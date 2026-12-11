package com.example.neza.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.MultiFactorResolver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val error: String = "",
    val success: Boolean = false,
)

class LoginViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()


    fun onCorreoChange(nuevoCorreo: String) {
        _uiState.update { it.copy(correo = nuevoCorreo, error = "") }
    }

    fun onPasswordChange(nuevoPassword: String) {
        _uiState.update { it.copy(password = nuevoPassword, error = "") }
    }

    fun clearError(){
        _uiState.update { it.copy(error = "") }
    }

    fun login() {
        val currentState = _uiState.value
        if (currentState.correo.isBlank() || currentState.password.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu correo y contraseña") }
            return
        }

        auth.signInWithEmailAndPassword(currentState.correo.trim(), currentState.password)
            .addOnSuccessListener {
                _uiState.update { it.copy(success = true) }
            }
            .addOnFailureListener { exception ->
                _uiState.update {
                    it.copy(
                        error = "Verifique sus datos!!!"
                    )
                }
            }
    }

    fun resetLoginSuccess() {
        //_uiState.update { it.copy(isLoginSuccess = false) }
    }
}