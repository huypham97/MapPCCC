package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.layer.LayerRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.MapPointDomainEntity
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for adding a single point to a layer
 */
interface AddPointToLayerUseCase : BaseUseCase<Unit, AddPointToLayerUseCase.Params> {
    data class Params(
        val layerId: String,
        val point: MapPointDomainEntity
    )
}

class AddPointToLayerUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val layerRepository: LayerRepository
) : AddPointToLayerUseCase {

    override suspend fun execute(params: AddPointToLayerUseCase.Params) {
        layerRepository.addPointToLayer(params.layerId, params.point)
    }
}