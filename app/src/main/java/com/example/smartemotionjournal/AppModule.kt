package com.example.smartemotionjournal

import androidx.room.Room
import com.example.smartemotionjournal.data.LocationService
import com.example.smartemotionjournal.data.database.SmartEmotionJournalDatabase
import com.example.smartemotionjournal.data.repositories.DiaryRepository
import com.example.smartemotionjournal.ui.screens.editor.EditorViewModel
import com.example.smartemotionjournal.ui.screens.metadata.MetadataViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    // Data sources

    single {
        Room.databaseBuilder(
            get(),
            SmartEmotionJournalDatabase::class.java,
            "smart-emotion-journal"
        ).build()
    }

    single { get<SmartEmotionJournalDatabase>().diaryDAO() }

    single { LocationService(get()) }

    // Repositories

    single { DiaryRepository(get(), get()) }

    // ViewModels

    viewModel { EditorViewModel(get()) }
    viewModel { (entryId: Long) -> MetadataViewModel(entryId, get()) }

}
