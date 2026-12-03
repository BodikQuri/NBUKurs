package ua.bodikquri.kurs.core.model

import java.time.LocalDate

/**
 * Official NBU rate: how many hryvnias one unit of [currencyCode] costs on [date].
 *
 * @property currencyCode ISO 4217 letter code, e.g. "USD".
 * @property numericCode ISO 4217 numeric code, e.g. 840.
 * @property name currency name as returned by NBU (Ukrainian).
 * @property rate UAH per 1 unit of the currency. A `Double` is enough for an
 * informational rate; switch to BigDecimal if the app ever does accounting math.
 */
data class ExchangeRate(
    val currencyCode: String,
    val numericCode: Int,
    val name: String,
    val rate: Double,
    val date: LocalDate,
)
