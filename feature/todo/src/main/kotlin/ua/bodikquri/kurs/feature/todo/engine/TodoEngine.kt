package ua.bodikquri.kurs.feature.todo.engine

import kotlinx.coroutines.flow.Flow

/**
 * The Flutter engine behind the todo screen, as the ViewModel sees it.
 * The real implementation is [TodoFlutterEngine]; tests use a fake.
 */
interface TodoEngine {

    /** Idempotent; suspends until the engine is running. Call on the main thread. */
    suspend fun warmUp()

    /** Whether Flutter currently shows a frame. Collect only after [warmUp]. */
    fun flutterUiDisplayed(): Flow<Boolean>
}
