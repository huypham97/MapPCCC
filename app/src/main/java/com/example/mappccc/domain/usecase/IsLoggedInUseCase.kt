package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.auth.AuthRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface IsLoggedInUseCase : BaseUseCase<Boolean, Unit>

class IsLoggedInUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val authRepository: AuthRepository
) : IsLoggedInUseCase {
    override suspend fun execute(params: Unit): Boolean {
        return authRepository.accessToken.isNullOrEmpty().not()
    }

}