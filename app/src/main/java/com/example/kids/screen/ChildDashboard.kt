package com.example.kids.screen



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Child Dashboard - Choose a level and game to play.
 * Rewritten for fresh layout + unique text.
 */
@Composable
fun ChildDashboardScreen(
    childUsername: String,
    onGameSelect: (Int, Int) -> Unit,
    onLogout: () -> Unit
) {
    val levels = listOf(1, 2)
    val games = listOf(1, 2, 3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {

        Text(
            text = "Hello, $childUsername! 👋",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Pick a level and start your adventure!",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(levels) { _, level ->

                // Level Title
                Text(
                    text = "LEVEL $level",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                )

                // Games for this level
                games.forEach { game ->
                    Button(
                        onClick = { onGameSelect(level, game) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text("Play Game $game")
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Log Out")
                }
            }
        }
    }
}
