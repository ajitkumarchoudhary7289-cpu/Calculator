package com.example.data.repository

import com.example.data.local.SmartBillDao
import com.example.data.local.SmartBillEntity
import kotlinx.coroutines.flow.Flow

class SmartBillRepository(private val dao: SmartBillDao) {
    val allBills: Flow<List<SmartBillEntity>> = dao.getAllBills()

    suspend fun getById(id: Long): SmartBillEntity? = dao.getBillById(id)

    suspend fun saveBill(bill: SmartBillEntity): Long = dao.upsertBill(bill)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
