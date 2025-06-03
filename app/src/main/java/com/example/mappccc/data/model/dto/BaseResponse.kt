package com.example.mappccc.data.model.dto

interface BaseResponse<T> {
    fun toDomain(): T
}