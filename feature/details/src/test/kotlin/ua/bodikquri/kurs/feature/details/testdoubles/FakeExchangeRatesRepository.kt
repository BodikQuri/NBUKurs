package ua.bodikquri.kurs.feature.details.testdoubles

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.model.ExchangeRate
import java.time.LocalDate

/** In-memory cache of rates; history refreshes are recorded and scriptable. */
class FakeExchangeRatesRepository : ExchangeRatesRepository {

    private val cache = MutableStateFlow<List<ExchangeRate>>(emptyList())

    /** Rates a successful [refreshRateHistory] adds to the cache. */
    var historyAfterRefresh: List<ExchangeRate> = emptyList()

    /** If set, [refreshRateHistory] throws it. */
    var refreshError: Throwable? = null

    /** If set, [refreshRateHistory] suspends until it completes. */
    var refreshGate: CompletableDeferred<Unit>? = null

    /** Arguments of every [refreshRateHistory] call, in order. */
    val historyRequests = mutableListOf<Triple<String, LocalDate, LocalDate>>()

    fun setCachedRates(rates: List<ExchangeRate>) {
        cache.value = rates
    }

    override fun observeLatestRates(): Flow<List<ExchangeRate>> = cache.map { rates ->
        val latest = rates.maxOfOrNull { it.date } ?: return@map emptyList()
        rates.filter { it.date == latest }
    }

    override fun observeRates(date: LocalDate): Flow<List<ExchangeRate>> =
        cache.map { rates -> rates.filter { it.date == date } }

    override fun observeRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<ExchangeRate>> = cache.map { rates ->
        rates.filter { it.currencyCode == currencyCode && it.date in from..to }.sortedBy { it.date }
    }

    override suspend fun refresh(date: LocalDate?) = Unit

    override suspend fun refreshRateHistory(currencyCode: String, from: LocalDate, to: LocalDate) {
        historyRequests += Triple(currencyCode, from, to)
        refreshGate?.await()
        refreshError?.let { throw it }
        cache.update { it + historyAfterRefresh }
    }
}
