package com.swiftshare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.swiftshare.ui.screens.*
import com.swiftshare.ui.theme.SwiftShareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SwiftShareTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SwiftShareApp()
                }
            }
        }
    }
}

@Composable
fun SwiftShareApp() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onSendClick = { navController.navigate("fileSelection") },
                onReceiveClick = { navController.navigate("discovery") }
            )
        }
        
        composable("fileSelection") {
            FileSelectionScreen(
                onSendClick = { navController.navigate("discovery") },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable("discovery") {
            DiscoveryScreen(
                onDeviceSelected = { navController.navigate("transfer") },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable("transfer") {
            TransferProgressScreen(
                onPauseClick = { /* TODO */ },
                onCancelClick = { navController.popBackStack() }
            )
        }
        
        composable("history") {
            HistoryScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
