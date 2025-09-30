package com.example.metadeproteina

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.metadeproteina.ui.ChatScreen
import com.example.metadeproteina.ui.DailyReportScreen
import com.example.metadeproteina.ui.SettingsScreen
import com.example.metadeproteina.ui.viewModel.ChatViewModel

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: ChatViewModel by viewModels {
                object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return ChatViewModel(this@MainActivity) as T
                    }
                }
            }

            val isDarkMode by viewModel.isDarkMode.collectAsState()  // Observa mudanças de tema

            // Tema básico Material3 (sem custom theme — usa dark/light baseado no ViewModel)
            MaterialTheme(
                colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme(),  // Alterna cores globais
                content = {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        // NavHost para navegação entre telas
                        val navController = rememberNavController()
                        NavHost(
                            navController = navController,
                            startDestination = "chat"  // Tela inicial: Chat
                        ) {
                            composable("chat") {
                                ChatScreen(
                                    viewModel = viewModel,
                                    onSettingsClick = { navController.navigate("settings") }  // Vai para Settings
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    navController = navController
                                )
                            }
                            composable("reports") {
                                DailyReportScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}