package io.adapty.focusjournal.data.repository

import io.adapty.focusjournal.data.dao.JournalEntryDao
import io.adapty.focusjournal.data.model.JournalEntry
import kotlinx.coroutines.flow.Flow
class JournalRepository(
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