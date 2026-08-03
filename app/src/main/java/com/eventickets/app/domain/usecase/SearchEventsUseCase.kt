package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.repository.EventRepository

/**
 * Busca eventos pelo nome, opcionalmente filtrando por cidade.
 *
 * Regra de negócio: uma consulta vazia é tratada como "sem filtro" (lista todos os
 * eventos); já uma consulta muito curta (1 caractere) é ignorada localmente — evita
 * bater na rede a cada tecla digitada antes que a busca faça sentido. [MIN_QUERY_LENGTH]
 * é exposto para que a camada de apresentação saiba, sem duplicar a regra, quando uma
 * chamada efetivamente vai à rede (para decidir se mostra loading).
 */
class SearchEventsUseCase(
    private val repository: EventRepository,
) {
    suspend operator fun invoke(query: String, cityId: String?): Resource<List<Event>> {
        val normalized = query.trim()
        if (normalized.isNotEmpty() && normalized.length < MIN_QUERY_LENGTH) {
            return Resource.Success(emptyList())
        }
        return repository.searchEvents(normalized, cityId)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
