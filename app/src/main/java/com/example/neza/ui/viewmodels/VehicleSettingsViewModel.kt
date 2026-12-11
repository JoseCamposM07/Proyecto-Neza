package com.example.neza.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class VehicleSettingsUiState(
    val vehicleId: String? = null,
    val marca: String = "",
    val modelo: String = "",
    val matricula: String = "",
    val anho: String = "",
    val kilometraje: String = "",
    val isLoading: Boolean = false,
    val message: String = ""
)

class VehicleSettingsViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(VehicleSettingsUiState())
    val uiState: StateFlow<VehicleSettingsUiState> = _uiState.asStateFlow()

    init {
        loadVehicle()
    }

    fun loadVehicle() {
        val uid = auth.currentUser?.uid ?: return
        _uiState.update { it.copy(isLoading = true) }

        db.collection("usuarios").document(uid)
            .collection("vehiculos")
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                val doc = snapshot.documents.firstOrNull()
                if (doc != null) {
                    _uiState.update {
                        it.copy(
                            vehicleId = doc.id,
                            marca = doc.getString("marca") ?: "",
                            modelo = doc.getString("modelo") ?: "",
                            matricula = doc.getString("matricula") ?: "",
                            anho = doc.getString("año") ?: "",
                            kilometraje = doc.getString("kilometraje") ?: "",
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            vehicleId = null,
                            marca = "",
                            modelo = "",
                            matricula = "",
                            anho = "",
                            kilometraje = "",
                            isLoading = false
                        )
                    }
                }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, message = e.localizedMessage ?: "Error al cargar vehículo")
                }
            }
    }

    fun onMarcaChange(v: String) = _uiState.update { it.copy(marca = v) }
    fun onModeloChange(v: String) = _uiState.update { it.copy(modelo = v) }
    fun onMatriculaChange(v: String) = _uiState.update { it.copy(matricula = v.uppercase()) }
    fun onAnhoChange(v: String) = _uiState.update { it.copy(anho = v) }
    fun onKilometrajeChange(v: String) = _uiState.update { it.copy(kilometraje = v) }

    fun saveOrUpdateVehicle() {
        val uid = auth.currentUser?.uid ?: return
        val state = _uiState.value

        if (state.marca.isBlank() || state.modelo.isBlank() || state.matricula.isBlank() ||
            state.anho.isBlank() || state.kilometraje.isBlank()) {
            _uiState.update { it.copy(message = "Completa todos los campos del vehículo") }
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        val data = hashMapOf(
            "marca" to state.marca.trim(),
            "modelo" to state.modelo.trim(),
            "matricula" to state.matricula.trim(),
            "año" to state.anho.trim(),
            "kilometraje" to state.kilometraje.trim()
        )

        val vehiculosRef = db.collection("usuarios").document(uid).collection("vehiculos")
        val currentId = state.vehicleId

        if (currentId != null) {
            // Actualiza el vehículo existente
            vehiculosRef.document(currentId)
                .set(data)
                .addOnSuccessListener {
                    _uiState.update { it.copy(isLoading = false, message = "Vehículo actualizado") }
                }
                .addOnFailureListener { e ->
                    _uiState.update { it.copy(isLoading = false, message = e.localizedMessage ?: "Error al actualizar") }
                }
        } else {
            // Crea uno nuevo si antes lo eliminó
            vehiculosRef.add(data)
                .addOnSuccessListener { docRef ->
                    _uiState.update {
                        it.copy(vehicleId = docRef.id, isLoading = false, message = "Vehículo registrado")
                    }
                }
                .addOnFailureListener { e ->
                    _uiState.update { it.copy(isLoading = false, message = e.localizedMessage ?: "Error al guardar") }
                }
        }
    }

    fun deleteVehicle() {
        val uid = auth.currentUser?.uid ?: return
        val currentId = _uiState.value.vehicleId ?: return

        _uiState.update { it.copy(isLoading = true) }

        db.collection("usuarios").document(uid)
            .collection("vehiculos").document(currentId)
            .delete()
            .addOnSuccessListener {
                _uiState.update {
                    it.copy(
                        vehicleId = null,
                        marca = "",
                        modelo = "",
                        matricula = "",
                        anho = "",
                        kilometraje = "",
                        isLoading = false,
                        message = "Vehículo eliminado"
                    )
                }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(isLoading = false, message = e.localizedMessage ?: "Error al eliminar vehículo")
                }
            }
    }

    fun clearMessage() = _uiState.update { it.copy(message = "") }
    fun resetState() {
        _uiState.value = VehicleSettingsUiState()
    }
}