package com.eventickets.app.presentation.model

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.model.Event

/**
 * Modelo de apresentação: dados de um evento JÁ formatados para a UI.
 *
 * A ViewModel converte [Event] (domínio) -> [EventUi] uma única vez, então o composable
 * apenas renderiza Strings — sem formatar data/preço na tela (nenhuma lógica na UI).
 */
@Immutable
data class EventUi(
    val id: String,
    val title: String,
    val imageUrl: String,
    val dateText: String,
    val venueText: String,
    val priceText: String,
)

fun Event.toUi(): EventUi = EventUi(
    id = id,
    title = name,
    imageUrl = imageUrl,
    dateText = EventFormatter.shortDate(dateTime),
    venueText = "$venue · ${city.name}",
    priceText = EventFormatter.fromPrice(price),
)
