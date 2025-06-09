package com.example.mappccc.utils.extentions

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Wrapper cho event để đảm bảo chỉ được consume một lần
 */
data class Event<T>(private val content: T) {
    private val hasBeenHandled = AtomicBoolean(false)

    /**
     * Trả về content và đánh dấu event đã được handled
     * Trả về null nếu event đã được handled trước đó
     */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled.compareAndSet(false, true)) {
            content
        } else {
            null
        }
    }

    /**
     * Trả về content ngay cả khi đã được handled (để peek)
     */
    fun peekContent(): T = content
}

/**
 * Extension function để observe Flow với lifecycle-aware
 * Tự động hủy subscription khi lifecycle bị destroy
 */
inline fun <T> Flow<T>.observe(
    lifecycleOwner: LifecycleOwner,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    crossinline action: suspend (T) -> Unit,
): Job {
    return lifecycleOwner.lifecycleScope.launch {
        lifecycleOwner.repeatOnLifecycle(state) {
            collect { value ->
                action(value)
            }
        }
    }
}

inline fun <T, R> Flow<T>.observe(
    lifecycleOwner: LifecycleOwner,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    crossinline mapper: (T) -> R,
    crossinline action: suspend (R) -> Unit,
): Job {
    return lifecycleOwner.lifecycleScope.launch {
        lifecycleOwner.repeatOnLifecycle(state) {
            this@observe
                .map { value -> mapper(value) }
                .distinctUntilChanged()
                .collect { distinctValue: R ->
                    action(distinctValue)
                }
        }
    }
}

inline fun <T> Flow<Event<T>>.observeEvent(
    lifecycleOwner: LifecycleOwner,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    crossinline action: suspend (T) -> Unit,
): Job {
    return lifecycleOwner.lifecycleScope.launch {
        lifecycleOwner.repeatOnLifecycle(state) {
            collect { event ->
                event.getContentIfNotHandled()?.let { content ->
                    action(content)
                }
            }
        }
    }
}