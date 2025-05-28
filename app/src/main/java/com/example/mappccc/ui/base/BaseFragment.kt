package com.example.mappccc.ui.base

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.fragment.findNavController
import javax.inject.Inject

abstract class BaseFragment<B : ViewDataBinding> : Fragment() {

    @Inject
    lateinit var routerManager: RouterManager

    protected lateinit var binding: B

    protected val navController by lazy {
        findNavController()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        initData()
        super.onCreate(savedInstanceState)
    }

    open fun initData() {
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        setContentView(inflater, getLayoutResId(), container)
        initRouterManager()
        return binding.root
    }

    private fun initRouterManager() {
        routerManager.setCurrentFragment(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(savedInstanceState)
        initObserver()
    }

    protected open fun setContentView(
        inflater: LayoutInflater,
        layoutResID: Int,
        container: ViewGroup?
    ) {
        binding = DataBindingUtil.inflate(inflater, layoutResID, container, false)
        binding.lifecycleOwner = getLifeCycleOwner()
        onCreateBinding()
    }

    protected abstract fun getLayoutResId(): Int

    abstract fun getLifeCycleOwner(): LifecycleOwner

    open fun onCreateBinding() {}

    open fun initViews(savedInstanceState: Bundle?) {}

    open fun initObserver() {}

    open fun onHandleBackPressed() {
        popBackStack(true)
    }

    open fun popBackStack(applyActivityPopBack: Boolean = false): Boolean {
        val check = navController.popBackStack()

        if (!check && applyActivityPopBack) {
            requireActivity().finish()
            return false
        }

        return check
    }

    open fun onDispatchKeyEvent(event: KeyEvent, dispatch: Boolean): Boolean {
        return dispatch
    }
}