package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.RoadWatchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: RoadWatchViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            is AppScreen.Splash -> SplashScreenView(viewModel)
                            is AppScreen.Onboarding1 -> OnboardingView(viewModel, step = 1)
                            is AppScreen.Onboarding2 -> OnboardingView(viewModel, step = 2)
                            is AppScreen.Onboarding3 -> OnboardingView(viewModel, step = 3)
                            is AppScreen.RoleSelection -> RoleSelectionView(viewModel)
                            is AppScreen.FormReport -> ReporterReportFormView(viewModel)
                            is AppScreen.MainDashboard -> MainDashboardView(viewModel)
                            else -> SplashScreenView(viewModel)
                        }
                    }
                }
            }
        }
    }
}
