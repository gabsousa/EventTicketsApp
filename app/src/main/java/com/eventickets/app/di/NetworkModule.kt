package com.eventickets.app.di

import com.eventickets.app.data.connectivity.AndroidNetworkMonitor
import com.eventickets.app.domain.connectivity.NetworkMonitor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * [NetworkMonitor] usado por repositórios que precisam checar conectividade antes de bater
 * no Firestore (ex.: [com.eventickets.app.data.repository.EventRepositoryImpl]).
 */
val networkModule = module {
    single<NetworkMonitor> { AndroidNetworkMonitor(androidContext()) }
}
