package ua.bodikquri.kurs.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ua.bodikquri.kurs.core.database.dao.ExchangeRateDao
import ua.bodikquri.kurs.core.database.model.ExchangeRateEntity
import ua.bodikquri.kurs.core.database.util.LocalDateConverter

@Database(
    entities = [ExchangeRateEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(LocalDateConverter::class)
internal abstract class KursDatabase : RoomDatabase() {
    abstract fun exchangeRateDao(): ExchangeRateDao
}
