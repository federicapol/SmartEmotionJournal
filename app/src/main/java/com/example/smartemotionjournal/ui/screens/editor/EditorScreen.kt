package com.example.smartemotionjournal.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.smartemotionjournal.ui.SmartEmotionJournalRoute
import com.example.smartemotionjournal.ui.composables.AppBar
import com.example.smartemotionjournal.ui.composables.DateField
import com.example.smartemotionjournal.ui.composables.PhotoRow
import com.example.smartemotionjournal.utils.rememberCameraLauncher

@Composable
fun EditorScreen(
    state: EditorState,
    actions: EditorActions,
    navController: NavHostController
) {
    var showDiscardDialog by remember { mutableStateOf(false) }
    val pickPhotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris -> actions.addPhotos(uris) }
    val takePicture = rememberCameraLauncher { uri -> actions.addPhotos(listOf(uri)) }

    fun onBack() {
        if (state.hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            navController.navigateUp()
        }
    }

    // System back gesture
    BackHandler(onBack = ::onBack)

    Scaffold(topBar = { AppBar("Nuova nota", navController, onBackClick = ::onBack) }
    ) { contentPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            DateField(state.entryDate, actions.setEntryDate)
            OutlinedTextField(
                value = state.title,
                onValueChange = actions.setTitle,
                label = { Text("Titolo") },
                placeholder = { Text("Titolo del giorno...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            OutlinedTextField(
                value = state.content,
                onValueChange = actions.setContent,
                label = { Text("Com'è andata oggi?") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                minLines = 10,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.photos.isNotEmpty()) {
                PhotoRow(state.photos, actions.removePhoto)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = takePicture) {
                    Text("Scatta foto")
                }
                OutlinedButton(
                    onClick = {
                        pickPhotos.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("Galleria")
                }
            }
            Button(
                onClick = {
                    actions.save { entryId ->
                        navController.navigate(SmartEmotionJournalRoute.Metadata(entryId))
                    }
                },
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salva")
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Vuoi scartare la nota?") },
            text = { Text("Quello che hai scritto non verrà salvato.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    navController.navigateUp()
                }) {
                    Text("Scarta")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Continua a scrivere")
                }
            }
        )
    }

}
