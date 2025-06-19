package com.example.mappccc.utils

import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity.ElectricityUnit
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity.FirePump
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity.LocalPolice
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity.MedicalFacility
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity.SpecializedFirefightingTeam
import com.example.mappccc.domain.entities.LayerTypeDomainEntity.FireHydrant
import com.example.mappccc.domain.entities.LayerTypeDomainEntity.WaterSource

object Constant {
    const val SHARED_PREFS_FILENAME = "secret_shared_prefs"

    const val WATER_SOURCE_TYPE = "water_source"
    const val FIRE_HYDRANT_TYPE = "fire_hydrant"
    const val ORGANIZATION_TYPE = "organization"
    const val VEHICLE_TYPE = "vehicle"
    const val MANAGEMENT_OBJECT_TYPE = "management_object"
    const val FIRE_POLICE_TYPE = "fire_police"
    const val LOCAL_POLICE_TYPE = "local_police"
    const val ELECTRICITY_UNIT_TYPE = "electricity_unit"
    const val WATER_SUPPLY_UNIT_TYPE = "water_supply_unit"
    const val FIRE_PUMP_TYPE = "fire_pump"
    const val CRANE_TRUCK_TYPE = "crane_truck"
    const val EXCAVATOR_TYPE = "excavator"
    const val MOTORBOAT_TYPE = "motorboat"
    const val HIGH_RISK_RESIDENTIAL_AREA_TYPE = "high_risk_residential_area"
    const val FIRE_EXPLOSION_HAZARD_FACILITY_TYPE = "fire_explosion_hazard_facility"
    const val SPECIALIZED_FIREFIGHTING_TEAM_TYPE = "specialized_firefighting_team"
    const val MEDICAL_FACILITY_TYPE = "medical_facility"

    const val EMPTY = ""
}

enum class FacilityType(val value: Int, val layerTypeId: String, val iconPoi: Int) {
    POLICE(1, LocalPolice.id, LocalPolice.iconPoi),
    ELECTRICITY(2, ElectricityUnit.id, ElectricityUnit.iconPoi),
    MEDICAL(3, MedicalFacility.id, MedicalFacility.iconPoi),
    WATER(4, WaterSource.id, WaterSource.iconPoi),
    FIRE_HYDRANT(5, FireHydrant.id, FireHydrant.iconPoi),
    FIREFIGHTING_TEAM(6, SpecializedFirefightingTeam.id, SpecializedFirefightingTeam.iconPoi),
    RESCUE_EQUIPMENT(7, FirePump.id, FirePump.iconPoi),
}