package com.eventickets.app.di

import com.eventickets.app.data.payment.RemotePaymentGateway
import com.eventickets.app.data.repository.CheckoutRepositoryImpl
import com.eventickets.app.data.repository.CityRepositoryImpl
import com.eventickets.app.data.repository.EventRepositoryImpl
import com.eventickets.app.data.repository.PreferencesRepositoryImpl
import com.eventickets.app.data.repository.PurchaseRepositoryImpl
import com.eventickets.app.domain.gateway.PaymentGateway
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

    // PaymentGateway continua apontando para o backend fictício (fora do escopo desta
    // mudança — ver docs/ARCHITECTURE.md, seção Cielo Smart). Ainda assim já está atrás da
    // mesma porta que a integração real vai usar; trocar é mudar só esta linha.
    single<PaymentGateway> { RemotePaymentGateway(get()) }
}
