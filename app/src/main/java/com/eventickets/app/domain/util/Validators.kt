package com.eventickets.app.domain.util

/**
 * Validações de autenticação compartilhadas entre [com.eventickets.app.domain.usecase.LoginUseCase]
 * e [com.eventickets.app.domain.usecase.RegisterUseCase] — regra de negócio pertence ao
 * domínio, não à tela.
 */
private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

const val MIN_PASSWORD_LENGTH = 6

fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())
