package com.example.mappccc.domain.usecase

import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseNonSuspendUseCase
import javax.inject.Inject

interface InitNavigationSdkUseCase : BaseNonSuspendUseCase<Unit, Unit>

class InitNavigationSdkUseCaseImpl @Inject constructor(
    private val navigationRepository: NavigationRepository,
) : InitNavigationSdkUseCase {

    override fun execute(params: Unit) {
        navigationRepository.initializeNavigationSdk()
    }

}