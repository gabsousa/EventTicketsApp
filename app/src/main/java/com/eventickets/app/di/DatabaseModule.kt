package com.eventickets.app.di

import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.eventickets.app.data.local.EventCatalogSynchronizer
import com.eventickets.app.data.local.database.AppDatabase
import com.eventickets.app.data.local.datasource.LocalJsonDataSource
import com.eventickets.app.data.local.datasource.LocalJsonDataSourceImpl
import com.eventickets.app.data.local.datastore.UserPreferencesDataSource
import com.eventickets.app.data.local.datastore.UserPreferencesDataSourceImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val android.content.Context.dataStore by preferencesDataStore(name = "user_preferences")

/**
 * Persistência local: Room (catálogo de eventos + compras) e DataStore Preferences
 * (cidade selecionada + ordenação da Search — nunca Room para preferências do usuário).
 */
val databaseModule = module {

    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.NAME,
        ).fallbackToDestructiveMigration().build()
    }

    single { get<AppDatabase>().eventDao() }
    single { get<AppDatabase>().purchaseDao() }
    single { get<AppDatabase>().userDao() }

    single { androidContext().dataStore }
    single<UserPreferencesDataSource> { UserPreferencesDataSourceImpl(get()) }

    single<LocalJsonDataSource> { LocalJsonDataSourceImpl(androidContext(), get()) }
    single { EventCatalogSynchronizer(get(), get()) }
}
