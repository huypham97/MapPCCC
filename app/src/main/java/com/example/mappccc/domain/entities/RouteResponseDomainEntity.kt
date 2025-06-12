package com.example.mappccc.domain.entities

data class RouteResponseDomainEntity(
    val totalCount: Int?,
    val isSuccess: Boolean?,
    val code: Int?,
    val message: String?,
    val requestTime: String?,
    val data: RouteDataDomainEntity?
)

data class RouteDataDomainEntity(
    val routes: List<RouteDomainEntity>?
)

data class RouteDomainEntity(
    val legs: List<LegDomainEntity>?,
    val distanceMeters: Int?,
    val duration: String?,
    val polyline: PolylineDomainEntity?
)

data class LegDomainEntity(
    val steps: List<StepDomainEntity>?
)

data class StepDomainEntity(
    val distanceMeters: Int?,
    val staticDuration: String?,
    val polyline: PolylineDomainEntity?,
    val startLocation: LocationDomainEntity?,
    val endLocation: LocationDomainEntity?,
    val navigationInstruction: NavigationInstructionDomainEntity?,
    val localizedValues: LocalizedValuesDomainEntity?,
    val travelMode: String?
)

data class PolylineDomainEntity(
    val encodedPolyline: String?
)

data class LocationDomainEntity(
    val latLng: LatLngDomainEntity?
)

data class LatLngDomainEntity(
    val latitude: Double?,
    val longitude: Double?
)

data class NavigationInstructionDomainEntity(
    val maneuver: String?,
    val instructions: String?
)

data class LocalizedValuesDomainEntity(
    val distance: LocalizedValueDomainEntity?,
    val staticDuration: LocalizedValueDomainEntity?
)

data class LocalizedValueDomainEntity(
    val text: String?
)