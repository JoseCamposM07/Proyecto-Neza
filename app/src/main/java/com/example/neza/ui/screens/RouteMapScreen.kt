package com.example.neza.ui.screens

import android.R.attr.icon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView

@Composable
fun RouteMapScreen(onNavigateToRoutePlanningRoute: () -> Unit) {
    Configuration.getInstance().userAgentValue = "NezaApp/1.0 (com.example.neza)"
    MapScreen(
        nav = onNavigateToRoutePlanningRoute,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(nav: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("Mapa")},
                actions = {
                    IconButton(onClick = nav) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Boton topbar"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        OpenStreetMapView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            center = GeoPoint(21.8853, -102.2916),
            zoom = 15.0
        )
    }
}

@Composable
fun OpenStreetMapView(
    modifier: Modifier = Modifier,
    center: GeoPoint,
    zoom: Double = 15.0
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(zoom)
            controller.setCenter(center)
        }
    }
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { mapView },
        update = { view ->
            view.controller.setZoom(zoom)
            view.controller.setCenter(center)
        }
    )
}
