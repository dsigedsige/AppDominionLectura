package com.dsige.dominion.lectura.presentation.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import com.dsige.dominion.lectura.helper.setupEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.app.ActivityCompat
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.presentation.viewModel.UsuarioViewModel
import com.dsige.dominion.lectura.databinding.ActivityLoginBinding
import com.dsige.dominion.lectura.helper.Permission
import com.dsige.dominion.lectura.helper.Util
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity(), View.OnClickListener {

    private val binding by lazy {
        ActivityLoginBinding.inflate(layoutInflater)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        var cantidad = 0

        when (requestCode) {
            1 -> {
                for (valor: Int in grantResults) {
                    if (valor == PackageManager.PERMISSION_DENIED) {
                        cantidad += 1
                    }
                }
                if (cantidad > 0) {
                    binding.buttonEnviar.visibility = View.GONE
                    messagePermission()
                } else {
                    binding.buttonEnviar.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.buttonEnviar -> {
                val usuario = binding.editTextUser.text.toString().trim()
                val pass = binding.editTextPass.text.toString().trim()
                if (usuario.isEmpty()) {
                    usuarioViewModel.setError("Ingrese usuario")
                    return
                }
                if (pass.isEmpty()) {
                    usuarioViewModel.setError("Ingrese password")
                }
                load()
                usuarioViewModel.getLogin(
                    usuario, pass, pass, Util.getVersion(), Util.getVersion()
                )
            }
        }
    }

    private val usuarioViewModel by viewModels<UsuarioViewModel>()
    private lateinit var builder: AlertDialog.Builder
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(binding.root)
        bindUI()
    }

    private fun permision() {
        if (!Permission.hasPermissions(this@LoginActivity, *Permission.PERMISSIONS)) {
            ActivityCompat.requestPermissions(
                this@LoginActivity, Permission.PERMISSIONS, Permission.PERMISSION_ALL
            )
        }
    }

    private fun bindUI() {
        binding.textViewVersion.text = String.format("Versión %s", Util.getVersion())
        binding.buttonEnviar.setOnClickListener(this)

        permision()

        usuarioViewModel.mensajeError.observe(this) {
            if (it != null) {
                closeLoad()
                Util.toastMensaje(this, it)
            }
        }
        usuarioViewModel.mensajeSuccess.observe(this) {
            if (it != null) {
                closeLoad()
                goMainActivity()
            }
        }
    }

    private fun load() {
        builder = AlertDialog.Builder(ContextThemeWrapper(this@LoginActivity, R.style.AppTheme))
        @SuppressLint("InflateParams") val view =
            LayoutInflater.from(this@LoginActivity).inflate(R.layout.dialog_login, null)
        builder.setView(view)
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

    private fun goMainActivity() {
        usuarioViewModel.registerToken(this)
        Util.executeGpsWork(this)
        Util.executeBatteryWork(this)
        Util.executePhotosWorkV2(this)
        startActivity(
            Intent(this, MainActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }

    private fun messagePermission() {
        MaterialAlertDialogBuilder(ContextThemeWrapper(this@LoginActivity, R.style.AppTheme))
            .setTitle("Permisos Denegados")
            .setMessage("Debes de aceptar los permisos para poder acceder al aplicativo.")
            .setPositiveButton("Aceptar") { dialogInterface, _ ->
                permision()
                dialogInterface.dismiss()
            }.show()
    }
}