package ua.bodikquri.kurs.feature.todo

import android.content.Context
import androidx.annotation.MainThread
import io.flutter.FlutterInjector
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor

/**
 * One long-lived FlutterEngine for the todo module.
 *
 * Starting an engine (loading libflutter, booting the Dart VM, running Dart's
 * main, opening the Drift database) takes noticeable time, so it is created on
 * the first visit and then kept in [FlutterEngineCache]. Later visits attach a
 * new FlutterFragment to the same running engine: they open instantly and keep
 * Flutter-side UI state (scroll position, filters, open sheets).
 *
 * The cost is memory: the engine stays alive for the rest of the process.
 */
internal object TodoFlutterEngine {

    const val ID = "kurs_todo"

    /** Dart entry point in flutter_todo/lib/main.dart (`@pragma('vm:entry-point')`). */
    private const val DART_ENTRYPOINT = "embeddedMain"

    /** Idempotent. FlutterEngine must be created on the main thread. */
    @MainThread
    fun ensureStarted(context: Context) {
        val cache = FlutterEngineCache.getInstance()
        if (cache.contains(ID)) return

        val engine = FlutterEngine(context.applicationContext)
        engine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint(
                FlutterInjector.instance().flutterLoader().findAppBundlePath(),
                DART_ENTRYPOINT,
            ),
        )
        cache.put(ID, engine)
    }
}
