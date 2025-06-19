package com.example.mappccc.domain.usecase

import com.example.mappccc.data.repository.auth.AuthRepository
import com.example.mappccc.domain.base.BaseNonSuspendUseCase
import com.example.mappccc.utils.Constant
import javax.inject.Inject

interface RemoveAccessTokenUseCase : BaseNonSuspendUseCase<Unit, Unit>

class RemoveAccessTokenUseCaseImpl @Inject constructor(
    private val authRepository: AuthRepository
) : RemoveAccessTokenUseCase {
    override fun execute(params: Unit) {
        authRepository.accessToken = Constant.EMPTY
    }

}