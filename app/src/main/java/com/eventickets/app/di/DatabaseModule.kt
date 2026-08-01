package com.eventickets.app.di

import androidx.room.Room
import com.eventickets.app.data.local.EventTicketsDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {

    single {
        Room.databaseBuilder(
            androidContext(),
            EventTicketsDatabase::class.java,
            EventTicketsDatabase.NAME,
        ).fallbackToDestructiveMigration().build()
    }

    single { get<EventTicketsDatabase>().ticketDao() }
}
