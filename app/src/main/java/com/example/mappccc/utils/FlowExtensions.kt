package com.example.mappccc.utils

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Collects values from this [Flow] only when the [owner]'s lifecycle is at least `STARTED`.
 *
 * Collection automatically starts/stops/resumes based on the [owner]'s lifecycle state changes
 * via [repeatOnLifecycle]. Uses [collectLatest] by default to process only the newest value,
 * ideal for UI updates.
 *
 * @param T The type of elements from the [Flow].
 * @param owner The [LifecycleOwner] to observe (e.g., an Activity or Fragment).
 * @param action The suspendable action to perform for each value.
 */
fun <T> Flow<T>.collectInStartedState(
    owner: LifecycleOwner,
    action: suspend (T) -> Unit,
) {
    owner.lifecycleScope.launch {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            collectLatest(action)
        }
    }
}