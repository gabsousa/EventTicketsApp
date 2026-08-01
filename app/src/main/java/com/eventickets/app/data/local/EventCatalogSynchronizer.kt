package com.eventickets.app.data.local

import android.database.sqlite.SQLiteException
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.local.dao.EventDao
import com.eventickets.app.data.local.datasource.LocalAssetNotFoundException
import com.eventickets.app.data.local.datasource.LocalJsonDataSource
import com.eventickets.app.data.local.datasource.LocalJsonParseException
import com.eventickets.app.data.mapper.toEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Garante que `assets/events.json` foi importado para o Room, uma única vez por processo.
 *
 * Compartilhado entre [com.eventickets.app.data.repository.EventRepositoryImpl] e
 * [com.eventickets.app.data.repository.CityRepositoryImpl] (cidades são derivadas dos
 * eventos que já estão no Room) — registrado como `single` no Koin para que os dois
 * repositórios enxerguem o mesmo estado de sincronização, sem duplicar a lógica (DRY).
 *
 * `insertAll` usa `REPLACE`, então repetir a sincronização a cada processo é idempotente;
 * se o conteúdo de `events.json` mudar entre versões do app, a próxima sincronização
 * atualiza o Room automaticamente.
 */
class EventCatalogSynchronizer(
    private val localJsonDataSource: LocalJsonDataSource,
    private val eventDao: EventDao,
) {
    private val mutex = Mutex()
    private var hasSynced = false

    /** `null` = sincronizado com sucesso (ou já estava). Não-nulo = a causa real da falha. */
    suspend fun ensureSynced(): Resource.Failure? {
        if (hasSynced) return null
        return mutex.withLock {
            if (hasSynced) return@withLock null
            val result = sync()
            hasSynced = true
            result as? Resource.Failure
        }
    }

    private suspend fun sync(): Resource<Unit> = try {
        val jsonEvents = localJsonDataSource.loadEvents()
        eventDao.insertAll(jsonEvents.map { it.toEntity() })
        Resource.Success(Unit)
    } catch (e: LocalAssetNotFoundException) {
        Resource.Failure(AppError.LocalFileNotFound)
    } catch (e: LocalJsonParseException) {
        Resource.Failure(AppError.LocalDataCorrupted(e.message))
    } catch (e: SQLiteException) {
        Resource.Failure(AppError.LocalDatabaseError)
    }
}
