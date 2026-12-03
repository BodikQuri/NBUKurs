package ua.bodikquri.kurs.core.data.testdoubles

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ua.bodikquri.kurs.core.database.dao.ExchangeRateDao
import ua.bodikquri.kurs.core.database.model.ExchangeRateEntity
import java.time.LocalDate

/** In-memory DAO with the same semantics as the Room queries. */
class FakeExchangeRateDao : ExchangeRateDao {

    private val rows = MutableStateFlow<List<ExchangeRateEntity>>(emptyList())

    override fun observeLatestRates(): Flow<List<ExchangeRateEntity>> = rows.map { all ->
        val latest = all.maxOfOrNull { it.date } ?: return@map emptyList()
        all.filter { it.date == latest }.sortedBy { it.currencyCode }
    }

    override fun observeRates(date: LocalDate): Flow<List<ExchangeRateEntity>> = rows.map { all ->
        all.filter { it.date == date }.sortedBy { it.currencyCode }
    }

    override fun observeRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<ExchangeRateEntity>> = rows.map { all ->
        all.filter { it.currencyCode == currencyCode && it.date in from..to }.sortedBy { it.date }
    }

    override suspend fun upsertRates(rates: List<ExchangeRateEntity>) {
        rows.update { current ->
            val newKeys = rates.map { it.currencyCode to it.date }.toSet()
            current.filterNot { (it.currencyCode to it.date) in newKeys } + rates
        }
    }
}
