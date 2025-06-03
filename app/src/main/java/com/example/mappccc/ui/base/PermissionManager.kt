package com.example.mappccc.ui.base

import android.app.Activity
import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.Fragment
import com.example.mappccc.R
import com.example.mappccc.utils.CommonUtils

interface PermissionManager {

    /**
     * Checks if one or more permissions have been granted.
     *
     * @param context The context to use for checking permissions.
     * @param permissions A vararg list of permission strings to check (e.g., `Manifest.permission.CAMERA`).
     * @return `true` if all specified permissions are granted, `false` otherwise.
     */
    fun hasPermissions(context: Context, vararg permissions: String): Boolean


    /**
     * A quick check for foreground location permissions (either fine or coarse).
     *
     * @param context The context to use for checking location permissions.
     * @return `true` if either fine or coarse location permission is granted, `false` otherwise.
     */
    fun hasLocationPermissions(context: Context): Boolean

    /**
     * A quick check for fine (precise) location permission.
     *
     * @param context The context to use for checking fine location permission.
     * @return `true` if fine location permission is granted, `false` otherwise.
     */
    fun hasFineLocationPermission(context: Context): Boolean

    /**
     * Registers an [ActivityResultLauncher] for requesting a single permission.
     * The registering component (Fragment/Activity) should call this method, typically in `onCreate` or `onAttach`.
     *
     * @param fragment The [Fragment] registering this launcher.
     * @param onGranted Callback invoked when the permission is granted. It receives the granted permission string.
     * @param onDenied Callback invoked when the permission is denied. It receives the denied permission string
     *                 and a boolean indicating if the permission was permanently denied (i.e., "Don't ask again" was selected).
     * @return An [ActivityResultLauncher<String>] that you can use to `launch()` the permission request
     *         by passing the permission string (e.g., `Manifest.permission.CAMERA`).
     */
    fun registerForSinglePermission(
        fragment: Fragment,
        onGranted: (permission: String) -> Unit,
        onDenied: (permission: String, isPermanentlyDenied: Boolean) -> Unit,
    ): ActivityResultLauncher<String>

    /**
     * Registers an [ActivityResultLauncher] for requesting multiple permissions.
     * The registering component (Fragment/Activity) should call this method, typically in `onCreate` or `onAttach`.
     *
     * @param fragment The [Fragment] registering this launcher.
     * @param onResult Callback invoked with the results of the permission requests.
     *                 It provides lists of granted permissions, denied permissions,
     *                 and permissions that were permanently denied.
     * @return An [ActivityResultLauncher<Array<String>>] that you can use to `launch()` the permission request
     *         by passing an array of permission strings.
     */
    fun registerForMultiplePermissions(
        fragment: Fragment,
        onResult: (
            grantedPermissions: List<String>,
            deniedPermissions: List<String>,
            permanentlyDeniedPermissions: List<String>,
        ) -> Unit,
    ): ActivityResultLauncher<Array<String>>

    /**
     * Shows a dialog explaining why the app needs a particular permission (a rationale).
     * This should typically be shown if `shouldShowRequestPermissionRationale` returns `true`.
     *
     * @param activity The [Activity] context to display the dialog.
     * @param title The title of the rationale dialog.
     * @param message The explanatory message detailing why the permission is needed.
     * @param positiveButtonText Text for the positive button (e.g., "OK", "Proceed"). Defaults to "OK".
     * @param onProceed Callback invoked when the user clicks the positive button, indicating they wish to proceed
     *                  with the permission request. This is where you would typically call `launch()` on your permission launcher.
     * @param negativeButtonText Text for the negative button (e.g., "Cancel", "No thanks"). Defaults to "Cancel".
     * @param onCancel Optional callback invoked when the user clicks the negative button or dismisses the dialog.
     */
    fun showRationaleDialog(
        activity: Activity,
        title: String,
        message: String,
        positiveButtonText: String = CommonUtils.getString(R.string.ok_button_text),
        onProceed: () -> Unit,
        negativeButtonText: String = CommonUtils.getString(R.string.cancel_button_text),
        onCancel: (() -> Unit)? = null,
    )

    /**
     * Shows a dialog informing the user that one or more permissions have been permanently denied
     * and suggests navigating to the app settings to grant them.
     * This should typically be shown if a permission is denied and `shouldShowRequestPermissionRationale` returns `false`.
     *
     * @param activity The [Activity] context to display the dialog.
     * @param deniedPermissions A list of permission strings that were permanently denied. This can be used to customize the message.
     * @param title The title of the dialog. Defaults to "Permission Denied".
     * @param messagePrefix A prefix for the message explaining the situation.
     *                      Defaults to "To use this feature, you need to grant the following permissions from app settings:".
     * @param positiveButtonText Text for the button that navigates to app settings. Defaults to "Settings".
     * @param negativeButtonText Text for the button to close the dialog. Defaults to "Close".
     */
    fun showPermanentlyDeniedDialog(
        activity: Activity,
        deniedPermissions: List<String>,
        title: String = CommonUtils.getString(R.string.permission_denied_title),
        messagePrefix: String = "Để sử dụng tính năng này, bạn cần cấp các quyền sau từ cài đặt ứng dụng:",
        positiveButtonText: String = CommonUtils.getString(R.string.setting_button_text),
        negativeButtonText: String = CommonUtils.getString(R.string.close_button_text),
    )

    companion object {
        const val CAMERA = android.Manifest.permission.CAMERA
        const val READ_EXTERNAL_STORAGE = android.Manifest.permission.READ_EXTERNAL_STORAGE
        const val WRITE_EXTERNAL_STORAGE = android.Manifest.permission.WRITE_EXTERNAL_STORAGE
        const val ACCESS_FINE_LOCATION = android.Manifest.permission.ACCESS_FINE_LOCATION
        const val ACCESS_COARSE_LOCATION = android.Manifest.permission.ACCESS_COARSE_LOCATION
        const val ACCESS_BACKGROUND_LOCATION =
            android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
    }
}