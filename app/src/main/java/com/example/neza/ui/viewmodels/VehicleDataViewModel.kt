package com.example.neza.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class VehicleDataUiState(
    val marca: String = "",
    val modelo: String = "",
    val matricula: String = "",
    val anho: String = "",
    val kilometraje: String = "",
    val isLoading: Boolean = false,
    val error: String = "",
    val success: Boolean = false
)

class VehicleDataViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(VehicleDataUiState())
    val uiState: StateFlow<VehicleDataUiState> = _uiState.asStateFlow()

    fun onMarcaChange(v: String) = _uiState.update { it.copy(marca = v, error = "") }
    fun onModeloChange(v: String) = _uiState.update { it.copy(modelo = v, error = "") }
    fun onMatriculaChange(v: String) = _uiState.update { it.copy(matricula = v.uppercase(), error = "") }
    fun onAnhoChange(v: String) = _uiState.update { it.copy(anho = v, error = "") }
    fun onKilometrajeChange(v: String) = _uiState.update { it.copy(kilometraje = v, error = "") }

    fun clearError(){
        _uiState.update { it.copy(error = "") }
    }

    fun saveVehicle() {
        val state = _uiState.value
        val uid = auth.currentUser?.uid

        if (uid == null) {
            _uiState.update { it.copy(error = "No hay una sesión de usuario activa") }
            return
        }
        if (state.marca.isBlank() || state.modelo.isBlank() ||
            state.matricula.isBlank() || state.anho.isBlank() || state.kilometraje.isBlank() ) {
            _uiState.update { it.copy(error = "Completa todos los datos del vehículo") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = "") }

        val vehicleData = hashMapOf(
            "marca" to state.marca.trim(),
            "modelo" to state.modelo.trim(),
            "matricula" to state.matricula.trim(),
            "año" to state.anho,
            "kilometraje" to state.kilometraje.trim()
        )

        db.collection("usuarios").document(uid)
            .collection("vehiculos")
            .add(vehicleData)
            .addOnSuccessListener {
                _uiState.update { it.copy(isLoading = false, success = true) }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.localizedMessage ?: "Ha ocurrido un error. Intente más tarde")
                }
            }
    }

    fun resetVehicleDataViewModel(){
        _uiState.value = VehicleDataUiState()
    }
}