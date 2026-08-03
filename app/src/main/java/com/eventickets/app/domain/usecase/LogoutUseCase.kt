package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.repository.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): Resource<Unit> = authRepository.logout()
}
