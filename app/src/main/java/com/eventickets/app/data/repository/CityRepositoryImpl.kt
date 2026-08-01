package com.eventickets.app.data.repository

import com.eventickets.app.core.network.safeApiCall
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.result.map
import com.eventickets.app.data.remote.api.EventTicketsApi
import com.eventickets.app.data.remote.dto.CityDto
import com.eventickets.app.data.remote.mapper.toDomain
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lista cidades via API e mantém a cidade selecionada como estado observável em memória.
 *
 * Mantida em [MutableStateFlow] (singleton no Koin) para que qualquer tela reaja à troca.
 * Persistência entre execuções ficaria natural com DataStore — deixado como ponto de extensão
 * para não acoplar o domínio a detalhes de armazenamento agora (YAGNI/KISS).
 */
class CityRepositoryImpl(
    private val api: EventTicketsApi,
) : CityRepository {

    private val selectedCity = MutableStateFlow<City?>(null)

    override suspend fun getCities(): Resource<List<City>> =
        safeApiCall { api.getCities() }.map { it.map(CityDto::toDomain) }

    override fun observeSelectedCity(): Flow<City?> = selectedCity.asStateFlow()

    override suspend fun selectCity(city: City?) {
        selectedCity.value = city
    }
}
