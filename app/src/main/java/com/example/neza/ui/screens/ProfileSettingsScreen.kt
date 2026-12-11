package com.example.neza.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.ui.viewmodels.ProfileSettingsViewModel

@Composable
fun ProfileSettingsScreen(
    onNavigateToLogin: () -> Unit,
    profileViewModel: ProfileSettingsViewModel = viewModel()
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect (Unit) {
        profileViewModel.loadUserProfile()
    }

    LaunchedEffect(uiState.accountDeleted) {
        if (uiState.accountDeleted) {
            profileViewModel.resetState()
            onNavigateToLogin()
        }
    }

    LaunchedEffect(uiState.message) {
        if (uiState.message.isNotBlank()) {
            val toast = Toast.makeText(
                context,
                uiState.message,
                Toast.LENGTH_SHORT
            )
            toast.show()
            profileViewModel.clearMessage()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar cuenta") },
            text = { Text("Esta acción eliminará tu cuenta y tus datos de forma permanente.") },
            confirmButton = {
                Button (onClick = {
                    showDeleteDialog = false
                    profileViewModel.deleteAccount()
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton (onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold (
        topBar = {
            TopAppBar(title = {Text(text = "Configurar Perfil", style = MaterialTheme.typography.titleLarge)})
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = uiState.correo,
                onValueChange = {},
                label = { Text("Correo") },
                enabled = false
            )
            OutlinedTextField(
                value = uiState.nombre,
                onValueChange = { profileViewModel.onNombreChange(it) },
                label = { Text("Nombre") }
            )
            OutlinedTextField(
                value = uiState.telefono,
                onValueChange = { profileViewModel.onTelefonoChange(it) },
                label = { Text("Teléfono") }
            )

            Button(
                onClick = { profileViewModel.updateProfile() },
                enabled = !uiState.isLoading
            ) {
                Text("Guardar cambios")
            }

            Button(
                onClick = { showDeleteDialog = true },
                enabled = !uiState.isLoading
            ) {
                Text("Eliminar cuenta")
            }
        }
    }
}