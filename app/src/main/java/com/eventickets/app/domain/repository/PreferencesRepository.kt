package com.eventickets.app.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Preferências do usuário que precisam sobreviver ao fechamento do app (DataStore, não
 * Room — Room é para dados de catálogo/transação, não para configuração do usuário).
 *
 * A cidade selecionada continua exposta por [CityRepository] (não duplicada aqui) — só a
 * implementação de onde ela é guardada muda, de memória para DataStore.
 */
interface PreferencesRepository {
    /** `true` = A-Z, `false` = Z-A. Booleano em vez de enum para não expor um tipo de UI (`SortOrder`) ao domínio. */
    fun observeSearchSortAscending(): Flow<Boolean>
    suspend fun setSearchSortAscending(ascending: Boolean)
}
