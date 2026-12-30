package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartBillDao {
    @Query("SELECT * FROM smart_bills ORDER BY timestamp DESC")
    fun getAllBills(): Flow<List<SmartBillEntity>>

    @Query("SELECT * FROM smart_bills WHERE id = :id LIMIT 1")
    suspend fun getBillById(id: Long): SmartBillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBill(bill: SmartBillEntity): Long

    @Query("DELETE FROM smart_bills WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM smart_bills")
    suspend fun clearAll()
}
