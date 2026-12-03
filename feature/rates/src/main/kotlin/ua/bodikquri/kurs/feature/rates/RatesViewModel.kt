package ua.bodikquri.kurs.feature.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.bodikquri.kurs.core.analytics.AnalyticsEvent
import ua.bodikquri.kurs.core.analytics.AnalyticsHelper
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import ua.bodikquri.kurs.feature.rates.domain.GetRatesFeedUseCase
import javax.inject.Inject

@HiltViewModel
class RatesViewModel @Inject constructor(
    getRatesFeed: GetRatesFeedUseCase,
    private val ratesRepository: ExchangeRatesRepository,
    private val userDataRepository: UserDataRepository,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)

    private val _events = Channel<RatesEvent>(Channel.BUFFERED)
    val events: Flow<RatesEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<RatesUiState> = combine(getRatesFeed(), isRefreshing) { feed, refreshing ->
        if (feed.date == null) {
            RatesUiState.Empty(isRefreshing = refreshing)
        } else {
            RatesUiState.Success(
                date = feed.date,
                favorites = feed.favorites,
                others = feed.others,
                isRefreshing = refreshing,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        // Keep the upstream alive for 5 s so a configuration change doesn't restart it.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RatesUiState.Loading,
    )

    init {
        // Cached data is shown immediately; this only brings it up to date.
        refresh()
    }

    fun refresh() {
        if (isRefreshing.value) return
        isRefreshing.value = true
        viewModelScope.launch {
            try {
                ratesRepository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Network, HTTP or parsing error: the cached rates stay on screen.
                _events.send(RatesEvent.RefreshFailed)
            } finally {
                isRefreshing.value = false
            }
        }
    }

    // No use case: a pass-through wrapper would add a class without adding logic.
    fun setFavorite(currencyCode: String, favorite: Boolean) {
        viewModelScope.launch {
            userDataRepository.setCurrencyFavorite(currencyCode, favorite)
        }
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.FAVORITE_CHANGED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.CURRENCY_CODE, currencyCode),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.FAVORITE, favorite.toString()),
                ),
            ),
        )
    }
}
