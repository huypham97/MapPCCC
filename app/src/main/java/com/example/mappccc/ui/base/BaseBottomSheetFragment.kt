package com.example.mappccc.ui.base

import androidx.databinding.ViewDataBinding

abstract class BaseBottomSheetFragment<B : ViewDataBinding> : BaseFragment<B>() {

    abstract fun getBottomSheetContainerId(): Int
}