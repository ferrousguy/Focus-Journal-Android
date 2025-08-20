package io.adapty.focusjournal.data.database

import androidx.room.*
import io.adapty.focusjournal.data.dao.JournalEntryDao
import io.adapty.focusjournal.data.model.JournalEntry

@Database(
    entities = [JournalEntry::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FocusJournalDatabase : RoomDatabase() {
    abstract fun journalEntryDao(): JournalEntryDao
}