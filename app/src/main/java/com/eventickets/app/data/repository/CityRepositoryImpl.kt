package com.eventickets.app.data.repository

import android.database.sqlite.SQLiteException
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.local.EventCatalogSynchronizer
import com.eventickets.app.data.local.dao.EventDao
import com.eventickets.app.data.local.datastore.UserPreferencesDataSource
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/**
 * Cidades não têm uma tabela própria — são derivadas dos eventos já sincronizados no Room
 * (`SELECT DISTINCT city, state`, ver [EventDao.getDistinctCities]). A cidade SELECIONADA,
 * por outro lado, é uma preferência do usuário e vive no [UserPreferencesDataSource]
 * (DataStore), não no Room — sobrevive ao fechamento do app, e Room não é lugar para
 * preferências de UI.
 */
class CityRepositoryImpl(
    private val synchronizer: EventCatalogSynchronizer,
    private val eventDao: EventDao,
    private val preferences: UserPreferencesDataSource,
) : CityRepository {

    override suspend fun getCities(): Resource<List<City>> {
        val syncFailure = synchronizer.ensureSynced()
        val cities = try {
            eventDao.getDistinctCities().first().map { City(id = it.city, name = it.city, state = it.state) }
        } catch (e: SQLiteException) {
            return Resource.Failure(AppError.LocalDatabaseError)
        }
        return if (cities.isEmpty() && syncFailure != null) syncFailure else Resource.Success(cities)
    }

    override fun observeSelectedCity(): Flow<City?> = combine(
        preferences.selectedCityId,
        preferences.selectedCityName,
        preferences.selectedCityState,
    ) { id, name, state ->
        if (id != null && name != null) City(id = id, name = name, state = state.orEmpty()) else null
    }

    override suspend fun selectCity(city: City?) {
        preferences.setSelectedCity(id = city?.id, name = city?.name, state = city?.state)
    }
}
