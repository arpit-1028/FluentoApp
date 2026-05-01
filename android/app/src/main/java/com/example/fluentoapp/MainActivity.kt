package com.example.fluentoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.runtime.remember

import com.example.fluentoapp.ui.theme.FluentoAppTheme

// Screens
import com.example.fluentoapp.ui.screens.auth.LoginScreen
import com.example.fluentoapp.ui.screens.auth.RegisterScreen
import com.example.fluentoapp.ui.screens.welcome.WelcomeScreen
import com.example.fluentoapp.ui.screens.home.HomeScreen
import com.example.fluentoapp.ui.screens.quiz.LevelSelectionScreen
import com.example.fluentoapp.ui.screens.quiz.QuizScreen
import com.example.fluentoapp.ui.screens.pronunciation.PronunciationLevelScreen
import com.example.fluentoapp.ui.screens.pronunciation.PronunciationScreen
import com.example.fluentoapp.ui.screens.pronunciation.MicPermissionWrapper
import com.example.fluentoapp.ui.screens.splash.SplashScreen

// Data
import com.example.fluentoapp.data.local.TokenDataStore

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val LEVEL_SELECTION = "level_selection"
    const val QUIZ = "quiz/{level}"
    const val PRONUNCIATION_LEVEL = "pronunciation_level"
    const val PRONUNCIATION = "pronunciation/{level}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FluentoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    val navController = rememberNavController()
                    val tokenDataStore = remember { TokenDataStore(this) }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH
                    ) {

                        // 🔹 Splash
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                tokenDataStore = tokenDataStore,
                                onLoggedIn = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                },
                                onNotLoggedIn = {
                                    navController.navigate(Routes.WELCOME) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 🔹 Welcome
                        composable(Routes.WELCOME) {
                            WelcomeScreen(
                                onGetStarted = { navController.navigate(Routes.REGISTER) },
                                onAlreadyHaveAccount = { navController.navigate(Routes.LOGIN) }
                            )
                        }

                        // 🔹 Login
                        composable(Routes.LOGIN) {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate(Routes.REGISTER)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 🔹 Register
                        composable(Routes.REGISTER) {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = {
                                    navController.navigate(Routes.LOGIN)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 🔹 Home (single definition only)
                        composable(Routes.HOME) {
                            HomeScreen(
                                onStartQuiz          = { navController.navigate(Routes.LEVEL_SELECTION) },
                                onStartPronunciation = { navController.navigate(Routes.PRONUNCIATION_LEVEL) },
                                onLogout             = {
                                    // Logout pe Welcome screen pe bhejo, back stack clear karo
                                    navController.navigate(Routes.WELCOME) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 🔹 Quiz Level Selection
                        composable(Routes.LEVEL_SELECTION) {
                            LevelSelectionScreen(
                                onLevelSelected = { level ->
                                    navController.navigate("quiz/$level")
                                }
                            )
                        }

                        // 🔹 Quiz Screen
                        composable(
                            route = Routes.QUIZ,
                            arguments = listOf(
                                navArgument("level") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val level =
                                backStackEntry.arguments?.getString("level") ?: "easy"

                            QuizScreen(
                                level = level,
                                onBack = { navController.popBackStack() },
                                onFinish = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.LEVEL_SELECTION) {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        // 🔹 Pronunciation Level
                        composable(Routes.PRONUNCIATION_LEVEL) {
                            PronunciationLevelScreen(
                                onLevelSelected = { level ->
                                    navController.navigate("pronunciation/$level")
                                }
                            )
                        }

                        // 🔹 Pronunciation Screen
                        composable(
                            route = Routes.PRONUNCIATION,
                            arguments = listOf(
                                navArgument("level") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val level =
                                backStackEntry.arguments?.getString("level") ?: "easy"

                            MicPermissionWrapper {
                                PronunciationScreen(
                                    level = level,
                                    onBack = { navController.popBackStack() },
                                    onFinish = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.PRONUNCIATION_LEVEL) {
                                                inclusive = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}