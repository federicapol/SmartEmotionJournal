package com.example.smartemotionjournal.ui.screens.editor

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartemotionjournal.data.database.DiaryEntry
import com.example.smartemotionjournal.data.repositories.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EditorState(
    val title: String = "",
    val content: String = "",
    val entryDate: String = LocalDate.now().toString(),
    val photos: List<Uri> = emptyList(),
    val savedPhotos: List<Uri> = emptyList(),
    val savedEntry: DiaryEntry? = null,
    val isSaving: Boolean = false
) {
    val canSave get() = title.isNotBlank() && content.isNotBlank() && !isSaving

    val hasUnsavedChanges
        get() = title.trim() != savedEntry?.title.orEmpty() ||
                content.trim() != savedEntry?.content.orEmpty() ||
                (savedEntry != null && entryDate != savedEntry.entryDate) ||
                photos != savedPhotos

    fun toDiaryEntry() = savedEntry?.copy(
        entryDate = entryDate,
        title = title.trim(),
        content = content.trim()
    ) ?: DiaryEntry(
        entryDate = entryDate,
        createdAt = System.currentTimeMillis(),
        title = title.trim(),
        content = content.trim()
    )
}

data class EditorActions(
    val setTitle: (String) -> Unit,
    val setContent: (String) -> Unit,
    val setEntryDate: (String) -> Unit,
    val addPhotos: (List<Uri>) -> Unit,
    val removePhoto: (Uri) -> Unit,
    val save: (onSaved: (Long) -> Unit) -> Unit
)

class EditorViewModel(repository: DiaryRepository) : ViewModel() {
    private val _state = MutableStateFlow(EditorState())
    val state = _state.asStateFlow()

    val actions = EditorActions(
        { title -> _state.update { it.copy(title = title) } },
        { content -> _state.update { it.copy(content = content) } },
        { entryDate -> _state.update { it.copy(entryDate = entryDate) } },
        { uris -> _state.update { it.copy(photos = (it.photos + uris).distinct()) } },
        { uri -> _state.update { it.copy(photos = it.photos - uri) } },
        { onSaved ->
            if (state.value.canSave) {
                _state.update { it.copy(isSaving = true) }
                viewModelScope.launch {
                    val entry = state.value.toDiaryEntry()
                    val entryId = repository.saveEntry(entry)
                    val photos = repository.savePhotos(entryId, state.value.photos)
                    _state.update {
                        it.copy(
                            savedEntry = entry.copy(id = entryId),
                            photos = photos,
                            savedPhotos = photos,
                            isSaving = false
                        )
                    }
                    onSaved(entryId)
                }
            }
        }
    )
}
