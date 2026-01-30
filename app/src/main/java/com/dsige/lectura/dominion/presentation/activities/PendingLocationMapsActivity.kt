package com.dsige.lectura.dominion.presentation.activities

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import com.dsige.lectura.dominion.helper.setupEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.dsige.lectura.dominion.R
import com.dsige.lectura.dominion.data.local.entity.SuministroCortes
import com.dsige.lectura.dominion.data.local.entity.SuministroLectura
import com.dsige.lectura.dominion.data.local.entity.SuministroReconexion
import com.dsige.lectura.dominion.presentation.viewModel.SuministroViewModel
import com.dsige.lectura.dominion.databinding.CardviewResumenMapsBinding
import com.dsige.lectura.dominion.helper.Constants.CORTE
import com.dsige.lectura.dominion.helper.Constants.LECTURA
import com.dsige.lectura.dominion.helper.Constants.RECONEXION
import com.dsige.lectura.dominion.helper.Constants.RELECTURA
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PendingLocationMapsActivity : AppCompatActivity(), OnMapReadyCallback, LocationListener,
    GoogleMap.OnMarkerClickListener {

    private val suministroViewModel by viewModels<SuministroViewModel>()
    private lateinit var mMap: GoogleMap
    private lateinit var locationManager: LocationManager

    private var estado: Int = 0
    private var isFirstTime: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(R.layout.activity_pending_location_maps)
        val b = intent.extras
        if (b != null) {
            estado = b.getInt("estado")
            bindUI()
        }
    }

    private fun bindUI() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onResume() {
        super.onResume()
        if (!this.isGPSEnabled()) {
            showInfoAlert()
        }
    }

    @SuppressLint("MissingPermission", "PotentialBehaviorOverride")
    override fun onMapReady(p: GoogleMap) {
        val permisos = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            mMap = p
            zoomToLocation("-12.036175", "-76.999561")
            locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            mMap.isMyLocationEnabled = true
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 15000, 0f, this)

            when (estado) {
                LECTURA -> {
                    suministroViewModel.getSuministroLectura(estado, 1, 0).observe(this) {
                        mMap.clear()
                        for (s: SuministroLectura in it) {
                            if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(
                                            LatLng(
                                                s.latitud.toDouble(),
                                                s.longitud.toDouble()
                                            )
                                        )
                                        .title(s.iD_Suministro.toString())
                                        .icon(
                                            BitmapDescriptorFactory.defaultMarker(
                                                BitmapDescriptorFactory.HUE_RED
                                            )
                                        )
                                )
                            }
                        }
                    }
                }

                RELECTURA -> {
                    suministroViewModel.getSuministroLectura(estado, 1, 0).observe(this) {
                        mMap.clear()
                        for (suministro: SuministroLectura in it) {
                            if (suministro.latitud.isNotEmpty() || suministro.longitud.isNotEmpty()) {
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(
                                            LatLng(
                                                suministro.latitud.toDouble(),
                                                suministro.longitud.toDouble()
                                            )
                                        )
                                        .title(suministro.iD_Suministro.toString())
                                        .icon(
                                            getColoredMarkerIcon(suministro.colorSuministro)
                                        )
                                )
                            }
                        }
                    }
                }

                CORTE -> {
                    suministroViewModel.getSuministroCortesMap(estado, 1).observe(this) {
                        mMap.clear()
                        for (s: SuministroCortes in it) {
                            if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(
                                            LatLng(
                                                s.latitud.toDouble(),
                                                s.longitud.toDouble()
                                            )
                                        )
                                        .title(s.iD_Suministro.toString())
                                        .icon(
                                            BitmapDescriptorFactory.defaultMarker(
                                                BitmapDescriptorFactory.HUE_RED
                                            )
                                        )
                                )
                            }
                        }
                    }
                }

                RECONEXION -> {
                    suministroViewModel.getSuministroReconexion(estado, 1).observe(this) {
                        mMap.clear()
                        for (s: SuministroReconexion in it) {
                            if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(
                                            LatLng(
                                                s.latitud.toDouble(),
                                                s.longitud.toDouble()
                                            )
                                        )
                                        .title(s.iD_Suministro.toString())
                                        .icon(
                                            BitmapDescriptorFactory.defaultMarker(
                                                BitmapDescriptorFactory.HUE_BLUE
                                            )
                                        )
                                )
                            }
                        }
                    }
                }

                9 -> {
                    suministroViewModel.getSuministroTapas(estado.toString(), 1).observe(this) {
                        mMap.clear()
                        for (s: SuministroLectura in it) {
                            if (s.latitud.isNotEmpty() || s.longitud.isNotEmpty()) {
                                mMap.addMarker(
                                    MarkerOptions()
                                        .position(
                                            LatLng(
                                                s.latitud.toDouble(),
                                                s.longitud.toDouble()
                                            )
                                        )
                                        .title(s.iD_Suministro.toString())
                                        .icon(
                                            BitmapDescriptorFactory.defaultMarker(
                                                BitmapDescriptorFactory.HUE_BLUE
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
            mMap.setOnMarkerClickListener(this)

        } else {
            ActivityCompat.requestPermissions(this, permisos, 1)
        }
    }

    private fun getColoredMarkerIcon(colorHex: String): BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(this, R.drawable.baseline_location_on_24)!!.mutate()
        val color = Color.parseColor(colorHex)
        drawable.setTint(color)

        val width = drawable.intrinsicWidth
        val height = drawable.intrinsicHeight
        drawable.setBounds(0, 0, width, height)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    private fun zoomToLocation(latitud: String, longitud: String) {
        val camera = CameraPosition.Builder()
            .target(LatLng(latitud.toDouble(), longitud.toDouble()))
            .zoom(10f)  // limite 21
            //.bearing(165) // 0 - 365°
            .tilt(30f)        // limit 90
            .build()
        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(camera))
    }

    private fun Context.isGPSEnabled() =
        (getSystemService(Context.LOCATION_SERVICE) as LocationManager).isProviderEnabled(
            LocationManager.GPS_PROVIDER
        )

    private fun showInfoAlert() {
        val builder = AlertDialog.Builder(ContextThemeWrapper(this, R.style.AppTheme))
        builder.setTitle("GPS Signal")
        builder.setMessage("Necesitas tener habilitado la señal de GPS. Te gustaria habilitar la señal de GPS ahora ?.")
        builder.setPositiveButton("Aceptar") { dialog, _ ->
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            startActivity(intent)
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
    }

    override fun onLocationChanged(p: Location) {
        if (isFirstTime) {
            zoomToLocation(p.latitude.toString(), p.longitude.toString())
            isFirstTime = false
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(p0: String?, p1: Int, p2: Bundle?) {
    }

    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}

    override fun onMarkerClick(p: Marker): Boolean {
        dialogResumen(p.title!!)
        return true
    }


    private fun dialogResumen(t: String) {
        val builder =
            MaterialAlertDialogBuilder(ContextThemeWrapper(this, R.style.AppTheme))
        val v = CardviewResumenMapsBinding.inflate(LayoutInflater.from(this))
        builder.setView(v.root)
        when (estado) {
            CORTE -> {
                suministroViewModel.getSuministroCorteById(t.toInt()).observe(this) { corte ->
                    v.apply {
                        if (corte != null) {
                            textViewOrden.text = String.format("Orden: %s", corte.orden)
                            textViewMedidor.text =
                                String.format("Medidor :%s", corte.suministro_Medidor)
                            textViewContrato.text =
                                String.format("Contrato :%s", corte.suministro_Numero)
                            textViewDireccion.text = corte.suministro_Direccion
                            btnGo.setOnClickListener {
                                openSuministro<FormCorteActivity>(
                                    corte.orden, "Corte", corte.estado
                                )
                            }
                        }
                    }
                }
            }

            RECONEXION -> {
                suministroViewModel.getSuministroReconexionById(t.toInt())
                    .observe(this) { reconexion ->
                        v.apply {
                            if (reconexion != null) {
                                textViewOrden.text = String.format("Orden: %s", reconexion.orden)
                                textViewMedidor.text =
                                    String.format("Medidor :%s", reconexion.suministro_Medidor)
                                textViewContrato.text =
                                    String.format("Contrato :%s", reconexion.suministro_Numero)
                                textViewDireccion.text = reconexion.suministro_Direccion

                                btnGo.setOnClickListener {
                                    openSuministro<FormReconexionActivity>(
                                        reconexion.orden, "Reconexion", reconexion.estado
                                    )
                                }
                            }
                        }
                    }
            }

            else -> {
                suministroViewModel.getSuministroLecturaById(t.toInt()).observe(this) { lectura ->
                    v.apply {
                        if (lectura != null) {
                            textViewOrden.text = String.format("Orden: %s", lectura.orden)
                            textViewMedidor.text =
                                String.format("Medidor :%s", lectura.suministro_Medidor)
                            textViewContrato.text =
                                String.format("Contrato :%s", lectura.suministro_Numero)
                            textViewDireccion.text = lectura.suministro_Direccion

                            btnGo.setOnClickListener { _ ->
                                openSuministro<FormLecturaActivity>(
                                    lectura.orden,
                                    getFormNameByState(lectura.estado),
                                    lectura.estado
                                )
                            }
                        }
                    }
                }
            }
        }
        val dialog = builder.create()
        dialog.show()
    }

    private fun getFormNameByState(estado: Int): String {
        return if (estado == 1) "Lectura" else "Relectura"
    }

    private inline fun <reified T> Activity.openSuministro(
        orden: Int,
        nombre: String,
        estado: Int
    ) {
        val intent = Intent(this, T::class.java)
        intent.putExtra("orden", orden)
        intent.putExtra("nombre", nombre)
        intent.putExtra("estado", estado)
        startActivity(intent)
    }
}