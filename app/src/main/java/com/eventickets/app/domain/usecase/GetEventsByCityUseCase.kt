package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.repository.EventRepository

class GetEventsByCityUseCase(
    private val repository: EventRepository,
) {
    suspend operator fun invoke(cityId: String?): Resource<List<Event>> =
        repository.getEventsByCity(cityId)
}
