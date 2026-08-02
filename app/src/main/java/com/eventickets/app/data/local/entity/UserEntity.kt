package com.eventickets.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representação persistida de um usuário autenticado. A sessão ATUAL (qual `id` está logado
 * agora) não vive aqui — fica no DataStore
 * ([com.eventickets.app.data.local.datastore.UserPreferencesDataSource]), já que é uma
 * preferência do dispositivo, não um dado de catálogo.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val photoUrl: String?,
    val createdAtEpoch: Long?,
    /** Hash (nunca a senha em texto plano) — ver [com.eventickets.app.core.util.PasswordHasher]. */
    val passwordHash: String,
)
