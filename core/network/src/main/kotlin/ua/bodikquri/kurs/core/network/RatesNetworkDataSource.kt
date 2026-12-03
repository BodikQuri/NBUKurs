package ua.bodikquri.kurs.core.network

import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.time.LocalDate

/** Access to the NBU exchange rates API. */
interface RatesNetworkDataSource {
    /**
     * Rates of all currencies for [date], or for today when [date] is null.
     * Throws on network or parsing errors.
     */
    suspend fun getRates(date: LocalDate? = null): List<NetworkExchangeRate>
}
