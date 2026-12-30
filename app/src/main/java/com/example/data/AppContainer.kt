package com.example.data

import android.content.Context
import com.example.data.local.CalculatorDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.HistoryRepository
import com.example.data.repository.SmartBillRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: CalculatorDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        CalculatorDatabase.getInstance(appContext)
    }
    val historyRepository: HistoryRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        HistoryRepository(database.historyDao())
    }
    val smartBillRepository: SmartBillRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SmartBillRepository(database.smartBillDao())
    }
    val preferencesRepository: UserPreferencesRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        UserPreferencesRepository(appContext)
    }
}
