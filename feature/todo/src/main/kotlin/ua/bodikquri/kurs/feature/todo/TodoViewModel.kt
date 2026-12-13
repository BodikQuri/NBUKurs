package ua.bodikquri.kurs.feature.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ua.bodikquri.kurs.feature.todo.engine.TodoEngine
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

sealed interface TodoUiState {
    /** The Flutter engine is starting; show the splash, no fragment yet. */
    data object Starting : TodoUiState

    /** The engine runs; the splash stays until Flutter has drawn a frame. */
    data class Running(val flutterUiDisplayed: Boolean) : TodoUiState

    /** The engine couldn't start; the splash shows an error instead of a spinner. */
    data object Failed : TodoUiState
}

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val engine: TodoEngine,
) : ViewModel() {

    val uiState: StateFlow<TodoUiState> = flow {
        emit(TodoUiState.Starting)
        try {
            engine.warmUp()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emit(TodoUiState.Failed)
            return@flow
        }
        emitAll(engine.flutterUiDisplayed().map { TodoUiState.Running(flutterUiDisplayed = it) })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoUiState.Starting,
    )
}
