package com.eventickets.app.data.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.firebase.toAppError
import com.eventickets.app.data.local.datastore.UserPreferencesDataSource
import com.eventickets.app.data.remote.firebase.dto.EventDto
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

/**
 * Cidades não têm uma coleção própria no Firestore — são derivadas dos eventos já cadastrados
 * (`events`, campos `city`/`state`). A cidade SELECIONADA, por outro lado, é uma preferência do
 * usuário e vive no [UserPreferencesDataSource] (DataStore) — sobrevive ao fechamento do app e
 * não depende de rede.
 */
class CityRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val preferences: UserPreferencesDataSource,
) : CityRepository {

    override suspend fun getCities(): Resource<List<City>> = try {
        val cities = firestore.collection(EVENTS_COLLECTION).get().await()
            .toObjects(EventDto::class.java)
            .distinctBy { it.city }
            .map { City(id = it.city, name = it.city, state = it.state) }
        Resource.Success(cities)
    } catch (e: Exception) {
        Resource.Failure(e.toAppError())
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

    private companion object {
        const val EVENTS_COLLECTION = "events"
    }
}
