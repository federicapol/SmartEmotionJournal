package com.example.smartemotionjournal

import androidx.room.Room
import com.example.smartemotionjournal.data.LocationService
import com.example.smartemotionjournal.data.database.SmartEmotionJournalDatabase
import com.example.smartemotionjournal.data.remote.OSMDataSource
import com.example.smartemotionjournal.data.repositories.DiaryRepository
import com.example.smartemotionjournal.ui.screens.editor.EditorViewModel
import com.example.smartemotionjournal.ui.screens.metadata.MetadataViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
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

    single {
        HttpClient {
            // Error responses (4xx, 5xx) throw an exception
            expectSuccess = true

            // Nominatim requires the name of the app
            defaultRequest {
                headers.append(HttpHeaders.UserAgent, "SmartEmotionJournal/1.0")
            }

            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }

    single { OSMDataSource(get()) }

    // Repositories

    single { DiaryRepository(get(), get()) }

    // ViewModels

    viewModel { EditorViewModel(get()) }
    viewModel { (entryId: Long) -> MetadataViewModel(entryId, get(), get(), get()) }

}
