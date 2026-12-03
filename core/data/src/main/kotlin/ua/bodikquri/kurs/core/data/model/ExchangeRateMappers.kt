package ua.bodikquri.kurs.core.data.model

import ua.bodikquri.kurs.core.database.model.ExchangeRateEntity
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** NBU returns dates in responses as `dd.MM.yyyy`. */
private val NbuResponseDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

internal fun NetworkExchangeRate.asEntity() = ExchangeRateEntity(
    currencyCode = currencyCode,
    date = LocalDate.parse(exchangeDate, NbuResponseDateFormat),
    numericCode = numericCode,
    name = name,
    rate = rate,
)

internal fun ExchangeRateEntity.asExternalModel() = ExchangeRate(
    currencyCode = currencyCode,
    numericCode = numericCode,
    name = name,
    rate = rate,
    date = date,
)
