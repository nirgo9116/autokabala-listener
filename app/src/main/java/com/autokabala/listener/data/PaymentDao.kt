package com.autokabala.listener.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PaymentRecord): Long

    @Update
    suspend fun update(record: PaymentRecord)

    @Query("SELECT * FROM payment_records ORDER BY createdAt DESC")
    fun getAllRecords(): Flow<List<PaymentRecord>>

    @Query("SELECT * FROM payment_records WHERE id = :id")
    suspend fun getById(id: Long): PaymentRecord?

    @Query("UPDATE payment_records SET isConfirmed = 1, iCountDocId = :docId WHERE id = :id")
    suspend fun markConfirmed(id: Long, docId: String)
}
