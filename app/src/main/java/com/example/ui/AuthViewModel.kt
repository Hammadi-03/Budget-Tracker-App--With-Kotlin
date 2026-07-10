package com.example.ui

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }
    
    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail

    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    init {
        auth?.let { firebaseAuth ->
            _userEmail.value = firebaseAuth.currentUser?.email
            authStateListener = FirebaseAuth.AuthStateListener { listener ->
                _userEmail.value = listener.currentUser?.email
            }
            firebaseAuth.addAuthStateListener(authStateListener!!)
        }
    }

    override fun onCleared() {
        super.onCleared()
        authStateListener?.let { auth?.removeAuthStateListener(it) }
    }

    fun isUserLoggedIn(): Boolean {
        return auth?.currentUser != null
    }

    fun signUp(email: String, pass: String) {
        val currentAuth = auth
        if (currentAuth == null) {
            _authState.value = AuthState.Error("Firebase not initialized. Please check google-services.json")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                currentAuth.createUserWithEmailAndPassword(email, pass).await()
                saveUserToFirestore(email)
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign up failed")
            }
        }
    }

    private suspend fun saveUserToFirestore(email: String) {
        val currentDb = db
        val currentAuth = auth
        if (currentDb != null && currentAuth?.currentUser != null) {
            val user = hashMapOf(
                "email" to email,
                "createdAt" to System.currentTimeMillis()
            )
            try {
                currentDb.collection("users").document(currentAuth.currentUser!!.uid).set(user).await()
            } catch (e: Exception) {
                // Log or handle firestore error
            }
        }
    }

    fun login(email: String, pass: String) {
        val currentAuth = auth
        if (currentAuth == null) {
            _authState.value = AuthState.Error("Firebase not initialized. Please check google-services.json")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                currentAuth.signInWithEmailAndPassword(email, pass).await()
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun signInWithGoogle(context: Context, webClientId: String) {
        val currentAuth = auth
        if (currentAuth == null) {
            _authState.value = AuthState.Error("Firebase not initialized")
            return
        }
        
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val credentialManager = CredentialManager.create(context)
                
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()
                
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential
                
                if (credential is androidx.credentials.CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                    val authResult = currentAuth.signInWithCredential(firebaseCredential).await()
                    authResult.user?.email?.let { saveUserToFirestore(it) }
                    _authState.value = AuthState.Success
                } else {
                    _authState.value = AuthState.Error("Unexpected credential type")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Google Sign-In failed")
            }
        }
    }

    fun logout() {
        auth?.signOut()
        _authState.value = AuthState.Idle
    }
    
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
