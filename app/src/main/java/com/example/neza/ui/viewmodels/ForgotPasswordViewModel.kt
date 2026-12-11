package com.example.neza.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ForgotPasswordUiState(
    val correo: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val emailSent: Boolean = false
)

class ForgotPasswordViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, error = null) }

    fun clearError(){
        _uiState.update { it.copy(error = "") }
    }

    fun sendResetEmail() {
        val email = _uiState.value.correo.trim()
        if (email.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu correo electrónico") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                _uiState.update { it.copy(isLoading = false, emailSent = true) }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.localizedMessage)
                }
            }
    }
}