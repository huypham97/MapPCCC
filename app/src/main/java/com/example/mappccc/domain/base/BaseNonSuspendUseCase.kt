package com.example.mappccc.domain.base

interface BaseNonSuspendUseCase<out Type : Any, in Params> {

    fun execute(params: Params): Type

    operator fun invoke(params: Params): Result<Type> {
        return try {
            val result = execute(params)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}