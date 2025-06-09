package com.example.mappccc.data.model.dto

import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.domain.entities.DestinationNearbyListDomainEntity
import com.example.mappccc.domain.entities.PropertyDomainEntity
import com.google.gson.annotations.SerializedName

data class DestinationNearbyListDto(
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
    val data: List<DestinationNearbyDto>?,
) : BaseResponse<DestinationNearbyListDomainEntity> {

    override fun toDomain(): DestinationNearbyListDomainEntity {
        return DestinationNearbyListDomainEntity(
            totalCount = this.totalCount,
            isSuccess = this.isSuccess,
            code = this.code,
            message = this.message,
            requestTime = this.requestTime,
            data = this.data?.map { it.toDomain() },
        )
    }
}

data class DestinationNearbyDto(
    @SerializedName("property")
    val property: PropertyDto?,
    @SerializedName("distanceM")
    val distanceM: Int?,
) : BaseResponse<DestinationNearbyDomainEntity> {

    override fun toDomain(): DestinationNearbyDomainEntity {
        return DestinationNearbyDomainEntity(
            property = this.property?.toDomain(),
            distanceM = this.distanceM,
        )
    }
}

data class PropertyDto(
    @SerializedName("id")
    val id: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("code")
    val codeProperty: String?,
    @SerializedName("lat")
    val lat: Double?,
    @SerializedName("lng")
    val lng: Double?,
    @SerializedName("note")
    val note: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("phoneContacts")
    val phoneContacts: String?,
    @SerializedName("isShow")
    val isShow: Boolean?,
    @SerializedName("type")
    val type: String?,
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
    @SerializedName("address")
    val address: String?,
) : BaseResponse<PropertyDomainEntity> {

    override fun toDomain(): PropertyDomainEntity {
        return PropertyDomainEntity(
            id = this.id,
            name = this.name,
            code = this.codeProperty,
            lat = this.lat,
            lng = this.lng,
            note = this.note,
            phone = this.phone,
            phoneContacts = this.phoneContacts,
            isShow = this.isShow,
            type = this.type,
            createdBy = this.createdBy,
            createdTime = this.createdTime,
            updatedBy = this.updatedBy,
            updatedTime = this.updatedTime,
            isDelete = this.isDelete,
            address = this.address,
        )
    }
}