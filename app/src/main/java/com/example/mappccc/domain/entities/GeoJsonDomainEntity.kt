package com.example.mappccc.domain.entities

data class GeoJsonDomainEntity(
    val totalCount: Int?,
    val isSuccess: Boolean?,
    val code: Int?,
    val message: String?,
    val requestTime: String?,
    val featureCollection: FeatureCollectionDomainEntity?
)

data class FeatureCollectionDomainEntity(
    val type: String?,
    val features: List<FeatureDomainEntity>?,
)

data class FeatureDomainEntity(
    val type: String?, // "Feature"
    val properties: FeaturePropertiesDomainEntity?,
    val geometry: GeometryDomainEntity?,
)

data class FeaturePropertiesDomainEntity(
    val id: Int?,
    val name: String?,
    val code: String?,
    val status: Int?,
    val type: Int?,
    val latitude: Double?,
    val longitude: Double?,
    val note: String?,
    val isShow: Boolean?,
    val createdBy: String?,
    val createdTime: String?,
    val updatedBy: String?,
    val updatedTime: String?,
    val isDelete: Boolean?,
)

data class GeometryDomainEntity(
    val type: String?, // "Point"
    val coordinates: List<Double>?,
)
