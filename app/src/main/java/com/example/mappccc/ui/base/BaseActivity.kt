package com.example.mappccc.ui.base

import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.example.mappccc.utils.system.ScreenUtils
import javax.inject.Inject

abstract class BaseActivity<B : ViewDataBinding> : AppCompatActivity() {

    protected lateinit var binding: B

    @Inject
    lateinit var routerManager: RouterManager

    // Keyboard hide exclusion manager
    private val keyboardHideExclusionManager = KeyboardHideExclusionManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        ScreenUtils.applyWindow(window)
        super.onCreate(savedInstanceState)
        initData()
        setBindingContentView(getLayoutResId())
        initRouterManager()
        initViews(savedInstanceState)
        initObserver()
        initActions()
    }

    open fun initActions() {
    }

    fun initRouterManager() {
        supportFragmentManager.fragments.find { it is NavHostFragment }?.findNavController()
            ?.let(routerManager::initNavController)
        routerManager.initActivity(this)
    }

    open fun initData() {
    }

    protected abstract fun getLayoutResId(): Int

    protected open fun setBindingContentView(@LayoutRes layoutId: Int) {
        binding = DataBindingUtil.setContentView(this, layoutId)
        binding.lifecycleOwner = this
    }

    protected open fun initViews(savedInstanceState: Bundle?) {
        setupEdgeToEdgeWindow()
    }

    private fun setupEdgeToEdgeWindow() {
        window.statusBarColor = ContextCompat.getColor(this, android.R.color.transparent)
        window.navigationBarColor = ContextCompat.getColor(this, android.R.color.transparent)

        var flags = window.decorView.systemUiVisibility
        flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Navigation bar icon is black
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }

        window.decorView.systemUiVisibility = flags

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    protected open fun initObserver() {}

    // Keyboard hide exclusion methods
    fun addExcludedViewFromHideKeyboard(view: View) {
        keyboardHideExclusionManager.addExcludedView(view)
    }

    fun removeExcludedViewFromHideKeyboard(view: View) {
        keyboardHideExclusionManager.removeExcludedView(view)
    }

    fun clearExcludedViews() {
        keyboardHideExclusionManager.clearExcludedViews()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action === MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (v is EditText) {
                if (!keyboardHideExclusionManager.shouldSkipHideKeyboard(
                        v,
                        event.rawX,
                        event.rawY,
                    )
                ) {
                    v.clearFocus()
                    val imm: InputMethodManager =
                        getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(v.windowToken, 0)
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun isViewTouched(view: View, x: Float, y: Float): Boolean {
        val rect = Rect()
        view.getGlobalVisibleRect(rect)
        return rect.contains(x.toInt(), y.toInt())
    }

    override fun onDestroy() {
        if (isFinishing) {
            routerManager.clearVariable()
        }
        clearExcludedViews()
        super.onDestroy()
    }

    fun setStatusBarAppearance(
        statusBarColor: Int, // Ví dụ: Color.TRANSPARENT, ContextCompat.getColor(this, R.color.white)
        isLightStatusBarIcons: Boolean // true nếu icon status bar nên là màu tối (cho nền sáng), false nếu icon nên là màu sáng (cho nền tối)
    ) {
        window.statusBarColor = statusBarColor

        // Điều khiển màu của icon trên status bar (đồng hồ, wifi, pin,...)
        val wic = WindowInsetsControllerCompat(window, window.decorView)
        wic.isAppearanceLightStatusBars = isLightStatusBarIcons
    }

    /**
     * Inner class to manage views that should not trigger keyboard hide when touched.
     */
    // Inner class for managing keyboard hide exclusions
    private class KeyboardHideExclusionManager {
        private val excludedViews = mutableListOf<View>()

        fun addExcludedView(view: View) {
            excludedViews.add(view)
        }

        fun removeExcludedView(view: View) {
            excludedViews.remove(view)
        }

        fun clearExcludedViews() {
            excludedViews.clear()
        }

        /**
         * Determines if the keyboard hide action should be skipped based on the touch event.
         *
         * @param editText The currently focused EditText.
         * @param touchX The x-coordinate of the touch event.
         * @param touchY The y-coordinate of the touch event.
         * @return True if the keyboard hide should be skipped, false otherwise.
         */
        fun shouldSkipHideKeyboard(editText: EditText, touchX: Float, touchY: Float): Boolean {
            // Check if touch is on excluded views
            val isTouchOnExcludedView = excludedViews.any { excludedView ->
                isViewTouched(excludedView, touchX, touchY)
            }

            if (isTouchOnExcludedView) {
                return true
            }

            // Check if touch is on EditText itself
            val editTextRect = Rect()
            editText.getGlobalVisibleRect(editTextRect)
            return editTextRect.contains(touchX.toInt(), touchY.toInt())
        }

        /**
         * Checks if a given view is touched at the specified coordinates.
         *
         * @param view The view to check.
         * @param x The x-coordinate of the touch.
         * @param y The y-coordinate of the touch.
         * @return True if the view is touched, false otherwise.
         */
        private fun isViewTouched(view: View, x: Float, y: Float): Boolean {
            val rect = Rect()
            view.getGlobalVisibleRect(rect)
            return rect.contains(x.toInt(), y.toInt())
        }
    }
}