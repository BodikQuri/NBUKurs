package ua.bodikquri.kurs.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ua.bodikquri.kurs.core.database.model.ExchangeRateEntity
import java.time.LocalDate

@Dao
interface ExchangeRateDao {

    /** Rates for the most recent date in the cache; empty list if the cache is empty. */
    @Query(
        """
        SELECT * FROM exchange_rates
        WHERE date = (SELECT MAX(date) FROM exchange_rates)
        ORDER BY currency_code
        """,
    )
    fun observeLatestRates(): Flow<List<ExchangeRateEntity>>

    @Query("SELECT * FROM exchange_rates WHERE date = :date ORDER BY currency_code")
    fun observeRates(date: LocalDate): Flow<List<ExchangeRateEntity>>

    /** Rates of one currency from [from] to [to] inclusive, oldest first. */
    @Query(
        """
        SELECT * FROM exchange_rates
        WHERE currency_code = :currencyCode AND date BETWEEN :from AND :to
        ORDER BY date
        """,
    )
    fun observeRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<ExchangeRateEntity>>

    /** Inserts new rows and replaces existing ones with the same currency and date. */
    @Upsert
    suspend fun upsertRates(rates: List<ExchangeRateEntity>)
}
