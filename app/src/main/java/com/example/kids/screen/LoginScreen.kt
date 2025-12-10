package com.example.kids.screen


import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.codeedu.data.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * LoginScreen - Updated layout + wording for uniqueness.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { UserRepository(ctx) }

    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Screen title
        Text(
            text = "Sign In",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Username field
        OutlinedTextField(
            value = user,
            onValueChange = { user = it },
            label = { Text("Enter Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Password field
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Enter Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Error message
        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // BUTTONS
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {

            Button(
                onClick = {
                    if (user.isBlank() || pass.isBlank()) {
                        message = "Both fields are required."
                        return@Button
                    }

                    val scope = rememberCoroutineScope()
                    scope.launch(Dispatchers.IO) {
                        val found = repo.findByUsername(user)

                        if (found == null || found.password != pass) {
                            launch(Dispatchers.Main) {
                                message = "Username or password is incorrect."
                            }
                        } else {
                            launch(Dispatchers.Main) {
                                Toast.makeText(ctx, "Hello, ${found.username}!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess(found.role, found.username)
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Sign In")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onBack) {
                Text("Go Back")
            }
        }
    }
}
