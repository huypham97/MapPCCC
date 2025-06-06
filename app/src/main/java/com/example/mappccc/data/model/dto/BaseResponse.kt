package com.example.mappccc.data.model.dto

interface BaseResponse<T> {
    val totalCount: Int?
        get() = null
    val isSuccess: Boolean?
        get() = null
    val code: Int?
        get() = null
    val message: String?
        get() = null
    val requestTime: String?
        get() = null

    fun toDomain(): T
}