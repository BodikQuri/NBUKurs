package ua.bodikquri.kurs.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One day of the NBU `NBU_Exchange/exchange_site` (history) response.
 *
 * Example: `{"exchangedate":"25.11.2026","r030":840,"cc":"USD","txt":"Долар США",
 * "enname":"US Dollar","rate":45.3541,"units":1,"rate_per_unit":45.3541,...}`
 *
 * Only the fields the app needs are declared. Internal: mapped to
 * [NetworkExchangeRate] so the rest of the app sees a single network model.
 */
@Serializable
internal data class NetworkRateHistoryItem(
    @SerialName("exchangedate") val exchangeDate: String,
    @SerialName("r030") val numericCode: Int,
    @SerialName("cc") val currencyCode: String,
    @SerialName("txt") val name: String,
    /** `rate` may be quoted for several `units`; this one is always per 1 unit. */
    @SerialName("rate_per_unit") val ratePerUnit: Double,
) {
    fun asNetworkExchangeRate() = NetworkExchangeRate(
        numericCode = numericCode,
        name = name,
        rate = ratePerUnit,
        currencyCode = currencyCode,
        exchangeDate = exchangeDate,
    )
}
