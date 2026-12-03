package ua.bodikquri.kurs.core.data.repository

import kotlinx.coroutines.flow.Flow
import ua.bodikquri.kurs.core.model.ExchangeRate
import java.time.LocalDate

/**
 * Exchange rates, offline-first: all reads come from the local cache, and
 * [refresh] is the only way new data gets in.
 */
interface ExchangeRatesRepository {

    /** Rates for the most recent cached date. Emits an empty list while the cache is empty. */
    fun observeLatestRates(): Flow<List<ExchangeRate>>

    /** Cached rates for [date]; empty if that date was never fetched. */
    fun observeRates(date: LocalDate): Flow<List<ExchangeRate>>

    /**
     * Fetches rates for [date] (today if null) and stores them in the cache.
     * Throws if the request fails; the cache stays untouched in that case.
     */
    suspend fun refresh(date: LocalDate? = null)
}
