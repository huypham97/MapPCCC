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
        initAction()
    }

    open fun initAction() {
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

}