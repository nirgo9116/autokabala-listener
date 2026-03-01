package com.autokabala.listener.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class PaymentRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).paymentDao()

    val allPayments: Flow<List<Payment>> = dao.observeAll()

    suspend fun save(payment: Payment): Long = dao.insert(payment)

    suspend fun markReceiptCreated(id: Long, receiptId: String) {
        val payment = dao.getById(id) ?: return
        dao.update(payment.copy(receiptId = receiptId))
    }
}
