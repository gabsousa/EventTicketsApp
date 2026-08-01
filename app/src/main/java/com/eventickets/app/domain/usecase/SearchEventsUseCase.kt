package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.repository.EventRepository

/**
 * Encapsula a regra de "o que é uma busca válida" (aqui: mínimo de 2 caracteres),
 * mantendo essa decisão fora da ViewModel e reutilizável.
 */
class SearchEventsUseCase(
    private val repository: EventRepository,
) {
    suspend operator fun invoke(query: String, cityId: String?): Resource<List<Event>> {
        val normalized = query.trim()
        if (normalized.length < MIN_QUERY_LENGTH) return Resource.Success(emptyList())
        return repository.searchEvents(normalized, cityId)
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
