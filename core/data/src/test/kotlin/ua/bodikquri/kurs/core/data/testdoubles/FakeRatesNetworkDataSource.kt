package ua.bodikquri.kurs.core.data.testdoubles

import ua.bodikquri.kurs.core.network.RatesNetworkDataSource
import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.time.LocalDate

class FakeRatesNetworkDataSource : RatesNetworkDataSource {

    /** What the next [getRates] call returns. */
    var response: List<NetworkExchangeRate> = emptyList()

    /** If set, [getRates] throws it instead of returning [response]. */
    var error: Throwable? = null

    /** Dates passed to [getRates], in call order. */
    val requestedDates = mutableListOf<LocalDate?>()

    override suspend fun getRates(date: LocalDate?): List<NetworkExchangeRate> {
        requestedDates += date
        error?.let { throw it }
        return response
    }
}
