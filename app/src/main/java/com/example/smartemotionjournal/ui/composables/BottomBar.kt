package com.example.smartemotionjournal.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.smartemotionjournal.ui.SmartEmotionJournalRoute

private data class BottomBarTab(
    val route: SmartEmotionJournalRoute,
    val label: String,
    val icon: ImageVector
)

private val leftTabs = listOf(
    BottomBarTab(SmartEmotionJournalRoute.Home, "Home", Icons.Outlined.Home),
    BottomBarTab(SmartEmotionJournalRoute.Archive, "Archivio", Icons.AutoMirrored.Outlined.MenuBook)
)

private val rightTabs = listOf(
    BottomBarTab(SmartEmotionJournalRoute.Report, "Report", Icons.Outlined.BarChart),
    BottomBarTab(SmartEmotionJournalRoute.Settings, "Impostazioni", Icons.Outlined.Settings)
)

// Screens where the bottom bar is hidden (S-40)
private val routesWithoutBottomBar = listOf(
    SmartEmotionJournalRoute.Lock::class,
    SmartEmotionJournalRoute.Editor::class,
    SmartEmotionJournalRoute.Metadata::class
)

fun NavDestination?.showsBottomBar(): Boolean =
    this != null && routesWithoutBottomBar.none { hasRoute(it) }

@Composable
fun BottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationBar {
        leftTabs.forEach { tab ->
            TabItem(tab, currentDestination, navController)
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            FilledIconButton(
                onClick = { navController.navigate(SmartEmotionJournalRoute.Editor()) },
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nuova nota")
            }
        }

        rightTabs.forEach { tab ->
            TabItem(tab, currentDestination, navController)
        }
    }
}

@Composable
private fun RowScope.TabItem(
    tab: BottomBarTab,
    currentDestination: NavDestination?,
    navController: NavHostController
) {
    NavigationBarItem(
        selected = currentDestination?.hasRoute(tab.route::class) == true,
        onClick = {
            navController.navigate(tab.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        },
        icon = { Icon(tab.icon, contentDescription = null) },
        label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    )
}
