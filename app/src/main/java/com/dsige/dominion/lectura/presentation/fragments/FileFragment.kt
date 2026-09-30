package com.dsige.dominion.lectura.presentation.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.viewpager.widget.ViewPager
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.GrandesClientes
import com.dsige.dominion.lectura.presentation.viewModel.ClienteViewModel
import com.dsige.dominion.lectura.databinding.FragmentFileBinding
import com.dsige.dominion.lectura.helper.Util
import dagger.hilt.android.AndroidEntryPoint

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class FileFragment : Fragment(), View.OnClickListener {

    private val binding by lazy {
        FragmentFileBinding.inflate(layoutInflater)
    }
    override fun onClick(v: View) {
        when (v.id) {
            R.id.fabVerificate -> if (c.estado == 7) {
                load()
                clienteViewModel.verificateFile(c)
            } else {
                clienteViewModel.setError("Favor de completar el primer formulario.")
            }
            R.id.fabClose -> requireActivity().finish()
        }
    }


    private val clienteViewModel by viewModels<ClienteViewModel>()

    lateinit var c: GrandesClientes
    private var clienteId: Int = 0
    lateinit var builder: AlertDialog.Builder
    private var dialog: AlertDialog? = null
    private var viewPager: ViewPager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            clienteId = it.getInt(ARG_PARAM1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = binding.root
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindUI()
    }

    private fun bindUI() {
        viewPager = requireActivity().findViewById(R.id.viewPager)
        clienteViewModel.getClienteById(clienteId).observe(viewLifecycleOwner) {
            c = it
            binding.editTextCodigoEMR.setText(c.codigoEMR)
        }

        clienteViewModel.mensajeError.observe(viewLifecycleOwner) { s ->
            if (s != null) {
                closeLoad()
                if (s == "Favor de completar el primer formulario.") {
                    Util.dialogMensaje(requireContext(), "Mensaje", s)
                    viewPager?.currentItem = 0
                } else {
                    binding.textViewMensaje.text = s
                }
            }
        }

        clienteViewModel.mensajeSuccess.observe(viewLifecycleOwner) { s ->
            if (s != null) {
                closeLoad()
                binding.fabVerificate.visibility = View.GONE
                binding.fabClose.visibility = View.VISIBLE
                binding.textViewMensaje.text = s
            }
        }

        binding.fabVerificate.setOnClickListener(this)
        binding.fabClose.setOnClickListener(this)
    }

    private fun load() {
        builder = AlertDialog.Builder(ContextThemeWrapper(context, R.style.AppTheme))
        @SuppressLint("InflateParams") val view =
            LayoutInflater.from(context).inflate(R.layout.dialog_login, null)
        builder.setView(view)
        val textViewTitle: TextView = view.findViewById(R.id.textViewTitle)
        textViewTitle.text = String.format("%s", "Verificando...")
        dialog = builder.create()
        dialog!!.setCanceledOnTouchOutside(false)
        dialog!!.setCancelable(false)
        dialog!!.show()
    }

    private fun closeLoad() {
        if (dialog != null) {
            if (dialog!!.isShowing) {
                dialog!!.dismiss()
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: Int) =
            FileFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_PARAM1, param1)
                }
            }
    }
}