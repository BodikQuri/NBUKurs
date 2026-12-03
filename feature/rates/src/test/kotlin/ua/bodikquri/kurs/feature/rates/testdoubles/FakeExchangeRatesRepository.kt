package ua.bodikquri.kurs.feature.rates.testdoubles

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.model.ExchangeRate
import java.time.LocalDate

/** Holds the "latest" rates in memory; [refresh] behavior is scriptable per test. */
class FakeExchangeRatesRepository : ExchangeRatesRepository {

    private val latest = MutableStateFlow<List<ExchangeRate>>(emptyList())

    /** Rates that a successful [refresh] puts into the cache; null keeps the cache as is. */
    var ratesAfterRefresh: List<ExchangeRate>? = null

    /** If set, [refresh] throws it. */
    var refreshError: Throwable? = null

    /** If set, [refresh] suspends until it completes, to observe the in-progress state. */
    var refreshGate: CompletableDeferred<Unit>? = null

    var refreshCount = 0
        private set

    fun setCachedRates(rates: List<ExchangeRate>) {
        latest.value = rates
    }

    override fun observeLatestRates(): Flow<List<ExchangeRate>> = latest

    override fun observeRates(date: LocalDate): Flow<List<ExchangeRate>> =
        latest.map { rates -> rates.filter { it.date == date } }

    override fun observeRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<ExchangeRate>> =
        latest.map { rates -> rates.filter { it.currencyCode == currencyCode && it.date in from..to } }

    override suspend fun refreshRateHistory(currencyCode: String, from: LocalDate, to: LocalDate) = Unit

    override suspend fun refresh(date: LocalDate?) {
        refreshCount++
        refreshGate?.await()
        refreshError?.let { throw it }
        ratesAfterRefresh?.let { latest.value = it }
    }
}
