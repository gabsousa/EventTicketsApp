package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow

class ObserveSelectedCityUseCase(
    private val repository: CityRepository,
) {
    operator fun invoke(): Flow<City?> = repository.observeSelectedCity()
}
