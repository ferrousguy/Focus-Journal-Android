package io.adapty.focusjournal

import android.app.Application
import androidx.room.Room
import io.adapty.focusjournal.data.database.FocusJournalDatabase
import io.adapty.focusjournal.data.repository.JournalRepository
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

    }
}