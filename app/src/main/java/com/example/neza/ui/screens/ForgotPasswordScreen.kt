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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.neza.R
import com.example.neza.ui.viewmodels.ForgotPasswordViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()
) {
    val uiState by forgotPasswordViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val emailSentToastMsg = stringResource(R.string.reset_password_email_sent)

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
                emailSentToastMsg,
                Toast.LENGTH_SHORT
            )
            toast.show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.forgot_password_title), style = MaterialTheme.typography.titleLarge) }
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
                label = { Text(stringResource(R.string.email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Button(
                onClick = { forgotPasswordViewModel.sendResetEmail() }
            ) {
                Text(stringResource(R.string.reset_password_button))
            }
        }
    }
}
