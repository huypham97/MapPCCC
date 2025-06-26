package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface InitNavigationSdkUseCase : BaseUseCase<Unit, Unit>

class InitNavigationSdkUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val navigationRepository: NavigationRepository,
) : InitNavigationSdkUseCase {

    override suspend fun execute(params: Unit) {
        navigationRepository.initializeNavigationSdk()
    }

}