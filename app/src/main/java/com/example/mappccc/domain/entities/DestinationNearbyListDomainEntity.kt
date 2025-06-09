package com.example.mappccc.domain.entities

data class DestinationNearbyListDomainEntity(
    val totalCount: Int?,
    val isSuccess: Boolean?,
    val code: Int?,
    val message: String?,
    val requestTime: String?,
    val data: List<DestinationNearbyDomainEntity>?,
)

data class DestinationNearbyDomainEntity(
    val property: PropertyDomainEntity?,
    val distanceM: Int?,
)

data class PropertyDomainEntity(
    val id: Int?,
    val name: String?,
    val address: String?,
    val code: String?,
    val lat: Double?,
    val lng: Double?,
    val note: String?,
    val phone: String?,
    val phoneContacts: String?,
    val isShow: Boolean?,
    val type: String?,
    val createdBy: String?,
    val createdTime: String?,
    val updatedBy: String?,
    val updatedTime: String?,
    val isDelete: Boolean?,
)