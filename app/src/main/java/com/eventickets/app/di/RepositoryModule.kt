package com.eventickets.app.di

import com.eventickets.app.data.payment.RemotePaymentGateway
import com.eventickets.app.data.repository.CheckoutRepositoryImpl
import com.eventickets.app.data.repository.CityRepositoryImpl
import com.eventickets.app.data.repository.EventRepositoryImpl
import com.eventickets.app.data.repository.OrderRepositoryImpl
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.repository.CheckoutRepository
import com.eventickets.app.domain.repository.CityRepository
import com.eventickets.app.domain.repository.EventRepository
import com.eventickets.app.domain.repository.OrderRepository
import org.koin.dsl.module

/**
 * Liga cada porta (interface de domínio) à sua implementação (data).
 * É AQUI que a Inversão de Dependência acontece na prática — trocar de implementação
 * (ex.: outro gateway de pagamento) é uma única linha, sem tocar em domínio/apresentação.
 */
val repositoryModule = module {
    single<EventRepository> { EventRepositoryImpl(get()) }
    single<CityRepository> { CityRepositoryImpl(get()) }
    single<OrderRepository> { OrderRepositoryImpl(get(), get()) }
    single<CheckoutRepository> { CheckoutRepositoryImpl() }
    single<PaymentGateway> { RemotePaymentGateway(get()) }
}
