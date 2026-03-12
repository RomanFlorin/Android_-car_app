package com.example.exam26a

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.exam26a.ui.*
import com.example.exam26a.ui.theme.Exam26aTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val appContainer = (application as RentalApplication).container
        
        val mainViewModel: MainViewModel by viewModels {
            MainViewModel.Factory(appContainer.rentalRepository, appContainer.webSocketManager)
        }
        
        val analyticsViewModel: AnalyticsViewModel by viewModels {
            AnalyticsViewModel.Factory(appContainer.rentalRepository)
        }

        enableEdgeToEdge()
        setContent {
            Exam26aTheme {
                val navController = rememberNavController()
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        navController = navController,
                        mainViewModel = mainViewModel,
                        analyticsViewModel = analyticsViewModel
                    )
                }
            }
        }
    }
}