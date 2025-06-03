package com.example.mappccc.ui.base

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManagerImpl @Inject constructor() : PermissionManager {
    override fun hasPermissions(
        context: Context,
        vararg permissions: String
    ): Boolean {
        if (permissions.isEmpty()) return true
        return permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun hasLocationPermissions(context: Context): Boolean {
        return hasPermissions(context, PermissionManager.ACCESS_FINE_LOCATION) ||
                hasPermissions(context, PermissionManager.ACCESS_COARSE_LOCATION)
    }

    override fun hasFineLocationPermission(context: Context): Boolean {
        return hasPermissions(context, PermissionManager.ACCESS_FINE_LOCATION)
    }

    override fun registerForSinglePermission(
        fragment: Fragment,
        onGranted: (String) -> Unit,
        onDenied: (String, Boolean) -> Unit
    ): ActivityResultLauncher<String> {
        var lastRequestedPermission: String? = null

        return fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            lastRequestedPermission?.let { permission ->
                if (isGranted) {
                    onGranted(permission)
                } else {
                    val isPermanentlyDenied =
                        !fragment.shouldShowRequestPermissionRationale(permission)
                    onDenied(permission, isPermanentlyDenied)
                }
            }
            lastRequestedPermission = null // Reset
        }
    }

    override fun registerForMultiplePermissions(
        fragment: Fragment,
        onResult: (List<String>, List<String>, List<String>) -> Unit,
    ): ActivityResultLauncher<Array<String>> {
        return fragment.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissionsResult ->
            val grantedList = permissionsResult.filter { it.value }.map { it.key }
            val deniedList = permissionsResult.filter { !it.value }.map { it.key }
            val permanentlyDeniedList = deniedList.filter {
                !fragment.shouldShowRequestPermissionRationale(it)
            }
            onResult(grantedList, deniedList, permanentlyDeniedList)
        }
    }

    override fun showRationaleDialog(
        activity: Activity,
        title: String,
        message: String,
        positiveButtonText: String,
        onProceed: () -> Unit,
        negativeButtonText: String,
        onCancel: (() -> Unit)?
    ) {
        AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveButtonText) { dialog, _ ->
                onProceed()
                dialog.dismiss()
            }
            .setNegativeButton(negativeButtonText) { dialog, _ ->
                onCancel?.invoke()
                dialog.dismiss()
            }
            .setCancelable(false) // Thường thì không nên cho hủy dialog giải thích bằng nút back
            .show()
    }

    override fun showPermanentlyDeniedDialog(
        activity: Activity,
        deniedPermissions: List<String>,
        title: String,
        messagePrefix: String,
        positiveButtonText: String,
        negativeButtonText: String
    ) {
        if (deniedPermissions.isEmpty()) return

        val permissionsString = deniedPermissions.joinToString(", ") { it.substringAfterLast('.') }
        val message = "$messagePrefix\n- $permissionsString"

        AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveButtonText) { dialog, _ ->
                openAppSettings(activity)
                dialog.dismiss()
            }
            .setNegativeButton(negativeButtonText) { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    private fun openAppSettings(activity: Activity) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", activity.packageName, null)
        intent.data = uri
        activity.startActivity(intent)
    }
}