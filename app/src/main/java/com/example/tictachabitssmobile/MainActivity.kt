package com.example.tictachabitssmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tictachabitssmobile.ui.navigation.Screen
import com.example.tictachabitssmobile.ui.screens.HabitsScreen
import com.example.tictachabitssmobile.ui.screens.StatsScreen
import com.example.tictachabitssmobile.ui.screens.SettingsScreen
import com.example.tictachabitssmobile.ui.theme.TicTacHabitsMobileTheme
import com.example.tictachabitssmobile.viewmodel.HabitViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            TicTacHabitsMobileTheme {
                val systemUiController = rememberSystemUiController()

                SideEffect {
                    systemUiController.setSystemBarsColor(
                        color = Color.Transparent,
                        darkIcons = false
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HabitsApp()
                }
            }
        }
    }
}

@Composable
fun HabitsApp() {
    val navController = rememberNavController()
    val habitViewModel: HabitViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Habits.route
    ) {
        composable(Screen.Habits.route) {
            HabitsScreen(
                viewModel = habitViewModel,
                navController = navController
            )
        }

        composable(Screen.Stats.route) {
            StatsScreen(
                viewModel = habitViewModel,
                navController = navController
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = habitViewModel,
                navController = navController
            )
        }
    }
}