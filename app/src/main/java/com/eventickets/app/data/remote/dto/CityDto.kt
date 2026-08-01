package com.eventickets.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CityDto(
    val id: String,
    val name: String,
    val state: String,
)
