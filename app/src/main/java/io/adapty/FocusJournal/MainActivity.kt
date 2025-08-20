package io.adapty.focusjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import io.adapty.focusjournal.navigation.FocusJournalNavigation
import io.adapty.focusjournal.ui.theme.FocusJournalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val application = application as FocusJournalApplication
        
        enableEdgeToEdge()
        setContent {
            FocusJournalTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FocusJournalNavigation(
                        profileManager = application.profileManager,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}