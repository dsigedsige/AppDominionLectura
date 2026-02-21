package com.dsige.lectura.dominion.helper

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentActivity
import com.dsige.lectura.dominion.R
import com.permissionx.guolindev.PermissionX
import com.permissionx.guolindev.request.ExplainScope
import com.permissionx.guolindev.request.ForwardScope

object Permission {

    val PERMISSION_ALL = 1
    val PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        arrayOf(
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    val CAMERA_REQUEST = 1
    var WRITE_REQUEST = 9

    fun hasPermissions(context: Context, vararg permissions: String): Boolean {
        for (permission in permissions) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return false
            }
        }
        return true
    }

    fun FragmentActivity.requestPermissions(
        permissions: Array<String>,
        dialogTitle: String,
        onPermissionsGranted: () -> Unit
    ) {
        PermissionX.init(this)
            .permissions(*permissions)
            .onExplainRequestReason { scope, deniedList, _ ->
                showRequestReasonDialog(dialogTitle, scope, deniedList)
            }
            .onForwardToSettings { scope, deniedList ->
                showForwardToSettingsDialog(scope, deniedList)
            }
            .request { allGranted, _, _ ->
                if (allGranted) {
                    onPermissionsGranted()
                }
            }
    }

    private fun Context.showRequestReasonDialog(
        dialogTitle: String,
        scope: ExplainScope,
        deniedList: List<String>
    ) {
        scope.showRequestReasonDialog(
            deniedList,
            dialogTitle,//
            getString(R.string.action_ok),
            getString(R.string.action_cancel)
        )
    }

    private fun Context.showForwardToSettingsDialog(scope: ForwardScope, deniedList: List<String>) {
        scope.showForwardToSettingsDialog(
            deniedList,
            getString(R.string.dialog_config_permission),
            getString(R.string.action_config_manual),
            getString(R.string.action_cancel)
        )
    }
}