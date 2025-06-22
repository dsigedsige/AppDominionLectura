package com.dsige.lectura.dominion.presentation.activities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.os.StrictMode
import android.provider.MediaStore
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.dsige.lectura.dominion.BuildConfig
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.Photo
import com.dsige.lectura.dominion.presentation.viewModel.SuministroViewModel
import com.dsige.lectura.dominion.databinding.ActivityPhotoBinding
import com.dsige.lectura.dominion.helper.Constants.AVISOS
import com.dsige.lectura.dominion.helper.Constants.LECTURA
import com.dsige.lectura.dominion.helper.Constants.TAPAS
import com.dsige.lectura.dominion.helper.Constants.RELECTURA
import com.dsige.lectura.dominion.helper.Constants.CORTE
import com.dsige.lectura.dominion.helper.Constants.GALLERY
import com.dsige.lectura.dominion.helper.Constants.PHOTO
import com.dsige.lectura.dominion.helper.Constants.RECONEXION
import com.dsige.lectura.dominion.helper.Constants.RECUPEROS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_AVISOS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_RECUPEROS
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_RELECTURA
import com.dsige.lectura.dominion.helper.Constants.Services.SERVICES_TAPAS
import com.dsige.lectura.dominion.helper.Gps
import com.dsige.lectura.dominion.helper.Permission.requestPermissions
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.presentation.adapters.PhotoAdapter
import com.dsige.lectura.dominion.presentation.state.NotifyState
import com.dsige.lectura.dominion.presentation.viewModel.NotifyViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observer
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.util.Locale

@AndroidEntryPoint
class PhotoActivity : AppCompatActivity(), View.OnClickListener {

    private val suministroViewModel by viewModels<SuministroViewModel>()
    private val notifyViewModel: NotifyViewModel by viewModels()

    private val binding by lazy {
        ActivityPhotoBinding.inflate(layoutInflater)
    }

    companion object {
        private const val REQUEST_SHOW_SETTINGS = 123
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.buttonGrabar -> formValidate()
            R.id.buttonPhoto -> {
                val commonPermissions = arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )

                val extendedPermissions = commonPermissions.toMutableList()

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    extendedPermissions.addAll(
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    )
                }

