package com.example.smartemotionjournal.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

sealed interface SmartEmotionJournalRoute {
    @Serializable data object Lock : SmartEmotionJournalRoute
    @Serializable data object Home : SmartEmotionJournalRoute
    @Serializable data object Archive : SmartEmotionJournalRoute
    @Serializable data class Editor(val entryId: Long? = null) : SmartEmotionJournalRoute
    @Serializable data class Metadata(val entryId: Long) : SmartEmotionJournalRoute
    @Serializable data class DiaryDetails(val entryId: Long) : SmartEmotionJournalRoute
    @Serializable data object Report : SmartEmotionJournalRoute
    @Serializable data object Settings : SmartEmotionJournalRoute
    @Serializable data object Profile : SmartEmotionJournalRoute
    @Serializable data object Questions : SmartEmotionJournalRoute
    @Serializable data object MasterData : SmartEmotionJournalRoute
}

@Composable
fun SmartEmotionJournalNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = SmartEmotionJournalRoute.Home
    ) {
        composable<SmartEmotionJournalRoute.Lock> { }
        composable<SmartEmotionJournalRoute.Home> { }
        composable<SmartEmotionJournalRoute.Archive> { }
        composable<SmartEmotionJournalRoute.Editor> { }
        composable<SmartEmotionJournalRoute.Metadata> { }
        composable<SmartEmotionJournalRoute.DiaryDetails> { }
        composable<SmartEmotionJournalRoute.Report> { }
        composable<SmartEmotionJournalRoute.Settings> { }
        composable<SmartEmotionJournalRoute.Profile> { }
        composable<SmartEmotionJournalRoute.Questions> { }
        composable<SmartEmotionJournalRoute.MasterData> { }
    }
}
