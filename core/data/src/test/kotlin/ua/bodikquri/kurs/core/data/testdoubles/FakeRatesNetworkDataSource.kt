package ua.bodikquri.kurs.core.data.testdoubles

import ua.bodikquri.kurs.core.network.RatesNetworkDataSource
import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.time.LocalDate

class FakeRatesNetworkDataSource : RatesNetworkDataSource {

    /** What the next [getRates] call returns. */
    var response: List<NetworkExchangeRate> = emptyList()

    /** What the next [getRateHistory] call returns. */
    var historyResponse: List<NetworkExchangeRate> = emptyList()

    /** If set, every call throws it. */
    var error: Throwable? = null

    /** Dates passed to [getRates], in call order. */
    val requestedDates = mutableListOf<LocalDate?>()

    /** Arguments passed to [getRateHistory], in call order. */
    val requestedHistory = mutableListOf<Triple<String, LocalDate, LocalDate>>()

    override suspend fun getRates(date: LocalDate?): List<NetworkExchangeRate> {
        requestedDates += date
        error?.let { throw it }
        return response
    }

    override suspend fun getRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): List<NetworkExchangeRate> {
        requestedHistory += Triple(currencyCode, from, to)
        error?.let { throw it }
        return historyResponse
    }
}
