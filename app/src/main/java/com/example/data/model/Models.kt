package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

enum class TransactionType { INCOME, EXPENSE }
enum class Recurrence { NONE, DAILY, WEEKLY, MONTHLY }
enum class Currency(val symbol: String) {
    USD("$"), EUR("€"), GBP("£"), QAR("QAR"), AED("AED"), 
    SAR("SAR"), KWD("KWD"), IDR("Rp"), MYR("RM")
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: TransactionType,
    val amount: String,
    val currency: Currency,
    val baseAmount: String,
    val description: String,
    val categoryId: Int,
    val date: Long,
    val recurrence: Recurrence = Recurrence.NONE
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val iconName: String,
    val colorHex: String,
    val type: TransactionType
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: Int,
    val targetAmount: String
)

@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey val currency: String,
    val rate: String,
    val lastUpdated: Long
)
