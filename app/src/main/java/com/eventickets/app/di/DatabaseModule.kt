package com.eventickets.app.di

import androidx.datastore.preferences.preferencesDataStore
import com.eventickets.app.data.local.datastore.UserPreferencesDataSource
import com.eventickets.app.data.local.datastore.UserPreferencesDataSourceImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val android.content.Context.dataStore by preferencesDataStore(name = "user_preferences")

/**
 * Persistência local: só DataStore Preferences (cidade selecionada + ordenação da Search).
 * Eventos e compras vivem inteiramente no Cloud Firestore (ver [firebaseModule]/
 * [repositoryModule]) — o cache offline é o do próprio SDK do Firestore, não Room.
 */
val databaseModule = module {
    single { androidContext().dataStore }
    single<UserPreferencesDataSource> { UserPreferencesDataSourceImpl(get()) }
}
