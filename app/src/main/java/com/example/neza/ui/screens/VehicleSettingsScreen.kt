package com.example.neza.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.ui.viewmodels.VehicleSettingsViewModel

@Composable
fun VehicleSettingsScreen(
    vehicleViewModel: VehicleSettingsViewModel = viewModel()
) {
    val uiState by vehicleViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vehicleViewModel.loadVehicle()
    }

    LaunchedEffect(uiState.message) {
        if (uiState.message.isNotBlank()) {
            val toast = Toast.makeText(
                context,
                uiState.message,
                Toast.LENGTH_SHORT
            )
            toast.show()
            vehicleViewModel.clearMessage()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar vehículo") },
            text = { Text("¿Seguro que deseas eliminar los datos de tu vehículo?") },
            confirmButton = {
                Button(onClick = {
                    showDeleteDialog = false
                    vehicleViewModel.deleteVehicle()
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {Text(text = "Configurar Vehículo", style = MaterialTheme.typography.titleLarge)})
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            if (uiState.vehicleId == null && !uiState.isLoading) {
                Text(text = "No tienes un vehículo registrado")
            }

            OutlinedTextField(
                value = uiState.marca,
                onValueChange = { vehicleViewModel.onMarcaChange(it) },
                label = { Text("Marca") }
            )
            OutlinedTextField(
                value = uiState.modelo,
                onValueChange = { vehicleViewModel.onModeloChange(it) },
                label = { Text("Modelo") }
            )
            OutlinedTextField(
                value = uiState.matricula,
                onValueChange = { vehicleViewModel.onMatriculaChange(it) },
                label = { Text("Matricula") }
            )
            OutlinedTextField(
                value = uiState.anho,
                onValueChange = { vehicleViewModel.onAnhoChange(it) },
                label = { Text("Año") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = uiState.kilometraje,
                onValueChange = { vehicleViewModel.onKilometrajeChange(it) },
                label = { Text("Kilometraje") }
            )

            Button(
                onClick = { vehicleViewModel.saveOrUpdateVehicle() },
                enabled = !uiState.isLoading
            ) {
                Text(if (uiState.vehicleId != null) "Guardar cambios" else "Registrar vehículo")
            }

            if (uiState.vehicleId != null) {
                Button(
                    onClick = { showDeleteDialog = true },
                    enabled = !uiState.isLoading
                ) {
                    Text("Eliminar vehículo")
                }
            }
        }
    }
}