package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BudgetKuApplication
import com.example.data.ai.AiService
import com.example.data.ai.ChatMessage
import com.example.data.ai.Role
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

class AiViewModel(
    private val aiService: AiService,
    private val mainViewModel: MainViewModel,
    private val firestoreRepository: com.example.data.repository.FirestoreRepository
) : ViewModel() {

    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _monthlyRecap = MutableStateFlow<String?>(null)
    val monthlyRecap: StateFlow<String?> = _monthlyRecap.asStateFlow()

    init {
        viewModelScope.launch {
            firestoreRepository.getChatHistory().collect {
                _chatHistory.value = it
            }
        }
    }

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        val userMessage = ChatMessage(role = Role.USER, text = prompt)
        _isLoading.value = true
        _chatHistory.value = _chatHistory.value + userMessage

        viewModelScope.launch {
            try {
                firestoreRepository.saveChatMessage(userMessage)
            } catch (e: Exception) {
                // Ignore for now, chat won't be saved
            }
            
            val transactions = mainViewModel.transactions.value
            val context = buildFinancialContext(transactions)

            val aiResponse = aiService.getFinancialAdvice(prompt, context, _chatHistory.value)
            val aiMessage = ChatMessage(role = Role.AI, text = aiResponse)
            
            _chatHistory.value = _chatHistory.value + aiMessage
            try {
                firestoreRepository.saveChatMessage(aiMessage)
            } catch (e: Exception) {
                // Ignore for now
            }
            _isLoading.value = false
        }
    }

    fun generateMonthlyRecap() {
        if (_monthlyRecap.value != null) return
        
        _isLoading.value = true
        viewModelScope.launch {
            val transactions = mainViewModel.transactions.value
            val context = buildFinancialContext(transactions)
            val recap = aiService.getMonthlyRecap(context)
            _monthlyRecap.value = recap
            _isLoading.value = false
        }
    }

    private fun buildFinancialContext(transactions: List<TransactionEntity>): String {
        if (transactions.isEmpty()) return "No transactions yet."
        
        val totalIncome = transactions.filter { it.type.name == "INCOME" }
            .sumOf { try { BigDecimal(it.amount) } catch (e: Exception) { BigDecimal.ZERO } }
        val totalExpense = transactions.filter { it.type.name == "EXPENSE" }
            .sumOf { try { BigDecimal(it.amount) } catch (e: Exception) { BigDecimal.ZERO } }
        
        val categories = transactions.groupBy { it.categoryId }
            .map { entry -> 
                val catSum = entry.value.sumOf { try { BigDecimal(it.amount) } catch (e: Exception) { BigDecimal.ZERO } }
                "Category ID ${entry.key}: $catSum"
            }.joinToString("\n")

        return """
            Total Income: $totalIncome
            Total Expense: $totalExpense
            Net Savings: ${totalIncome - totalExpense}
            
            Spending by category:
            $categories
            
            Recent transactions:
            ${transactions.take(10).joinToString("\n") { "${it.type} - ${it.amount} - ${it.description}" }}
        """.trimIndent()
    }

    companion object {
        fun provideFactory(
            app: BudgetKuApplication,
            mainViewModel: MainViewModel
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AiViewModel(
                    app.container.aiService,
                    mainViewModel,
                    app.container.firestoreRepository
                ) as T
            }
        }
    }
}
