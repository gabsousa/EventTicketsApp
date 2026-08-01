package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository

class SelectCityUseCase(
    private val repository: CityRepository,
) {
    suspend operator fun invoke(city: City) = repository.selectCity(city)
}
