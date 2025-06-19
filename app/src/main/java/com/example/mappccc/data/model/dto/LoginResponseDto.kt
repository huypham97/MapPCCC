package com.example.mappccc.data.model.dto

import com.example.mappccc.domain.entities.LoginDataDomainEntity
import com.example.mappccc.domain.entities.LoginResponseDomainEntity
import com.google.gson.annotations.SerializedName

data class LoginResponseDto(
    @SerializedName("totalCount")
    override val totalCount: Int?,
    @SerializedName("isSuccess")
    override val isSuccess: Boolean?,
    @SerializedName("code")
    override val code: Int?,
    @SerializedName("message")
    override val message: String?,
    @SerializedName("requestTime")
    override val requestTime: String?,
    @SerializedName("data")
    val data: LoginDataDto?,
) : BaseResponse<LoginResponseDomainEntity> {
    override fun toDomain(): LoginResponseDomainEntity {
        return LoginResponseDomainEntity(
            totalCount = this.totalCount,
            isSuccess = this.isSuccess,
            code = this.code,
            message = this.message,
            requestTime = this.requestTime,
            data = this.data?.toDomain(),
        )
    }

}

data class LoginDataDto(
    @SerializedName("accessToken")
    val accessToken: String?,
    @SerializedName("refreshToken")
    val refreshToken: String?,
    @SerializedName("fullName")
    val fullName: String?,
    @SerializedName("isAdmin")
    val isAdmin: Boolean?,
) : BaseResponse<LoginDataDomainEntity> {
    override fun toDomain(): LoginDataDomainEntity {
        return LoginDataDomainEntity(
            accessToken = this.accessToken,
            refreshToken = this.refreshToken,
            fullName = this.fullName,
            isAdmin = this.isAdmin,
        )
    }

}