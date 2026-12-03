package ua.bodikquri.kurs

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData

@OptIn(ExperimentalCoroutinesApi::class)
class MainActivityViewModelTest {

    private val repository = FakeUserDataRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun stateIsLoading_untilSettingsAreRead() {
        val viewModel = MainActivityViewModel(repository)

        assertEquals(MainActivityUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun followsThemeChanges() = runTest {
        val viewModel = MainActivityViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(MainActivityUiState.Success(ThemeConfig.FOLLOW_SYSTEM), viewModel.uiState.value)

        repository.setThemeConfig(ThemeConfig.DARK)

        assertEquals(MainActivityUiState.Success(ThemeConfig.DARK), viewModel.uiState.value)
    }

    private class FakeUserDataRepository : UserDataRepository {
        private val state = MutableStateFlow(UserData(ThemeConfig.FOLLOW_SYSTEM, emptySet()))
        override val userData: Flow<UserData> = state

        override suspend fun setThemeConfig(themeConfig: ThemeConfig) {
            state.update { it.copy(themeConfig = themeConfig) }
        }

        override suspend fun setCurrencyFavorite(currencyCode: String, favorite: Boolean) = Unit
    }
}
