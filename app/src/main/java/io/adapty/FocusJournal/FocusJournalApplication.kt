package io.adapty.focusjournal

import android.app.Application
import androidx.room.Room
import com.adapty.Adapty
import com.adapty.ui.AdaptyUI
import io.adapty.focusjournal.data.database.FocusJournalDatabase
import io.adapty.focusjournal.data.repository.JournalRepository
import io.adapty.focusjournal.utils.AppConstants
import io.adapty.focusjournal.viewmodel.ProfileManager

class FocusJournalApplication : Application() {

    // Database
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            FocusJournalDatabase::class.java,
            "focus_journal_database"
        ).build()
    }

    // Repository
    private val journalRepository by lazy {
        JournalRepository(database.journalEntryDao())
    }

    // ProfileManager
    val profileManager by lazy {
        ProfileManager(journalRepository)
    }

    override fun onCreate() {
        super.onCreate()

        // Initialize Adapty SDK
        Adapty.activate(this, AppConstants.Adapty.API_KEY)
        
        // Initialize Adapty UI (if using AdaptyUI)
        // AdaptyUI.activate(this) // Will be enabled when paywall is configured
    }
}