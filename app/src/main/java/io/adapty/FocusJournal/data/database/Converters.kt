package io.adapty.focusjournal.data.database

import androidx.room.TypeConverter
import kotlinx.datetime.Instant

class Converters {
    @TypeConverter
    fun fromInstant(instant: Instant?): Long? {
        return instant?.toEpochMilliseconds()
    }

    @TypeConverter
    fun toInstant(epochMilliseconds: Long?): Instant? {
        return epochMilliseconds?.let { Instant.fromEpochMilliseconds(it) }
    }
}