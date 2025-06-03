package com.example.mappccc.domain.entities

data class MapPointDomainEntity(
    val latitude: Double,
    val longitude: Double,
    val type: Int,
    val name: String? = null,
    val id: Int? = null,
    val iconPoi: Int,
)