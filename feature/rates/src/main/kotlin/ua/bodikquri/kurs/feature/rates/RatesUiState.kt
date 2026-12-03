package ua.bodikquri.kurs.feature.rates

import ua.bodikquri.kurs.feature.rates.domain.UserExchangeRate
import java.time.LocalDate

sealed interface RatesUiState {

    /** Before the cache has been read for the first time. */
    data object Loading : RatesUiState

    /** The cache is empty, e.g. the first launch without internet. */
    data class Empty(val isRefreshing: Boolean) : RatesUiState

    data class Success(
        val date: LocalDate,
        val favorites: List<UserExchangeRate>,
        val others: List<UserExchangeRate>,
        val isRefreshing: Boolean,
    ) : RatesUiState
}

/** One-off events that must be shown once, not re-shown on recomposition. */
sealed interface RatesEvent {
    data object RefreshFailed : RatesEvent
}
