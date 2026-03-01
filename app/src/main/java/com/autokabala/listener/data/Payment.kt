package com.autokabala.listener.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderName: String,
    val amount: Double,
    val timestampMs: Long = System.currentTimeMillis(),
    /** iCount receipt ID returned after a successful API call; null if not yet created. */
    val receiptId: String? = null
)
