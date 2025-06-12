package com.example.mappccc.data.network.service

import com.example.mappccc.data.model.dto.DestinationNearbyListDto
import com.example.mappccc.data.model.dto.GeoJsonDto
import com.example.mappccc.data.model.dto.RouteResponseDto
import com.example.mappccc.data.model.dto.SearchLocationDto
import com.example.mappccc.data.model.request.DirectionsRequest
import com.example.mappccc.data.model.request.NearbyLocationsRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface HomeService {

    companion object {
        const val GET_FIRE_HYDRANT = "/FireHydrant/geojson"
        const val GET_WATER_SOURCE = "/Water/geojson"
        const val GET_ELECTRICITY_UNIT = "/Electricity/geojson"
        const val GET_FIRE_POLICE = "/FirefightingTeam/geojson/1"
        const val GET_LOCAL_POLICE = "/Police/geojson"
        const val GET_SPECIALIZED_FIREFIGHTING_POLICE = "/FirefightingTeam/geojson/2"
        const val GET_MEDICAL_FACILITY = "/Medical/geojson"
        const val GET_WATER_SUPPLY_UNIT = "/FirefightingTeam/geojson/3"
        const val GET_FIRE_PUMP = "/RescueEquipment/geojson/1"
        const val GET_CRANE_TRUCK = "/RescueEquipment/geojson/2"
        const val GET_EXCAVATOR = "/RescueEquipment/geojson/3"
        const val GET_MOTORBOAT = "/RescueEquipment/geojson/4"
        const val GET_HIGH_RISK_RESIDENTIAL_AREA = "/UnsafeFireUnit/geojson/1"
        const val GET_FIRE_EXPLOSION_HAZARD_FACILITY = "/UnsafeFireUnit/geojson/2"
        const val GET_SEARCH_LOCATION = "/location/search"
        const val POST_NEARBY_LOCATIONS = "/NearbyFacilities/search"
        const val POST_DIRECTION = "/direction"
    }

    @GET(GET_FIRE_HYDRANT)
    suspend fun requestGeoJsonTypeFireHydrant(): GeoJsonDto

    @GET(GET_WATER_SOURCE)
    suspend fun requestGeoJsonTypeWaterSource(): GeoJsonDto

    @GET(GET_FIRE_POLICE)
    suspend fun requestGeoJsonTypeFirePolice(): GeoJsonDto

    @GET(GET_LOCAL_POLICE)
    suspend fun requestGeoJsonTypeLocalPolice(): GeoJsonDto

    @GET(GET_SPECIALIZED_FIREFIGHTING_POLICE)
    suspend fun requestGeoJsonTypeSpecializedFirefightingTeam(): GeoJsonDto

    @GET(GET_ELECTRICITY_UNIT)
    suspend fun requestGeoJsonTypeElectricityUnit(): GeoJsonDto

    @GET(GET_MEDICAL_FACILITY)
    suspend fun requestGeoJsonTypeMedicalFacility(): GeoJsonDto

    @GET(GET_WATER_SUPPLY_UNIT)
    suspend fun requestGeoJsonTypeWaterSupplyUnit(): GeoJsonDto

    @GET(GET_FIRE_PUMP)
    suspend fun requestGeoJsonTypeFirePump(): GeoJsonDto

    @GET(GET_CRANE_TRUCK)
    suspend fun requestGeoJsonTypeCraneTruck(): GeoJsonDto

    @GET(GET_EXCAVATOR)
    suspend fun requestGeoJsonTypeExcavator(): GeoJsonDto

    @GET(GET_MOTORBOAT)
    suspend fun requestGeoJsonTypeMotorboat(): GeoJsonDto

    @GET(GET_HIGH_RISK_RESIDENTIAL_AREA)
    suspend fun requestGeoJsonTypeHighRiskResidentialArea(): GeoJsonDto

    @GET(GET_FIRE_EXPLOSION_HAZARD_FACILITY)
    suspend fun requestGeoJsonTypeFireExplosionHazardFacility(): GeoJsonDto

    @GET(GET_SEARCH_LOCATION)
    suspend fun getSearchLocationSuggestions(@Query("input") input: String): SearchLocationDto

    @POST(POST_NEARBY_LOCATIONS)
    suspend fun getNearbyFireSupportLocations(
        @Body requestBody: NearbyLocationsRequest,
    ): DestinationNearbyListDto

    @POST(POST_DIRECTION)
    suspend fun requestDirections(@Body requestBody: DirectionsRequest): RouteResponseDto
}