package com.example.kids.screen



import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.platform.LocalContext
import com.example.codeedu.data.ProgressFileLogger

/**
 * ExplorerStageOne - Updated version of Level2Game1.
 * This stage introduces a larger command sequence and a new map layout.
 */
@Composable
fun ExplorerStageOne(
    level: Int,
    childUsername: String,
    logger: ProgressFileLogger,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    // Max commands allowed for this stage
    val commandSequence = remember { mutableStateListOf<Command?>(null, null, null, null, null, null, null) }

    var characterPos by remember { mutableStateOf(Offset(180f, 350f)) }
    val animatedPos by animateOffsetAsState(targetValue = characterPos, label = "")

    val targetPos = Offset(65f, 60f)

    val reachedGoal =
        (animatedPos.x in targetPos.x - 20f..targetPos.x + 20f) &&
                (animatedPos.y in targetPos.y - 120f..targetPos.y + 20f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EAF6))
            .padding(8.dp)
    ) {
        Text("Available Commands (Press & Hold to Drag)", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CommandSource(Command.UP, Icons.Default.ArrowUpward)
            CommandSource(Command.DOWN, Icons.Default.ArrowDownward)
            CommandSource(Command.RIGHT, Icons.Default.ArrowForward)
            CommandSource(Command.LEFT, Icons.Default.ArrowBack)
        }

        Divider()

        Text(
            "Your Command Path - Stage 1",
            style = MaterialTheme.typography.titleMedium
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            maxItemsInEachRow = 6
        ) {
            repeat(commandSequence.size) { index ->
                Box(modifier = Modifier.padding(2.dp)) {
                    CommandTarget(
                        command = commandSequence[index],
                        onDrop = { dropped -> commandSequence[index] = dropped }
                    )
                }
            }
        }

        Divider()

        // Map canvas
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f)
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

            // Goal
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .offset(targetPos.x.dp, targetPos.y.dp)
                    .background(Color.Green)
            )

            // Player
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .offset(animatedPos.x.dp, animatedPos.y.dp)
                    .background(Color.Red)
            )
        }

        if (reachedGoal) {
            Text(
                "You made it to the finish!",
                color = Color(0xFF2E7D32),
                style = MaterialTheme.typography.headlineMedium,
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
                    var current = Offset(180f, 350f)
                    characterPos = current
                    delay(200)

                    for (cmd in commandSequence) {
                        current = when (cmd) {
                            Command.UP -> current.copy(y = current.y - 55f)
                            Command.DOWN -> current.copy(y = current.y + 55f)
                            Command.RIGHT -> current.copy(x = current.x + 55f)
                            Command.LEFT -> current.copy(x = current.x - 55f)
                            null -> current
                        }

                        characterPos = current
                        delay(600)
                    }

                    if (
                        current.x in targetPos.x - 10f..targetPos.x + 10f &&
                        current.y in targetPos.y - 10f..targetPos.y + 10f
                    ) {
                        logger.log(childUsername, "Completed Stage 1 of Level $level")
                        delay(400)
                        onSuccess()
                    }
                }
            }) {
                Text("Run Path")
            }

            // RESET
            Button(onClick = {
                commandSequence.fill(null)
                characterPos = Offset(180f, 350f)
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
