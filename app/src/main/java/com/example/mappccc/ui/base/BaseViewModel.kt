package com.example.mappccc.ui.base

import android.Manifest
import androidx.annotation.RequiresPermission
import androidx.databinding.Observable
import androidx.databinding.PropertyChangeRegistry
import androidx.lifecycle.ViewModel
import com.example.mappccc.ui.common.event.Event
import com.example.mappccc.data.network.common.ConnectionHelper
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.Serializable

abstract class BaseViewModel : ViewModel(), Observable, Serializable {

    @delegate:Transient
    private val dataBindingCallback by lazy { PropertyChangeRegistry() }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isNetworkAvailable = MutableStateFlow(true)
    val isNetworkAvailable: StateFlow<Boolean> = _isNetworkAvailable.asStateFlow()

    private val _onBackPressedDispatcher = MutableSharedFlow<Event<Unit>>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val onBackPressedDispatcher: SharedFlow<Event<Unit>> = _onBackPressedDispatcher.asSharedFlow()

    protected fun showLoadingDialog() {
        _isLoading.value = true
    }

    protected fun dismissLoadingDialog() {
        _isLoading.value = false
    }

    override fun addOnPropertyChangedCallback(callback: Observable.OnPropertyChangedCallback?) {
        dataBindingCallback.add(callback)
    }

    override fun removeOnPropertyChangedCallback(callback: Observable.OnPropertyChangedCallback?) {
        dataBindingCallback.remove(callback)
    }

    protected fun notifyPropertyChanged(fieldId: Int) {
        dataBindingCallback.notifyCallbacks(this, fieldId, null)
    }
}