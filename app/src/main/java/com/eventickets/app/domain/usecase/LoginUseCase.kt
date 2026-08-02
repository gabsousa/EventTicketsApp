package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Resource<User> =
        authRepository.login(email, password)
}
