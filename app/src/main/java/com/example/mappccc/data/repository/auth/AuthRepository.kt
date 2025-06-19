package com.example.mappccc.data.repository.auth

import com.example.mappccc.data.model.request.LoginRequest
import com.example.mappccc.domain.entities.LoginResponseDomainEntity

interface AuthRepository {

    suspend fun login(loginRequest: LoginRequest): LoginResponseDomainEntity

    fun saveAccessToken(token: String?)

    var accessToken: String?
}