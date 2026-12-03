package ua.bodikquri.kurs.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One item of the NBU `statdirectory/exchange` response, kept 1:1 with the API.
 *
 * Example: `{"r030":840,"txt":"Долар США","rate":41.2345,"cc":"USD","exchangedate":"03.12.2026"}`
 */
@Serializable
data class NetworkExchangeRate(
    @SerialName("r030") val numericCode: Int,
    @SerialName("txt") val name: String,
    @SerialName("rate") val rate: Double,
    @SerialName("cc") val currencyCode: String,
    /** Date in `dd.MM.yyyy` format. */
    @SerialName("exchangedate") val exchangeDate: String,
)