                requestPermissions(
                    extendedPermissions.toTypedArray(),
                    getString(R.string.dialog_accept_permission)
                ) {
                    formPhoto(PHOTO)
                }
            }
        }
    }

    private fun formPhoto(type: Int) {
        val gps = Gps(this)
        if (gps.isLocationEnabled()) {
            if (tipo == CORTE || tipo == RECONEXION) {
                latitud = gps.getLatitude().toString()
                longitud = gps.getLongitude().toString()
            } else {
                if (latitud.isEmpty()) {
                    latitud = gps.getLatitude().toString()
                }
                if (longitud.isEmpty()) {
                    longitud = gps.getLongitude().toString()
                }
            }

            val isLocation = tipo == RELECTURA || tipo == TAPAS || tipo == LECTURA
            if (isLocation) {
                latitud = gps.getLatitude().toString()
                longitud = gps.getLongitude().toString()
                getAddressFromCoordinates(gps.getLatitude(), gps.getLongitude(), type)
                return
            }

            validateSizePhotos(type)
        } else {
            gps.showSettingsAlert(this)
            return
        }
    }

    private fun getAddressFromCoordinates(latitude: Double, longitude: Double, type: Int) {
        val geocoder = Geocoder(this, Locale.getDefault())
        try {
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]

                val street = address.thoroughfare
                val streetNumber = address.subThoroughfare
                val district = address.subLocality
                val city = address.locality
                val country = address.countryName

                val components = mutableListOf<String?>()
                components.add(street)
                components.add(streetNumber)
                components.add(district)
                if (tipo != RELECTURA) {
                    components.add(city)
                }
                components.add(country)

                direction = components.filterNotNull().joinToString(", ")
            } else {
                direction = "No hay data"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            direction = "Exception ${e.message}"
        }

        validateSizePhotos(type)
    }

    private fun validateSizePhotos(type: Int) {
        binding.buttonPhoto.visibility = View.INVISIBLE
        when (tipo) {
            LECTURA -> {
                val maxAllowedPhotos = if (isPhotoFachada == 1) 2 else 1
                if (cantidad < maxAllowedPhotos) {
                    goCamera()
                } else {
                    suministroViewModel.setAlert("Máximo $maxAllowedPhotos foto${if (maxAllowedPhotos > 1) "s" else ""}")
                }
            }

            RELECTURA -> {
                if (cantidad < 2) {
                    when (type) {
                        PHOTO -> goCamera()
                        else -> openGallery()
                    }
                } else {
                    suministroViewModel.setAlert("Máximo 2 fotos")
                }
            }

            TAPAS, RECUPEROS, AVISOS -> {
                if (cantidad < 1) {
                    goCamera()
                } else
                    suministroViewModel.setAlert("Maximo 1 foto")
            }

            CORTE -> {
                if (cantidad < 2) {
                    goCamera()
                } else
                    suministroViewModel.setAlert("Maximo 2 fotos")
            }

            RECONEXION -> {
                if (cantidad < CORTE) {
                    goCamera()
                } else
                    suministroViewModel.setAlert("Maximo 3 fotos")
            }
        }
    }

    private fun formValidate() {
        when (tipo) {
            LECTURA -> {
                val maxAllowedPhotos = if (isPhotoFachada == 1) 2 else 1
                if (cantidad == maxAllowedPhotos) {
                    updateData(receive, tipo, true)
                } else {
                    suministroViewModel.setAlert("Se requiere $maxAllowedPhotos foto${if (maxAllowedPhotos > 1) "s" else ""}")
                }
            }

            RELECTURA -> {
                val requiredPhotos = if (pidePhoto == "SI") 2 else 1

                if (cantidad == requiredPhotos) {
                    updateData(receive, tipo, true)
                } else {
                    suministroViewModel.setAlert("Se requiere $requiredPhotos foto${if (requiredPhotos > 1) "s" else ""}")
                }
            }

            TAPAS, RECUPEROS, AVISOS -> {
                if (cantidad == 1) {
                    updateData(receive, tipo, true)
                } else
                    suministroViewModel.setAlert("Se requiere 1 foto")
            }

            CORTE -> {
                if (cantidad == 2) {
                    if (online == 1) {
                        confirmSend()
                    } else {
                        updateData(receive, tipo, true)
                    }
                } else
                    suministroViewModel.setAlert("Se requiere 2 fotos")
            }

            RECONEXION -> {
                if (cantidad == 3) {
                    if (parentId == 92) {
                        if (online == 1) {
                            confirmSend()
                        } else {
                            updateData(receive, tipo, true)
                        }
                    } else {
                        suministroViewModel.updateRegistro(receive, tipo, 2)
                    }
                } else
                    suministroViewModel.setAlert("Se requiere 3 fotos")
            }
        }
    }

    private lateinit var builder: AlertDialog.Builder
    private var dialog: AlertDialog? = null

    private var receive: Int = 0
    private var tipo: Int = 0
    private var cantidad: Int = 0
    private var estado: Int = 0
    private var parentId: Int = 0

    private var orden: Int = 0
    private var titulo: String = ""
    private var orden2: Int = 0
    private var online: Int = 0
    private var suministro: String = ""
    private var fechaAsignacion: String = ""
    private var direction: String = ""
    private var nameImg: String = ""
    private var ubicacionId: Int = 0
    private var latitud: String = ""
    private var longitud: String = ""
    private var lecturaId: String = ""
    private var namePhoto: String = ""
    private var addressText: String = ""
    private var isPhotoFachada: Int = 0
    private var amountFotoFachada: Int = 0
    private var pidePhoto: String = ""
    private var sendNotification: Boolean = false

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("fileName", direction)
        outState.putString("nameImg", nameImg)
        outState.putInt("parentId", parentId)
        outState.putString("fechaAsignacion", fechaAsignacion)
        outState.putString("latitud", latitud)
        outState.putString("longitud", longitud)
        outState.putString("pidePhoto", pidePhoto)
        outState.putInt("receive", receive)
        outState.putInt("tipo", tipo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        val b = intent.extras
        if (b != null) {
            receive = b.getInt("envioId")
            titulo = b.getString("nombre", "")
            orden = b.getInt("orden")
            orden2 = b.getInt("orden_2")
            tipo = b.getInt("tipo")
            estado = b.getInt("estado")
            suministro = b.getString("suministro", "")
            fechaAsignacion = b.getString("fechaAsignacion", "")

            val isLocation = tipo == RELECTURA || tipo == TAPAS || tipo == LECTURA
            if (!isLocation) {
                latitud = b.getString("latitud", "")
                longitud = b.getString("longitud", "")
                direction = b.getString("direccion", "")
            }

            ubicacionId = b.getInt("ubicacionId")
            lecturaId = b.getString("lecturaId", "")
            namePhoto = b.getString("namePhoto", "")
            pidePhoto = b.getString("pidePhoto", "")
            sendNotification = b.getBoolean("sendNotification", false)
            setOnClickListeners()
            bindUI(receive, tipo)

            if (sendNotification) {
                filterNotificationBySuministro()
                collectNotifyState()
            }
        }
    }

    private fun filterNotificationBySuministro() {
        notifyViewModel.startListeningBySuministro(receive.toString())
    }

    private fun collectNotifyState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                notifyViewModel.state.collect { state ->
                    when (state) {
                        is NotifyState.Loading -> {}

                        is NotifyState.Success -> {
                            val notification = state.notifies
                            when (notification?.estadoBloqueo) {
                                2 -> {
                                    Util.toastMensaje(this@PhotoActivity, "Suministro aprobado")
                                    hideViewPendingApproval()
                                }

                                3 -> {
                                    suministroViewModel.registerBlocked(receive)
                                    Util.toastMensaje(
                                        this@PhotoActivity,
                                        "Suministro desaprobado"
                                    )
                                    goBackListActivity()
                                }

                                else -> {
                                    showViewPendingApproval()
                                }
                            }
                        }

                        is NotifyState.Error -> {}
                    }
                }
            }
        }
    }

    private fun showViewPendingApproval() {
        binding.tvMessage.visibility = VISIBLE
        binding.progressBar.visibility = VISIBLE
        binding.buttonGrabar.visibility = GONE
        binding.buttonPhoto.visibility = GONE
    }

    private fun hideViewPendingApproval() {
        binding.tvMessage.visibility = GONE
        binding.progressBar.visibility = GONE
        binding.buttonPhoto.visibility = VISIBLE
        binding.buttonGrabar.visibility = VISIBLE
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SHOW_SETTINGS && resultCode == RESULT_OK) suministroViewModel.startLocationUpdates()
    }

    private fun bindUI(id: Int, tipo: Int) {
        lifecycle.addObserver(suministroViewModel)
        suministroViewModel.addressUpdates.observe(this, this::onAddressUpdate)
        suministroViewModel.resolveSettingsEvent.observe(this) {
            it.resolve(
                this,
                REQUEST_SHOW_SETTINGS
            )
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Ingresar Foto"
        if (tipo != CORTE) {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            binding.toolbar.setNavigationOnClickListener {
                when (tipo) {
                    RECONEXION -> goBackActivity(FormReconexionActivity::class.java)
                    else -> goBackActivity(FormLecturaActivity::class.java)
                }
                finish()
            }
        }

        suministroViewModel.user.observe(this) {
            online = it.operario_EnvioEn_Linea
        }

        binding.buttonGrabar.setOnClickListener(this)
        binding.buttonPhoto.setOnClickListener(this)

        if (tipo == RECONEXION) {
            binding.buttonGrabar.text = String.format("Siguiente")
        }

        suministroViewModel.getRegistroBySuministro(id).observe(this) {
            if (it != null) {
                parentId = it.parentId
                isPhotoFachada = it.photoFachada

                checkIsPhotoFachada(isPhotoFachada == 1 && amountFotoFachada == 0)
            }
        }

        val layoutManager = GridLayoutManager(this, 2)
        val photoAdapter = PhotoAdapter(object : PhotoAdapter.OnItemClickListener {
            override fun onItemClick(photo: Photo, view: View, position: Int) {
                showPopupMenu(photo, view)
            }
        })
        binding.recyclerView.itemAnimator = DefaultItemAnimator()
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = photoAdapter


        suministroViewModel.getPhotoAllBySuministro(id, tipo, 0).observe(this) {
            cantidad = it.size

            amountFotoFachada = it.count { count -> count.tipoEntrada == 1 }

            checkIsPhotoFachada(isPhotoFachada == 1 && amountFotoFachada == 0)

            if (tipo == RELECTURA && pidePhoto == "SI" && it.size == 1) {
                binding.btnGallery.visibility = VISIBLE
            } else {
                binding.btnGallery.visibility = GONE
            }

            photoAdapter.addItems(it)
        }

        suministroViewModel.mensajeAlert.observe(this) {
            binding.buttonPhoto.visibility = VISIBLE
            Util.dialogMensaje(this, "Mensaje", it)
        }
        suministroViewModel.mensajeError.observe(this) {
            if (it != null) {
                binding.buttonPhoto.visibility = VISIBLE
                closeLoad()
                Util.toastMensaje(this, it)
            }
        }
        suministroViewModel.mensajeSuccess.observe(this) {
            if (it != null) {
                binding.buttonPhoto.visibility = VISIBLE
                closeLoad()
                if (it == "firma") {
                    val intent = Intent(this@PhotoActivity, ReconexionFirmActivity::class.java)
                    intent.putExtra("envioId", receive)
                    intent.putExtra("tipo", tipo)
                    intent.putExtra("online", online)
                    intent.putExtra("orden", orden)
                    intent.putExtra("orden_2", orden2)
                    intent.putExtra("suministro", suministro)
                    intent.putExtra("estado", estado)
                    intent.putExtra("nombre", titulo)
                    intent.putExtra("fechaAsignacion", fechaAsignacion)
                    intent.putExtra("direccion", direction)
                    intent.putExtra("latitud", latitud)
                    intent.putExtra("longitud", longitud)
                    startActivity(intent)
                    finish()
                } else {
                    siguienteOrden(tipo, estado)
                }
                Util.toastMensaje(this, it)
            }
        }
    }

    private fun setOnClickListeners() {
        binding.btnGallery.setOnClickListener {

            val commonPermissions = arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )

            val extendedPermissions = commonPermissions.toMutableList()

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                extendedPermissions.addAll(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                )
            }

            requestPermissions(
                extendedPermissions.toTypedArray(),
                getString(R.string.dialog_accept_permission)
            ) {
                formPhoto(GALLERY)
            }

        }
    }

    private fun onAddressUpdate(address: Address?) {
        addressText = address?.getAddressLine(0) ?: "N/A"
    }

    private fun goBackListActivity(){
        val intent = Intent(this@PhotoActivity, SuministroActivity::class.java)
        intent.putExtra("nombre", SERVICES_RELECTURA)
        intent.putExtra("estado", estado)
        intent.putExtra("ubicacionId", ubicacionId)
        startActivity(intent)
        finish()
    }

    private fun goBackActivity(activity: Class<*>) {
        val intent = Intent(this, activity)
        intent.putExtra("orden", orden)
        intent.putExtra("nombre", titulo)
        intent.putExtra("estado", estado)
        intent.putExtra("ubicacionId", ubicacionId)
        startActivity(intent)
        finish()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (tipo != CORTE) {
                when (tipo) {
                    RECONEXION -> goBackActivity(FormReconexionActivity::class.java)
                    else -> goBackActivity(FormLecturaActivity::class.java)
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun showPopupMenu(p: Photo, v: View) {
        val popupMenu = PopupMenu(this, v)
        popupMenu.menu.add(0, Menu.FIRST, 0, getText(R.string.ver))
        popupMenu.menu.add(1, Menu.FIRST + 1, 1, getText(R.string.deletePhoto))
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> {
                    val intent = Intent(this@PhotoActivity, PreviewCameraActivity::class.java)
                    intent.putExtra("nameImg", p.rutaFoto)
                    startActivity(intent)
                }

                2 -> confirmDeletePhoto(p)

            }
            false
        }
        popupMenu.show()
    }

    private fun load() {
        builder = AlertDialog.Builder(ContextThemeWrapper(this, R.style.AppTheme))
        @SuppressLint("InflateParams") val view =
            LayoutInflater.from(this).inflate(R.layout.dialog_login, null)
        val textViewTitle: TextView = view.findViewById(R.id.textViewTitle)
        builder.setView(view)
        textViewTitle.text = String.format("Enviando...")
        dialog = builder.create()
        dialog?.setCanceledOnTouchOutside(false)
        dialog?.setCancelable(false)
        dialog?.show()
    }

    private fun closeLoad() {
        if (dialog?.isShowing == true) {
            dialog?.dismiss()
        }
    }

    private fun confirmDeletePhoto(p: Photo) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Mensaje")
            .setMessage("Estas seguro de Eliminar esta foto ?")
            .setPositiveButton("SI") { dialog, _ ->
                suministroViewModel.deletePhoto(p, this)
                dialog.dismiss()
            }
            .setNegativeButton("NO") { dialog, _ ->
                dialog.cancel()
            }.show()
    }

    private fun goCamera() {
        nameImg = when (tipo) {
            CORTE, RECONEXION -> Util.getFechaSuministro(suministro.toInt(), tipo, fechaAsignacion)
            else -> Util.getFechaSuministroNew(
                if (isPhotoFachada == 1 && amountFotoFachada == 0) "F_$namePhoto" else namePhoto,
                lecturaId,
                cantidad + 1
            )
        }

        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            takePictureIntent.resolveActivity(this.packageManager)?.also {
                val photoFile: File? = try {
                    Util.createImageFile(nameImg, this)
                } catch (ex: IOException) {
                    null
                }
                photoFile?.also {
                    val uriSavedImage = FileProvider.getUriForFile(
                        this, BuildConfig.APPLICATION_ID + ".fileprovider", it
                    )
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, uriSavedImage)

                    if (Build.VERSION.SDK_INT >= 24) {
                        try {
                            val m =
                                StrictMode::class.java.getMethod("disableDeathOnFileUriExposure")
                            m.invoke(null)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                    cameraResultLauncher.launch(takePictureIntent)
                }
            }
        }
    }

    private val cameraResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                suministroViewModel.generatePhoto(
                    nameImg = nameImg,
                    context = this@PhotoActivity,
                    fechaAsignacion = fechaAsignacion,
                    direccion = if (tipo == CORTE || tipo == RECONEXION) addressText else direction,
                    latitud = latitud,
                    longitud = longitud,
                    receive = receive,
                    tipo = tipo,
                    fachada = isPhotoFachada,
                    suministro = suministro
                )
            }
            binding.buttonPhoto.visibility = VISIBLE
        }

    private fun updateData(receive: Int, tipo: Int, guardar: Boolean) {
        when (tipo) {
            LECTURA, RELECTURA, TAPAS, RECUPEROS, AVISOS -> {
                suministroViewModel.updateRegistro(receive, tipo, 1)
            }

            CORTE -> {
                if (guardar) {
                    suministroViewModel.updateRegistro(receive, tipo, 1)
                    return
                }
                if (online == 1) {
                    suministroViewModel.verificateCorte(suministro, receive, this)
                } else {
                    suministroViewModel.updateRegistro(receive, tipo, 1)
                }
            }

            RECONEXION -> {
                if (guardar) {
                    suministroViewModel.updateRegistro(receive, tipo, 1)
                    return
                }
                if (online == 1) {
                    suministroViewModel.sendFiles(receive, this)
                } else {
                    suministroViewModel.updateRegistro(receive, tipo, 1)
                }
            }
        }
    }

    private fun siguienteOrden(tipo: Int, estado: Int) {
        val title = when (estado) {
            LECTURA -> "Lectura Normales"
            RELECTURA -> "Relectura"
            CORTE -> "Cortes"
            RECONEXION -> "Reconexión"
            TAPAS -> SERVICES_TAPAS
            RECUPEROS -> SERVICES_RECUPEROS
            AVISOS -> SERVICES_AVISOS
            6 -> "Lectura Observadas"
            7 -> "Lectura Manuales"
            else -> ""

        }

        suministroViewModel.getSuministroRight(estado, orden, orden2)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<Int> {
                override fun onComplete() {}
                override fun onSubscribe(d: Disposable) {}
                override fun onError(e: Throwable) {
                    val intent = Intent(this@PhotoActivity, SuministroActivity::class.java)
                    intent.putExtra("nombre", title)
                    intent.putExtra("estado", estado)
                    startActivity(intent)
                    finish()
                }

                override fun onNext(t: Int) {
                    when (tipo) {
                        CORTE -> goListaSuministro("Corte", tipo)
                        RECONEXION -> goListaSuministro("Reconexión", tipo)
                        else -> {
                            val intent = Intent(this@PhotoActivity, FormLecturaActivity::class.java)
                            intent.putExtra("orden", t)
                            intent.putExtra("nombre", title)
                            intent.putExtra("estado", estado)
                            intent.putExtra("ubicacionId", ubicacionId)
                            startActivity(intent)
                            finish()
                        }
                    }
                }
            })
    }

    private fun goListaSuministro(title: String, tipo: Int) {
        val intent = Intent(this@PhotoActivity, SuministroActivity::class.java)
        intent.putExtra("nombre", title)
        intent.putExtra("estado", tipo)
        startActivity(intent)
        finish()
    }

    private fun confirmSend() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Mensaje")
            .setMessage("Estas seguro de enviar ?")
            .setPositiveButton("SI") { dialog, _ ->
                load()
                updateData(receive, tipo, false)
                dialog.dismiss()
            }
            .setNegativeButton("GUARDAR") { dialog, _ ->
                updateData(receive, tipo, true)
                dialog.cancel()
            }.show()
    }

    private fun checkIsPhotoFachada(value: Boolean) {
        if (value) showLayoutPhotoFachada() else hideLayoutPhotoFachada()
    }

    private fun showLayoutPhotoFachada() {
        binding.tvPhotoFachada.visibility = VISIBLE
    }

    private fun hideLayoutPhotoFachada() {
        binding.tvPhotoFachada.visibility = GONE
    }

    private fun openGallery() {
        nameImg = Util.getFechaSuministroNew(
            if (isPhotoFachada == 1 && amountFotoFachada == 0) "F_$namePhoto" else namePhoto,
            lecturaId,
            cantidad + 1
        )

        val i = Intent(Intent.ACTION_GET_CONTENT)
        i.type = "image/*"
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false)
        i.putExtra(Intent.EXTRA_LOCAL_ONLY, true)
        galleryResultLauncher.launch(i)
    }


    private val galleryResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                if (data != null) {
                    suministroViewModel.getFileFromGallery(
                        nameImg = nameImg,
                        context = this@PhotoActivity,
                        fechaAsignacion = fechaAsignacion,
                        direccion = if (tipo == CORTE || tipo == RECONEXION) addressText else direction,
                        latitud = latitud,
                        longitud = longitud,
                        receive = receive,
                        tipo = tipo,
                        fachada = isPhotoFachada,
                        suministro = suministro,
                        data = data
                    )
                }
            }
        }
}