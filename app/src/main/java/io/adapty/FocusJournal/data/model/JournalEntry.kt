package io.adapty.FocusJournal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import java.util.UUID

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val entry: String,
    val date: Instant
)