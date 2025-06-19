package com.example.mappccc.utils.extentions

import android.content.res.Resources
import android.graphics.Rect
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import com.example.mappccc.utils.Constant
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

fun View?.isVisibleOnScreen(): Boolean {
    if (this == null) {
        return false
    }
    if (!this.isShown) {
        return false
    }
    val actualPosition = Rect()
    this.getGlobalVisibleRect(actualPosition)
    val screen = Rect(0, 0, Resources.getSystem().displayMetrics.widthPixels, Resources.getSystem().displayMetrics.heightPixels)
    return actualPosition.intersect(screen)
}

/**
 * Sets a click listener that prevents multiple rapid clicks (spam clicks).
 *
 * @param defaultIntervalMillis The minimum interval in milliseconds between allowed clicks.
 *                              Defaults to 1000ms (1 second).
 * @param onSafeClick The lambda to be executed when a click is considered "safe" (not a spam click).
 */
fun View.setOnSafeClickListener(
    defaultIntervalMillis: Int = 1000,
    onSafeClick: (View) -> Unit
) {
    var lastTimeClicked: Long = 0
    setOnClickListener { view ->
        if (SystemClock.elapsedRealtime() - lastTimeClicked < defaultIntervalMillis) {
            return@setOnClickListener // Ignore this click
        }
        lastTimeClicked = SystemClock.elapsedRealtime()
        onSafeClick(view)
    }
}

/**
 * Returns a [StateFlow] that emits the text changes from this [TextInputEditText].
 *
 * This extension function allows you to observe the text entered into a [TextInputEditText]
 * in a reactive way using Kotlin Coroutines Flow.
 *
 * @return A [StateFlow] of [String] that emits the current text of the [TextInputEditText]
 *         whenever it changes.
 */
fun TextInputEditText.getQueryTextChangeStateFlow(): StateFlow<String> {
    val query = MutableStateFlow(Constant.EMPTY)

    addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun afterTextChanged(p0: Editable?) {
            query.value = p0.toString()
        }
    })
    return query
}