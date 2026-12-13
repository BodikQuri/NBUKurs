package ua.bodikquri.kurs.feature.todo

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ua.bodikquri.kurs.feature.todo.testdoubles.FakeTodoEngine
import ua.bodikquri.kurs.feature.todo.testdoubles.MainDispatcherRule

class TodoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val engine = FakeTodoEngine()
    private lateinit var viewModel: TodoViewModel

    // Created here, not as a field initializer: the rule must replace
    // Dispatchers.Main before viewModelScope is first used.
    @Before
    fun setUp() {
        viewModel = TodoViewModel(engine)
    }

    @Test
    fun startsInStartingState() = runTest {
        viewModel.uiState.test {
            assertEquals(TodoUiState.Starting, awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun warmUpDone_isRunningWithSplash() = runTest {
        viewModel.uiState.test {
            assertEquals(TodoUiState.Starting, awaitItem())

            engine.warmUpGate.complete(Unit)

            assertEquals(TodoUiState.Running(flutterUiDisplayed = false), awaitItem())
        }
    }

    @Test
    fun firstFrame_hidesSplash() = runTest {
        viewModel.uiState.test {
            assertEquals(TodoUiState.Starting, awaitItem())
            engine.warmUpGate.complete(Unit)
            assertEquals(TodoUiState.Running(flutterUiDisplayed = false), awaitItem())

            engine.displayed.value = true

            assertEquals(TodoUiState.Running(flutterUiDisplayed = true), awaitItem())
        }
    }

    @Test
    fun afterFirstFrame_splashStaysHidden_whenSurfaceGoesAway() = runTest {
        // Rotation or going to background destroys the surface
        // (onFlutterUiNoLongerDisplayed); the splash must not flash back.
        viewModel.uiState.test {
            assertEquals(TodoUiState.Starting, awaitItem())
            engine.warmUpGate.complete(Unit)
            assertEquals(TodoUiState.Running(flutterUiDisplayed = false), awaitItem())
            engine.displayed.value = true
            assertEquals(TodoUiState.Running(flutterUiDisplayed = true), awaitItem())

            engine.displayed.value = false

            expectNoEvents()
        }
    }

    @Test
    fun warmUpFailure_isFailed() = runTest {
        engine.failure = IllegalStateException("libflutter.so missing")

        viewModel.uiState.test {
            assertEquals(TodoUiState.Starting, awaitItem())

            engine.warmUpGate.complete(Unit)

            assertEquals(TodoUiState.Failed, awaitItem())
        }
    }
}
