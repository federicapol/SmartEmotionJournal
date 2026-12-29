package com.example.smartemotionjournal.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

private const val MAX_SUGGESTIONS = 10

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TagPicker(
    tags: List<String>,
    // Most used first
    availableTags: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    var isAdding by rememberSaveable { mutableStateOf(false) }
    var text by rememberSaveable { mutableStateOf("") }

    fun add(name: String) {
        onAdd(name)
        text = ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tags.forEach { tag ->
                InputChip(
                    selected = true,
                    onClick = { onRemove(tag) },
                    label = { Text(tag) },
                    trailingIcon = { Icon(Icons.Filled.Close, "Rimuovi $tag") }
                )
            }
            AssistChip(
                onClick = { isAdding = !isAdding },
                label = { Text(if (isAdding) "Chiudi" else "+ Tag") }
            )
        }

        if (isAdding) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Cerca o crea un tag") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add(text) }),
                modifier = Modifier.fillMaxWidth()
            )

            val query = text.trim()
            val suggestions = availableTags
                .filter { it !in tags && it.contains(query, ignoreCase = true) }
                .take(MAX_SUGGESTIONS)
            val isNew = query.isNotEmpty() &&
                (availableTags + tags).none { it.equals(query, ignoreCase = true) }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEach { tag ->
                    SuggestionChip(onClick = { add(tag) }, label = { Text(tag) })
                }
                if (isNew) {
                    AssistChip(onClick = { add(query) }, label = { Text("Crea \"$query\"") })
                }
            }
        }
    }
}
