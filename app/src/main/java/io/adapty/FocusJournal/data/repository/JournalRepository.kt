package io.adapty.FocusJournal.data.repository

import io.adapty.FocusJournal.data.dao.JournalEntryDao
import io.adapty.FocusJournal.data.model.JournalEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepository @Inject constructor(
    private val journalEntryDao: JournalEntryDao
) {
    fun getAllEntries(): Flow<List<JournalEntry>> = journalEntryDao.getAllEntries()

    suspend fun addEntry(entry: JournalEntry) {
        journalEntryDao.insertEntry(entry)
    }

    suspend fun deleteEntry(entry: JournalEntry) {
        journalEntryDao.deleteEntry(entry)
    }

    suspend fun deleteAllEntries() {
        journalEntryDao.deleteAllEntries()
    }
}