package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.NavigationStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing navigation status
 */
interface ObserveNavigationStatusUseCase : BaseUseCase<Flow<NavigationStatus>, Unit>

class ObserveNavigationStatusUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val navigationRepository: NavigationRepository
) : ObserveNavigationStatusUseCase {

    override suspend fun execute(params: Unit): Flow<NavigationStatus> {
        return navigationRepository.observeNavigationStatus()
    }
}