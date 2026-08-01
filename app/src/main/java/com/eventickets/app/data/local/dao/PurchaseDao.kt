package com.eventickets.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.eventickets.app.data.local.entity.PurchaseEntity
import kotlinx.coroutines.flow.Flow

/**
 * A data de corte entre "ativa" e "encerrada" é decidida aqui, em SQL — Single Source of
 * Truth: nenhuma outra camada reimplementa essa regra (nem a ViewModel, nem a Repository).
 */
@Dao
interface PurchaseDao {

    @Query("SELECT * FROM purchases WHERE eventDateEpoch >= (strftime('%s','now') * 1000) ORDER BY eventDateEpoch ASC")
    fun getActivePurchases(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE eventDateEpoch < (strftime('%s','now') * 1000) ORDER BY eventDateEpoch DESC")
    fun getFinishedPurchases(): Flow<List<PurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(purchase: PurchaseEntity)

    @Update
    suspend fun update(purchase: PurchaseEntity)
}
