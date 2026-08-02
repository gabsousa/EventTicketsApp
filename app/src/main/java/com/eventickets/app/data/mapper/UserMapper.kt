package com.eventickets.app.data.mapper

import com.eventickets.app.data.local.entity.UserEntity
import com.eventickets.app.domain.model.User

fun UserEntity.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    photoUrl = photoUrl,
    createdAt = createdAtEpoch?.toLocalDateTime(),
)
