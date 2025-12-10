package com.example.codeedu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.codeedu.screens.*
import com.example.codeedu.ui.theme.CodeEduTheme
import com.example.kids.ui.theme.KidsTheme


/**
 * MainActivity - App Entry Point
 * Handles theme + launching the navigation system.
 * Sound features removed completely.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            KidsTheme    {   // CHANGED HERE
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}


/**
 * AppNavigation - Controls all screen switching.
 * Updated to match ALL renamed screens.
 */
@Composable
fun AppNavigation() {

    var currentScreen by remember { mutableStateOf("welcome") }
    var navData by remember { mutableStateOf("") }

    when (currentScreen) {

        // -------------------- WELCOME --------------------
        "welcome" -> WelcomeScreen(
            onNavigate = { next ->
                currentScreen = next
            }
        )

        // -------------------- REGISTER --------------------
        "register" -> RegisterScreen(
            onBack = { currentScreen = "welcome" },
            onSuccess = { currentScreen = "welcome" }
        )

        // -------------------- LOGIN --------------------
        "login" -> LoginScreen(
            onLoginSuccess = { role, username ->
                navData = username
                currentScreen =
                    if (role == "parent") "parent_dashboard"
                    else "child_dashboard"
            },
            onBack = { currentScreen = "welcome" }
        )

        // -------------------- PARENT DASHBOARD --------------------
        "parent_dashboard" -> ParentDashboard(
            parentUsername = navData,
            onLogout = { currentScreen = "welcome" },
            onChildClick = { childUser ->
                navData = childUser
                currentScreen = "child_dashboard"
            }
        )

        // -------------------- CHILD DASHBOARD --------------------
        "child_dashboard" -> ChildDashboard(
            childUsername = navData,
            onGameSelect = { level, game ->
                navData = "$navData|$level|$game"
                currentScreen = "level_screen"
            },
            onLogout = { currentScreen = "welcome" }
        )

        // -------------------- LEVEL SYSTEM ENTRY --------------------
        "level_screen" -> {
            val parts = navData.split("|")
            val username = parts.getOrNull(0) ?: ""
            val levelNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
            val startGameNum = parts.getOrNull(2)?.toIntOrNull() ?: 1

            LevelScreen(
                childUsername = username,
                levelNumber = levelNum,
                startGameNumber = startGameNum,
                onBack = {
                    navData = username
                    currentScreen = "child_dashboard"
                },
                onAllGamesComplete = {
                    navData = username
                    currentScreen = "child_dashboard"
                }
            )
        }
    }
}
