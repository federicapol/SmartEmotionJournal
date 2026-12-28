package com.example.smartemotionjournal.ui.screens.metadata

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartemotionjournal.data.database.DiaryEntry
import com.example.smartemotionjournal.data.repositories.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MetadataState(
    val entry: DiaryEntry? = null,
    val mood: Int? = null,
    val dayRating: Int? = null,
    val isSaving: Boolean = false
) {
    val canSave get() = entry != null && mood != null && dayRating != null && !isSaving
}

data class MetadataActions(
    val setMood: (Int) -> Unit,
    val setDayRating: (Int) -> Unit,
    val save: (onSaved: (Long) -> Unit) -> Unit
)

class MetadataViewModel(entryId: Long, repository: DiaryRepository) : ViewModel() {
    private val _state = MutableStateFlow(MetadataState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val entry = repository.getEntry(entryId) ?: return@launch
            val dayRating = repository.getDayRating(entry.entryDate)
            _state.update {
                it.copy(entry = entry, mood = entry.moodRating, dayRating = dayRating)
            }
        }
    }

    val actions = MetadataActions(
        { mood -> _state.update { it.copy(mood = mood) } },
        { rating -> _state.update { it.copy(dayRating = rating) } },
        { onSaved ->
            val current = state.value
            if (current.canSave && current.entry != null && current.dayRating != null) {
                _state.update { it.copy(isSaving = true) }
                viewModelScope.launch {
                    repository.saveMetadata(
                        current.entry.copy(moodRating = current.mood),
                        current.dayRating
                    )
                    _state.update { it.copy(isSaving = false) }
                    onSaved(entryId)
                }
            }
        }
    )
}