package com.example.mappccc.domain.entities

data class LoginResponseDomainEntity(
    val totalCount: Int?,
    val isSuccess: Boolean?,
    val code: Int?,
    val message: String?,
    val requestTime: String?,
    val data: LoginDataDomainEntity?,
)

data class LoginDataDomainEntity(
    val accessToken: String?,
    val refreshToken: String?,
    val fullName: String?,
    val isAdmin: Boolean?,
)
