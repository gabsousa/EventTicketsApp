package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveSearchSortOrderUseCase(
    private val repository: PreferencesRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.observeSearchSortAscending()
}
