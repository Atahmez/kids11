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
 * ExplorerStageTwo - Updated replacement for Level2Game2.
 * Larger command chain and a slightly more difficult target position.
 */
@Composable
fun ExplorerStageTwo(
    level: Int,
    childUsername: String,
    logger: ProgressFileLogger,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    // Larger sequence capacity
    val commands = remember {
        mutableStateListOf<Command?>(null, null, null, null, null, null, null, null)
    }

    var playerPos by remember { mutableStateOf(Offset(180f, 350f)) }
    val animatedPos by animateOffsetAsState(targetValue = playerPos, label = "")

    val goalPos = Offset(65f, 10f)

    val reachedGoal =
        animatedPos.x in goalPos.x - 10f..goalPos.x + 10f &&
                animatedPos.y in goalPos.y - 10f..goalPos.y + 10f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE6F2FF))
            .padding(8.dp)
    ) {
        Text(
            "Drag Commands Below to Make Your Route",
            style = MaterialTheme.typography.titleMedium
        )

        // Commands row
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
            "Your Command  - Stage 2",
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

        // Canvas Map
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridSize = 150f
                val stroke = 10f
                val gridColor = Color.LightGray

                var x = 0f
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), stroke)
                    x += gridSize
                }

                var y = 0f
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), stroke)
                    y += gridSize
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

        if (reachedGoal) {
            Text(
                "Great job! You've reached the target!",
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
                        logger.log(childUsername, "Finished Explorer Stage 2 of Level $level")
                        delay(400)
                        onSuccess()
                    }
                }
            }) {
                Text("Execute")
            }

            // RESET BUTTON
            Button(onClick = {
                commands.fill(null)
                playerPos = Offset(180f, 350f)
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
