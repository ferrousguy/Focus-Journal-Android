package io.adapty.FocusJournal.data.database

import androidx.room.*
import io.adapty.FocusJournal.data.dao.JournalEntryDao
import io.adapty.FocusJournal.data.model.JournalEntry

@Database(
    entities = [JournalEntry::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FocusJournalDatabase : RoomDatabase() {
    abstract fun journalEntryDao(): JournalEntryDao
}