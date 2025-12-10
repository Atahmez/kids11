package com.example.kids.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.codeedu.data.ProgressFileLogger
import com.example.codeedu.data.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Parent Dashboard - View children's accounts & progress
 * Rewritten for unique layout + different text
 */
@Composable
fun ParentDashboardScreen(
    parentUsername: String,
    onChildClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { UserRepository(ctx) }
    val logger = remember { ProgressFileLogger(ctx) }

    var childList by remember { mutableStateOf(emptyList<com.example.codeedu.data.User>()) }
    var childProgress by remember { mutableStateOf(mapOf<String, String>()) }

    // Load child accounts + progress logs
    LaunchedEffect(parentUsername) {
        val scope = this
        scope.launch(Dispatchers.IO) {

            val loadedChildren = repo.getChildrenForParent(parentUsername)
            val progressData = mutableMapOf<String, String>()

            loadedChildren.forEach { child ->
                val logs = logger.readAll()
                    .lines()
                    .filter { it.contains(child.username) }
                    .joinToString("\n")
                progressData[child.username] =
                    if (logs.isBlank()) "No activity recorded yet." else logs
            }

            launch(Dispatchers.Main) {
                childList = loadedChildren
                childProgress = progressData
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Text(
            text = "Welcome, Parent!",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Here you can check your children's learning progress.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Show list of linked children
        if (childList.isEmpty()) {
            Text(
                text = "You don’t have any connected child accounts yet.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(childList) { child ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChildClick(child.username) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(
                                text = "Child: ${child.username}",
                                style = MaterialTheme.typography.titleMedium
