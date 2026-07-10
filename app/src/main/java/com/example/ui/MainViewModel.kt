package com.example.ui
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.TransactionEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionType
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.CategoryRepository
import com.example.data.repository.ExchangeRateRepository
import com.example.data.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.BudgetKuApplication

class MainViewModel(
    private val transactionRepository: TransactionRepository,
    private val firestoreRepository: FirestoreRepository,
    private val categoryRepository: CategoryRepository,
    private val exchangeRateRepository: ExchangeRateRepository
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val authState = kotlinx.coroutines.flow.MutableStateFlow(auth.currentUser)
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val transactions: StateFlow<List<TransactionEntity>> = authState.flatMapLatest { user ->
        if (user != null) {
            firestoreRepository.getTransactions().catch { emit(emptyList()) }
        } else {
            transactionRepository.getAllTransactions()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _localOnboardingCompleted = MutableStateFlow(false)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val onboardingCompleted: StateFlow<Boolean> = kotlinx.coroutines.flow.combine(
        authState.flatMapLatest { user ->
            if (user != null) {
                firestoreRepository.getOnboardingCompleted()
            } else {
                flowOf(false)
            }
        },
        _localOnboardingCompleted
    ) { firestore, local ->
        firestore || local
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun completeOnboarding() {
        _localOnboardingCompleted.value = true
        viewModelScope.launch {
            try {
                firestoreRepository.setOnboardingCompleted()
            } catch (e: Exception) {
                // Ignore for now
            }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val categories: StateFlow<List<CategoryEntity>> = authState.flatMapLatest { user ->
        if (user != null) {
            firestoreRepository.getCategories().catch { emit(emptyList()) }
        } else {
            categoryRepository.getAllCategories()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        authStateListener = FirebaseAuth.AuthStateListener { listener ->
            authState.value = listener.currentUser
        }
        auth.addAuthStateListener(authStateListener!!)
        seedCategories()
    }

    override fun onCleared() {
        super.onCleared()
        authStateListener?.let { auth.removeAuthStateListener(it) }
    }

    private var hasSeeded = false

    private fun seedCategories() {
        viewModelScope.launch {
            categories.collect { list ->
                if (!hasSeeded && list.isEmpty()) {
                    hasSeeded = true
                    // Only seed for local database to avoid Firestore optimistic update loops
                    if (auth.currentUser == null) {
                        val defaults = listOf(
                            CategoryEntity(name = "Food", iconName = "restaurant", colorHex = "#FF5722", type = TransactionType.EXPENSE),
                            CategoryEntity(name = "Transport", iconName = "directions_car", colorHex = "#2196F3", type = TransactionType.EXPENSE),
                            CategoryEntity(name = "Shopping", iconName = "shopping_cart", colorHex = "#9C27B0", type = TransactionType.EXPENSE),
                            CategoryEntity(name = "Salary", iconName = "attach_money", colorHex = "#4CAF50", type = TransactionType.INCOME),
                            CategoryEntity(name = "Freelance", iconName = "work", colorHex = "#8BC34A", type = TransactionType.INCOME)
                        )
                        defaults.forEach { insertCategory(it) }
                    }
                } else if (list.isNotEmpty()) {
                    hasSeeded = true
                }
            }
        }
    }

    fun insertTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            if (auth.currentUser != null) {
                try {
                    firestoreRepository.addTransaction(transaction)
                } catch (e: Exception) {
                    // Ignore or log error
                }
            } else {
                transactionRepository.insertTransaction(transaction)
            }
        }
    }

    fun insertCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (auth.currentUser != null) {
                try {
                    firestoreRepository.addCategory(category)
                } catch (e: Exception) {
                    // Ignore or log error
                }
            } else {
                categoryRepository.insertCategory(category)
            }
        }
    }
    
    fun syncRates() {
        viewModelScope.launch {
            exchangeRateRepository.syncRates()
        }
    }

    companion object {
        fun provideFactory(app: BudgetKuApplication): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(
                    app.container.transactionRepository,
                    app.container.firestoreRepository,
                    app.container.categoryRepository,
                    app.container.exchangeRateRepository
                ) as T
            }
        }
    }
}
