package com.example.smartemotionjournal.ui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.smartemotionjournal.ui.composables.AppBar

@Composable
fun SettingsScreen(navController: NavHostController) {
    Scaffold(
        topBar = { AppBar("Impostazioni", navController, showBackButton = false) }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Impostazioni")
        }
    }
}
