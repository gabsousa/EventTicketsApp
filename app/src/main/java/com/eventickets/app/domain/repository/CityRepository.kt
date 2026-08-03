package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.City
import kotlinx.coroutines.flow.Flow

/**
 * Além de listar cidades, mantém a cidade selecionada como estado observável do app.
 * Usar [Flow] permite que Home, Search e o FilterHeader reajam à troca de cidade sem
 * acoplamento — quem seleciona só chama [selectCity]; ninguém mais precisa saber disso.
 *
 * `city = null` representa "Todos os lugares" (nenhum filtro de cidade aplicado).
 */
interface CityRepository {
    suspend fun getCities(): Resource<List<City>>
    fun observeSelectedCity(): Flow<City?>
    suspend fun selectCity(city: City?)
}
