package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cobre [ObserveSearchSortOrderUseCase] e [SetSearchSortOrderUseCase]. */
class PreferencesUseCasesTest {

    @Test
    fun `observeSearchSortOrder_shouldReflectRepositoryValue`() = runTest {
        val repository = FakePreferencesRepository()
        val useCase = ObserveSearchSortOrderUseCase(repository)

        val latest = useCase().first()

        assertEquals(true, latest) // default = A-Z
    }

    @Test
    fun `setSearchSortOrder_shouldUpdateRepository`() = runTest {
        val repository = FakePreferencesRepository()
        val useCase = SetSearchSortOrderUseCase(repository)

        useCase(false)

        assertTrue(repository.setCalledWith == false)
    }

    private class FakePreferencesRepository : PreferencesRepository {
        private val sortAscending = MutableStateFlow(true)
        var setCalledWith: Boolean? = null

        override fun observeSearchSortAscending(): Flow<Boolean> = sortAscending
        override suspend fun setSearchSortAscending(ascending: Boolean) {
            setCalledWith = ascending
            sortAscending.value = ascending
        }
    }
}
