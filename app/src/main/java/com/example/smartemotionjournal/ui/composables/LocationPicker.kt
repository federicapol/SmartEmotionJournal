package com.example.smartemotionjournal.ui.composables

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.smartemotionjournal.data.Coordinates
import com.example.smartemotionjournal.utils.PermissionStatus
import com.example.smartemotionjournal.utils.openAppSettings
import com.example.smartemotionjournal.utils.rememberMultiplePermissions

@Composable
fun LocationPicker(
    name: String?,
    coordinates: Coordinates?,
    isDetecting: Boolean,
    hasFailed: Boolean,
    onDetect: () -> Unit
) {
    val ctx = LocalContext.current
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    val permissions = rememberMultiplePermissions(
        listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
    ) { statuses ->
        when {
            statuses.any { it.value == PermissionStatus.Granted } -> onDetect()
            statuses.all { it.value == PermissionStatus.PermanentlyDenied } ->
                showSettingsDialog = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (coordinates != null) {
            // Without internet there is no name, only the coordinates
            Text(name ?: "${coordinates.latitude}, ${coordinates.longitude}")
        }
        if (hasFailed) {
            Text(
                "Posizione non disponibile. Controlla che sia attiva sul telefono.",
                color = MaterialTheme.colorScheme.error
            )
        }
        OutlinedButton(
            onClick = {
                if (permissions.statuses.any { it.value == PermissionStatus.Granted }) onDetect()
                else permissions.launchPermissionRequest()
            },
            enabled = !isDetecting
        ) {
            Text(if (isDetecting) "Rilevamento..." else "Rileva posizione")
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Posizione non consentita") },
            text = { Text("Per rilevare il luogo, consenti la posizione nelle impostazioni dell'app.") },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    openAppSettings(ctx)
                }) {
                    Text("Apri impostazioni")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }
}
