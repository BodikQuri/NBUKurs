package ua.bodikquri.kurs.feature.details

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ua.bodikquri.kurs.core.analytics.AnalyticsEvent
import ua.bodikquri.kurs.core.analytics.TestAnalyticsHelper
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.feature.details.domain.HistoryPeriod
import ua.bodikquri.kurs.feature.details.domain.RateHistoryUseCase
import ua.bodikquri.kurs.feature.details.testdoubles.FakeExchangeRatesRepository
import ua.bodikquri.kurs.feature.details.testdoubles.MainDispatcherRule
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeExchangeRatesRepository()
    private val analyticsHelper = TestAnalyticsHelper()

    private fun createViewModel() = DetailsViewModel(
        savedStateHandle = SavedStateHandle(mapOf(DetailsViewModel.CURRENCY_CODE_KEY to "USD")),
        rateHistory = RateHistoryUseCase(repository, FIXED_CLOCK),
        analyticsHelper = analyticsHelper,
    )

    private fun TestScope.collectState(viewModel: DetailsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun initialState_isLoadingMonthForCurrency() = runTest {
        val viewModel = createViewModel()

        assertEquals(
            DetailsUiState("USD", HistoryPeriod.MONTH, isRefreshing = false, DetailsContent.Loading),
            viewModel.uiState.value,
        )
    }

    @Test
    fun init_refreshesMonthHistory() = runTest {
        createViewModel()

        assertEquals(
            listOf(Triple("USD", LocalDate.of(2026, 11, 4), LocalDate.of(2026, 12, 4))),
            repository.historyRequests,
        )
    }

    @Test
    fun successfulRefresh_showsHistoryWithLatestAndChange() = runTest {
        repository.historyAfterRefresh = listOf(usd(TODAY.minusDays(1), 40.0), usd(TODAY, 41.0))
        val viewModel = createViewModel()
        collectState(viewModel)

        val state = viewModel.uiState.value
        val content = state.content as DetailsContent.History
        assertEquals(false, state.isRefreshing)
        assertEquals("Долар США", content.name)
        assertEquals(usd(TODAY, 41.0), content.latest)
        assertEquals(listOf(40.0, 41.0), content.points.map { it.rate })
        assertEquals(1.0, content.change!!.absolute, 1e-9)
    }

    @Test
    fun refreshFailure_withNoCache_showsEmptyAndEmitsError() = runTest {
        repository.refreshError = IOException("offline")
        val viewModel = createViewModel()
        collectState(viewModel)

        assertEquals(DetailsContent.Empty, viewModel.uiState.value.content)
        assertEquals(false, viewModel.uiState.value.isRefreshing)
        viewModel.events.test {
            assertEquals(DetailsEvent.RefreshFailed, awaitItem())
        }
    }

    @Test
    fun refreshFailure_keepsCachedHistory() = runTest {
        repository.setCachedRates(listOf(usd(TODAY.minusDays(1), 40.0), usd(TODAY, 41.0)))
        repository.refreshError = IOException("offline")
        val viewModel = createViewModel()
        collectState(viewModel)

        assertTrue(viewModel.uiState.value.content is DetailsContent.History)
    }

    @Test
    fun selectPeriod_refreshesNewRange_andFiltersHistory() = runTest {
        repository.setCachedRates(listOf(usd(LocalDate.of(2026, 11, 10), 40.0), usd(TODAY, 41.0)))
        val viewModel = createViewModel()
        collectState(viewModel)

        viewModel.selectPeriod(HistoryPeriod.WEEK)

        assertEquals(
            Triple("USD", LocalDate.of(2026, 11, 27), LocalDate.of(2026, 12, 4)),
            repository.historyRequests.last(),
        )
        val state = viewModel.uiState.value
        assertEquals(HistoryPeriod.WEEK, state.period)
        // Nov 10 is outside the week: only today's point is left.
        assertEquals(listOf(41.0), (state.content as DetailsContent.History).points.map { it.rate })
    }

    @Test
    fun selectSamePeriod_doesNotRefreshAgain() = runTest {
        val viewModel = createViewModel()

        viewModel.selectPeriod(HistoryPeriod.MONTH)

        assertEquals(1, repository.historyRequests.size)
        assertEquals(emptyList<AnalyticsEvent>(), analyticsHelper.events)
    }

    @Test
    fun selectPeriod_logsAnalyticsEvent() = runTest {
        val viewModel = createViewModel()

        viewModel.selectPeriod(HistoryPeriod.QUARTER)

        assertTrue(
            analyticsHelper.hasLogged(
                AnalyticsEvent(
                    type = "history_period_selected",
                    extras = listOf(
                        AnalyticsEvent.Param("currency_code", "USD"),
                        AnalyticsEvent.Param("period", "quarter"),
                    ),
                ),
            ),
        )
    }

    @Test
    fun switchingPeriodMidRefresh_keepsRefreshingUntilNewOneFinishes() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.refreshGate = gate
        val viewModel = createViewModel()
        collectState(viewModel)

        // The month refresh is cancelled; the week refresh is now in flight.
        viewModel.selectPeriod(HistoryPeriod.WEEK)
        assertEquals(true, viewModel.uiState.value.isRefreshing)

        gate.complete(Unit)
        assertEquals(false, viewModel.uiState.value.isRefreshing)
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 3)
        val FIXED_CLOCK: Clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

        fun usd(date: LocalDate, rate: Double) = ExchangeRate("USD", 840, "Долар США", rate, date)
    }
}
