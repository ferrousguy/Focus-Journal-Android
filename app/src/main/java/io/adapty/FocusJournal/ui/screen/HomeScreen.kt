package io.adapty.focusjournal.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.adapty.focusjournal.viewmodel.ProfileManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profileManager: ProfileManager,
    onNavigateToHistory: () -> Unit,
    onShowPaywall: () -> Unit
) {
    val isPremium by profileManager.isPremium.collectAsStateWithLifecycle()
    val isLoading by profileManager.isLoading.collectAsStateWithLifecycle()

    var journalText by remember { mutableStateOf("") }
    var showUpgradeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Title
        Text(
            text = "Focus Journal",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Journal Entry Input
        OutlinedTextField(
            value = journalText,
            onValueChange = { journalText = it },
            label = { Text("How was your focus today?") },
            placeholder = { Text("Write about your focus, thoughts, and mood...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            maxLines = 10
        )

        // Save Button
        Button(
            onClick = {
                profileManager.addEntry(journalText)
                journalText = ""
            },
            enabled = journalText.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Entry")
        }

        Spacer(modifier = Modifier.height(32.dp))

        // History Button with Premium Gate
        Button(
            onClick = {
                if (isPremium) {
                    onNavigateToHistory()
                } else {
                    showUpgradeDialog = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = if (isPremium) {
                ButtonDefaults.buttonColors()
            } else {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            }
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = if (isPremium) "View History" else "View History (Premium)"
            )
        }

        // Premium Status Indicator
        if (!isPremium) {
            Text(
                text = "Upgrade to Premium to view your journal history",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    // Show upgrade dialog when needed
    if (showUpgradeDialog) {
        UpgradeDialog(
            profileManager = profileManager,
            onDismiss = { showUpgradeDialog = false },
            onPurchaseSuccess = { 
                showUpgradeDialog = false
                onNavigateToHistory()
            }
        )
    }
}