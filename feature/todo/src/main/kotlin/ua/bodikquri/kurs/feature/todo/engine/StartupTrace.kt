package ua.bodikquri.kurs.feature.todo.engine

import android.os.SystemClock
import android.util.Log

/**
 * Startup timing marks for the todo screen. Each line has the time since the
 * first mark and a wall-clock `epoch=`, which matches the Dart side's
 * `KursTodoStartup dart:<event> epoch=` lines (flutter_todo/lib/core/startup_trace.dart):
 *
 *     adb logcat -s KursTodoStartup flutter | grep KursTodoStartup
 */
internal object StartupTrace {

    private const val TAG = "KursTodoStartup"
    private var startedAt = 0L

    fun mark(event: String) {
        val now = SystemClock.elapsedRealtime()
        if (startedAt == 0L) startedAt = now
        Log.i(TAG, "$event +${now - startedAt}ms epoch=${System.currentTimeMillis()}")
    }
}
