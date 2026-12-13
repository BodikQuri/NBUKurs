package ua.bodikquri.kurs.feature.todo.testdoubles

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ua.bodikquri.kurs.feature.todo.engine.TodoEngine

/**
 * Warm-up waits for [warmUpGate] (tests complete it), then throws [failure] if set.
 * "Flutter UI displayed" is whatever the test puts into [displayed].
 */
class FakeTodoEngine : TodoEngine {
    val warmUpGate = CompletableDeferred<Unit>()
    var failure: Throwable? = null
    val displayed = MutableStateFlow(false)

    override suspend fun warmUp() {
        warmUpGate.await()
        failure?.let { throw it }
    }

    override fun flutterUiDisplayed(): Flow<Boolean> = displayed
}
