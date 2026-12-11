package com.example.neza.ui.viewmodels

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileSettingsUiState(
    val nombre: String = "",
    val apellidos: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val message: String = "",
    val accountDeleted: Boolean = false
)

class ProfileSettingsViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(ProfileSettingsUiState())
    val uiState: StateFlow<ProfileSettingsUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val user = auth.currentUser ?: return
        _uiState.update { it.copy(isLoading = true, email = user.email ?: "") }

        db.collection("usuarios").document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                _uiState.update {
                    it.copy(
                        nombre = doc.getString("nombre") ?: "",
                        apellidos = doc.getString("apellidos") ?: "",
                        isLoading = false
                    )
                }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, message = e.localizedMessage ?: "Error al cargar perfil")
                }
            }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v) }
    fun onApellidosChange(v: String) = _uiState.update { it.copy(apellidos = v) }

    fun updateProfile() {
        val uid = auth.currentUser?.uid ?: return
        val state = _uiState.value

        if (state.nombre.isBlank() || state.apellidos.isBlank()) {
            _uiState.update { it.copy(message = "Nombre y apellidos no pueden estar vacíos") }
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        val updates = mapOf(
            "nombre" to state.nombre.trim(),
            "apellidos" to state.apellidos.trim()
        )

        db.collection("usuarios").document(uid)
            .update(updates)
            .addOnSuccessListener {
                _uiState.update { it.copy(isLoading = false, message = "Datos actualizados") }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, message = e.localizedMessage ?: "Error al actualizar")
                }
            }
    }

    fun deleteAccount() {
        val user = auth.currentUser ?: return
        val uid = user.uid
        _uiState.update { it.copy(isLoading = true) }

        // 1. Primero borramos el documento del usuario en Firestore
        db.collection("usuarios").document(uid)
            .delete()
            .addOnSuccessListener {
                // 2. Después borramos la cuenta en Firebase Authentication
                user.delete()
                    .addOnSuccessListener {
                        _uiState.update { it.copy(isLoading = false, accountDeleted = true) }
                    }
                    .addOnFailureListener { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                message = e.localizedMessage ?: "Vuelve a iniciar sesión para eliminar tu cuenta"
                            )
                        }
                    }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, message = e.localizedMessage ?: "Error al eliminar datos")
                }
            }
    }

    fun clearMessage() = _uiState.update { it.copy(message = "") }
    fun resetState() {
        _uiState.value = ProfileSettingsUiState()
    }
}