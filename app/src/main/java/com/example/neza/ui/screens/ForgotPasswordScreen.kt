package com.example.neza.ui.screens

import android.graphics.Paint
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
import com.example.neza.ui.viewmodels.ForgotPasswordViewModel

@Composable
fun ForgotPasswordScreen(
    forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()
) {
    val uiState by forgotPasswordViewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.error) {
        if(uiState.error.isNotBlank()){
            val toast = Toast.makeText(
                context,
                uiState.error,
                Toast.LENGTH_SHORT
            )
            toast.show()
            forgotPasswordViewModel.clearError()
        }
    }

    LaunchedEffect(uiState.emailSent) {
        if(uiState.emailSent){
            val toast = Toast.makeText(
                context,
                "Se le enviará un correo para restablecer su contraseña",
                Toast.LENGTH_SHORT
            )
            toast.show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text(text = "Forgot Password Screen", style = MaterialTheme.typography.titleLarge)},
            )
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = uiState.correo,
                onValueChange = { forgotPasswordViewModel.onCorreoChange(it) },
                label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Button(
                onClick = { forgotPasswordViewModel.sendResetEmail() }
            ) {
                Text("Restablecer contraseña")
            }
        }
    }
}
