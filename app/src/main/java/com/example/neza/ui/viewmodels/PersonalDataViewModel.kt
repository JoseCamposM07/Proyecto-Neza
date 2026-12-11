package com.example.neza.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PersonalDataUiState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String = "",
    val success: Boolean = false
)

class PersonalDataViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(PersonalDataUiState())
    val uiState: StateFlow<PersonalDataUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, error = "") }
    fun onCorreoChange(v: String) = _uiState.update { it.copy(correo = v, error = "") }
    fun onTelefonoChange(v: String) = _uiState.update { it.copy(telefono = v, error = "") }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, error = "") }


    fun clearError(){
        _uiState.update { it.copy(error = "") }
    }
    fun registerUser() {
        val state = _uiState.value
        if (state.nombre.isBlank() || state.telefono.isBlank() ||
            state.correo.isBlank() || state.password.length < 6
        ) {
            _uiState.update {
                it.copy(error = "Completa todos los campos (contraseña mín. 6 caracteres)")
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = "") }

        auth.createUserWithEmailAndPassword(state.correo.trim(), state.password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val userData = hashMapOf(
                    "nombre" to state.nombre.trim(),
                    "correo" to state.correo.trim(),
                    "telefono" to state.telefono.trim(),
                )

                db.collection("usuarios").document(uid)
                    .set(userData)
                    .addOnSuccessListener {
                        _uiState.update { it.copy(isLoading = false, success = true) }
                    }
                    .addOnFailureListener { e ->
                        _uiState.update {
                            it.copy(isLoading = false, error = e.localizedMessage)
                        }
                    }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.localizedMessage)
                }
            }
    }

    fun resetPersonalDataViewModel(){
        _uiState.value = PersonalDataUiState()
    }
}