package com.example.smartemotionjournal

import androidx.room.Room
import com.example.smartemotionjournal.data.database.SmartEmotionJournalDatabase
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
}
