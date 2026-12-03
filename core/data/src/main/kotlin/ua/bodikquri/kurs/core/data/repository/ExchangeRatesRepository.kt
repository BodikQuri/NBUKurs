package ua.bodikquri.kurs.core.data.repository

import kotlinx.coroutines.flow.Flow
import ua.bodikquri.kurs.core.model.ExchangeRate
import java.time.LocalDate

/**
 * Exchange rates, offline-first: all reads come from the local cache, and the
 * `refresh*` functions are the only way new data gets in.
 */
interface ExchangeRatesRepository {

    /** Rates for the most recent cached date. Emits an empty list while the cache is empty. */
    fun observeLatestRates(): Flow<List<ExchangeRate>>

    /** Cached rates for [date]; empty if that date was never fetched. */
    fun observeRates(date: LocalDate): Flow<List<ExchangeRate>>

    /** Cached daily rates of one currency from [from] to [to] inclusive, oldest first. */
    fun observeRateHistory(currencyCode: String, from: LocalDate, to: LocalDate): Flow<List<ExchangeRate>>

    /**
     * Fetches rates of all currencies for [date] (today if null) and stores them.
     * Throws if the request fails; the cache stays untouched in that case.
     */
    suspend fun refresh(date: LocalDate? = null)

    /**
     * Fetches one currency's rates from [from] to [to] in a single request and stores them.
     * Throws if the request fails; the cache stays untouched in that case.
     */
    suspend fun refreshRateHistory(currencyCode: String, from: LocalDate, to: LocalDate)
}
