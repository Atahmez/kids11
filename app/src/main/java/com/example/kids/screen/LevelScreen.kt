package com.example.kids.screen



import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.codeedu.data.ProgressFileLogger

/**
 * LevelScreen - Directs the child to the correct game based on level and sequence.
 * Updated to use "Beginner" instead of "BeginnerGame",
 * and rewritten level labels & completion messages.
 */
@Composable
fun LevelScreen(
    childUsername: String,
    levelNumber: Int,
    onBack: () -> Unit,
    onAllGamesComplete: () -> Unit,
    startGameNumber: Int
) {
    var activeGame by remember { mutableStateOf(startGameNumber) }

    val context = LocalContext.current
    val logger = remember { ProgressFileLogger(context) }

    when (levelNumber) {

        // ----------------------------- LEVEL 1 -----------------------------
        1 -> {
            when (activeGame) {
                1 -> Beginner(
                    level = 1,
                    childUsername = childUsername,
                    logger = logger,
                    onSuccess = { activeGame = 2 },
                    onBack = onBack
                )

                2 -> StarterQuestTwo(
                    level = 1,
                    childUsername = childUsername,
                    logger = logger,
                    onSuccess = { activeGame = 3 },
                    onBack = { activeGame = 1 }
                )

                3 -> StarterQuestThree(
                    level = 1,
                    childUsername = childUsername,
                    logger = logger,
                    onSuccess = onAllGamesComplete,
                    onBack = { activeGame = 2 }
                )

                else -> Text("Awesome job! You’ve completed **Level 1**! 🎉")
            }
        }

        // ----------------------------- LEVEL 2 -----------------------------
        2 -> {
            when (activeGame) {
                1 -> ExplorerStageOne(
                    level = 2,
                    childUsername = childUsername,
                    logger = logger,
                    onSuccess = { activeGame = 2 },
                    onBack = onBack
                )

                2 -> ExplorerStageTwo(
                    level = 2,
                    childUsername = childUsername,
                    logger = logger,
                    onSuccess = { activeGame = 3 },
                    onBack = { activeGame = 1 }
                )

                3 -> ExplorerStageThree(
                    level = 2,
                    childUsername = childUsername,
                    logger = logger,
                    onSuccess = onAllGamesComplete,
                    onBack = { activeGame = 2 }
                )

                else -> Text("Great work! You’ve mastered **Level 2**! 🌟")
            }
        }

        // ----------------------------- LEVEL NOT AVAILABLE -----------------------------
        else -> {
            Text("Level $levelNumber is not available yet. Stay tuned for more adventures!")
        }
    }
}
