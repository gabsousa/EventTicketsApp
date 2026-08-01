package com.eventickets.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.eventickets.app.data.local.dao.EventDao
import com.eventickets.app.data.local.dao.PurchaseDao
import com.eventickets.app.data.local.entity.EventEntity
import com.eventickets.app.data.local.entity.PurchaseEntity

@Database(
    entities = [EventEntity::class, PurchaseEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun purchaseDao(): PurchaseDao

    companion object {
        const val NAME = "eventickets.db"
    }
}
