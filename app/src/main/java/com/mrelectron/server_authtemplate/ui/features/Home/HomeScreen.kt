package com.mrelectron.server_authtemplate.ui.features.Home


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(userEmail: String?) { // Added userEmail parameter
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to the Home Screen!",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (userEmail != null) {
            Text(
                text = "Logged in as: $userEmail",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            Text(
                text = "Welcome, Guest!", // Or handle the case where email is not available
                style = MaterialTheme.typography.bodyLarge
            )
        }
        // Add other Home Screen content here
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(userEmail = "user@example.com")
}

@Preview(showBackground = true)
@Composable
fun HomeScreenGuestPreview() {
    HomeScreen(userEmail = null)
}
