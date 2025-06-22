package com.dsige.lectura.dominion.presentation.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.view.ContextThemeWrapper
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.Servicio
import com.dsige.lectura.dominion.presentation.viewModel.SuministroViewModel
import com.dsige.lectura.dominion.databinding.DialogLecturaBinding
import com.dsige.lectura.dominion.databinding.FragmentMainBinding
import com.dsige.lectura.dominion.helper.Constants.AVISOS
import com.dsige.lectura.dominion.helper.Constants.LECTURA
import com.dsige.lectura.dominion.helper.Constants.LECTURA_OBSERVADAS
import com.dsige.lectura.dominion.helper.Constants.RECUPEROS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_AVISOS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_LECTURA
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_LECTURA_OBSERVADAS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_RECUPEROS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_TAPAS
import com.dsige.lectura.dominion.helper.Constants.TAPAS
import com.dsige.lectura.dominion.presentation.activities.SuministroActivity
import com.dsige.lectura.dominion.presentation.adapters.ServicioAdapter
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

private const val ARG_PARAM1 = "param1"

@AndroidEntryPoint
class MainFragment : Fragment() {

    private val suministroViewModel by viewModels<SuministroViewModel>()
    private var usuarioId: Int = 0

    private val binding by lazy {
        FragmentMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            usuarioId = it.getInt(ARG_PARAM1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = binding.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindUI()
    }

    override fun onStart() {
        super.onStart()
        suministroViewModel.getServices()
    }

    private fun bindUI() {
        suministroViewModel.getServices()
        val layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.itemAnimator = DefaultItemAnimator()
        binding.recyclerView.layoutManager = layoutManager
        val serviciodapter = ServicioAdapter(object : OnItemClickListener.ServicesListener {
            override fun onItemClick(s: Servicio, v: View, position: Int) {
                if (s.id_servicio == 1) {
                    tipoLectura(s)
                } else {
                    val intent = Intent(context!!, SuministroActivity::class.java)
                    intent.putExtra("estado", s.id_servicio)
                    intent.putExtra("nombre", s.nombre_servicio)
                    intent.putExtra("ubicacionId", s.ubicacion)
                    startActivity(intent)
                }

            }
        })
        binding.recyclerView.adapter = serviciodapter
        suministroViewModel.getServicios().observe(viewLifecycleOwner) {
            serviciodapter.addItems(it)
        }
    }


    private fun tipoLectura(s: Servicio) {
        val dialogBinding = DialogLecturaBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = MaterialAlertDialogBuilder(
            ContextThemeWrapper(
                requireContext(),
                R.style.AppTheme
            )
        ).apply {
            setTitle("Elija una opción")
            setView(dialogBinding.root)
            setIcon(R.mipmap.ic_launcher_round)

        }.create().apply {
            show()
        }

        suministroViewModel.getTipoLectura()

        dialogBinding.apply {
            linearLayoutNormales.setOnClickListener {
                val intent = Intent(context, SuministroActivity::class.java)
                intent.putExtra("estado", LECTURA)
                intent.putExtra("nombre", SERVICES_LECTURA)
                intent.putExtra("ubicacionId", s.ubicacion)
                startActivity(intent)
                dialog.dismiss()
            }

            linearLayoutObservadas.setOnClickListener {
                val intent = Intent(context, SuministroActivity::class.java)
                intent.putExtra("estado", LECTURA_OBSERVADAS)
                intent.putExtra("nombre", SERVICES_LECTURA_OBSERVADAS)
                intent.putExtra("ubicacionId", s.ubicacion)
                startActivity(intent)
                dialog.dismiss()
            }

            linearLayoutTapas.setOnClickListener {
                val intent = Intent(requireContext(), SuministroActivity::class.java)
                intent.putExtra("estado", TAPAS)
                intent.putExtra("nombre", SERVICES_TAPAS)
                intent.putExtra("ubicacionId", s.ubicacion)
                startActivity(intent)
                dialog.dismiss()
            }

            linearLayoutRecuperos.setOnClickListener {
                val intent = Intent(requireContext(), SuministroActivity::class.java)
                intent.putExtra("estado", RECUPEROS)
                intent.putExtra("nombre", SERVICES_RECUPEROS)
                intent.putExtra("ubicacionId", s.ubicacion)
                startActivity(intent)
                dialog.dismiss()
            }

            linearLayoutAvisos.setOnClickListener {
                val intent = Intent(requireContext(), SuministroActivity::class.java)
                intent.putExtra("estado", AVISOS)
                intent.putExtra("nombre", SERVICES_AVISOS)
                intent.putExtra("ubicacionId", s.ubicacion)
                startActivity(intent)
                dialog.dismiss()
            }

            suministroViewModel.getLecturas().observe(viewLifecycleOwner) { size ->
                size[0].takeIf { it != 0 }?.let {
                    textViewCountNormales.visibility = View.VISIBLE
                    textViewCountNormales.text = it.toString()
                }
                size[1].takeIf { it != 0 }?.let {
                    textViewCountObservadas.visibility = View.VISIBLE
                    textViewCountObservadas.text = it.toString()
                }
                size[2].takeIf { it != 0 }?.let {
                    textViewCountReclamos.visibility = View.VISIBLE
                    textViewCountReclamos.text = it.toString()
                }
                size[3].takeIf { it != 0 }?.let {
                    textViewCountRecuperos.visibility = View.VISIBLE
                    textViewCountRecuperos.text = it.toString()
                }
                size[4].takeIf { it != 0 }?.let {
                    textViewCountAvisos.visibility = View.VISIBLE
                    textViewCountAvisos.text = it.toString()
                }
            }

            buttonAceptar.setOnClickListener {
                dialog.dismiss()
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: Int) =
            MainFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_PARAM1, param1)
                }
            }
    }
}