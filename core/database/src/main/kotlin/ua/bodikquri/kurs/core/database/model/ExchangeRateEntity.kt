package ua.bodikquri.kurs.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import java.time.LocalDate

/** One currency rate on one day. A day's rates are stored as one row per currency. */
@Entity(
    tableName = "exchange_rates",
    primaryKeys = ["currency_code", "date"],
)
data class ExchangeRateEntity(
    @ColumnInfo(name = "currency_code") val currencyCode: String,
    @ColumnInfo(name = "date") val date: LocalDate,
    @ColumnInfo(name = "numeric_code") val numericCode: Int,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "rate") val rate: Double,
)
