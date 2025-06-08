package com.example.mappccc.domain.entities

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class MapPointDomainEntity(
    val latitude: Double,
    val longitude: Double,
    val type: Int,
    val name: String? = null,
    val id: Int? = null,
    val iconPoi: Int,
    val note: String? = null,
    val code: String? = null,
    val status: Int? = null,
) : Parcelable