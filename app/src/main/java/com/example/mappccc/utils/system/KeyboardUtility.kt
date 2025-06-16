package com.example.mappccc.utils.system

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.fragment.app.FragmentActivity

/**
 * Utility class for managing the soft keyboard.
 */
class KeyboardUtility {

    companion object {

        /**
         * Shows the soft keyboard.
         *
         * @param context The context from which to access the InputMethodManager.
         */
        fun showKeyBoard(context: Context) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
        }

        /**
         * Prevents the keyboard from showing on activity start and hides it if it's already visible.
         * This method sets the soft input mode to hidden and then explicitly calls [hideSoftKeyboard].
         *
         * @param activity The activity where the keyboard should be managed.
         */
        fun preventKeyboardOnStartAndHide(activity: Activity) {
            try {
                activity.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
                hideSoftKeyboard(activity)
            } catch (e: Exception) {
                // Print stack trace if an exception occurs
                e.printStackTrace()
            }
        }

        /**
         * Hides the soft keyboard.
         * This method attempts to hide the keyboard from the currently focused window in the activity.
         *
         */
        fun hideSoftKeyboard(activity: Activity) {
            try {
                val inputMethodManager: InputMethodManager =
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputMethodManager.hideSoftInputFromWindow(activity.currentFocus?.windowToken, 0)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun hideSoftKeyboard(activity: FragmentActivity) {
            try {
                val inputMethodManager: InputMethodManager =
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputMethodManager.hideSoftInputFromWindow(activity.currentFocus?.windowToken, 0)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun hideSoftKeyboard(context: Context, editText: EditText) {
            try {
                val inputMethodManager: InputMethodManager =
                    context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputMethodManager.hideSoftInputFromWindow(editText.windowToken, 0)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @SuppressLint("ClickableViewAccessibility")
        fun hideSoftKeyboard(activity: Activity, view: View) {
            try {
                if (view !is EditText) {
                    view.setOnTouchListener { _, _ ->
                        hideSoftKeyboard(activity)
                        false
                    }
                }

                if (view is ViewGroup) {
                    for (i in 0 until view.childCount) {
                        hideSoftKeyboard(activity, view.getChildAt(i))
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
