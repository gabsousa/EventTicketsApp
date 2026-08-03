package com.eventickets.app.di

import com.eventickets.app.domain.usecase.CancelTicketUseCase
import com.eventickets.app.domain.usecase.ClearCheckoutUseCase
import com.eventickets.app.domain.usecase.GetCheckoutCartUseCase
import com.eventickets.app.domain.usecase.GetCitiesUseCase
import com.eventickets.app.domain.usecase.GetCurrentUserUseCase
import com.eventickets.app.domain.usecase.GetEventDetailsUseCase
import com.eventickets.app.domain.usecase.GetEventsByCityUseCase
import com.eventickets.app.domain.usecase.GetFeaturedEventsUseCase
import com.eventickets.app.domain.usecase.IsUserAuthenticatedUseCase
import com.eventickets.app.domain.usecase.LoginUseCase
import com.eventickets.app.domain.usecase.LogoutUseCase
import com.eventickets.app.domain.usecase.ObservePurchasesUseCase
import com.eventickets.app.domain.usecase.ObserveSearchSortOrderUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import com.eventickets.app.domain.usecase.PurchaseTicketsUseCase
import com.eventickets.app.domain.usecase.RegisterUseCase
import com.eventickets.app.domain.usecase.SearchEventsUseCase
import com.eventickets.app.domain.usecase.SelectCityUseCase
import com.eventickets.app.domain.usecase.SetSearchSortOrderUseCase
import com.eventickets.app.domain.usecase.StartCheckoutUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

/**
 * Casos de uso registrados como `factory` (sem estado — instância barata por uso).
 * `factoryOf(::X)` resolve o construtor automaticamente, mantendo o módulo enxuto (DRY).
 */
val useCaseModule = module {
    factoryOf(::GetFeaturedEventsUseCase)
    factoryOf(::GetEventsByCityUseCase)
    factoryOf(::SearchEventsUseCase)
    factoryOf(::GetEventDetailsUseCase)
    factoryOf(::GetCitiesUseCase)
    factoryOf(::ObserveSelectedCityUseCase)
    factoryOf(::SelectCityUseCase)
    factoryOf(::ObservePurchasesUseCase)
    factoryOf(::CancelTicketUseCase)
    factoryOf(::ObserveSearchSortOrderUseCase)
    factoryOf(::SetSearchSortOrderUseCase)
    factoryOf(::PurchaseTicketsUseCase)
    factoryOf(::StartCheckoutUseCase)
    factoryOf(::GetCheckoutCartUseCase)
    factoryOf(::ClearCheckoutUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::IsUserAuthenticatedUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::RegisterUseCase)
}
