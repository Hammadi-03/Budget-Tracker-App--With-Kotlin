package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

class TransactionRepository(private val dao: TransactionDao) {
    fun getAllTransactions(): Flow<List<TransactionEntity>> = dao.getAllTransactions()
    
    suspend fun insertTransaction(transaction: TransactionEntity) {
        dao.insertTransaction(transaction)
    }
    
    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.deleteTransaction(transaction)
    }
}

class CategoryRepository(private val dao: CategoryDao) {
    fun getAllCategories(): Flow<List<CategoryEntity>> = dao.getAllCategories()
    
    suspend fun insertCategory(category: CategoryEntity) = dao.insertCategory(category)
}

class ExchangeRateRepository(private val dao: ExchangeRateDao) {
    suspend fun syncRates() {
        // Mocking the Frankfurter API response
        val mockedRates = listOf(
            ExchangeRateEntity("EUR", "0.92", System.currentTimeMillis()),
            ExchangeRateEntity("GBP", "0.79", System.currentTimeMillis()),
            ExchangeRateEntity("QAR", "3.64", System.currentTimeMillis()),
            ExchangeRateEntity("AED", "3.67", System.currentTimeMillis()),
            ExchangeRateEntity("SAR", "3.75", System.currentTimeMillis()),
            ExchangeRateEntity("KWD", "0.31", System.currentTimeMillis()),
            ExchangeRateEntity("IDR", "15500.0", System.currentTimeMillis()),
            ExchangeRateEntity("MYR", "4.73", System.currentTimeMillis())
        )
        dao.insertRates(mockedRates)
    }
    
    suspend fun getRates(): List<ExchangeRateEntity> {
        val rates = dao.getAllRates()
        if (rates.isEmpty()) {
            syncRates()
            return dao.getAllRates()
        }
        return rates
    }
    
    suspend fun convertToBase(amount: BigDecimal, fromCurrency: Currency, baseCurrency: Currency): BigDecimal {
        if (fromCurrency == baseCurrency) return amount
        
        val rates = getRates()
        val ratesMap = rates.associate { it.currency to BigDecimal(it.rate) }
        
        // Convert to USD first (since Frankfurter uses EUR by default but we can assume USD base for mock)
        // Here we just mock simplified conversion to avoid complex math.
        val fromRate = ratesMap[fromCurrency.name] ?: BigDecimal.ONE
        val toRate = ratesMap[baseCurrency.name] ?: BigDecimal.ONE
        
        val inUsd = if (fromCurrency == Currency.USD) amount else amount.divide(fromRate, 4, java.math.RoundingMode.HALF_UP)
        return if (baseCurrency == Currency.USD) inUsd else inUsd.multiply(toRate)
    }
}
