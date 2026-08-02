package com.eventickets.app.data.mapper

import com.eventickets.app.data.remote.firebase.dto.UserDto
import com.eventickets.app.domain.model.User

fun UserDto.toDomain(): User = User(
    id = uid,
    name = name,
    email = email,
    photoUrl = null,
    createdAt = createdAt?.toDate()?.time?.toLocalDateTime(),
)
