package ua.bodikquri.kurs.feature.details.domain

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.feature.details.testdoubles.FakeExchangeRatesRepository
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

class RateHistoryUseCaseTest {

    private val repository = FakeExchangeRatesRepository()
    private val subject = RateHistoryUseCase(repository, FIXED_CLOCK)

    @Test
    fun dateRange_coversLastNDaysPlusTomorrow() {
        assertEquals(LocalDate.of(2026, 11, 27)..LocalDate.of(2026, 12, 4), HistoryPeriod.WEEK.dateRange(TODAY))
        assertEquals(LocalDate.of(2026, 11, 4)..LocalDate.of(2026, 12, 4), HistoryPeriod.MONTH.dateRange(TODAY))
        assertEquals(LocalDate.of(2026, 9, 5)..LocalDate.of(2026, 12, 4), HistoryPeriod.QUARTER.dateRange(TODAY))
    }

    @Test
    fun refresh_requestsRangeOfPeriodForToday() = runTest {
        subject.refresh("USD", HistoryPeriod.WEEK)

        assertEquals(
            listOf(Triple("USD", LocalDate.of(2026, 11, 27), LocalDate.of(2026, 12, 4))),
            repository.historyRequests,
        )
    }

    @Test
    fun observe_returnsOnlyThePeriod_andComputesChange() = runTest {
        repository.setCachedRates(
            listOf(
                usd(LocalDate.of(2026, 11, 1), 40.0), // before the week
                usd(LocalDate.of(2026, 11, 28), 40.0),
                usd(LocalDate.of(2026, 12, 3), 41.0),
            ),
        )

        val history = subject.observe("USD", HistoryPeriod.WEEK).first()

        assertEquals(listOf(40.0, 41.0), history.points.map { it.rate })
        val change = history.change!!
        assertEquals(1.0, change.absolute, 1e-9)
        assertEquals(2.5, change.percent, 1e-9)
    }

    @Test
    fun observe_singlePoint_hasNoChange() = runTest {
        repository.setCachedRates(listOf(usd(TODAY, 41.0)))

        assertNull(subject.observe("USD", HistoryPeriod.WEEK).first().change)
    }

    @Test
    fun observe_negativeChange() = runTest {
        repository.setCachedRates(listOf(usd(TODAY.minusDays(1), 42.0), usd(TODAY, 41.0)))

        val change = subject.observe("USD", HistoryPeriod.WEEK).first().change!!

        assertEquals(-1.0, change.absolute, 1e-9)
        assertEquals(-2.380952, change.percent, 1e-6)
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 3)
        val FIXED_CLOCK: Clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

        fun usd(date: LocalDate, rate: Double) = ExchangeRate("USD", 840, "Долар США", rate, date)
    }
}
