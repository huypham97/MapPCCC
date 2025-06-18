package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.model.request.LoginRequest
import com.example.mappccc.data.network.common.NetworkResponseError.HttpError
import com.example.mappccc.data.repository.auth.AuthRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.LoginResponseDomainEntity
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface LoginUseCase : BaseUseCase<LoginResponseDomainEntity, LoginUseCase.Params> {
    data class Params(
        val username: String,
        val password: String,
    )
}

class LoginUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val authRepository: AuthRepository,
) : LoginUseCase {

    override suspend fun execute(params: LoginUseCase.Params): LoginResponseDomainEntity {
        val request = LoginRequest(
            username = params.username,
            password = params.password,
        )

        val result = authRepository.login(request)
        if (result.code == 200) {
            authRepository.saveAccessToken(result.data?.accessToken)
            return result
        } else {
            throw HttpError(
                code = result.code ?: 0,
                message = result.message.toString(),
                errorBody = null,
            )
        }
    }

}