package com.autokabala.listener.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PaymentRecord::class], version = 1, exportSchema = false)
abstract class PaymentDatabase : RoomDatabase() {

    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile private var INSTANCE: PaymentDatabase? = null

        fun getDatabase(context: Context): PaymentDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PaymentDatabase::class.java,
                    "payment_database"
                ).build().also { INSTANCE = it }
            }
    }
}
