package com.example.neza.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit,
    onNavigateToRouteMap: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("Inicio")},
                actions = {
                    Button (
                        onClick = onSettingsClick
                    ){
                        Text("Configuración")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Text(text = "Home Screen", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = onNavigateToRouteMap
            ){
                Text("Mapa")
            }
        }
    }
}
