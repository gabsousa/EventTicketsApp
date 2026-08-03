package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository

class GetCurrentUserUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): Resource<User?> = authRepository.getCurrentUser()
}
