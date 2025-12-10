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
 * ExplorerStageThree - Final challenge of Level 2.
 * Smaller command limit and trickier target placement.
 */
@Composable
fun ExplorerStageThree(
    level: Int,
    childUsername: String,
    logger: ProgressFileLogger,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val commands = remember {
        mutableStateListOf<Command?>(null, null, null, null, null, null)
    }

    var playerPos by remember { mutableStateOf(Offset(180f, 350f)) }
    val animatedPos by animateOffsetAsState(targetValue = playerPos, label = "")

    val goalPos = Offset(235f, 60f)

    val goalReached =
        animatedPos.x in goalPos.x - 20f..goalPos.x + 20f &&
                animatedPos.y in goalPos.y - 20f..goalPos.y + 20f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .padding(8.dp)
    ) {
        Text(
            text = "Choose Commands (Hold & Drag)",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CommandSource(Command.UP, Icons.Default.ArrowUpward)
            CommandSource(Command.DOWN, Icons.Default.ArrowDownward)
            CommandSource(Command.RIGHT, Icons.Default.ArrowForward)
            CommandSource(Command.LEFT, Icons.Default.ArrowBack)
        }

        Divider()

        Text(
            "Your Command Path - Stage 3",
            style = MaterialTheme.typography.titleMedium
        )

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            maxItemsInEachRow = 6
        ) {
            repeat(commands.size) { index ->
                Box(modifier = Modifier.padding(2.dp)) {
                    CommandTarget(
                        command = commands[index],
                        onDrop = { cmd -> commands[index] = cmd }
                    )
                }
            }
        }

        Divider()

        // Map + movement display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val grid = 150f
                val stroke = 10f
                val gridColor = Color.LightGray

                var x = 0f
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), stroke)
                    x += grid
                }

                var y = 0f
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), stroke)
                    y += grid
                }
            }

            // Goal tile
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .offset(goalPos.x.dp, goalPos.y.dp)
                    .background(Color.Green)
            )

            // Player tile
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .offset(animatedPos.x.dp, animatedPos.y.dp)
                    .background(Color.Red)
            )
        }

        if (goalReached) {
            Text(
                "Amazing! You reached the goal!",
                color = Color(0xFF2E7D32),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            // RUN THE COMMANDS
            Button(onClick = {
                scope.launch {
                    var pos = Offset(180f, 350f)
                    playerPos = pos
                    delay(200)

                    for (cmd in commands) {
                        pos = when (cmd) {
                            Command.UP -> pos.copy(y = pos.y - 55f)
                            Command.DOWN -> pos.copy(y = pos.y + 55f)
                            Command.RIGHT -> pos.copy(x = pos.x + 55f)
                            Command.LEFT -> pos.copy(x = pos.x - 55f)
                            null -> pos
                        }

                        playerPos = pos
                        delay(600)
                    }

                    if (
                        pos.x in goalPos.x - 10f..goalPos.x + 10f &&
                        pos.y in goalPos.y - 10f..goalPos.y + 10f
                    ) {
                        logger.log(childUsername, "Completed Stage 3 of Level $level")
                        delay(400)
                        onSuccess()
                    }
                }
            }) {
                Text("Run Path")
            }

            // RESET INPUTS
            Button(onClick = {
                commands.fill(null)
                playerPos = Offset(180f, 350f)
            }) {
                Text("Clear")
            }

            // BACK
            Button(onClick = onBack) {
                Text("Back")
            }
        }
    }
}


