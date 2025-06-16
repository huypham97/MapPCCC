package com.example.mappccc.ui.firepoint.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCase
import com.example.mappccc.ui.base.BaseViewModel
import com.example.mappccc.ui.firepoint.router.DetailFirePointRouter
import com.example.mappccc.utils.FacilityType
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailFirePointViewState(
    val latLng: LatLng? = null,
    val type: FacilityType = FacilityType.POLICE,
    val facilities: Flow<PagingData<DestinationNearbyDomainEntity>> = emptyFlow(),
    val isLoading: Boolean = false,
)

sealed class DetailFirePointEvent {
    object ExtinguishFireEvent: DetailFirePointEvent()
}

@HiltViewModel
class DetailFirePointViewModel @Inject constructor(
    private val fetchNearbyFacilitiesUseCase: FetchNearbyFacilitiesUseCase,
    private val detailFirePointRouter: DetailFirePointRouter,
) : BaseViewModel<DetailFirePointViewState, DetailFirePointEvent>() {
    override val initialUiState: DetailFirePointViewState
        get() = DetailFirePointViewState()

    fun fetchNearbyFacilities(latLng: LatLng, type: Int) {
        Logger.d(
            TAG,
            "Fetching nearby facilities for type: $type at ${latLng.latitude}, ${latLng.longitude}",
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                fetchNearbyFacilitiesUseCase.invoke(
                    FetchNearbyFacilitiesUseCase.Params(
                        lat = latLng.latitude,
                        long = latLng.longitude,
                        type = type,
                    )
                ).onSuccess { facilities ->
                    Logger.d(TAG, "Successfully fetched facilities for type: $type")
                    _uiState.update {
                        it.copy(
                            facilities = facilities.cachedIn(viewModelScope),
                        )
                    }
                }.onFailure { exception ->
                    Logger.e(TAG, "Failed to fetch facilities: ${exception.message}")
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Logger.e(TAG, "Exception in fetchNearbyFacilities: ${e.message}")
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateFacilityTypeByPosition(position: Int) {
        val type = when (position) {
            0 -> FacilityType.POLICE
            1 -> FacilityType.ELECTRICITY
            2 -> FacilityType.MEDICAL
            3 -> FacilityType.WATER
            4 -> FacilityType.FIRE_HYDRANT
            5 -> FacilityType.FIREFIGHTING_TEAM
            6 -> FacilityType.RESCUE_EQUIPMENT
            else -> FacilityType.POLICE // Default fallback
        }
        _uiState.update { it.copy(type = type) }
    }

    fun showFireExtinguishDialog() {
        detailFirePointRouter.showFireExtinguishDialog {
            emitEvent(DetailFirePointEvent.ExtinguishFireEvent)
        }
    }
}