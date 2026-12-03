package ua.bodikquri.kurs.feature.rates

import app.cash.turbine.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import ua.bodikquri.kurs.core.analytics.AnalyticsEvent
import ua.bodikquri.kurs.core.analytics.TestAnalyticsHelper
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.feature.rates.domain.GetRatesFeedUseCase
import ua.bodikquri.kurs.feature.rates.domain.UserExchangeRate
import ua.bodikquri.kurs.feature.rates.testdoubles.FakeExchangeRatesRepository
import ua.bodikquri.kurs.feature.rates.testdoubles.FakeUserDataRepository
import ua.bodikquri.kurs.feature.rates.testdoubles.MainDispatcherRule
import java.io.IOException
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class RatesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val ratesRepository = FakeExchangeRatesRepository()
    private val userDataRepository = FakeUserDataRepository(favorites = setOf("USD"))
    private val analyticsHelper = TestAnalyticsHelper()

    private fun createViewModel() = RatesViewModel(
        getRatesFeed = GetRatesFeedUseCase(ratesRepository, userDataRepository),
        ratesRepository = ratesRepository,
        userDataRepository = userDataRepository,
        analyticsHelper = analyticsHelper,
    )

    /** uiState is WhileSubscribed, so something has to collect it for it to update. */
    private fun TestScope.collectState(viewModel: RatesViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun stateIsLoading_beforeAnyoneCollects() = runTest {
        val viewModel = createViewModel()

        assertEquals(RatesUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun init_refreshesOnce() = runTest {
        createViewModel()

        assertEquals(1, ratesRepository.refreshCount)
    }

    @Test
    fun successfulRefresh_showsRatesWithFavoritesFirst() = runTest {
        ratesRepository.ratesAfterRefresh = listOf(EUR, USD)
        val viewModel = createViewModel()
        collectState(viewModel)

        assertEquals(
            RatesUiState.Success(
                date = DATE,
                favorites = listOf(UserExchangeRate(USD, isFavorite = true)),
                others = listOf(UserExchangeRate(EUR, isFavorite = false)),
                isRefreshing = false,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun refreshInProgress_isReflectedInState() = runTest {
        val gate = CompletableDeferred<Unit>()
        ratesRepository.refreshGate = gate
        val viewModel = createViewModel()
        collectState(viewModel)

        assertEquals(RatesUiState.Empty(isRefreshing = true), viewModel.uiState.value)

        gate.complete(Unit)

        assertEquals(RatesUiState.Empty(isRefreshing = false), viewModel.uiState.value)
    }

    @Test
    fun refreshFailure_withEmptyCache_showsEmptyAndEmitsError() = runTest {
        ratesRepository.refreshError = IOException("offline")
        val viewModel = createViewModel()
        collectState(viewModel)

        assertEquals(RatesUiState.Empty(isRefreshing = false), viewModel.uiState.value)
        viewModel.events.test {
            assertEquals(RatesEvent.RefreshFailed, awaitItem())
        }
    }

    @Test
    fun refreshFailure_keepsCachedRatesOnScreen() = runTest {
        ratesRepository.setCachedRates(listOf(USD))
        ratesRepository.refreshError = IOException("offline")
        val viewModel = createViewModel()
        collectState(viewModel)

        val state = viewModel.uiState.value as RatesUiState.Success
        assertEquals(listOf(USD), state.favorites.map { it.rate })
        assertEquals(false, state.isRefreshing)
    }

    @Test
    fun refresh_whileAlreadyRefreshing_isIgnored() = runTest {
        ratesRepository.refreshGate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.refresh()
        viewModel.refresh()

        assertEquals(1, ratesRepository.refreshCount)
    }

    @Test
    fun setFavorite_movesRateBetweenSections() = runTest {
        ratesRepository.setCachedRates(listOf(EUR, USD))
        val viewModel = createViewModel()
        collectState(viewModel)

        viewModel.setFavorite("EUR", favorite = true)
        viewModel.setFavorite("USD", favorite = false)

        val state = viewModel.uiState.value as RatesUiState.Success
        assertEquals(listOf("EUR"), state.favorites.map { it.rate.currencyCode })
        assertEquals(listOf("USD"), state.others.map { it.rate.currencyCode })
    }

    @Test
    fun setFavorite_logsAnalyticsEvent() = runTest {
        val viewModel = createViewModel()

        viewModel.setFavorite("EUR", favorite = true)

        assertEquals(
            listOf(
                AnalyticsEvent(
                    type = "favorite_changed",
                    extras = listOf(
                        AnalyticsEvent.Param("currency_code", "EUR"),
                        AnalyticsEvent.Param("favorite", "true"),
                    ),
                ),
            ),
            analyticsHelper.events,
        )
    }

    private companion object {
        val DATE: LocalDate = LocalDate.of(2026, 12, 3)
        val EUR = ExchangeRate("EUR", 978, "Євро", 44.98, DATE)
        val USD = ExchangeRate("USD", 840, "Долар США", 41.23, DATE)
    }
}
