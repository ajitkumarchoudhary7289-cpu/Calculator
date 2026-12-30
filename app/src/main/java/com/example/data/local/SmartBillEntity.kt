package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smart_bills")
data class SmartBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val billTitle: String,
    val rawInputText: String,
    val itemsJson: String,
    val discountValue: String = "0",
    val isDiscountPercent: Boolean = true,
    val gstPercent: String = "0",
    val additionalCharges: String = "0",
    val amountPaid: String = "0",
    val subtotal: String = "0",
    val discountAmount: String = "0",
    val gstAmount: String = "0",
    val grandTotal: String = "0",
    val remainingBalance: String = "0",
    val stepsSummary: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
