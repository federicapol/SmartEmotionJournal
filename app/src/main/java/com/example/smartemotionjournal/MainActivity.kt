package com.example.smartemotionjournal

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartemotionjournal.ui.SmartEmotionJournalNavGraph
import com.example.smartemotionjournal.ui.composables.BottomBar
import com.example.smartemotionjournal.ui.composables.showsBottomBar
import com.example.smartemotionjournal.ui.theme.SmartEmotionJournalTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartEmotionJournalTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()

                Scaffold(
                    bottomBar = {
                        if (backStackEntry?.destination.showsBottomBar()) {
                            BottomBar(navController)
                        }
                    },
                    contentWindowInsets = WindowInsets(0)
                ) { innerPadding ->
                    SmartEmotionJournalNavGraph(
                        navController,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}
