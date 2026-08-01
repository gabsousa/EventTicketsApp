package com.eventickets.app.domain.model

data class City(
    val id: String,
    val name: String,
    val state: String,
) {
    val displayName: String get() = "$name, $state"
}
