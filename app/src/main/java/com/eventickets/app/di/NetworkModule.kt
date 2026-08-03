package com.eventickets.app.di

import com.eventickets.app.BuildConfig
import com.eventickets.app.data.connectivity.AndroidNetworkMonitor
import com.eventickets.app.data.remote.api.EventTicketsApi
import com.eventickets.app.domain.connectivity.NetworkMonitor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json

/**
 * Módulo de rede. Constrói Json, OkHttp, Retrofit e a API como singletons, além do
 * [NetworkMonitor] usado por repositórios que precisam checar conectividade antes de bater
 * no Firestore (ex.: [com.eventickets.app.data.repository.EventRepositoryImpl]).
 * A URL base vem do BuildConfig — nenhum detalhe de infraestrutura vaza para outras camadas.
 */
val networkModule = module {

    single<NetworkMonitor> { AndroidNetworkMonitor(androidContext()) }

    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }

    single<EventTicketsApi> { get<Retrofit>().create(EventTicketsApi::class.java) }
}
