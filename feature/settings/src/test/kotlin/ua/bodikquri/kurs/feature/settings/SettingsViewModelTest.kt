package ua.bodikquri.kurs.feature.settings

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ua.bodikquri.kurs.core.analytics.AnalyticsEvent
import ua.bodikquri.kurs.core.analytics.TestAnalyticsHelper
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.feature.settings.testdoubles.FakeUserDataRepository
import ua.bodikquri.kurs.feature.settings.testdoubles.MainDispatcherRule

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeUserDataRepository(themeConfig = ThemeConfig.DARK)
    private val analyticsHelper = TestAnalyticsHelper()
    private lateinit var viewModel: SettingsViewModel

    // Created here, not as a field initializer: the rule must replace
    // Dispatchers.Main before viewModelScope is first used.
    @Before
    fun setUp() {
        viewModel = SettingsViewModel(repository, analyticsHelper)
    }

    private fun TestScope.collectState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun stateIsLoading_beforeAnyoneCollects() {
        assertEquals(SettingsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun showsStoredTheme() = runTest {
        collectState()

        assertEquals(SettingsUiState.Success(ThemeConfig.DARK), viewModel.uiState.value)
    }

    @Test
    fun setThemeConfig_savesAndUpdatesState() = runTest {
        collectState()

        viewModel.setThemeConfig(ThemeConfig.LIGHT)

        assertEquals(SettingsUiState.Success(ThemeConfig.LIGHT), viewModel.uiState.value)
    }

    @Test
    fun setThemeConfig_logsAnalyticsEvent() {
        viewModel.setThemeConfig(ThemeConfig.LIGHT)

        assertEquals(
            listOf(
                AnalyticsEvent(
                    type = "theme_changed",
                    extras = listOf(AnalyticsEvent.Param("theme", "light")),
                ),
            ),
            analyticsHelper.events,
        )
    }
}
