package com.example.mappccc.data.repository.auth

import com.example.mappccc.data.local.prefs.DataPreferences
import com.example.mappccc.data.model.request.LoginRequest
import com.example.mappccc.data.network.service.LoginService
import com.example.mappccc.domain.entities.LoginResponseDomainEntity
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val loginService: LoginService,
    private val dataPreferences: DataPreferences,
) : AuthRepository {

    override suspend fun login(
        loginRequest: LoginRequest
    ): LoginResponseDomainEntity {
        return loginService.login(loginRequest).toDomain()
    }

    override fun saveAccessToken(token: String?) {
        dataPreferences.accessToken = token
    }

    override var accessToken: String?
        get() = dataPreferences.accessToken
        set(value) {
            dataPreferences.accessToken = value
        }
}