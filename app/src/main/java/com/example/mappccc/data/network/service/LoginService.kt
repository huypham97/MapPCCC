package com.example.mappccc.data.network.service

import com.example.mappccc.data.model.dto.LoginResponseDto
import com.example.mappccc.data.model.request.LoginRequest
import com.example.mappccc.data.network.annotation.NoAuth
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginService {

    companion object {
        const val POST_LOGIN = "/user/login"
    }

    @NoAuth
    @POST(POST_LOGIN)
    suspend fun login(@Body request: LoginRequest): LoginResponseDto
}