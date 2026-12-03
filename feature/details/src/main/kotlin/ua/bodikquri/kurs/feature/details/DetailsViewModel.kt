package ua.bodikquri.kurs.feature.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.bodikquri.kurs.core.analytics.AnalyticsEvent
import ua.bodikquri.kurs.core.analytics.AnalyticsHelper
import ua.bodikquri.kurs.feature.details.domain.HistoryPeriod
import ua.bodikquri.kurs.feature.details.domain.RateHistoryUseCase
import ua.bodikquri.kurs.feature.details.navigation.DetailsRoute
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rateHistory: RateHistoryUseCase,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    /**
     * Type-safe navigation stores route properties in SavedStateHandle under their
     * names, so this is [DetailsRoute.currencyCode]. Reading the key directly keeps
     * the ViewModel testable on the JVM.
     */
    private val currencyCode: String = checkNotNull(savedStateHandle[CURRENCY_CODE_KEY]) {
        "DetailsViewModel needs a currencyCode argument"
    }

    private val period = MutableStateFlow(HistoryPeriod.MONTH)
    private val isRefreshing = MutableStateFlow(false)

    private val _events = Channel<DetailsEvent>(Channel.BUFFERED)
    val events: Flow<DetailsEvent> = _events.receiveAsFlow()

    private val content: Flow<Pair<HistoryPeriod, DetailsContent>> = period.flatMapLatest { selected ->
        rateHistory.observe(currencyCode, selected).map { history ->
            val latest = history.points.lastOrNull()
            selected to if (latest == null) {
                DetailsContent.Empty
            } else {
                DetailsContent.History(
                    name = latest.name,
                    latest = latest,
                    points = history.points,
                    change = history.change,
                )
            }
        }
    }

    val uiState: StateFlow<DetailsUiState> = combine(
        period,
        content,
        isRefreshing,
    ) { selected, (contentPeriod, content), refreshing ->
        DetailsUiState(
            currencyCode = currencyCode,
            period = selected,
            isRefreshing = refreshing,
            // Right after a period switch, show Loading instead of the old period's chart.
            content = if (contentPeriod == selected) content else DetailsContent.Loading,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailsUiState(currencyCode, period.value, isRefreshing = false, DetailsContent.Loading),
    )

    private var refreshJob: Job? = null
    private var refreshGeneration = 0

    init {
        refresh()
    }

    fun selectPeriod(newPeriod: HistoryPeriod) {
        if (period.value == newPeriod) return
        period.value = newPeriod
        refresh()
        analyticsHelper.logEvent(
            AnalyticsEvent(
                type = AnalyticsEvent.Types.HISTORY_PERIOD_SELECTED,
                extras = listOf(
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.CURRENCY_CODE, currencyCode),
                    AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.PERIOD, newPeriod.name.lowercase()),
                ),
            ),
        )
    }

    /** Refreshes the selected period, cancelling a refresh of a previously selected one. */
    fun refresh() {
        val generation = ++refreshGeneration
        val periodToRefresh = period.value
        refreshJob?.cancel()
        isRefreshing.value = true
        refreshJob = viewModelScope.launch {
            try {
                rateHistory.refresh(currencyCode, periodToRefresh)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(DetailsEvent.RefreshFailed)
            } finally {
                // A cancelled older refresh must not clear the flag of the newer one.
                if (generation == refreshGeneration) isRefreshing.value = false
            }
        }
    }

    internal companion object {
        const val CURRENCY_CODE_KEY = "currencyCode"
    }
}
