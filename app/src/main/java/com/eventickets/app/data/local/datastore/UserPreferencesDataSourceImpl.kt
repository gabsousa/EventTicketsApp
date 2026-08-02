package com.eventickets.app.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesDataSourceImpl(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesDataSource {

    override val selectedCityId: Flow<String?> = dataStore.data.map { it[SELECTED_CITY_ID] }
    override val selectedCityName: Flow<String?> = dataStore.data.map { it[SELECTED_CITY_NAME] }
    override val selectedCityState: Flow<String?> = dataStore.data.map { it[SELECTED_CITY_STATE] }

    override suspend fun setSelectedCity(id: String?, name: String?, state: String?) {
        dataStore.edit { prefs ->
            if (id == null || name == null) {
                prefs.remove(SELECTED_CITY_ID)
                prefs.remove(SELECTED_CITY_NAME)
                prefs.remove(SELECTED_CITY_STATE)
            } else {
                prefs[SELECTED_CITY_ID] = id
                prefs[SELECTED_CITY_NAME] = name
                prefs[SELECTED_CITY_STATE] = state.orEmpty()
            }
        }
    }

    override val searchSortAscending: Flow<Boolean> =
        dataStore.data.map { it[SEARCH_SORT_ASCENDING] ?: true }

    override suspend fun setSearchSortAscending(ascending: Boolean) {
        dataStore.edit { it[SEARCH_SORT_ASCENDING] = ascending }
    }

    override val currentUserId: Flow<String?> = dataStore.data.map { it[CURRENT_USER_ID] }

    override suspend fun setCurrentUserId(id: String?) {
        dataStore.edit { prefs ->
            if (id == null) prefs.remove(CURRENT_USER_ID) else prefs[CURRENT_USER_ID] = id
        }
    }

    private companion object {
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val SELECTED_CITY_NAME = stringPreferencesKey("selected_city_name")
        val SELECTED_CITY_STATE = stringPreferencesKey("selected_city_state")
        val SEARCH_SORT_ASCENDING = booleanPreferencesKey("search_sort_ascending")
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
    }
}
