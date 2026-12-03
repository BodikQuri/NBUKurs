package ua.bodikquri.kurs.core.database.util

import androidx.room.TypeConverter
import java.time.LocalDate

/** Stores dates as epoch days, so SQL `MAX(date)` and `ORDER BY date` work as expected. */
internal class LocalDateConverter {
    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun fromEpochDay(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)
}
