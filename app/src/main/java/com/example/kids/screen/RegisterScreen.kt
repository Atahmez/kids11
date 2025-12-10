package com.example.kids.screen



import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codeedu.data.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * RegisterScreen - Kids & Parents create new accounts
 * Rewritten UI + text for uniqueness
 */
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { UserRepository(ctx) }

    var name by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var parentMode by remember { mutableStateOf(false) }
    var linkedParent by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Title
        Text(
            text = "Create Your Kidz Account",
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Username field
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Choose a Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Password field
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Create a Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Parent mode toggle
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = parentMode,
                onCheckedChange = { parentMode = it }
            )
            Text("Registering as a Parent")
        }

        // Child linking field
        if (!parentMode) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = linkedParent,
                onValueChange = { linkedParent = it },
                label = { Text("Parent Username (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "If your parent has an account, enter their username here.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Error or feedback
        if (feedback.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = feedback,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Register button
        Button(
            onClick = {
                val scope = rememberCoroutineScope()
                scope.launch(Dispatchers.Main) {

                    val result = if (parentMode) {
                        repo.registerParent(name, pass)
                    } else {
                        repo.registerChild(name, pass, linkedParent)
                    }

                    if (result.isSuccess) {
                        Toast.makeText(ctx, "Account created!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    } else {
                        feedback = result.exceptionOrNull()?.message ?: "Something went wrong."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("Create Account", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}
