package com.example.mappccc.domain.entities

import com.example.mappccc.R
import com.example.mappccc.utils.Constant

open class LayerTypeDomainEntity(
    open val id: String,
    val title: String,
    val icon: Int?,
    open val iconPoi: Int,
) {
    object WaterSource : LayerTypeDomainEntity(
        id = Constant.WATER_SOURCE_TYPE,
        title = "Nguồn nước",
        icon = R.drawable.ic_water_resource,
        iconPoi = R.drawable.ic_poi_water_resource,
    )

    object FireHydrant : LayerTypeDomainEntity(
        id = Constant.FIRE_HYDRANT_TYPE,
        title = "Trụ chữa cháy",
        icon = R.drawable.ic_fire_hydrant,
        iconPoi = R.drawable.ic_poi_fire_hydrant,
    )

    data class Organization(
        val subTypes: List<LayerLevel2TypeDomainEntity>
    ) : LayerTypeDomainEntity(
        id = Constant.ORGANIZATION_TYPE,
        title = "Cơ quan",
        icon = R.drawable.ic_local_police,
        iconPoi = R.drawable.ic_poi_local_police,
    )

    data class Vehicle(
        val subTypes: List<LayerLevel2TypeDomainEntity>
    ) : LayerTypeDomainEntity(
        id = Constant.VEHICLE_TYPE,
        title = "Phương tiện",
        icon = R.drawable.ic_fire_truck,
        iconPoi = R.drawable.ic_poi_firefighting_team,
    )

    data class ManagementObject(
        val subTypes: List<LayerLevel2TypeDomainEntity>
    ) : LayerTypeDomainEntity(
        id = Constant.MANAGEMENT_OBJECT_TYPE,
        title = "Đối tượng quản lý",
        icon = R.drawable.ic_fire_extinguisher,
        iconPoi = R.drawable.ic_poi_rescue_facilities,
    )
}

open class LayerLevel2TypeDomainEntity(
    override val id: String,
    val displayName: String,
    override val iconPoi: Int,
) : LayerTypeDomainEntity(id = id, title = displayName, icon = null, iconPoi = iconPoi) {
    object FirePolice : LayerLevel2TypeDomainEntity(
        id = Constant.FIRE_POLICE_TYPE,
        displayName = "Cảnh sát PCCC",
        iconPoi = R.drawable.ic_poi_fire_police,
    )

    object LocalPolice : LayerLevel2TypeDomainEntity(
        id = Constant.LOCAL_POLICE_TYPE,
        displayName = "Công an cấp xã",
        iconPoi = R.drawable.ic_poi_local_police,
    )

    object SpecializedFirefightingTeam : LayerLevel2TypeDomainEntity(
        id = Constant.SPECIALIZED_FIREFIGHTING_TEAM_TYPE,
        displayName = "Đội chữa cháy chuyên ngành",
        iconPoi = R.drawable.ic_poi_firefighting_team,
    )

    object ElectricityUnit : LayerLevel2TypeDomainEntity(
        id = Constant.ELECTRICITY_UNIT_TYPE,
        displayName = "Đơn vị điện lực",
        iconPoi = R.drawable.ic_poi_electricity,
    )

    object MedicalFacility : LayerLevel2TypeDomainEntity(
        id = Constant.MEDICAL_FACILITY_TYPE,
        displayName = "Cơ sở y tế (có xe cứu thương)",
        iconPoi = R.drawable.ic_poi_medical,
    )

    object WaterSupplyUnit : LayerLevel2TypeDomainEntity(
        id = Constant.WATER_SUPPLY_UNIT_TYPE,
        displayName = "Đơn vị cấp nước (có xe tec)",
        iconPoi = R.drawable.ic_poi_water_supply,
    )

    object FirePump : LayerLevel2TypeDomainEntity(
        id = Constant.FIRE_PUMP_TYPE,
        displayName = "Bơm chữa cháy",
        iconPoi = R.drawable.ic_poi_fire_pump,
    )

    object CraneTruck : LayerLevel2TypeDomainEntity(
        id = Constant.CRANE_TRUCK_TYPE,
        displayName = "Xe có cần vươn",
        iconPoi = R.drawable.ic_poi_crane_truck,
    )

    object Excavator : LayerLevel2TypeDomainEntity(
        id = Constant.EXCAVATOR_TYPE,
        displayName = "Máy xúc",
        iconPoi = R.drawable.ic_poi_excavator,
    )

    object Motorboat : LayerLevel2TypeDomainEntity(
        id = Constant.MOTORBOAT_TYPE,
        displayName = "Xuồng máy",
        iconPoi = R.drawable.ic_poi_motorboat,
    )

    object HighRiskResidentialArea : LayerLevel2TypeDomainEntity(
        id = Constant.HIGH_RISK_RESIDENTIAL_AREA_TYPE,
        displayName = "Khu dân cư nguy cơ cháy cao",
        iconPoi = R.drawable.ic_poi_high_risk_area,
    )

    object FireExplosionHazardFacility : LayerLevel2TypeDomainEntity(
        id = Constant.FIRE_EXPLOSION_HAZARD_FACILITY_TYPE,
        displayName = "Cơ sở nguy hiểm cháy nổ",
        iconPoi = R.drawable.ic_poi_fire_hazard_facility,
    )
}