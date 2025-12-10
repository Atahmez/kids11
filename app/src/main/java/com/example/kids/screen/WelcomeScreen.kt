package com.example.kids.screen



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * WelcomeScreen - First screen kids see when opening the app.
 * Updated branding: "Kidz"
 */
@Composable
fun WelcomeScreen(onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E1))   // Softer kid-friendly yellow
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App title
        Text(
            text = "Kidz 🎉",
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Fun tagline
        Text(
            text = "Learn • Play • Code",
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(60.dp))

        // LOGIN BUTTON
        Button(
            onClick = { onNavigate("login") },
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text("Login", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // REGISTER BUTTON
        Button(
            onClick = { onNavigate("register") },
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(56.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("Register", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
