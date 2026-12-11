package com.example.neza.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.ui.viewmodels.VehicleDataViewModel

@Composable
fun VehicleDataScreen(
    onNavigateToHome: () -> Unit,
    vehicleDataViewModel: VehicleDataViewModel = viewModel()
) {
    val uiState by vehicleDataViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.error) {
        if(uiState.error.isNotBlank()){
            val toast = Toast.makeText(
                context,
                uiState.error,
                Toast.LENGTH_SHORT
            )
            toast.show()
            vehicleDataViewModel.clearError()
        }
    }

    LaunchedEffect(uiState.success) {
        if(uiState.success){
            vehicleDataViewModel.resetVehicleDataViewModel()
            onNavigateToHome()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {Text(text = "Vehicle Data Screen", style = MaterialTheme.typography.titleLarge)})
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = uiState.marca,
                onValueChange = { vehicleDataViewModel.onMarcaChange(it) },
                label = { Text("Marca") }
            )
            OutlinedTextField(
                value = uiState.modelo,
                onValueChange = { vehicleDataViewModel.onModeloChange(it) },
                label = { Text("Modelo") }
            )
            OutlinedTextField(
                value = uiState.matricula,
                onValueChange = { vehicleDataViewModel.onMatriculaChange(it) },
                label = { Text("Matrícula") }
            )
            OutlinedTextField(
                value = uiState.anho,
                onValueChange = { vehicleDataViewModel.onAnhoChange(it) },
                label = { Text("Año") }
            )
            OutlinedTextField(
                value = uiState.kilometraje,
                onValueChange = { vehicleDataViewModel.onKilometrajeChange(it) },
                label = { Text("Kilometraje") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = { vehicleDataViewModel.saveVehicle() }
            ) {
                Text("Confirmar datos y registrarse")
            }
            Text("Al dar click en confirmar,\nacepta nuestra política de privacidad.")
        }
    }
}
