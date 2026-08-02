package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.util.MIN_PASSWORD_LENGTH
import com.eventickets.app.domain.util.isValidEmail

class RegisterUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(name: String, email: String, password: String): Resource<User> {
        if (!isValidEmail(email)) return Resource.Failure(AppError.InvalidEmail)
        if (password.length < MIN_PASSWORD_LENGTH) return Resource.Failure(AppError.WeakPassword)
        return authRepository.register(name.trim(), email.trim(), password)
    }
}
