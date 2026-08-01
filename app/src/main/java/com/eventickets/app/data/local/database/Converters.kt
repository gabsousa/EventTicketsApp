package com.eventickets.app.data.local.database

import androidx.room.TypeConverter
import com.eventickets.app.domain.model.PurchaseStatus

/** Room não persiste enums nativamente — converte para/de `String` pelo nome da constante. */
class Converters {
    @TypeConverter
    fun fromPurchaseStatus(status: PurchaseStatus): String = status.name

    @TypeConverter
    fun toPurchaseStatus(value: String): PurchaseStatus = PurchaseStatus.valueOf(value)
}
