package com.example.group19_tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

class PastGamesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PastGamesScreen(onBackButtonClick = { finish() }) // Call finish() to close the activity
        }
    }
}

@Composable
fun PastGamesScreen(onBackButtonClick: () -> Unit) {
    // Main container without a background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween // Space between elements
        ) {
            // Title with yellow background
            Box(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .background(color = Color.Yellow)
                    .padding(16.dp) // Padding inside the title box
            ) {
                Text(
                    text = "Past Games Screen",
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            // Spacer to push the button down
            Spacer(modifier = Modifier.weight(1f))

            // Centered Back Button at the bottom
            Button(
                onClick = onBackButtonClick,
                modifier = Modifier.align(Alignment.CenterHorizontally) // Center the button horizontally
            ) {
                Text("Back")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PastGamesScreenPreview() {
    PastGamesScreen(onBackButtonClick = {})
}

