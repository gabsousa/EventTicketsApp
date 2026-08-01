package com.eventickets.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.eventickets.app.data.local.dao.TicketDao
import com.eventickets.app.data.local.entity.TicketEntity

@Database(
    entities = [TicketEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class EventTicketsDatabase : RoomDatabase() {
    abstract fun ticketDao(): TicketDao

    companion object {
        const val NAME = "eventickets.db"
    }
}
