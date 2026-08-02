package com.eventickets.app.di

import com.eventickets.app.data.payment.CieloPaymentGateway
import com.eventickets.app.data.payment.CieloPaymentResultBus
import com.eventickets.app.data.repository.CheckoutRepositoryImpl
import com.eventickets.app.data.repository.CityRepositoryImpl
import com.eventickets.app.data.repository.EventRepositoryImpl
import com.eventickets.app.data.repository.LocalAuthRepositoryImpl
import com.eventickets.app.data.repository.PreferencesRepositoryImpl
import com.eventickets.app.data.repository.PurchaseRepositoryImpl
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.repository.CheckoutRepository
import com.eventickets.app.domain.repository.CityRepository
import com.eventickets.app.domain.repository.EventRepository
import com.eventickets.app.domain.repository.PreferencesRepository
import com.eventickets.app.domain.repository.PurchaseRepository
import org.koin.dsl.module

/**
 * Liga cada porta (interface de domínio) à sua implementação (data).
 * É AQUI que a Inversão de Dependência acontece na prática — trocar de implementação
 * (ex.: JSON local por API REST, ou este gateway por um real de Cielo) é uma única linha,
 * sem tocar em domínio ou apresentação.
 */
val repositoryModule = module {
    single<EventRepository> { EventRepositoryImpl(get(), get()) }
    single<CityRepository> { CityRepositoryImpl(get(), get(), get()) }
    single<PurchaseRepository> { PurchaseRepositoryImpl(get()) }
    single<PreferencesRepository> { PreferencesRepositoryImpl(get()) }
    single<CheckoutRepository> { CheckoutRepositoryImpl() }

    // Autenticação — hoje local (Room + DataStore). Migrar para Firebase Authentication troca
    // apenas esta linha por FirebaseAuthRepositoryImpl; nada mais no app muda.
    single<AuthRepository> { LocalAuthRepositoryImpl(get(), get()) }

    // Cielo Smart — integração via Deep Link conforme a documentação oficial.
    // Para trocar de gateway (Stripe, PagSeguro, etc.): basta substituir as duas linhas abaixo.
    // Nada nas camadas de domínio, use cases ou apresentação precisa mudar (Open/Closed).
    single { CieloPaymentResultBus() }
    single<PaymentGateway> { CieloPaymentGateway(get(), get()) }
}
