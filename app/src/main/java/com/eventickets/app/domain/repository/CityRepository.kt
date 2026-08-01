package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.City
import kotlinx.coroutines.flow.Flow

/**
 * Além de listar cidades, mantém a cidade selecionada como estado observável do app.
 * Usar [Flow] permite que Home, Search e a TopBar reajam à troca de cidade sem acoplamento.
 */
interface CityRepository {
    suspend fun getCities(): Resource<List<City>>
    fun observeSelectedCity(): Flow<City?>
    suspend fun selectCity(city: City)
}
