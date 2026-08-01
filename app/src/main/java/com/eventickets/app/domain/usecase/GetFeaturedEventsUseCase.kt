package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.repository.EventRepository

/**
 * Um caso de uso = uma intenção de negócio. Fina camada sobre o repositório que dá
 * um nome ubíquo à operação e é o ponto natural para orquestrar regras futuras
 * (ex.: combinar destaques + recomendados). `operator invoke` deixa a chamada fluida.
 */
class GetFeaturedEventsUseCase(
    private val repository: EventRepository,
) {
    suspend operator fun invoke(cityId: String?): Resource<List<Event>> =
        repository.getFeaturedEvents(cityId)
}
