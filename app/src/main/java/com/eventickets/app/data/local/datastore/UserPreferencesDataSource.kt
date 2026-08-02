package com.eventickets.app.data.local.datastore

import kotlinx.coroutines.flow.Flow

/**
 * Porta de acesso ao DataStore Preferences. Só lida com tipos primitivos (nunca [City][
 * com.eventickets.app.domain.model.City] nem `SortOrder` de apresentação) — a Repository é
 * quem monta/desmonta esses tipos a partir do que está guardado aqui.
 */
interface UserPreferencesDataSource {
    val selectedCityId: Flow<String?>
    val selectedCityName: Flow<String?>
    val selectedCityState: Flow<String?>
    suspend fun setSelectedCity(id: String?, name: String?, state: String?)

    /** `true` = A-Z, `false` = Z-A. */
    val searchSortAscending: Flow<Boolean>
    suspend fun setSearchSortAscending(ascending: Boolean)

    /** Id do usuário autenticado no momento, ou `null` se não houver sessão ativa. */
    val currentUserId: Flow<String?>
    suspend fun setCurrentUserId(id: String?)
}
