package com.eventickets.app.presentation.purchasesuccess

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.domain.analytics.AnalyticsTracker
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PurchaseSuccessViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `init_shouldLogOpenPurchaseSuccess`() {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)

        PurchaseSuccessViewModel(analytics)

        verify { analytics.logOpenPurchaseSuccess() }
    }

    @Test
    fun `viewTicketsClicked_shouldEmitOpenTickets`() = runTest {
        val viewModel = PurchaseSuccessViewModel(mockk(relaxed = true))

        viewModel.effects.test {
            viewModel.onEvent(PurchaseSuccessEvent.ViewTicketsClicked)
            assertEquals(PurchaseSuccessEffect.OpenTickets, awaitItem())
        }
    }
}
