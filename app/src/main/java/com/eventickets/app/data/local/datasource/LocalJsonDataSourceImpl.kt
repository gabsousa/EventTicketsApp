package com.eventickets.app.data.local.datasource

import android.content.Context
import com.eventickets.app.data.local.datasource.dto.EventJsonDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.IOException

/**
 * Lê `assets/events.json` usando o `Context` (via `androidContext()` do Koin — sempre o
 * `applicationContext`, nunca uma Activity, evitando vazamento de memória).
 *
 * Só faz UMA coisa: abrir o asset e desserializar. Não conhece Room, não conhece domínio,
 * não decide o que fazer em caso de erro — só sinaliza a causa exata através de exceções
 * específicas, que a Repository traduz para [com.eventickets.app.core.result.AppError].
 */
class LocalJsonDataSourceImpl(
    private val context: Context,
    private val json: Json,
) : LocalJsonDataSource {

    override suspend fun loadEvents(): List<EventJsonDto> = withContext(Dispatchers.IO) {
        val raw = try {
            context.assets.open(EVENTS_FILE).bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            throw LocalAssetNotFoundException(EVENTS_FILE, e)
        }

        try {
            json.decodeFromString<List<EventJsonDto>>(raw)
        } catch (e: SerializationException) {
            throw LocalJsonParseException(EVENTS_FILE, e)
        } catch (e: IllegalArgumentException) {
            // kotlinx.serialization também usa IllegalArgumentException para alguns formatos inválidos.
            throw LocalJsonParseException(EVENTS_FILE, e)
        }
    }

    private companion object {
        const val EVENTS_FILE = "events.json"
    }
}
