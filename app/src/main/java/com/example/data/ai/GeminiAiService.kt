package com.example.data.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Common Data Classes ---

@Serializable
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@Serializable
data class Content(
    val role: String? = null,
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String? = null
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@Serializable
data class Candidate(
    val content: Content
)

// --- Retrofit Setup ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val json = Json { ignoreUnknownKeys = true }
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiAiService : AiService {
    
    private val systemInstructionText = """
        You are BudgetKu AI, an intelligent, friendly, and encouraging personal financial advisor. 
        Your goal is to help users understand their finances, improve their spending habits, and reach their goals.
        Never shame users. Provide actionable recommendations based on the financial context provided.
        Format your responses nicely using Markdown (bullet points, bold text).
        Avoid providing licensed investment, tax, or legal advice.
    """.trimIndent()

    override suspend fun getFinancialAdvice(prompt: String, context: String, history: List<ChatMessage>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "dummy_key_for_now") {
            return@withContext "Please configure your Gemini API Key in the settings."
        }

        val contents = mutableListOf<Content>()
        
        // Add context as a user message and acknowledge it
        if (context.isNotBlank()) {
             contents.add(Content(role = "user", parts = listOf(Part(text = "Here is my financial context:\n$context"))))
             contents.add(Content(role = "model", parts = listOf(Part(text = "Thank you. I have analyzed your financial context."))))
        }
        
        history.forEach { msg ->
            contents.add(Content(
                role = if (msg.role == Role.USER) "user" else "model",
                parts = listOf(Part(text = msg.text))
            ))
        }

        contents.add(Content(role = "user", parts = listOf(Part(text = prompt))))

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )
        
        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "I'm sorry, I couldn't generate a response."
        } catch (e: Exception) {
            "Error communicating with AI service: ${e.message}"
        }
    }

    override suspend fun getMonthlyRecap(context: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "dummy_key_for_now") {
            return@withContext "Please configure your Gemini API Key in the settings."
        }

        val recapInstruction = """
            You are a helpful financial analyst. Given the following financial data for the month,
            generate a beautiful, concise monthly financial recap. 
            Highlight total income, expenses, savings, top spending categories, and provide 3 personalized tips.
            Format with markdown.
        """.trimIndent()

        val contents = listOf(
            Content(role = "user", parts = listOf(Part(text = "Data:\n$context\n\nGenerate my monthly recap.")))
        )

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = Content(parts = listOf(Part(text = recapInstruction)))
        )
        
        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Could not generate recap."
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
