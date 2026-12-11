package com.example.neza.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.R
import com.example.neza.ui.viewmodels.VehicleDataViewModel

@OptIn(ExperimentalMaterial3Api::class)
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
            TopAppBar(title = { Text(text = stringResource(R.string.vehicle_data_title), style = MaterialTheme.typography.titleLarge) })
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
                label = { Text(stringResource(R.string.brand)) }
            )
            OutlinedTextField(
                value = uiState.modelo,
                onValueChange = { vehicleDataViewModel.onModeloChange(it) },
                label = { Text(stringResource(R.string.model)) }
            )
            OutlinedTextField(
                value = uiState.matricula,
                onValueChange = { vehicleDataViewModel.onMatriculaChange(it) },
                label = { Text(stringResource(R.string.license_plate)) }
            )
            OutlinedTextField(
                value = uiState.anho,
                onValueChange = { vehicleDataViewModel.onAnhoChange(it) },
                label = { Text(stringResource(R.string.year)) }
            )
            OutlinedTextField(
                value = uiState.kilometraje,
                onValueChange = { vehicleDataViewModel.onKilometrajeChange(it) },
                label = { Text(stringResource(R.string.mileage)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = { vehicleDataViewModel.saveVehicle() }
            ) {
                Text(stringResource(R.string.confirm_and_register))
            }
            Text(
                text = stringResource(R.string.privacy_policy_notice),
                textAlign = TextAlign.Center
            )
        }
    }
}
