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
    val tags: List<String> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val isSaving: Boolean = false
) {
    val canSave get() = entry != null && mood != null && dayRating != null && !isSaving
}

data class MetadataActions(
    val setMood: (Int) -> Unit,
    val setDayRating: (Int) -> Unit,
    val addTag: (String) -> Unit,
    val removeTag: (String) -> Unit,
    val save: (onSaved: (Long) -> Unit) -> Unit
)

class MetadataViewModel(entryId: Long, repository: DiaryRepository) : ViewModel() {
    private val _state = MutableStateFlow(MetadataState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val entry = repository.getEntry(entryId) ?: return@launch
            val dayRating = repository.getDayRating(entry.entryDate)
            val tags = repository.getEntryTags(entryId).map { it.name }
            _state.update {
                it.copy(
                    entry = entry,
                    mood = entry.moodRating,
                    dayRating = dayRating,
                    tags = tags
                )
            }
        }
        viewModelScope.launch {
            repository.getVisibleTags().collect { tags ->
                _state.update { it.copy(availableTags = tags.map { tag -> tag.name }) }
            }
        }
    }

    val actions = MetadataActions(
        { mood -> _state.update { it.copy(mood = mood) } },
        { rating -> _state.update { it.copy(dayRating = rating) } },
        { name ->
            val tag = name.trim()
            val isPresent = state.value.tags.any { it.equals(tag, ignoreCase = true) }
            if (tag.isNotEmpty() && !isPresent) {
                _state.update { it.copy(tags = it.tags + tag) }
            }
        },
        { name -> _state.update { it.copy(tags = it.tags - name) } },
        { onSaved ->
            val current = state.value
            if (current.canSave && current.entry != null && current.dayRating != null) {
                _state.update { it.copy(isSaving = true) }
                viewModelScope.launch {
                    repository.saveMetadata(
                        current.entry.copy(moodRating = current.mood),
                        current.dayRating,
                        current.tags
                    )
                    _state.update { it.copy(isSaving = false) }
                    onSaved(entryId)
                }
            }
        }
    )
}