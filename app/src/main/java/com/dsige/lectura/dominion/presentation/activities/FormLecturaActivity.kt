package com.dsige.lectura.dominion.presentation.activities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dsige.lectura.dominion.presentation.adapters.DetalleGrupoAdapter
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.*
import com.dsige.lectura.dominion.presentation.viewModel.SuministroViewModel
import com.dsige.lectura.dominion.databinding.ActivityFormLecturaBinding
import com.dsige.lectura.dominion.domain.model.NotifyModel
import com.dsige.lectura.dominion.helper.Constants.AVISOS
import com.dsige.lectura.dominion.helper.Constants.LECTURA
import com.dsige.lectura.dominion.helper.Constants.LECTURA_OBSERVADAS
import com.dsige.lectura.dominion.helper.Constants.Observations.LECTURA_OK
import com.dsige.lectura.dominion.helper.Constants.RECUPEROS
import com.dsige.lectura.dominion.helper.Constants.RELECTURA
import com.dsige.lectura.dominion.helper.Constants.RelecturaValues.MOTIVO
import com.dsige.lectura.dominion.helper.Constants.RelecturaValues.OBSERVATION
import com.dsige.lectura.dominion.helper.Constants.TAPAS
import com.dsige.lectura.dominion.helper.Gps
import com.dsige.lectura.dominion.helper.Permission.requestPermissions
import com.dsige.lectura.dominion.helper.Util
import com.dsige.lectura.dominion.presentation.listeners.OnItemClickListener
import com.dsige.lectura.dominion.presentation.viewModel.NotifyViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.Timestamp
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observer
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.schedulers.Schedulers

@AndroidEntryPoint
class FormLecturaActivity : AppCompatActivity(), View.OnClickListener {

    private val suministroViewModel by viewModels<SuministroViewModel>()
    private val notifyViewModel: NotifyViewModel by viewModels()


    private val binding by lazy {
        ActivityFormLecturaBinding.inflate(layoutInflater)
    }

