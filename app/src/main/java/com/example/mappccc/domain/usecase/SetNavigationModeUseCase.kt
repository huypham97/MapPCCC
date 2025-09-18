package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for setting navigation mode (audio guidance, etc.)
 */
interface SetNavigationModeUseCase : BaseUseCase<Unit, SetNavigationModeUseCase.Params> {
    data class Params(
        val enableAudioGuidance: Boolean,
        val enableSimulation: Boolean = false,
        val speedMultiplier: Float = 1.0f
    )
}

class SetNavigationModeUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val navigationRepository: NavigationRepository
) : SetNavigationModeUseCase {
    
    override suspend fun execute(params: SetNavigationModeUseCase.Params) {
        navigationRepository.setAudioGuidance(params.enableAudioGuidance)
        if (params.enableSimulation) {
            navigationRepository.enableSimulation(params.speedMultiplier)
        }
    }
}