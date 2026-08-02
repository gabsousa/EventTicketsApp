package com.eventickets.app.domain.model

import java.time.LocalDateTime

/**
 * Usuário autenticado. `photoUrl` e `createdAt` são opcionais: nem todo provedor de
 * autenticação garante os dois (login local não tem foto; a data de criação pode não vir
 * preenchida dependendo do provedor) — a tela de perfil deve exibir o que houver disponível.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val photoUrl: String? = null,
    val createdAt: LocalDateTime? = null,
)
