package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.*

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(context: Context) {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "budgetku_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val firestoreRepository: FirestoreRepository by lazy {
        FirestoreRepository(FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())
    }
    
    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(database.transactionDao())
    }
    
    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }
    
    val exchangeRateRepository: ExchangeRateRepository by lazy {
        ExchangeRateRepository(database.exchangeRateDao())
    }
    
    val aiService: com.example.data.ai.AiService by lazy {
        com.example.data.ai.GeminiAiService()
    }
}
