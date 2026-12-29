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
fun ChipPicker(
    selected: List<String>,
    // Most used first
    available: List<String>,
    addLabel: String,
    fieldLabel: String,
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
            selected.forEach { name ->
                InputChip(
                    selected = true,
                    onClick = { onRemove(name) },
                    label = { Text(name) },
                    trailingIcon = { Icon(Icons.Filled.Close, "Rimuovi $name") }
                )
            }
            AssistChip(
                onClick = { isAdding = !isAdding },
                label = { Text(if (isAdding) "Chiudi" else addLabel) }
            )
        }

        if (isAdding) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(fieldLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add(text) }),
                modifier = Modifier.fillMaxWidth()
            )

            val query = text.trim()
            val suggestions = available
                .filter { it !in selected && it.contains(query, ignoreCase = true) }
                .take(MAX_SUGGESTIONS)
            val isNew = query.isNotEmpty() &&
                (available + selected).none { it.equals(query, ignoreCase = true) }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEach { name ->
                    SuggestionChip(onClick = { add(name) }, label = { Text(name) })
                }
                if (isNew) {
                    AssistChip(onClick = { add(query) }, label = { Text("Crea \"$query\"") })
                }
            }
        }
    }
}
