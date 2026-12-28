package com.example.smartemotionjournal.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.smartemotionjournal.ui.screens.archive.ArchiveScreen
import com.example.smartemotionjournal.ui.screens.editor.EditorScreen
import com.example.smartemotionjournal.ui.screens.editor.EditorViewModel
import com.example.smartemotionjournal.ui.screens.home.HomeScreen
import com.example.smartemotionjournal.ui.screens.metadata.MetadataScreen
import com.example.smartemotionjournal.ui.screens.metadata.MetadataViewModel
import com.example.smartemotionjournal.ui.screens.report.ReportScreen
import com.example.smartemotionjournal.ui.screens.settings.SettingsScreen
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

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
fun SmartEmotionJournalNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SmartEmotionJournalRoute.Home,
        modifier = modifier
    ) {
        composable<SmartEmotionJournalRoute.Lock> { }
        composable<SmartEmotionJournalRoute.Home> {
            HomeScreen(navController)
        }
        composable<SmartEmotionJournalRoute.Archive> {
            ArchiveScreen(navController)
        }
        composable<SmartEmotionJournalRoute.Editor> {
            val editorVm = koinViewModel<EditorViewModel>()
            val state by editorVm.state.collectAsStateWithLifecycle()
            EditorScreen(state, editorVm.actions, navController)
        }
        composable<SmartEmotionJournalRoute.Metadata> { backStackEntry ->
            val route = backStackEntry.toRoute<SmartEmotionJournalRoute.Metadata>()
            val metadataVm = koinViewModel<MetadataViewModel> { parametersOf(route.entryId) }
            val state by metadataVm.state.collectAsStateWithLifecycle()
            MetadataScreen(state, metadataVm.actions, navController)
        }
        composable<SmartEmotionJournalRoute.DiaryDetails> { }
        composable<SmartEmotionJournalRoute.Report> {
            ReportScreen(navController)
        }
        composable<SmartEmotionJournalRoute.Settings> {
            SettingsScreen(navController)
        }
        composable<SmartEmotionJournalRoute.Profile> { }
        composable<SmartEmotionJournalRoute.Questions> { }
        composable<SmartEmotionJournalRoute.MasterData> { }
    }
}
