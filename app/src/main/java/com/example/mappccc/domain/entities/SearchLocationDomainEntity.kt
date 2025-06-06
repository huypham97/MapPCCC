package com.example.mappccc.domain.entities

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

data class SearchLocationDomainEntity(
    val totalCount: Int?,
    val isSuccess: Boolean?,
    val code: Int?,
    val message: String?,
    val requestTime: String?,
    val data: List<LocationSuggestionDomainEntity>?,
)

@Parcelize
data class LocationSuggestionDomainEntity(
    val description: String?,
    val latitude: Double?,
    val longitude: Double?,
) : Parcelable