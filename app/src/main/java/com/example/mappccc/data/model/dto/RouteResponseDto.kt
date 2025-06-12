package com.example.mappccc.data.model.dto

import com.example.mappccc.domain.entities.LatLngDomainEntity
import com.example.mappccc.domain.entities.LegDomainEntity
import com.example.mappccc.domain.entities.LocalizedValueDomainEntity
import com.example.mappccc.domain.entities.LocalizedValuesDomainEntity
import com.example.mappccc.domain.entities.LocationDomainEntity
import com.example.mappccc.domain.entities.NavigationInstructionDomainEntity
import com.example.mappccc.domain.entities.PolylineDomainEntity
import com.example.mappccc.domain.entities.RouteDataDomainEntity
import com.example.mappccc.domain.entities.RouteDomainEntity
import com.example.mappccc.domain.entities.RouteResponseDomainEntity
import com.example.mappccc.domain.entities.StepDomainEntity
import com.google.gson.annotations.SerializedName

data class RouteResponseDto(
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
    val data: RouteDataDto?
) : BaseResponse<RouteResponseDomainEntity> {
    override fun toDomain(): RouteResponseDomainEntity {
        return RouteResponseDomainEntity(
            totalCount = this.totalCount,
            isSuccess = this.isSuccess,
            code = this.code,
            message = this.message,
            requestTime = this.requestTime,
            data = this.data?.toDomain()
        )
    }
}

data class RouteDataDto(
    @SerializedName("routes")
    val routes: List<RouteDto>?
) : BaseResponse<RouteDataDomainEntity> {
    override fun toDomain(): RouteDataDomainEntity {
        return RouteDataDomainEntity(
            routes = this.routes?.map { it.toDomain() }
        )
    }
}

data class RouteDto(
    @SerializedName("legs")
    val legs: List<LegDto>?,
    @SerializedName("distanceMeters")
    val distanceMeters: Int?,
    @SerializedName("duration")
    val duration: String?,
    @SerializedName("polyline")
    val polyline: PolylineDto?
) : BaseResponse<RouteDomainEntity> {
    override fun toDomain(): RouteDomainEntity {
        return RouteDomainEntity(
            legs = this.legs?.map { it.toDomain() },
            distanceMeters = this.distanceMeters,
            duration = this.duration,
            polyline = this.polyline?.toDomain()
        )
    }
}

data class LegDto(
    @SerializedName("steps")
    val steps: List<StepDto>?
) : BaseResponse<LegDomainEntity> {
    override fun toDomain(): LegDomainEntity {
        return LegDomainEntity(
            steps = this.steps?.map { it.toDomain() }
        )
    }
}

data class StepDto(
    @SerializedName("distanceMeters")
    val distanceMeters: Int?,
    @SerializedName("staticDuration")
    val staticDuration: String?,
    @SerializedName("polyline")
    val polyline: PolylineDto?,
    @SerializedName("startLocation")
    val startLocation: LocationDto?,
    @SerializedName("endLocation")
    val endLocation: LocationDto?,
    @SerializedName("navigationInstruction")
    val navigationInstruction: NavigationInstructionDto?,
    @SerializedName("localizedValues")
    val localizedValues: LocalizedValuesDto?,
    @SerializedName("travelMode")
    val travelMode: String?
) : BaseResponse<StepDomainEntity> {
    override fun toDomain(): StepDomainEntity {
        return StepDomainEntity(
            distanceMeters = this.distanceMeters,
            staticDuration = this.staticDuration,
            polyline = this.polyline?.toDomain(),
            startLocation = this.startLocation?.toDomain(),
            endLocation = this.endLocation?.toDomain(),
            navigationInstruction = this.navigationInstruction?.toDomain(),
            localizedValues = this.localizedValues?.toDomain(),
            travelMode = this.travelMode
        )
    }
}

data class PolylineDto(
    @SerializedName("encodedPolyline")
    val encodedPolyline: String?
) : BaseResponse<PolylineDomainEntity> {
    override fun toDomain(): PolylineDomainEntity {
        return PolylineDomainEntity(
            encodedPolyline = this.encodedPolyline
        )
    }
}

data class LocationDto(
    @SerializedName("latLng")
    val latLng: LatLngDto?
) : BaseResponse<LocationDomainEntity> {
    override fun toDomain(): LocationDomainEntity {
        return LocationDomainEntity(
            latLng = this.latLng?.toDomain()
        )
    }
}

data class LatLngDto(
    @SerializedName("latitude")
    val latitude: Double?,
    @SerializedName("longitude")
    val longitude: Double?
) : BaseResponse<LatLngDomainEntity> {
    override fun toDomain(): LatLngDomainEntity {
        return LatLngDomainEntity(
            latitude = this.latitude,
            longitude = this.longitude
        )
    }
}

data class NavigationInstructionDto(
    @SerializedName("maneuver")
    val maneuver: String?,
    @SerializedName("instructions")
    val instructions: String?
) : BaseResponse<NavigationInstructionDomainEntity> {
    override fun toDomain(): NavigationInstructionDomainEntity {
        return NavigationInstructionDomainEntity(
            maneuver = this.maneuver,
            instructions = this.instructions
        )
    }
}

data class LocalizedValuesDto(
    @SerializedName("distance")
    val distance: LocalizedValueDto?,
    @SerializedName("staticDuration")
    val staticDuration: LocalizedValueDto?
) : BaseResponse<LocalizedValuesDomainEntity> {
    override fun toDomain(): LocalizedValuesDomainEntity {
        return LocalizedValuesDomainEntity(
            distance = this.distance?.toDomain(),
            staticDuration = this.staticDuration?.toDomain()
        )
    }
}

data class LocalizedValueDto(
    @SerializedName("text")
    val text: String?
) : BaseResponse<LocalizedValueDomainEntity> {
    override fun toDomain(): LocalizedValueDomainEntity {
        return LocalizedValueDomainEntity(
            text = this.text
        )
    }
}