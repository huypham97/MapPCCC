package com.example.mappccc.utils.extentions

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Wrapper for events to ensure they are consumed only once.
 * This is useful for scenarios like navigation events or showing a SnackBar
 * where the event should only trigger an action once.
 */
data class Event<T>(private val content: T) {
    private val hasBeenHandled = AtomicBoolean(false)

    /**
     * Returns the content and marks the event as handled.
     * Returns null if the event has already been handled.
     * This method is thread-safe.
     */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled.compareAndSet(false, true)) {
            content
        } else {
            null
        }
    }

    /**
     * Returns the content even if it has already been handled (for peeking).
     * This is useful for debugging or logging purposes.
     */
    fun peekContent(): T = content
}

/**
 * Extension function to observe a Flow in a lifecycle-aware manner.
 * Automatically cancels the subscription when the lifecycle is destroyed.
 *
 * @param lifecycleOwner The LifecycleOwner (e.g., Activity or Fragment) to scope the observation.
 * @param state The Lifecycle.State at which the collection should start (defaults to STARTED).
 * @param action The suspend function to be executed for each emitted value.
 * @return A Job representing the coroutine that collects the Flow. This can be used to cancel the collection manually if needed.
 * @see androidx.lifecycle.repeatOnLifecycle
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
/**
 * Extension function to observe a Flow in a lifecycle-aware manner, with an additional mapping step and distinctUntilChanged.
 * This is useful when you want to transform the emitted values before processing them and only react to distinct changes.
 * Automatically cancels the subscription when the lifecycle is destroyed.
 *
 * @param lifecycleOwner The LifecycleOwner (e.g., Activity or Fragment) to scope the observation.
 * @param state The Lifecycle.State at which the collection should start (defaults to STARTED).
 * @param mapper A function to transform each emitted value of type T to type R.
 * @param action The suspend function to be executed for each distinct transformed value of type R.
 * @return A Job representing the coroutine that collects the Flow. This can be used to cancel the collection manually if needed.
 * @see androidx.lifecycle.repeatOnLifecycle
 * @see kotlinx.coroutines.flow.map
 * @see kotlinx.coroutines.flow.distinctUntilChanged
 */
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

/**
 * Extension function to observe a Flow of Events in a lifecycle-aware manner.
 * It ensures that each event is handled only once.
 * Automatically cancels the subscription when the lifecycle is destroyed.
 *
 * @param lifecycleOwner The LifecycleOwner (e.g., Activity or Fragment) to scope the observation.
 * @param state The Lifecycle.State at which the collection should start (defaults to STARTED).
 * @param action The suspend function to be executed for the content of each unhandled event.
 * @return A Job representing the coroutine that collects the Flow. This can be used to cancel the collection manually if needed.
 * @see Event
 * @see androidx.lifecycle.repeatOnLifecycle
 */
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