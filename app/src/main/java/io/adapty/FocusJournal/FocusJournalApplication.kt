package io.adapty.FocusJournal

import android.app.Application
import androidx.room.Room
import io.adapty.FocusJournal.data.database.FocusJournalDatabase
import io.adapty.FocusJournal.data.repository.JournalRepository
import io.adapty.FocusJournal.viewmodel.ProfileManager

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