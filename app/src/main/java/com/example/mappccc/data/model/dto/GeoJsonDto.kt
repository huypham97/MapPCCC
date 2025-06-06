package com.example.mappccc.data.model.dto

import com.example.mappccc.domain.entities.FeatureCollectionDomainEntity
import com.example.mappccc.domain.entities.FeatureDomainEntity
import com.example.mappccc.domain.entities.FeaturePropertiesDomainEntity
import com.example.mappccc.domain.entities.GeoJsonDomainEntity
import com.example.mappccc.domain.entities.GeometryDomainEntity
import com.google.gson.annotations.SerializedName

data class GeoJsonDto(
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
    val featureCollection: FeatureCollectionDto?
) : BaseResponse<GeoJsonDomainEntity> {
    override fun toDomain(): GeoJsonDomainEntity {
        return GeoJsonDomainEntity(
            totalCount = this.totalCount,
            isSuccess = this.isSuccess,
            code = this.code,
            message = this.message,
            requestTime = this.requestTime,
            featureCollection = this.featureCollection?.toDomain(),
        )
    }
}

data class FeatureCollectionDto(
    @SerializedName("type")
    val type: String?, // "FeatureCollection"
    @SerializedName("features")
    val features: List<FeatureDto>?,
) : BaseResponse<FeatureCollectionDomainEntity> {
    override fun toDomain(): FeatureCollectionDomainEntity {
        return FeatureCollectionDomainEntity(
            type = this.type,
            features = this.features?.map { it.toDomain() },
        )
    }
}

data class FeatureDto(
    @SerializedName("type")
    val type: String?, // "Feature"
    @SerializedName("properties")
    val properties: FeaturePropertiesDto?,
    @SerializedName("geometry")
    val geometry: GeometryDto?,
) : BaseResponse<FeatureDomainEntity> {
    override fun toDomain(): FeatureDomainEntity {
        return FeatureDomainEntity(
            type = this.type,
            properties = this.properties?.toDomain(),
            geometry = this.geometry?.toDomain(),
        )
    }
}

data class FeaturePropertiesDto(
    @SerializedName("id")
    val id: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("code")
    val codeFeatureProperties: String?,
    @SerializedName("status")
    val status: Int?,
    @SerializedName("type")
    val type: Int?,
    @SerializedName("lat")
    val latitude: Double?,
    @SerializedName("lng")
    val longitude: Double?,
    @SerializedName("note")
    val note: String?,
    @SerializedName("isShow")
    val isShow: Boolean?,
    @SerializedName("createdBy")
    val createdBy: String?,
    @SerializedName("createdTime")
    val createdTime: String?,
    @SerializedName("updatedBy")
    val updatedBy: String?,
    @SerializedName("updatedTime")
    val updatedTime: String?,
    @SerializedName("isDelete")
    val isDelete: Boolean?,
) : BaseResponse<FeaturePropertiesDomainEntity> {
    override fun toDomain(): FeaturePropertiesDomainEntity {
        return FeaturePropertiesDomainEntity(
            id = this.id,
            name = this.name,
            code = this.codeFeatureProperties,
            status = this.status,
            type = this.type,
            latitude = this.latitude,
            longitude = this.longitude,
            note = this.note,
            isShow = this.isShow,
            createdBy = this.createdBy,
            createdTime = this.createdTime,
            updatedBy = this.updatedBy,
            updatedTime = this.updatedTime,
            isDelete = this.isDelete,
        )
    }
}

data class GeometryDto(
    @SerializedName("type")
    val type: String?,
    @SerializedName("coordinates")
    val coordinates: List<Double>?,
) : BaseResponse<GeometryDomainEntity> {
    override fun toDomain(): GeometryDomainEntity {
        return GeometryDomainEntity(
            type = this.type,
            coordinates = this.coordinates,
        )
    }
}
