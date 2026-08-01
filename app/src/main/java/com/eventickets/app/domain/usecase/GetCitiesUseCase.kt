package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository

class GetCitiesUseCase(
    private val repository: CityRepository,
) {
    suspend operator fun invoke(): Resource<List<City>> = repository.getCities()
}
