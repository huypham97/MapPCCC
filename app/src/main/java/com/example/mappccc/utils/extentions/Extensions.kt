package com.example.mappccc.utils.extentions

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.provider.Settings
import android.text.Html
import android.text.Spanned
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.example.mappccc.domain.model.Location
import com.google.android.gms.maps.model.LatLng
import java.text.SimpleDateFormat
import java.util.Date


fun Activity.hideKeyboard() {
    val inputMethodManager = getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    val view = currentFocus ?: View(this)
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
}

inline fun FragmentManager.inTransaction(func: FragmentTransaction.() -> Unit) {
    kotlin.runCatching {
        val fragmentTransaction = beginTransaction()
        fragmentTransaction.func()
        fragmentTransaction.commitAllowingStateLoss()
    }
}

fun Boolean.toLong() = if (this) 1L else 0L

fun TextView.leftDrawable(@DrawableRes id: Int = 0) {
    this.setCompoundDrawablesWithIntrinsicBounds(id, 0, 0, 0)
}

fun Long.getDateTime(format: String): String {
    val sdf = SimpleDateFormat(format)
    val netDate = Date(this)
    return sdf.format(netDate)
}

fun List<String>.doesInclude(thisWord: String): Boolean =
    this.any { it.contains(thisWord, ignoreCase = true) }

fun String.loadByHtml(): Spanned? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(
            this,
            Html.FROM_HTML_MODE_COMPACT
        )
    } else {
        Html.fromHtml(this)
    }
}

fun String.setColor(context: Context, @ColorRes colorRes: Int): String {
    return "<font color='${ContextCompat.getColor(context, colorRes)}'>$this</font>"
}

val Context.animatorDurationScale: Float
    get() = Settings.Global.getFloat(
        this.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )

val Any.TAG: String
    get() = this::class.java.simpleName


/**
 * Converts an Int value from dp (density-independent pixels) to px (pixels).
 */
fun Int.dpToPx(): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this.toFloat(),
        Resources.getSystem().displayMetrics,
    ).toInt()
}

/**
 * Converts an Float value from dp (density-independent pixels) to px (pixels).
 * Typically, dp is an integer, but Float can be used for more flexibility.
 */
fun Float.dpToPx(): Float {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this,
        Resources.getSystem().displayMetrics
    )
}

inline fun <reified T : Parcelable> Bundle.getParcelableCompat(key: String, clazz: Class<T>): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.getParcelable(key, clazz)
    } else {
        @Suppress("DEPRECATION")
        this.getParcelable(key) as? T
    }
}

inline fun <reified T : Parcelable> Bundle.getParcelableCompat(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.getParcelable(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        this.getParcelable(key) as? T
    }
}

/**
 * Converts a Google Maps LatLng object to a custom Location object.
 * @return A new Location object with the latitude and longitude from the LatLng object.
 */
fun LatLng.toLocation(): Location = Location(this.latitude, this.longitude)

/**
 * Returns the Double value if it's not null, otherwise returns 0.0.
 * @return The Double value or 0.0 if the Double is null.
 */
fun Double?.orNull(): Double = this ?: 0.0

/**
 * Returns the Long value if it's not null, otherwise returns 0L.
 * @return The Long value or 0L if the Long is null.
 */
fun Long?.orNull(): Long = this ?: 0L