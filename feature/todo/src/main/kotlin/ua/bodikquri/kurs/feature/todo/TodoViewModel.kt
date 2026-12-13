package ua.bodikquri.kurs.feature.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformWhile
import ua.bodikquri.kurs.feature.todo.engine.TodoEngine
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

sealed interface TodoUiState {
    /** The Flutter engine is starting; show the splash, no fragment yet. */
    data object Starting : TodoUiState

    /**
     * The engine runs; the splash stays until Flutter has drawn its first frame.
     * Once true, it stays true for this screen: a surface destroyed by rotation or
     * by going to background must not bring the loading splash back.
     */
    data class Running(val flutterUiDisplayed: Boolean) : TodoUiState

    /**
     * The engine couldn't start: [TodoEngine.warmUp] threw (in practice, engine
     * creation or running the Dart entry point). FlutterLoader failures on its own
     * background thread crash the process before reaching here.
     */
    data object Failed : TodoUiState
}

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val engine: TodoEngine,
) : ViewModel() {

    // Eagerly: the warm-up starts with the screen and the "first frame shown"
    // latch lives as long as the ViewModel. WhileSubscribed would restart the
    // flow after a stay in background and show the splash again.
    val uiState: StateFlow<TodoUiState> = flow {
        try {
            engine.warmUp()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emit(TodoUiState.Failed)
            return@flow
        }
        emitAll(
            engine.flutterUiDisplayed().transformWhile { displayed ->
                emit(TodoUiState.Running(flutterUiDisplayed = displayed))
                !displayed // stop after the first frame
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = TodoUiState.Starting,
    )
}
