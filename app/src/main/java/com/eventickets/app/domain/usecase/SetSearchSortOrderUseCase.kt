package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.repository.PreferencesRepository

class SetSearchSortOrderUseCase(
    private val repository: PreferencesRepository,
) {
    suspend operator fun invoke(ascending: Boolean) = repository.setSearchSortAscending(ascending)
}
