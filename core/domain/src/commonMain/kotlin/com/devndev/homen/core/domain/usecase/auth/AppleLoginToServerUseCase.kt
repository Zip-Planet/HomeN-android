package com.devndev.homen.core.domain.usecase.auth

import com.devndev.homen.core.domain.model.auth.AuthToken
import com.devndev.homen.core.domain.model.common.ApiResult
import com.devndev.homen.core.domain.repository.AuthRepository

class AppleLoginToServerUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(code: String, idToken: String?): ApiResult<AuthToken> {
        return authRepository.appleLoginToServer(code, idToken)
    }
}
