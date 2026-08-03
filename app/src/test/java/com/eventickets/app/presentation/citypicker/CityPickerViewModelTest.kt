package com.eventickets.app.presentation.citypicker

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.repository.CityRepository
import com.eventickets.app.domain.usecase.GetCitiesUseCase
import com.eventickets.app.domain.usecase.SelectCityUseCase
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CityPickerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val saoPaulo = City("sp", "São Paulo", "SP")
    private val rio = City("rj", "Rio de Janeiro", "RJ")

    private fun viewModel(repository: CityRepository, analytics: AnalyticsTracker = mockk(relaxed = true)) =
        CityPickerViewModel(
            getCities = GetCitiesUseCase(repository),
            selectCity = SelectCityUseCase(repository),
            analytics = analytics,
        )

    @Test
    fun `load_shouldPopulateCities_onSuccess`() = runTest {
        val viewModel = viewModel(FakeCityRepository(cities = Resource.Success(listOf(saoPaulo, rio))))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals(listOf("sp", "rj"), state.cities.map { it.id })
    }

    @Test
    fun `load_shouldShowError_whenRepositoryFails`() = runTest {
        val viewModel = viewModel(FakeCityRepository(cities = Resource.Failure(AppError.Network)))

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.errorMessage != null)
    }

    @Test
    fun `queryChanged_shouldFilterLocally_withoutNewRepositoryCall`() = runTest {
        val repository = CountingCityRepository(cities = Resource.Success(listOf(saoPaulo, rio)))
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        val callsAfterLoad = repository.getCitiesCount

        viewModel.onEvent(CityPickerEvent.QueryChanged("rio"))

        assertEquals(listOf("rj"), viewModel.uiState.value.cities.map { it.id })
        assertEquals(callsAfterLoad, repository.getCitiesCount) // filtro é local, sem nova chamada
    }

    @Test
    fun `citySelected_shouldCallSelectCity_logAnalytics_andNavigateBack`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val repository = CountingCityRepository(cities = Resource.Success(listOf(saoPaulo, rio)))
        val viewModel = viewModel(repository, analytics)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onEvent(CityPickerEvent.CitySelected("sp"))
            assertEquals(CityPickerEffect.NavigateBack, awaitItem())
        }
        assertEquals(saoPaulo, repository.lastSelected)
        verify { analytics.logSelectCity("sp") }
    }

    @Test
    fun `allPlacesSelected_shouldClearCitySelection`() = runTest {
        val repository = CountingCityRepository(cities = Resource.Success(listOf(saoPaulo)))
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onEvent(CityPickerEvent.AllPlacesSelected)
            assertEquals(CityPickerEffect.NavigateBack, awaitItem())
        }
        assertEquals(null, repository.lastSelected)
    }

    @Test
    fun `backClicked_shouldEmitNavigateBack`() = runTest {
        val viewModel = viewModel(FakeCityRepository(cities = Resource.Success(emptyList())))
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onEvent(CityPickerEvent.BackClicked)
            assertEquals(CityPickerEffect.NavigateBack, awaitItem())
        }
    }

    private open class FakeCityRepository(private val cities: Resource<List<City>>) : CityRepository {
        override suspend fun getCities(): Resource<List<City>> = cities
        override fun observeSelectedCity(): Flow<City?> = flowOf(null)
        override suspend fun selectCity(city: City?) = Unit
    }

    private class CountingCityRepository(cities: Resource<List<City>>) : FakeCityRepository(cities) {
        var getCitiesCount = 0
        var lastSelected: City? = null
        override suspend fun getCities(): Resource<List<City>> {
            getCitiesCount++
            return super.getCities()
        }
        override suspend fun selectCity(city: City?) {
            lastSelected = city
        }
    }
}
