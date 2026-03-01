package com.autokabala.listener.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_records")
data class PaymentRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderName: String,
    val amount: String,
    /** True once a receipt was successfully created in iCount. */
    val isConfirmed: Boolean = false,
    /** iCount document ID returned after receipt creation. */
    val iCountDocId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
