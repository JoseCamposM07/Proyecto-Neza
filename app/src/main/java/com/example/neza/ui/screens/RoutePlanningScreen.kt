package com.example.neza.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.neza.R

@Composable
fun RoutePlanningScreen(
    onNavigateToRouteMap: () -> Unit,
) {
    var destino by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = stringResource(R.string.enter_destination_title), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = destino,
            onValueChange = { lugar ->
                destino = lugar
            },
            label = { Text(stringResource(R.string.destination_label)) },
            placeholder = { Text(stringResource(R.string.destination_placeholder)) },
            singleLine = true
        )
        Button(
            onClick = onNavigateToRouteMap
        ) {
            Text(stringResource(R.string.start_trip_button))
        }
    }
}