    override fun onClick(v: View) {
        with(binding) {
            when (v.id) {
                R.id.buttonGrabar -> requestPermissions(
                    arrayOf(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Manifest.permission.ACCESS_FINE_LOCATION
                            Manifest.permission.POST_NOTIFICATIONS
                        } else {
                            Manifest.permission.ACCESS_FINE_LOCATION
                            Manifest.permission.READ_EXTERNAL_STORAGE
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        }
                    ), getString(R.string.dialog_accept_permission)
                ) {
                    formRegistro()
                }

                R.id.editTextDialogObservacion -> dialogSpinner(OBSERVATION)
                R.id.checkBoxUbicacionInterno -> {
                    if (checkBoxUbicacionInterno.isChecked) {
                        r.registro_Desplaza = "2"
                        checkBoxUbicacionExterno.isChecked = false
                    }
                }

                R.id.checkBoxUbicacionExterno -> {
                    if (checkBoxUbicacionExterno.isChecked) {
                        r.registro_Desplaza = "1"
                        checkBoxUbicacionInterno.isChecked = false
                    }
                }

                R.id.imageViewMap -> {
                    if (latitud.isNotEmpty() || longitud.isNotEmpty()) {
                        Util.hideKeyboard(this@FormLecturaActivity)
                        startActivity(
                            Intent(
                                this@FormLecturaActivity,
                                MapsActivity::class.java
                            ).putExtra("latitud", latitud).putExtra("longitud", longitud)
                                .putExtra("title", suministroNumero)
                        )
                    } else {
                        Util.toastMensaje(
                            this@FormLecturaActivity, "Este suministro no cuenta con coordenadas"
                        )
                    }
                }
            }
        }
    }


    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.options, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        Util.hideKeyboard(this)
        when (item.itemId) {
            R.id.before -> beforeOrAfterSuministro(estado, "Before")
            R.id.after -> beforeOrAfterSuministro(estado, "Next")
        }
        return super.onOptionsItemSelected(item)
    }


    private var orden: Int = 0
    private var ordenOperario: Int = 0
    private var titulo: String = ""
    private var estado: Int = 0
    private var online: Int = 0
    private var tipoCliente: Int = 0
    private var cliente: String = ""
    private var telefono: String = ""

    // Se utiliza para Lectura Recuperadas
    private var recuperada = 0
    private var pidePhoto: String = ""
    private var pideLectura: String = ""

    private var lecturaAnterior: Double = 0.0
    private var lecturaMax: Double = 0.0
    private var lecturaMin: Double = 0.0


    private var contrato: String = ""
    private var fechaAsignacion: String = ""
    private var grupoId: Int = 0
    private var ubicacionId: Int = 0
    private var direccion: String = ""
    private var latitud: String = ""
    private var longitud: String = ""

    private var suministroNumero = ""
    private var tipo: Int = 0
    private var lecturaManual: Int = 0
    private var namePhoto: String = ""
    private var lecturaId: String = ""
    private var sendNotification: Boolean = false

    private lateinit var r: Registro

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        r = Registro()

        val b = intent.extras
        if (b != null) {
            titulo = b.getString("nombre", "")
            orden = b.getInt("orden")
            estado = b.getInt("estado")
            ubicacionId = b.getInt("ubicacionId")
            bindUI()
            setOnClickListeners()
        }
    }

    private fun bindUI() {
        with(binding) {
            setSupportActionBar(toolbar)
            supportActionBar?.title = titulo
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            toolbar.setNavigationOnClickListener {
                Util.hideKeyboard(this@FormLecturaActivity)
                finish()
            }

            suministroViewModel.getRegistros().observe(this@FormLecturaActivity) {
                if (it.size >= 10) {
                    Util.executeLecturaWork(this@FormLecturaActivity)
                }
            }

            tipo = if (estado == LECTURA || estado == LECTURA_OBSERVADAS) LECTURA else estado
            recuperada = if (estado == 10) 10 else 0
            lecturaManual = if (estado == 7) 1 else 0

            suministroViewModel.user.observe(this@FormLecturaActivity) {
                online = it.operario_EnvioEn_Linea
                r.iD_Operario = it.iD_Operario
            }

            getLecturaByOrden(orden)

            Util.showKeyboard(editTextLectura, this@FormLecturaActivity)
            editTextLectura.setOnEditorActionListener { v, _, _ ->
                if (v.text.toString().isNotEmpty()) {
                    Util.hideKeyboard(this@FormLecturaActivity)
                }
                true
            }

            buttonGrabar.setOnClickListener(this@FormLecturaActivity)
            checkBoxUbicacionInterno.setOnClickListener(this@FormLecturaActivity)
            checkBoxUbicacionExterno.setOnClickListener(this@FormLecturaActivity)
            imageViewMap.setOnClickListener(this@FormLecturaActivity)
            editTextDialogObservacion.setOnClickListener(this@FormLecturaActivity)

            suministroViewModel.mensajeSuccess.observe(this@FormLecturaActivity) {
                if (it == "photo") {
                    sendNotification()
                    goToPhoto()
                } else {
                    Util.toastMensaje(this@FormLecturaActivity, it)
                    clearView()
                    beforeOrAfterSuministro(estado, "Next")
                }
            }
            suministroViewModel.mensajeError.observe(this@FormLecturaActivity) {
                Util.toastMensaje(this@FormLecturaActivity, it)
            }
        }
    }

    private fun setOnClickListeners() {
        binding.editTextMotivo.setOnClickListener {
            dialogSpinner(MOTIVO)
        }
    }

    private fun dialogSpinner(type: Int) {
        val builder = MaterialAlertDialogBuilder(ContextThemeWrapper(this, R.style.AppTheme))
        @SuppressLint("InflateParams") val v =
            LayoutInflater.from(this).inflate(R.layout.dialog_combo, null)
        val textViewTitulo: TextView = v.findViewById(R.id.textViewTitulo)
        val recyclerView: RecyclerView = v.findViewById(R.id.recyclerView)
        val layoutManager = LinearLayoutManager(this)
        recyclerView.itemAnimator = DefaultItemAnimator()
        recyclerView.layoutManager = layoutManager
        recyclerView.addItemDecoration(
            DividerItemDecoration(
                recyclerView.context, DividerItemDecoration.VERTICAL
            )
        )
        builder.setView(v)
        val dialog = builder.create()
        dialog.show()

        with(binding) {
            when (type) {
                OBSERVATION -> {
                    textViewTitulo.text = String.format("%s", "Codigo de Observación")
                    val detalleGrupoAdapter =
                        DetalleGrupoAdapter(object : OnItemClickListener.DetalleGrupoListener {
                            override fun onItemClick(d: DetalleGrupo, view: View, position: Int) {

                                validateSpinnerNotification(d)

                                if (estado == LECTURA) {
                                    pidePhoto = d.pideFoto
                                    pideLectura = d.pideLectura
                                }
                                r.registro_Constancia = ""
                                editTextMotivo.text = null

                                r.grupo_Incidencia_Codigo = d.iD_DetalleGrupo.toString()
                                r.grupoIndicenciaCodigoNombre = d.descripcion
                                editTextDialogObservacion.setText(d.descripcion)
                                grupoId = d.iD_DetalleGrupo

                                if (d.iD_DetalleGrupo == 5) {
                                    layoutMedidor.visibility = VISIBLE
                                    layoutLectura.visibility = VISIBLE
                                    layoutNroLectura.visibility = GONE
                                    editTextLectura.text = null
                                } else {
                                    layoutMedidor.visibility = GONE
                                    layoutLectura.visibility = GONE
                                    layoutNroLectura.visibility = VISIBLE
                                    layoutObservacion.visibility = VISIBLE
                                }

                                if (pideLectura == "NO") {
                                    editTextLectura.text = null
                                    editTextLectura.isEnabled = false
                                } else {
                                    editTextLectura.isEnabled = true
                                }

                                if (estado != 1) {
                                    if (d.ubicaMedidor != 0) {
                                        r.registro_Desplaza = d.ubicaMedidor.toString()
                                        when (d.ubicaMedidor) {
                                            2 -> {
                                                checkBoxUbicacionInterno.isChecked = true
                                                checkBoxUbicacionExterno.isChecked = false
                                            }

                                            1 -> {
                                                checkBoxUbicacionExterno.isChecked = true
                                                checkBoxUbicacionInterno.isChecked = false
                                            }
                                        }
                                    }
                                }

                                dialog.dismiss()
                            }
                        })
                    recyclerView.adapter = detalleGrupoAdapter
                    val lecturaEstado =
                        if (estado == 1 || estado == 7 || estado == 6 || estado == 9 || estado == 10) 1 else estado

                    suministroViewModel.getDetalleGrupoByLectura(lecturaEstado)
                        .observe(this@FormLecturaActivity) {
                            detalleGrupoAdapter.addItems(it)
                        }
                }

                MOTIVO -> {
                    textViewTitulo.text = String.format("%s", "Motivo")
                    val detalleGrupoAdapter =
                        DetalleGrupoAdapter(object : OnItemClickListener.DetalleGrupoListener {
                            override fun onItemClick(d: DetalleGrupo, view: View, position: Int) {
                                pidePhoto = d.pideFoto
                                pideLectura = d.pideLectura
                                r.registro_Constancia = d.iD_DetalleGrupo.toString()
                                editTextMotivo.setText(d.descripcion)
                                dialog.dismiss()
                            }
                        })
                    recyclerView.adapter = detalleGrupoAdapter

                    suministroViewModel.getMotivoRelectura(r.grupo_Incidencia_Codigo.toInt())
                        .observe(this@FormLecturaActivity) {
                            detalleGrupoAdapter.addItems(it)
                        }
                }
            }
        }
    }

    private fun validateInitialNotification(register: Registro) {
        sendNotification = register.grupoIndicenciaCodigoNombre.uppercase().contains(LECTURA_OK)
            .not() && estado == RELECTURA
    }

    private fun validateSpinnerNotification(detalle: DetalleGrupo) {
        sendNotification = detalle.descripcion.uppercase().contains(LECTURA_OK)
            .not() && detalle.id_Servicio == RELECTURA
    }

    private fun clearView() {
        r = Registro()
        with(binding) {
            editTextLectura.text = null
        }
    }

    /**
     * estado = Tipo de Servicio
     * */
    private fun beforeOrAfterSuministro(estado: Int, type: String) {
        clearView()
        when (type) {
            "Before" -> suministroViewModel.getSuministroLeft(estado, orden, ordenOperario)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Int> {
                    override fun onComplete() {}
                    override fun onSubscribe(d: Disposable) {}
                    override fun onError(e: Throwable) {}
                    override fun onNext(t: Int) {
                        getLecturaByOrden(t)
                    }
                })

            "Next" -> suministroViewModel.getSuministroRight(estado, orden, ordenOperario)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Int> {
                    override fun onComplete() {}
                    override fun onSubscribe(d: Disposable) {}
                    override fun onError(e: Throwable) {}
                    override fun onNext(t: Int) {
                        getLecturaByOrden(t)
                    }
                })
        }
    }

    private fun getLecturaByOrden(number: Int) {
        suministroViewModel.getSuministroLecturaByOrdenTask(number)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<SuministroLectura> {
                override fun onComplete() {}
                override fun onSubscribe(d: Disposable) {}
                override fun onError(e: Throwable) {}
                override fun onNext(s: SuministroLectura) {
                    showSuministro(s)
                }
            })
    }

    private fun showSuministro(it: SuministroLectura) {
        with(binding) {
            if (it.estado == 1 && it.tipoCliente == 1) {
                Util.setMultiTextColor(
                    arrayListOf(
                        textViewCliente,
                        textView7,
                        textViewDireccion,
                        textViewContrato,
                        textViewMedidor
                    ), this@FormLecturaActivity, R.color.colorRed
                )
            } else {
                Util.setMultiTextColor(
                    arrayListOf(
                        textViewCliente,
                        textView7,
                        textViewDireccion,
                        textViewContrato,
                        textViewMedidor
                    ), this@FormLecturaActivity, R.color.colorPrimary
                )
            }

            if (estado == RELECTURA) {
                layoutMotivo.visibility = VISIBLE
            }

            lecturaMax = it.suministro_LecturaMaxima.toDouble()
            lecturaMin = it.suministro_LecturaMinima.toDouble()

            textViewContrato.text = String.format("Cuenta contrato : %s", it.suministro_Numero)
            contrato = it.suministro_Numero
            fechaAsignacion = it.fechaAsignacion
            textViewMedidor.text = String.format("Medidor : %s", it.suministro_Medidor)
            textViewCliente.text = it.suministro_Cliente
            textViewDireccion.text = it.suministro_Direccion
            direccion = it.suministro_Direccion
            textViewOrden.text = String.format("Orden : %s", it.orden)

            // For Lectura
            r.photoFachada = it.valida6
            r.iD_Suministro = it.iD_Suministro
            r.registro_TipoProceso = it.suministro_TipoProceso
            r.fecha_Sincronizacion_Android = Util.getFechaActual()
            lecturaAnterior = it.lecturaAnterior.toDouble()
            r.suministro_Numero = it.suministro_Numero.toInt()
            tipoCliente = it.tipoCliente
            cliente = it.suministro_Cliente
            orden = it.orden
            ordenOperario = it.suministroOperario_Orden

            textViewTelefono.visibility = VISIBLE
            textViewNota.visibility = VISIBLE
            textViewTelefono.text = String.format("Telf : %s", it.telefono)
            telefono = it.telefono
            textViewNota.text = it.nota

            latitud = it.latitud
            longitud = it.longitud
            suministroNumero = it.suministro_Numero
            namePhoto = it.namePhoto
            lecturaId = it.lecturaId

            suministroViewModel.getRegistroBySuministroTask(it.iD_Suministro)
                .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Registro> {
                    override fun onComplete() {}
                    override fun onSubscribe(d: Disposable) {}
                    override fun onError(e: Throwable) {
                        getComboObservation()
                    }

                    override fun onNext(d: Registro) {
                        validateInitialNotification(d)
                        r = d

                        when (d.registro_Desplaza) {
                            "2" -> {
                                checkBoxUbicacionInterno.isChecked = true
                                checkBoxUbicacionExterno.isChecked = false
                            }

                            "1" -> {
                                checkBoxUbicacionExterno.isChecked = true
                                checkBoxUbicacionInterno.isChecked = false
                            }
                        }

                        pidePhoto = d.pidePhoto
                        pideLectura = d.pideLectura
                        grupoId = d.grupo_Incidencia_Codigo.toInt()
                        editTextDialogObservacion.setText(d.grupoIndicenciaCodigoNombre)
                        editTextMotivo.setText(d.motivoNombre)
                        if (grupoId == 5) {
                            layoutMedidor.visibility = VISIBLE
                            layoutLectura.visibility = VISIBLE
                            layoutNroLectura.visibility = GONE
                            editTextLectura.text = null

                            val obs: List<String> = d.registro_Observacion.split("/")
                            if (obs.isNotEmpty()) {
                                editTextMedidor.setText(obs[0])
                                editTextLectura2.setText(obs[1])
                            }
                        } else {
                            layoutMedidor.visibility = GONE
                            layoutLectura.visibility = GONE
                            layoutNroLectura.visibility = VISIBLE
                            layoutObservacion.visibility = VISIBLE
                            editTextObservacion.setText(d.registro_Observacion)
                        }

                        editTextLectura.setText(d.registro_Lectura)
                    }
                })
        }
    }

    private fun getComboObservation() {
        with(binding) {
            checkBoxUbicacionExterno.isChecked = false
            checkBoxUbicacionInterno.isChecked = false
            editTextObservacion.text = null
        }

        val lecturaEstado =
            if (estado == LECTURA || estado == LECTURA_OBSERVADAS || estado == TAPAS || estado == RECUPEROS || estado == AVISOS) LECTURA else estado

        suministroViewModel.getDetalleGrupoByFirstLectura(lecturaEstado)
            .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<DetalleGrupo> {
                override fun onSubscribe(d: Disposable) {}
                override fun onError(e: Throwable) {}
                override fun onComplete() {}
                override fun onNext(d: DetalleGrupo) {
                    if (tipo == LECTURA) {
                        pidePhoto = d.pideFoto
                        pideLectura = d.pideLectura
                    }
                    r.grupo_Incidencia_Codigo = d.iD_DetalleGrupo.toString()
                    r.grupoIndicenciaCodigoNombre = d.descripcion
                    with(binding) {
                        editTextDialogObservacion.setText(d.descripcion)
                        if (pideLectura == "NO") {
                            editTextLectura.text = null
                            editTextLectura.isEnabled = false
                        } else {
                            editTextLectura.isEnabled = true
                        }
                    }
                }
            })
    }

    private fun formRegistro() {
        with(binding) {
            val valConfirm: String = editTextLectura.text.toString()
            val lectura: Int = if (valConfirm.isEmpty()) 0 else valConfirm.toInt()
            val gps = Gps(this@FormLecturaActivity)
            if (gps.isLocationEnabled()) {
                if (gps.getLatitude().toString() == "0.0" || gps.getLongitude()
                        .toString() == "0.0"
                ) {
                    gps.showAlert(this@FormLecturaActivity)
                } else {
                    Util.hideKeyboard(this@FormLecturaActivity)
                    r.registro_Latitud = gps.getLatitude().toString()
                    r.registro_Longitud = gps.getLongitude().toString()
                    r.registro_Lectura = editTextLectura.text.toString()
                    r.registro_Confirmar_Lectura = editTextLectura.text.toString()
                    r.motivoNombre = editTextMotivo.text.toString()
                    r.pidePhoto = pidePhoto
                    r.pideLectura = pideLectura

                    r.registro_Observacion = if (grupoId == 5) {
                        editTextMedidor.text.toString() + "/" + editTextLectura2.text.toString()
                    } else {
                        editTextObservacion.text.toString()
                    }

                    if (estado == RELECTURA) {
                        if (editTextMotivo.text.toString().isEmpty()) {
                            Util.toastMensaje(this@FormLecturaActivity, "Seleccione Motivo.")
                            return
                        }
                    }

                    if (pideLectura == "SI") {
                        if (estado == LECTURA || estado == RECUPEROS || estado == AVISOS) {
                            if (editTextLectura.text.toString().isEmpty()) {
                                Util.toastMensaje(this@FormLecturaActivity, "Digite Lectura..")
                                return
                            }
                        } else {
                            if (editTextObservacion.text.toString().isEmpty()) {
                                Util.toastMensaje(
                                    this@FormLecturaActivity, "Ingrese una observación"
                                )
                                return
                            }
                        }
                    }

                    if (!checkBoxUbicacionExterno.isChecked && !checkBoxUbicacionInterno.isChecked) {
                        Util.toastMensaje(
                            this@FormLecturaActivity, "Seleccione INTERNO o EXTERNO."
                        )
                        return
                    }

                    when (estado) {
                        LECTURA, RECUPEROS -> validarLectura(lectura, 1)
                        7 -> validarLectura(lectura, 0)
                        else -> saveRegistro("1", 2)
                    }
                }
            } else {
                gps.showSettingsAlert(this@FormLecturaActivity)
            }
        }
    }

    private fun validarLectura(lecturaNueva: Int, estado: Int) {
        val result = lecturaNueva - lecturaAnterior
        if (estado != 1) {
            saveRegistro("0", 1)
            return
        }
        if (tipoCliente != 0) {
            isPideLectura()
            return
        }
        if (lecturaMin < result && lecturaMax > result) {
            isPidePhoto()
        } else {
            isPideLectura()
        }
    }

    private fun isPideLectura() {
        if (pideLectura == "SI") {
            confirmLectura()
        } else {
            saveRegistro("1", 2)
        }
    }

    private fun isPidePhoto() {
        if (pidePhoto == "SI") {
            isPideLectura()
        } else {
            saveRegistro("0", 1)
        }
    }

    private fun confirmLectura() {
        val builder = MaterialAlertDialogBuilder(ContextThemeWrapper(this, R.style.AppTheme))
        @SuppressLint("InflateParams") val v =
            LayoutInflater.from(this).inflate(R.layout.dialog_confirm, null)
        val editTextLecturaConfirm = v.findViewById<TextView>(R.id.editTextLecturaConfirm)
        val buttonCancelar: MaterialButton = v.findViewById(R.id.buttonCancelar)
        val buttonAceptar: MaterialButton = v.findViewById(R.id.buttonAceptar)
        builder.setView(v)
        val dialog = builder.create()
        dialog.show()

        buttonAceptar.setOnClickListener {
            val confirm = editTextLecturaConfirm.text.toString()
            if (confirm == binding.editTextLectura.text.toString()) {
                saveRegistro("1", 2)
                dialog.dismiss()
            } else {
                editTextLecturaConfirm.error = "Lectura no es igual"
                editTextLecturaConfirm.requestFocus()
            }
        }
        buttonCancelar.setOnClickListener {
            dialog.cancel()
        }
    }

    private fun saveRegistro(tieneFoto: String, e: Int) {
        r.registro_Fecha_SQLITE = Util.getFechaActual()
        r.fecha_Sincronizacion_Android = r.registro_Fecha_SQLITE
        r.registro_TieneFoto = tieneFoto
        r.estado = e
        r.lecturaManual = lecturaManual
        r.orden = orden
        r.tipo = if (recuperada == RECUPEROS) RECUPEROS else tipo
        suministroViewModel.insertRegistro(r)
    }

    private fun goToPhoto() {
        val intent = Intent(this, PhotoActivity::class.java)
        intent.putExtra("envioId", r.iD_Suministro)
        intent.putExtra("orden", orden)
        intent.putExtra("orden_2", ordenOperario)
        intent.putExtra("tipo", tipo)
        intent.putExtra("estado", estado)
        intent.putExtra("nombre", titulo)
        intent.putExtra("suministro", contrato.trim())
        intent.putExtra("fechaAsignacion", fechaAsignacion.trim())
        intent.putExtra("direccion", direccion)
        intent.putExtra("ubicacionId", ubicacionId)
        intent.putExtra("latitud", latitud)
        intent.putExtra("longitud", longitud)
        intent.putExtra("lecturaId", lecturaId)
        intent.putExtra("namePhoto", namePhoto)
        intent.putExtra("pidePhoto", pidePhoto)
        intent.putExtra("sendNotification", sendNotification)
        startActivity(intent)
        finish()
    }

    private fun sendNotification() {
        if (sendNotification) {
            val notify = NotifyModel(
                id = r.iD_Suministro.toString(),
                cliente = cliente,
                direccion = direccion,
                estadoBloqueo = 1,
                fecha = Timestamp.now(),
                mensaje = "${r.grupoIndicenciaCodigoNombre}, ${binding.editTextObservacion.text}",
                operario = "",
                suministro = r.iD_Suministro.toString(),
                suministroNumero = r.suministro_Numero.toString(),
                telefono = telefono
            )

            notifyViewModel.updateNotify(notify)
        }
    }
}