package com.example.mappccc.ui.base

import androidx.databinding.ViewDataBinding
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.LifecycleObserver

abstract class BaseDialogFragment<B : ViewDataBinding>: DialogFragment(), LifecycleObserver