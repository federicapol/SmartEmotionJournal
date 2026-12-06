package com.example.smartemotionjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.smartemotionjournal.ui.SmartEmotionJournalNavGraph
import com.example.smartemotionjournal.ui.theme.SmartEmotionJournalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartEmotionJournalTheme {
                val navController = rememberNavController()
                SmartEmotionJournalNavGraph(navController)
            }
        }
    }
}