package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CalculationHistoryEntity::class, SmartBillEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CalculatorDatabase : RoomDatabase() {
    abstract fun historyDao(): CalculationHistoryDao
    abstract fun smartBillDao(): SmartBillDao

    companion object {
        @Volatile
        private var INSTANCE: CalculatorDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `smart_bills` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `billTitle` TEXT NOT NULL,
                        `rawInputText` TEXT NOT NULL,
                        `itemsJson` TEXT NOT NULL,
                        `discountValue` TEXT NOT NULL,
                        `isDiscountPercent` INTEGER NOT NULL,
                        `gstPercent` TEXT NOT NULL,
                        `additionalCharges` TEXT NOT NULL,
                        `amountPaid` TEXT NOT NULL,
                        `subtotal` TEXT NOT NULL,
                        `discountAmount` TEXT NOT NULL,
                        `gstAmount` TEXT NOT NULL,
                        `grandTotal` TEXT NOT NULL,
                        `remainingBalance` TEXT NOT NULL,
                        `stepsSummary` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CalculatorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CalculatorDatabase::class.java,
                    "calculator_pro_max.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
