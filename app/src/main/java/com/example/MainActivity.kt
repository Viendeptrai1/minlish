package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.model.Deck
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

sealed class Screen {
    object Dashboard : Screen()
    data class DeckDetails(val deck: Deck) : Screen()
    data class Learning(val deck: Deck) : Screen()
    data class WordAddEdit(val deck: Deck) : Screen()
    object Settings : Screen()
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsState()
                
                // Stack of screens to support Back Button natively!
                var screenStack by remember { mutableStateOf(listOf<Screen>(Screen.Dashboard)) }
                val currentScreen = screenStack.lastOrNull() ?: Screen.Dashboard

                fun navigateTo(screen: Screen) {
                    screenStack = screenStack + screen
                }

                fun navigateBack() {
                    if (screenStack.size > 1) {
                        screenStack = screenStack.dropLast(1)
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding)
                    
                    if (!isOnboardingCompleted) {
                        OnboardingScreen(
                            viewModel = viewModel,
                            onComplete = {
                                // Forces transition to Dashboard
                            },
                            modifier = screenModifier
                        )
                    } else {
                        // Sliding transition router
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                slideInHorizontally(
                                    initialOffsetX = { fullWidth -> fullWidth },
                                    animationSpec = tween(durationMillis = 350)
                                ) + fadeIn(tween(350)) togetherWith slideOutHorizontally(
                                    targetOffsetX = { fullWidth -> -fullWidth },
                                    animationSpec = tween(durationMillis = 350)
                                ) + fadeOut(tween(350))
                            },
                            label = "Main App screen transitions"
                        ) { target ->
                            when (target) {
                                is Screen.Dashboard -> {
                                    DashboardScreen(
                                        viewModel = viewModel,
                                        onNavigateToDeckDetails = { deck -> navigateTo(Screen.DeckDetails(deck)) },
                                        onNavigateToStudy = { deck ->
                                            viewModel.startStudySession(deck, srsOnly = false)
                                            navigateTo(Screen.Learning(deck))
                                        },
                                        onNavigateToSettings = { navigateTo(Screen.Settings) },
                                        modifier = screenModifier
                                    )
                                }
                                is Screen.DeckDetails -> {
                                    DeckDetailsScreen(
                                        viewModel = viewModel,
                                        deck = target.deck,
                                        onNavigateBack = { navigateBack() },
                                        onNavigateToAddWord = { deck -> navigateTo(Screen.WordAddEdit(deck)) },
                                        onNavigateToStudy = { deck ->
                                            viewModel.startStudySession(deck, srsOnly = true)
                                            navigateTo(Screen.Learning(deck))
                                        },
                                        modifier = screenModifier
                                    )
                                }
                                is Screen.Learning -> {
                                    LearningScreen(
                                        viewModel = viewModel,
                                        deck = target.deck,
                                        onNavigateBack = { navigateBack() },
                                        modifier = screenModifier
                                    )
                                }
                                is Screen.WordAddEdit -> {
                                    WordAddEditScreen(
                                        viewModel = viewModel,
                                        deck = target.deck,
                                        onNavigateBack = { navigateBack() },
                                        modifier = screenModifier
                                    )
                                }
                                is Screen.Settings -> {
                                    SettingsScreen(
                                        viewModel = viewModel,
                                        onNavigateBack = { navigateBack() },
                                        modifier = screenModifier
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

