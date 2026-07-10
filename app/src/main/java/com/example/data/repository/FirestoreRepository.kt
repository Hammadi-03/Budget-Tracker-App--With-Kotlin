package com.example.data.repository
import com.example.data.ai.ChatMessage

import com.example.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val userId: String?
        get() = auth.currentUser?.uid

    private fun getUserDoc() = userId?.let { firestore.collection("users").document(it) }

    suspend fun setOnboardingCompleted() {
        val userDoc = getUserDoc() ?: return
        userDoc.set(hashMapOf("onboardingCompleted" to true), com.google.firebase.firestore.SetOptions.merge()).await()
    }

    fun getOnboardingCompleted(): Flow<Boolean> = callbackFlow {
        val userDoc = getUserDoc()
        if (userDoc == null) {
            trySend(false)
            return@callbackFlow
        }
        val subscription = userDoc.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(false)
                return@addSnapshotListener
            }
            trySend(snapshot?.getBoolean("onboardingCompleted") ?: false)
        }
        awaitClose { subscription.remove() }
    }

    fun getChatHistory(): Flow<List<ChatMessage>> = callbackFlow {
        val userDoc = getUserDoc()
        if (userDoc == null) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = userDoc.collection("chats")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val roleStr = doc.getString("role") ?: "AI"
                        val role = if (roleStr == "USER") com.example.data.ai.Role.USER else com.example.data.ai.Role.AI
                        com.example.data.ai.ChatMessage(
                            role = role,
                            text = doc.getString("text") ?: ""
                        )
                    } catch (e: Exception) { null }
                } ?: emptyList()
                trySend(messages)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun saveChatMessage(message: com.example.data.ai.ChatMessage) {
        val userDoc = getUserDoc() ?: return
        val data = hashMapOf(
            "role" to message.role.name,
            "text" to message.text,
            "timestamp" to System.currentTimeMillis()
        )
        userDoc.collection("chats").add(data).await()
    }

    fun getTransactions(): Flow<List<TransactionEntity>> = callbackFlow {
        val userDoc = getUserDoc()
        if (userDoc == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        val subscription = userDoc.collection("transactions")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                val transactions = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        TransactionEntity(
                            id = doc.id.hashCode(), // Temporary ID mapping
                            type = TransactionType.valueOf(doc.getString("type") ?: "EXPENSE"),
                            amount = doc.getString("amount") ?: "0",
                            currency = Currency.valueOf(doc.getString("currency") ?: "USD"),
                            baseAmount = doc.getString("baseAmount") ?: "0",
                            description = doc.getString("description") ?: "",
                            categoryId = doc.getLong("categoryId")?.toInt() ?: 0,
                            date = doc.getLong("date") ?: System.currentTimeMillis(),
                            recurrence = Recurrence.valueOf(doc.getString("recurrence") ?: "NONE")
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                
                trySend(transactions)
            }
        
        awaitClose { subscription.remove() }
    }

    suspend fun addTransaction(transaction: TransactionEntity) {
        val userDoc = getUserDoc() ?: return
        val data = hashMapOf(
            "type" to transaction.type.name,
            "amount" to transaction.amount,
            "currency" to transaction.currency.name,
            "baseAmount" to transaction.baseAmount,
            "description" to transaction.description,
            "categoryId" to transaction.categoryId,
            "date" to transaction.date,
            "recurrence" to transaction.recurrence.name
        )
        userDoc.collection("transactions").add(data).await()
    }

    fun getCategories(): Flow<List<CategoryEntity>> = callbackFlow {
        val userDoc = getUserDoc()
        if (userDoc == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        val subscription = userDoc.collection("categories")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                val categories = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        CategoryEntity(
                            id = doc.id.hashCode(),
                            name = doc.getString("name") ?: "",
                            iconName = doc.getString("iconName") ?: "help",
                            colorHex = doc.getString("colorHex") ?: "#000000",
                            type = TransactionType.valueOf(doc.getString("type") ?: "EXPENSE")
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                
                trySend(categories)
            }
        
        awaitClose { subscription.remove() }
    }

    suspend fun addCategory(category: CategoryEntity) {
        val userDoc = getUserDoc() ?: return
        val data = hashMapOf(
            "name" to category.name,
            "iconName" to category.iconName,
            "colorHex" to category.colorHex,
            "type" to category.type.name
        )
        userDoc.collection("categories").add(data).await()
    }
}
