package com.example.mappccc.ui.base

import androidx.databinding.Observable
import androidx.databinding.PropertyChangeRegistry
import androidx.lifecycle.ViewModel
import com.example.mappccc.utils.extentions.Event
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.Serializable

abstract class BaseViewModel<S, E> : ViewModel(), Observable, Serializable {

    @delegate:Transient
    private val dataBindingCallback by lazy { PropertyChangeRegistry() }

    abstract val initialUiState: S
    protected val _uiState: MutableStateFlow<S> by lazy { MutableStateFlow(initialUiState) }
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    protected val _uiEvent = MutableSharedFlow<Event<E>>(
        replay = 1,  // Không replay sự kiện cũ cho collector mới
        extraBufferCapacity = 1, // Buffer một sự kiện để tránh mất mát nếu collector chậm
        onBufferOverflow = BufferOverflow.DROP_OLDEST // Bỏ sự kiện cũ nhất nếu buffer đầy
    )
    val uiEvent: SharedFlow<Event<E>> = _uiEvent.asSharedFlow()

    fun updateUiState(block: S.() -> S) {
        _uiState.value = _uiState.value.block()
    }

    protected fun emitEvent(event: E) {
        _uiEvent.tryEmit(Event(event))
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