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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.ui.viewmodels.PersonalDataViewModel

@Composable
fun PersonalDataScreen(
    onNavigateToVehicleData: () -> Unit,
    personalDataViewModel: PersonalDataViewModel = viewModel()
) {
    val uiState by personalDataViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.success) {
        if(uiState.success){
            personalDataViewModel.resetPersonalDataViewModel()
            onNavigateToVehicleData()
        }
    }

    LaunchedEffect(uiState.error) {
        if(uiState.error.isNotEmpty()){
            val toast = Toast.makeText(
                context,
                uiState.error,
                Toast.LENGTH_SHORT
            )
            toast.show()
            personalDataViewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {Text(text = "Personal Data Screen", style = MaterialTheme.typography.titleLarge)})
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){
            OutlinedTextField(
                value = uiState.nombre,
                onValueChange = { personalDataViewModel.onNombreChange(it) },
                label = { Text("Nombre") }
            )
            OutlinedTextField(
                value = uiState.correo,
                onValueChange = { personalDataViewModel.onCorreoChange(it) },
                label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                value = uiState.telefono,
                onValueChange = { personalDataViewModel.onTelefonoChange(it) },
                label = { Text("Telefono") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = uiState.password,
                onValueChange = { personalDataViewModel.onPasswordChange(it) },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            Button(
                onClick = { personalDataViewModel.registerUser() }
            ) {
                Text("Continuar")
            }
        }
    }
}
