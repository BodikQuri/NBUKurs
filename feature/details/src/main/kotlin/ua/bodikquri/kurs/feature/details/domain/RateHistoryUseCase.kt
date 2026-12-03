package ua.bodikquri.kurs.feature.details.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.model.ExchangeRate
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

enum class HistoryPeriod(val days: Long) {
    WEEK(7),
    MONTH(30),
    QUARTER(90),
    ;

    /**
     * The last [days] days including [today], plus tomorrow: NBU publishes the next
     * day's rate in the afternoon, and it should show up as soon as it exists.
     */
    fun dateRange(today: LocalDate): ClosedRange<LocalDate> =
        today.minusDays(days - 1)..today.plusDays(1)
}

/** Change from the first to the last point of a period. */
data class RateChange(
    val absolute: Double,
    val percent: Double,
)

data class RateHistory(
    /** Oldest first. */
    val points: List<ExchangeRate>,
    /** Null when there are fewer than two points to compare. */
    val change: RateChange?,
)

/**
 * History of one currency over a [HistoryPeriod]. Observing and refreshing share
 * one date range calculation, so the screen always refreshes what it shows.
 */
class RateHistoryUseCase @Inject constructor(
    private val ratesRepository: ExchangeRatesRepository,
    private val clock: Clock,
) {
    fun observe(currencyCode: String, period: HistoryPeriod): Flow<RateHistory> {
        val range = period.dateRange(LocalDate.now(clock))
        return ratesRepository
            .observeRateHistory(currencyCode, range.start, range.endInclusive)
            .map { points -> RateHistory(points, points.change()) }
    }

    /** Throws if the request fails. */
    suspend fun refresh(currencyCode: String, period: HistoryPeriod) {
        val range = period.dateRange(LocalDate.now(clock))
        ratesRepository.refreshRateHistory(currencyCode, range.start, range.endInclusive)
    }

    private fun List<ExchangeRate>.change(): RateChange? {
        if (size < 2) return null
        val first = first().rate
        val absolute = last().rate - first
        return RateChange(absolute = absolute, percent = absolute / first * 100)
    }
}
