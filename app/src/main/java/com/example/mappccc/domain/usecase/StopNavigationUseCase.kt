package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface StopNavigationUseCase : BaseUseCase<Unit, Unit>

class StopNavigationUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val navigationRepository: NavigationRepository
) : StopNavigationUseCase {

    override suspend fun execute(params: Unit) {
        return navigationRepository.stopNavigation()
    }

}