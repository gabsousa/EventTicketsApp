package com.eventickets.app.data.repository

import com.eventickets.app.data.local.datastore.UserPreferencesDataSource
import com.eventickets.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class PreferencesRepositoryImpl(
    private val preferences: UserPreferencesDataSource,
) : PreferencesRepository {

    override fun observeSearchSortAscending(): Flow<Boolean> = preferences.searchSortAscending

    override suspend fun setSearchSortAscending(ascending: Boolean) =
        preferences.setSearchSortAscending(ascending)
}
