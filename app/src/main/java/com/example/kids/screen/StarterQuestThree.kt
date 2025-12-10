package com.example.kids.screen



import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.Canvas
import com.example.codeedu.data.ProgressFileLogger

/**
 * StarterQuestThree - Final challenge for Level 1.
 * Longer command chain and larger travel distance to reach the goal.
 */
@Composable
fun StarterQuestThree(
    level: Int,
    childUsername: String,
    logger: ProgressFileLogger,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {

    val scope = rememberCoroutineScope()

    // Six-step command sequence
    val commands = remember { mutableStateListOf<Command?>(null, null, null, null, null, null) }

    var playerPos by remember { mutableStateOf(Offset(20f, 25f)) }
    val animatedPos by animateOffsetAsState(targetValue = playerPos, label = "")

    val goalPos = Offset(275f, 495f)

    val reachedGoal =
        animatedPos.x in goalPos.x - 50..goalPos.x + 50 &&
                animatedPos.y in goalPos.y - 50..goalPos.y + 50

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFECFFFD))
            .padding(6.dp)
    ) {

        Text(
            "Build Your Movement Plan (Drag Commands)",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CommandSource(Command.UP, Icons.Default.ArrowUpward)
            CommandSource(Command.DOWN, Icons.Default.ArrowDownward)
            CommandSource(Command.RIGHT, Icons.Default.ArrowForward)
            CommandSource(Command.LEFT, Icons.Default.ArrowBack)
        }

        Divider()

        Text(
            "Command Slots – Quest 3",
            style = MaterialTheme.typography.titleMedium
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            maxItemsInEachRow = 6
        ) {
            commands.forEachIndexed { index, cmd ->
                Box(modifier = Modifier.padding(2.dp)) {
                    CommandTarget(
                        command = cmd,
                        onDrop = { drop -> commands[index] = drop }
                    )
                }
            }
        }

        Divider()

        // Game Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {

                val grid = 325f
                val stroke = 10f
                val lightGrid = Color.LightGray

                var x = 0f
                while (x < size.width) {
                    drawLine(lightGrid, Offset(x, 0f), Offset(x, size.height), stroke)
                    x += grid
                }

                var y = 0f
                while (y < size.height) {
                    drawLine(lightGrid, Offset(0f, y), Offset(size.width, y), stroke)
                    y += grid
                }
            }

            // Goal tile
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .offset(goalPos.x.dp, goalPos.y.dp)
                    .background(Color.Green)
            )

            // Player tile
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .offset(animatedPos.x.dp, animatedPos.y.dp)
                    .background(Color.Red)
            )
        }

        if (reachedGoal) {
            Text(
                "Fantastic job! You made it to the goal!",
                color = Color(0xFF2E7D32),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            // RUN PATH
            Button(onClick = {
                scope.launch {
                    var pos = Offset(20f, 25f)
                    playerPos = pos
                    delay(150)

                    for (cmd in commands) {
                        pos = when (cmd) {
                            Command.UP -> pos.copy(y = pos.y - 125f)
                            Command.DOWN -> pos.copy(y = pos.y + 125f)
                            Command.RIGHT -> pos.copy(x = pos.x + 125f)
                            Command.LEFT -> pos.copy(x = pos.x - 125f)
                            null -> pos
                        }
                        playerPos = pos
                        delay(550)
                    }

                    if (
                        pos.x in goalPos.x - 10..goalPos.x + 10 &&
                        pos.y in goalPos.y - 10..goalPos.y + 10
                    ) {
                        logger.log(childUsername, "Completed Starter Quest 3 for Level $level")
                        delay(450)
                        onSuccess()
                    }
                }
            }) {
                Text("Run Path")
            }

            // RESET BUTTON
            Button(onClick = {
                commands.fill(null)
                playerPos = Offset(20f, 25f)
            }) {
                Text("Clear Slots")
            }

            // BACK BUTTON
            Button(onClick = onBack) {
                Text("Back")
            }
        }
    }
}
