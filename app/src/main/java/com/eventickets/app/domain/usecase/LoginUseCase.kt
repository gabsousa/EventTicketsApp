package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.util.isValidEmail

class LoginUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Resource<User> {
        if (!isValidEmail(email)) return Resource.Failure(AppError.InvalidEmail)
        return authRepository.login(email.trim(), password)
    }
}
