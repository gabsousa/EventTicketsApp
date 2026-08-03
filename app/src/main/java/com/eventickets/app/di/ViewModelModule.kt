package com.eventickets.app.di

import com.eventickets.app.presentation.citypicker.CityPickerViewModel
import com.eventickets.app.presentation.eventdetails.EventDetailsViewModel
import com.eventickets.app.presentation.home.HomeViewModel
import com.eventickets.app.presentation.login.LoginViewModel
import com.eventickets.app.presentation.payment.PaymentViewModel
import com.eventickets.app.presentation.profile.ProfileViewModel
import com.eventickets.app.presentation.purchasesuccess.PurchaseSuccessViewModel
import com.eventickets.app.presentation.register.RegisterViewModel
import com.eventickets.app.presentation.search.SearchViewModel
import com.eventickets.app.presentation.ticket.TicketViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

/**
 * ViewModels. `viewModelOf` integra com o ciclo de vida do Android e injeta o
 * SavedStateHandle automaticamente (usado por EventDetailsViewModel para ler o eventId).
 */
val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::EventDetailsViewModel)
    viewModelOf(::PaymentViewModel)
    viewModelOf(::TicketViewModel)
    viewModelOf(::CityPickerViewModel)
    viewModelOf(::PurchaseSuccessViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
}
