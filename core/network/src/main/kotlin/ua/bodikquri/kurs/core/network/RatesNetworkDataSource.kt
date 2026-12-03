package ua.bodikquri.kurs.core.network

import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.time.LocalDate

/** Access to the NBU exchange rates API. All calls throw on network or parsing errors. */
interface RatesNetworkDataSource {

    /** Rates of all currencies for [date], or for today when [date] is null. */
    suspend fun getRates(date: LocalDate? = null): List<NetworkExchangeRate>

    /**
     * Daily rates of one currency from [from] to [to] inclusive, oldest first.
     * One request for the whole range. Weekends are included with the last
     * working day's rate.
     */
    suspend fun getRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): List<NetworkExchangeRate>
}
