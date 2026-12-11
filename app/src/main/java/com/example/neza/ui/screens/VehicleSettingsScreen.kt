package com.example.neza.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.ui.viewmodels.VehicleSettingsViewModel

@Composable
fun VehicleSettingsScreen(
    vehicleViewModel: VehicleSettingsViewModel = viewModel()
) {
    val uiState by vehicleViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vehicleViewModel.loadVehicle()
    }

    LaunchedEffect(uiState.message) {
        if (uiState.message.isNotBlank()) {
            snackbarHostState.showSnackbar(uiState.message)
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Configurar Vehículo", style = MaterialTheme.typography.titleLarge)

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
                value = uiState.placas,
                onValueChange = { vehicleViewModel.onPlacasChange(it) },
                label = { Text("Placas") }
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