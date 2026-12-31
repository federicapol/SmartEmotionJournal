package com.example.smartemotionjournal.ui.screens.metadata

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.smartemotionjournal.ui.SmartEmotionJournalRoute
import com.example.smartemotionjournal.ui.composables.AppBar
import com.example.smartemotionjournal.ui.composables.ChipPicker
import com.example.smartemotionjournal.ui.composables.LocationPicker
import com.example.smartemotionjournal.ui.composables.MoodPicker
import com.example.smartemotionjournal.ui.composables.RatingBar

@Composable
fun MetadataScreen(
    state: MetadataState, actions: MetadataActions, navController: NavHostController
) {
    Scaffold(topBar = { AppBar("Dettagli diario", navController) }) { contentPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Text("Umore", style = MaterialTheme.typography.titleMedium)
            MoodPicker(state.mood, actions.setMood)

            Text(
                "Voto della giornata: ${state.dayRating ?: "-"}/10",
                style = MaterialTheme.typography.titleMedium
            )
            RatingBar(state.dayRating, actions.setDayRating)

            Text("Tag", style = MaterialTheme.typography.titleMedium)
            ChipPicker(
                selected = state.tags,
                available = state.availableTags,
                addLabel = "+ Tag",
                fieldLabel = "Cerca o crea un tag",
                onAdd = actions.addTag,
                onRemove = actions.removeTag
            )

            Text("Persone", style = MaterialTheme.typography.titleMedium)
            ChipPicker(
                selected = state.people,
                available = state.availablePeople,
                addLabel = "+ Persona",
                fieldLabel = "Cerca o aggiungi una persona",
                onAdd = actions.addPerson,
                onRemove = actions.removePerson
            )

            Text("Luogo", style = MaterialTheme.typography.titleMedium)
            LocationPicker(
                name = state.locationName,
                coordinates = state.coordinates,
                isDetecting = state.isDetecting,
                hasFailed = state.locationFailed,
                onDetect = actions.detectLocation
            )

            Button(
                onClick = {
                    actions.save { entryId ->
                        // back go to home not to the editor
                        navController.navigate(SmartEmotionJournalRoute.DiaryDetails(entryId)) {
                            popUpTo<SmartEmotionJournalRoute.Home>()
                        }
                    }
                }, enabled = state.canSave, modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salva")
            }
        }
    }
}
