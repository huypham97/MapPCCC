package com.example.mappccc.ui.base

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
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
        window.statusBarColor = ContextCompat.getColor(this, android.R.color.transparent)
        window.navigationBarColor = ContextCompat.getColor(this, android.R.color.transparent)

        var flags = window.decorView.systemUiVisibility
        flags = flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Navigation bar icon is black
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            flags = flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }

        window.decorView.systemUiVisibility = flags

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    protected open fun initObserver() {}

    protected fun checkHasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action === MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (v is EditText) {
                val outRect = Rect()
                v.getGlobalVisibleRect(outRect)
                if (!outRect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                    v.clearFocus()
                    val imm: InputMethodManager =
                        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(v.windowToken, 0)
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onDestroy() {
        routerManager.clearVariable()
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

}