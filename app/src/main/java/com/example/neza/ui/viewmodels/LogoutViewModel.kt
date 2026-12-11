package com.example.neza.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LogoutUiState(
    val logout: Boolean = false
)

class LogoutViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(LogoutUiState())

    val uiState: StateFlow<LogoutUiState> = _uiState.asStateFlow()

    fun logout() {
        auth.signOut()
        Log.d("Neza", "Usuario actual: ${auth.currentUser}")
        _uiState.update { it.copy(logout = true) }
    }

    fun resetLogoutViewModel(){
        _uiState.value = LogoutUiState()
    }
}