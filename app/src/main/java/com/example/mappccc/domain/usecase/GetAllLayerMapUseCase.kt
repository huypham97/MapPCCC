package com.example.mappccc.domain.usecase

import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.domain.base.BaseNonSuspendUseCase
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import javax.inject.Inject

abstract class GetAllLayerMapUseCase : BaseNonSuspendUseCase<List<LayerTypeDomainEntity>, Unit>

class GetAllLayerMapUseCaseImpl @Inject constructor(
    private val homeRepository: HomeRepository,
) : GetAllLayerMapUseCase() {
    override fun execute(params: Unit): List<LayerTypeDomainEntity> {
        return homeRepository.getAllLayers().apply {
            Logger.d(this@GetAllLayerMapUseCaseImpl.TAG, "filterChips size: ${this.size}")
        }
    }
}