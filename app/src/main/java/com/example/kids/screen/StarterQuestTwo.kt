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
 * StarterQuestTwo - Updated version of Level 1 Game 2.
 * Shorter command chain and a more direct goal challenge.
 */
@Composable
fun StarterQuestTwo(
    level: Int,
    childUsername: String,
    logger: ProgressFileLogger,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {

    val scope = rememberCoroutineScope()

    // Four-step command path for this stage
    val commands = remember { mutableStateListOf<Command?>(null, null, null, null) }

    var playerPos by remember { mutableStateOf(Offset(20f, 25f)) }
    val animatedPos by animateOffsetAsState(targetValue = playerPos, label = "")

    val goalPos = Offset(150f, 400f)

    val reachedGoal =
        animatedPos.x in goalPos.x - 10..goalPos.x + 10 &&
                animatedPos.y in goalPos.y - 10..goalPos.y + 10

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE6FFFA))
            .padding(12.dp)
    ) {

        Text(
            text = "Drag Your Movement Commands Below",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CommandSource(Command.UP, Icons.Default.ArrowUpward)
            CommandSource(Command.DOWN, Icons.Default.ArrowDownward)
            CommandSource(Command.RIGHT, Icons.Default.ArrowForward)
            CommandSource(Command.LEFT, Icons.Default.ArrowBack)
        }

        Divider()

        Text(
            text = "Your Command List - Quest 2",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            commands.forEachIndexed { i, cmd ->
                CommandTarget(
                    command = cmd,
                    onDrop = { newCmd -> commands[i] = newCmd }
                )
            }
        }

        Divider()

        // Game board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {

                val grid = 325f
                val lineWidth = 10f
                val lineColor = Color.LightGray

                var x = 0f
                while (x < size.width) {
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), lineWidth)
                    x += grid
                }

                var y = 0f
                while (y < size.height) {
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), lineWidth)
                    y += grid
                }
            }

            Box(
                modifier = Modifier
                    .size(75.dp)
                    .offset(goalPos.x.dp, goalPos.y.dp)
                    .background(Color.Green)
            )

            Box(
                modifier = Modifier
                    .size(75.dp)
                    .offset(animatedPos.x.dp, animatedPos.y.dp)
                    .background(Color.Red)
            )
        }

        if (reachedGoal) {
            Text(
                text = "You reached the finish point!",
                color = Color(0xFF1B5E20),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            // RUN BUTTON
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
                        logger.log(childUsername, "Completed Starter Quest 2 for Level $level")
                        delay(400)
                        onSuccess()
                    }
                }
            }) {
                Text("Start")
            }

            // RESET BUTTON
            Button(onClick = {
                commands.fill(null)
                playerPos = Offset(20f, 25f)
            }) {
                Text("Clear")
            }

            // BACK BUTTON
            Button(onClick = onBack) {
                Text("Back")
            }
        }
    }
}
