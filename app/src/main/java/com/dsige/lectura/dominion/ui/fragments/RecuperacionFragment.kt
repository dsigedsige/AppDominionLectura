package com.dsige.lectura.dominion.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.dsige.lectura.dominion.data.local.model.Photo
import com.dsige.lectura.dominion.data.viewModel.SuministroViewModel
import com.dsige.lectura.dominion.databinding.FragmentRecuperacionBinding
import com.dsige.lectura.dominion.helper.Permission
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.ui.adapters.RecuperaPhotoAdapter
import com.dsige.lectura.dominion.ui.listeners.OnItemClickListener
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class RecuperacionFragment : Fragment() {

    private val suministroViewModel by viewModels<SuministroViewModel>()
    private var param1: String? = null
    private var param2: String? = null

    private val binding by lazy {
        FragmentRecuperacionBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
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
        suministroViewModel.getRecoveredPhotos()
    }

    private fun bindUI() {
        suministroViewModel.getRecoveredPhotos()

        val layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.itemAnimator = DefaultItemAnimator()
        binding.recyclerView.layoutManager = layoutManager
        val recuperaPhotoAdapter = RecuperaPhotoAdapter(object : OnItemClickListener.PhotoListener {
            override fun onItemClick(f: Photo, view: View, position: Int) {
                Util.toastMensaje(requireContext(), "En desarrollo")
            }
        })
        binding.recyclerView.adapter = recuperaPhotoAdapter
        suministroViewModel.getPhotosRecuperadas().observe(viewLifecycleOwner) {
            recuperaPhotoAdapter.addItems(it)
        }

    }

    private fun goCamera(nameImg: String) {
//        nameImg = Util.getFechaSuministro(
//            suministro.toInt(),
//            if (tipo == 2 || tipo == 9) 10 else tipo,
//            fechaAsignacion
//        )
//        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
//            takePictureIntent.resolveActivity(packageManager)?.also {
//                val photoFile: File? = try {
//                    Util.createImageFile(nameImg, this)
//                } catch (ex: IOException) {
//                    null
//                }
//                photoFile?.also {
//                    val uriSavedImage = Uri.fromFile(it)
//                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, uriSavedImage)
//
//                    if (Build.VERSION.SDK_INT >= 24) {
//                        try {
//                            val m =
//                                StrictMode::class.java.getMethod("disableDeathOnFileUriExposure")
//                            m.invoke(null)
//                        } catch (e: Exception) {
//                            e.printStackTrace()
//                        }
//                    }
//                    startActivityForResult(takePictureIntent, Permission.CAMERA_REQUEST)
//                }
//            }
//        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Permission.CAMERA_REQUEST && resultCode == AppCompatActivity.RESULT_OK) {

//                suministroViewModel.generarArchivo(
//                    nameImg,
//                    this@PhotoActivity,
//                    fechaAsignacion,
//                    direccion,
//                    gps.getLatitude().toString(),
//                    gps.getLongitude().toString(),
//                    receive,
//                    tipo
//                )


        }
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            RecuperacionFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}