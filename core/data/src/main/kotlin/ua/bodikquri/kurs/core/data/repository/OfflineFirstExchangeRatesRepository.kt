package ua.bodikquri.kurs.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.bodikquri.kurs.core.data.model.asEntity
import ua.bodikquri.kurs.core.data.model.asExternalModel
import ua.bodikquri.kurs.core.database.dao.ExchangeRateDao
import ua.bodikquri.kurs.core.database.model.ExchangeRateEntity
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.core.network.RatesNetworkDataSource
import java.time.LocalDate
import javax.inject.Inject

internal class OfflineFirstExchangeRatesRepository @Inject constructor(
    private val dao: ExchangeRateDao,
    private val network: RatesNetworkDataSource,
) : ExchangeRatesRepository {

    override fun observeLatestRates(): Flow<List<ExchangeRate>> =
        dao.observeLatestRates().map { it.map(ExchangeRateEntity::asExternalModel) }

    override fun observeRates(date: LocalDate): Flow<List<ExchangeRate>> =
        dao.observeRates(date).map { it.map(ExchangeRateEntity::asExternalModel) }

    override fun observeRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<ExchangeRate>> =
        dao.observeRateHistory(currencyCode, from, to).map { it.map(ExchangeRateEntity::asExternalModel) }

    // Room and Retrofit suspend functions are main-safe, so no withContext(IO) needed.
    override suspend fun refresh(date: LocalDate?) {
        val rates = network.getRates(date).map { it.asEntity() }
        dao.upsertRates(rates)
    }

    override suspend fun refreshRateHistory(currencyCode: String, from: LocalDate, to: LocalDate) {
        // Same table as the daily rates: history and the main list share one cache.
        val rates = network.getRateHistory(currencyCode, from, to).map { it.asEntity() }
        dao.upsertRates(rates)
    }
}
