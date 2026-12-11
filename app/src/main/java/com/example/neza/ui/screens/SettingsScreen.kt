package com.example.neza.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.ui.viewmodels.LogoutViewModel

@Composable
fun SettingsScreen(
    onProfileSettingsClick: () -> Unit,
    onVehicleSettingsClick: () -> Unit,
    onLanguageSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAboutClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    logoutViewModel: LogoutViewModel = viewModel()
) {
    val uiState by logoutViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.logout) {
        if(uiState.logout){
            logoutViewModel.resetLogoutViewModel()
            onNavigateToLogin()
        }
    }

    Scaffold() { innerPadding ->
        Column (
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Settings Screen", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = onProfileSettingsClick
            ) {
                Text("Configurar Perfil")
            }
            Button(
                onClick = onVehicleSettingsClick
            ) {
                Text("Configurar Vehículo")
            }
            Button(
                onClick = onLanguageSettingsClick
            ) {
                Text("Configurar Idioma")
            }
            Button(
                onClick = onHelpClick
            ) {
                Text("Ayuda")
            }
            Button(
                onClick = onAboutClick
            ) {
                Text("Acerca de")
            }
            Button(
                onClick = { logoutViewModel.logout() }
            ) {
                Text("Cerrar Sesión")
            }
        }
    }
}
