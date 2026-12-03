package ua.bodikquri.kurs.core.data.repository

import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ua.bodikquri.kurs.core.data.testdoubles.FakeExchangeRateDao
import ua.bodikquri.kurs.core.data.testdoubles.FakeRatesNetworkDataSource
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.io.IOException
import java.time.LocalDate

class OfflineFirstExchangeRatesRepositoryTest {

    private lateinit var dao: FakeExchangeRateDao
    private lateinit var network: FakeRatesNetworkDataSource
    private lateinit var subject: OfflineFirstExchangeRatesRepository

    @Before
    fun setUp() {
        dao = FakeExchangeRateDao()
        network = FakeRatesNetworkDataSource()
        subject = OfflineFirstExchangeRatesRepository(dao, network)
    }

    @Test
    fun observeLatestRates_emitsEmpty_thenRefreshedRates() = runTest {
        network.response = listOf(usd("03.12.2026", 41.5), eur("03.12.2026", 45.1))

        subject.observeLatestRates().test {
            assertEquals(emptyList<ExchangeRate>(), awaitItem())

            subject.refresh()

            assertEquals(
                listOf(
                    ExchangeRate("EUR", 978, "Євро", 45.1, DEC_3),
                    ExchangeRate("USD", 840, "Долар США", 41.5, DEC_3),
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun observeLatestRates_returnsOnlyMostRecentDate() = runTest {
        network.response = listOf(usd("02.12.2026", 41.0))
        subject.refresh(DEC_2)
        network.response = listOf(usd("03.12.2026", 41.5))
        subject.refresh(DEC_3)

        val latest = subject.observeLatestRates().first()

        assertEquals(listOf(DEC_3), latest.map { it.date })
        assertEquals(41.5, latest.single().rate, 0.0)
    }

    @Test
    fun observeRates_returnsRequestedDate() = runTest {
        network.response = listOf(usd("02.12.2026", 41.0))
        subject.refresh(DEC_2)
        network.response = listOf(usd("03.12.2026", 41.5))
        subject.refresh(DEC_3)

        assertEquals(41.0, subject.observeRates(DEC_2).first().single().rate, 0.0)
    }

    @Test
    fun refresh_passesDateToNetwork() = runTest {
        subject.refresh(DEC_2)
        subject.refresh()

        assertEquals(listOf(DEC_2, null), network.requestedDates)
    }

    @Test
    fun refresh_sameDateTwice_replacesInsteadOfDuplicating() = runTest {
        network.response = listOf(usd("03.12.2026", 41.5))
        subject.refresh()
        network.response = listOf(usd("03.12.2026", 41.7))
        subject.refresh()

        assertEquals(41.7, subject.observeLatestRates().first().single().rate, 0.0)
    }

    @Test
    fun refresh_networkError_throwsAndKeepsCache() = runTest {
        network.response = listOf(usd("03.12.2026", 41.5))
        subject.refresh()
        network.error = IOException("offline")

        val thrown = runCatching { subject.refresh() }.exceptionOrNull()

        assertTrue(thrown is IOException)
        assertEquals(41.5, subject.observeLatestRates().first().single().rate, 0.0)
    }

    @Test
    fun refreshRateHistory_requestsRangeAndFillsHistory() = runTest {
        network.historyResponse = listOf(usd("02.12.2026", 41.0), usd("03.12.2026", 41.5))

        subject.refreshRateHistory("USD", DEC_2, DEC_3)

        assertEquals(listOf(Triple("USD", DEC_2, DEC_3)), network.requestedHistory)
        assertEquals(
            listOf(41.0, 41.5),
            subject.observeRateHistory("USD", DEC_2, DEC_3).first().map { it.rate },
        )
    }

    @Test
    fun observeRateHistory_onlyRequestedCurrencyAndRange_oldestFirst() = runTest {
        network.response = listOf(usd("03.12.2026", 41.5), eur("03.12.2026", 45.1))
        subject.refresh(DEC_3)
        network.response = listOf(usd("01.12.2026", 40.9))
        subject.refresh(LocalDate.of(2026, 12, 1))
        network.historyResponse = listOf(usd("02.12.2026", 41.0))
        subject.refreshRateHistory("USD", DEC_2, DEC_2)

        val history = subject.observeRateHistory("USD", DEC_2, DEC_3).first()

        assertEquals(listOf(DEC_2, DEC_3), history.map { it.date })
        assertEquals(setOf("USD"), history.map { it.currencyCode }.toSet())
    }

    @Test
    fun historyRefresh_alsoUpdatesLatestRatesOfThatDay() = runTest {
        network.response = listOf(usd("03.12.2026", 41.5))
        subject.refresh()
        network.historyResponse = listOf(usd("03.12.2026", 41.6))

        subject.refreshRateHistory("USD", DEC_3, DEC_3)

        assertEquals(41.6, subject.observeLatestRates().first().single().rate, 0.0)
    }

    private companion object {
        val DEC_2: LocalDate = LocalDate.of(2026, 12, 2)
        val DEC_3: LocalDate = LocalDate.of(2026, 12, 3)

        fun usd(date: String, rate: Double) = NetworkExchangeRate(840, "Долар США", rate, "USD", date)
        fun eur(date: String, rate: Double) = NetworkExchangeRate(978, "Євро", rate, "EUR", date)
    }
}
