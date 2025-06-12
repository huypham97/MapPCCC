package com.example.mappccc.domain.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface BaseUseCase<out Type : Any?, in Params> {

    var dispatcher: CoroutineDispatcher

    suspend fun execute(params: Params): Type

    suspend operator fun invoke(params: Params): Result<Type> {
        return withContext(dispatcher) {
            try {
                val result = execute(params)
                Result.success(result)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}