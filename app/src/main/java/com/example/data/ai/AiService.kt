package com.example.data.ai

interface AiService {
    suspend fun getFinancialAdvice(prompt: String, context: String, history: List<ChatMessage> = emptyList()): String
    suspend fun getMonthlyRecap(context: String): String
}

data class ChatMessage(
    val role: Role,
    val text: String
)

enum class Role {
    USER, AI
}
