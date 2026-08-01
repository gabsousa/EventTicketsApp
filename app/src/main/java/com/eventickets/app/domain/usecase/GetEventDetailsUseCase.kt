package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.repository.EventRepository

class GetEventDetailsUseCase(
    private val repository: EventRepository,
) {
    suspend operator fun invoke(eventId: String): Resource<EventDetails> =
        repository.getEventDetails(eventId)
}
