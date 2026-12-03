package ua.bodikquri.kurs.feature.details

import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.feature.details.domain.HistoryPeriod
import ua.bodikquri.kurs.feature.details.domain.RateChange

data class DetailsUiState(
    val currencyCode: String,
    val period: HistoryPeriod,
    val isRefreshing: Boolean,
    val content: DetailsContent,
)

sealed interface DetailsContent {

    /** Before the cache has been read for the selected period. */
    data object Loading : DetailsContent

    /** Nothing cached for this period, e.g. offline on first open. */
    data object Empty : DetailsContent

    data class History(
        val name: String,
        /** The most recent point of [points]. */
        val latest: ExchangeRate,
        /** Oldest first. */
        val points: List<ExchangeRate>,
        val change: RateChange?,
    ) : DetailsContent
}

sealed interface DetailsEvent {
    data object RefreshFailed : DetailsEvent
}
