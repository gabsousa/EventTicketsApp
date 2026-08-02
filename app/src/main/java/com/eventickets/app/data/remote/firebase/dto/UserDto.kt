package com.eventickets.app.data.remote.firebase.dto

import com.google.firebase.Timestamp

/**
 * Espelha o documento `users/{uid}` no Cloud Firestore. Todos os campos têm default (exigido
 * pelo `toObject<UserDto>()` do Firestore, que desserializa via construtor sem argumentos).
 */
data class UserDto(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)
