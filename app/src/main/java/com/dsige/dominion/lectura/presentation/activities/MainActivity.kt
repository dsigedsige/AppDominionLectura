package com.dsige.dominion.lectura.presentation.activities

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import com.dsige.dominion.lectura.helper.setupEdgeToEdge
import androidx.fragment.app.Fragment
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.Usuario
import com.dsige.dominion.lectura.databinding.ActivityMainBinding
import com.dsige.dominion.lectura.databinding.NavHeaderMainBinding
import com.dsige.dominion.lectura.helper.Permission
import com.dsige.dominion.lectura.helper.Util
import com.dsige.dominion.lectura.presentation.fragments.MainFragment
import com.dsige.dominion.lectura.presentation.fragments.SendFragment
import com.dsige.dominion.lectura.presentation.viewModel.UsuarioViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {
    private val usuarioViewModel by viewModels<UsuarioViewModel>()
    private lateinit var remoteConfig: FirebaseRemoteConfig


    private lateinit var builder: AlertDialog.Builder
    private var dialog: AlertDialog? = null
    private var usuarioId: Int = 0
    private var logout: String = "off"
    private var link: String = ""
    private var name: String = ""

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(binding.root)
        bindUI()
    }

    private fun bindUI() {
        usuarioViewModel.user.observe(this) { u ->
            if (u != null) {
                getUser(u)
                setSupportActionBar(binding.main.toolbar)
                val toggle = ActionBarDrawerToggle(
                    this@MainActivity,
                    binding.drawerLayout,
                    binding.main.toolbar,
                    R.string.navigation_drawer_open,
                    R.string.navigation_drawer_close
                )
                binding.drawerLayout.addDrawerListener(toggle)
                toggle.syncState()
                binding.navigationView.setNavigationItemSelectedListener(this@MainActivity)
                fragmentByDefault(MainFragment.newInstance(usuarioId))
                message()
                remoteConfig()
            } else {
                goLogin()
            }
        }

        usuarioViewModel.fotosPendientes.observe(this) { count ->
            val header = binding.navigationView.getHeaderView(0)
            val headerBinding = NavHeaderMainBinding.bind(header)
            if (count != null && count > 0) {
                val label = if (count == 1) "1 foto pendiente de envío"
                            else "$count fotos pendientes de envío"
                headerBinding.textViewPendientes.text = label
                headerBinding.textViewPendientes.visibility = android.view.View.VISIBLE
            } else {
                headerBinding.textViewPendientes.visibility = android.view.View.GONE
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.title) {
            "Sincronizar" -> dialogFunction(
                1,
                "Al sincronizar eliminando todo tus avances. Deseas Sincronizar ?"
            )

            "Inicio de Actividades" -> changeFragment(
                MainFragment.newInstance(usuarioId), item.title.toString()
            )

            "Envio de Pendientes" -> changeFragment(
                SendFragment.newInstance("", ""), item.title.toString()
            )

            "Servicio Gps" -> {
                Log.d("LOG", "Servicio GGPS")
                Util.executeGpsWork(this)
                Util.executeBatteryWork(this)
                Util.executePhotosWorkV2(this)
            }

            "Cerrar Sesión" -> dialogFunction(
                3,
                "Al cerrar Sesión estaras eliminando todo tus avances. \nDeseas Salir ?"
            )
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun load(title: String) {
        builder = AlertDialog.Builder(ContextThemeWrapper(this@MainActivity, R.style.AppTheme))
        @SuppressLint("InflateParams") val view =
            LayoutInflater.from(this@MainActivity).inflate(R.layout.dialog_login, null)
        builder.setView(view)
        val textViewTitle: TextView = view.findViewById(R.id.textViewTitle)
        textViewTitle.text = title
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

    private fun changeFragment(fragment: Fragment, title: String) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.content_frame, fragment)
            .commit()
        supportActionBar?.title = title
    }

    private fun fragmentByDefault(f: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.content_frame, f)
            .commit()
        supportActionBar?.title = "Inicio de Actividades"
    }

    private fun getUser(u: Usuario) {
        val header = binding.navigationView.getHeaderView(0)
        val headerBinding = NavHeaderMainBinding.bind(header)
        headerBinding.textViewName.text = String.format("%s - %s", u.iD_Operario, u.operario_Nombre)
        headerBinding.textViewEmail.text = String.format("Versión: %s", Util.getVersion())
        usuarioId = u.iD_Operario
    }

    private fun goLogin() {
        if (logout == "off") {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun message() {
        usuarioViewModel.mensajeSuccess.observe(this) { s ->
            if (s != null) {
                closeLoad()
                if (s == "Close") {
                    val intent = Intent(this@MainActivity, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                } else {
                    Util.toastMensaje(this, s)
                }

                if (s == "Sincronización Completa") {
                    changeFragment(
                        MainFragment.newInstance(usuarioId), "Inicio de Actividades"
                    )
                }
            }
        }
        usuarioViewModel.mensajeError.observe(this@MainActivity) { s ->
            if (s != null) {
                closeLoad()
                Util.snackBarMensaje(window.decorView, s)
            }
        }
    }

    private fun dialogFunction(tipo: Int, title: String) {
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Mensaje")
            .setMessage(title)
            .setPositiveButton("SI") { dialog, _ ->
                when (tipo) {
                    1 -> {
                        load("Sincronizando..")
                        usuarioViewModel.sync(usuarioId, Util.getVersion())
                    }

                    3 -> {
                        logout = "on"
                        Util.closeGpsWork(this)
                        Util.closeBatteryWork(this)
                        Util.closePhotosWork(this)
                        Util.closePhotosWorkV2(this)
                        load("Cerrando Session")
                        usuarioViewModel.logout()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("NO") { dialog, _ ->
                dialog.cancel()
            }
        dialog.show()
    }

    private fun remoteConfig() {

        remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.fetch()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    remoteConfig.activate()
                    val isUpdate = remoteConfig.getBoolean(Util.KEY_UPDATE_ENABLE)
                    if (isUpdate) {
                        val version = remoteConfig.getString(Util.KEY_UPDATE_VERSION)
                        Log.d("LOG", version)
                        val appVersion = Util.getVersion()
                        val url = remoteConfig.getString(Util.KEY_UPDATE_URL)
                        val name = remoteConfig.getString(Util.KEY_UPDATE_NAME)

                        if (version != appVersion) {
                            updateAndroid(url, name, version)
                        }
                    }
                }
            }
    }

    private fun updateAndroid(url: String, nombre: String, title: String) {
        val builderUpdate =
            AlertDialog.Builder(ContextThemeWrapper(this@MainActivity, R.style.AppTheme))
        @SuppressLint("InflateParams") val view =
            LayoutInflater.from(this@MainActivity).inflate(R.layout.dialog_new_version, null)
        val textViewTile = view.findViewById<TextView>(R.id.textViewTitle)
        val buttonUpdate = view.findViewById<MaterialButton>(R.id.buttonUpdate)
        builderUpdate.setView(view)
        val dialogUpdate = builderUpdate.create()
        dialogUpdate.setCanceledOnTouchOutside(false)
        dialogUpdate.setCancelable(false)
        dialogUpdate.show()
        textViewTile.text = String.format("%s %s", "Nueva Versión", title)
        buttonUpdate.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                download(url.trim { it <= ' ' }, nombre)
            } else {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    Permission.WRITE_REQUEST
                )
            }
            dialogUpdate.dismiss()
        }
        link = url.trim { it <= ' ' }
        name = nombre
    }

    private fun download(url: String, name: String) {
        val file = File(Environment.DIRECTORY_DOWNLOADS, name)
        if (file.exists()) {
            file.delete()
        }
        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
//        Log.i("TAG", url)
        val mUri = Uri.parse(url)
        val r = DownloadManager.Request(mUri)
        r.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI or DownloadManager.Request.NETWORK_MOBILE)
        r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        //r.setAllowedOverRoaming(false);
        //r.setVisibleInDownloadsUi(false)
        r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
        r.setTitle(name)
        r.setMimeType("application/vnd.android.package-archive")
//        if (Build.VERSION.SDK_INT <= 25) {
//            val downloadId = dm.enqueue(r)
//            val onComplete = object : BroadcastReceiver() {
//                override fun onReceive(txt: Context, intent: Intent) {
//                    val uri = Uri.fromFile(File(Environment.getExternalStorageDirectory() , name))
//                    val install = Intent(Intent.ACTION_VIEW)
//                    install.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
//                    install.setDataAndType(uri, dm.getMimeTypeForDownloadedFile(downloadId))
//                    startActivity(install)
//                    unregisterReceiver(this)
//                    finish()
//                }
//            }
//            registerReceiver(onComplete, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
//            Util.toastMensaje(this, getString(R.string.wait_download))
//        } else {
        dm.enqueue(r)
        usuarioViewModel.setError(getString(R.string.wait_download))

//        }
    }
}