package com.example.mappccc.data.model.dto

import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import com.example.mappccc.domain.entities.SearchLocationDomainEntity
import com.google.gson.annotations.SerializedName

data class SearchLocationDto(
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
    val data: List<LocationSuggestionDto>?,
) : BaseResponse<SearchLocationDomainEntity> {
    override fun toDomain(): SearchLocationDomainEntity {
        return SearchLocationDomainEntity(
            totalCount = this.totalCount,
            isSuccess = this.isSuccess,
            code = this.code,
            message = this.message,
            requestTime = this.requestTime,
            data = this.data?.map { it.toDomain() },
        )
    }
}

data class LocationSuggestionDto(
    @SerializedName("description")
    val description: String?,
    @SerializedName("latitude")
    val latitude: Double?,
    @SerializedName("longitude")
    val longitude: Double?,
) : BaseResponse<LocationSuggestionDomainEntity> {

    override fun toDomain(): LocationSuggestionDomainEntity {
        return LocationSuggestionDomainEntity(
            description = this.description,
            latitude = this.latitude,
            longitude = this.longitude,
        )
    }
}