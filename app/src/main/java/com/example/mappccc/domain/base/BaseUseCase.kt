package com.example.mappccc.domain.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

abstract class BaseUseCase<out Type : Any, in Params> {

    protected abstract suspend fun execute(params: Params): Type

    open suspend operator fun invoke(
        dispatcher: CoroutineDispatcher,
        params: Params,
    ): Result<Type> {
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