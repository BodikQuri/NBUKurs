package ua.bodikquri.kurs.feature.todo.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.annotation.MainThread
import io.flutter.FlutterInjector
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.embedding.engine.renderer.FlutterUiDisplayListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * One long-lived FlutterEngine for the todo module.
 *
 * Starting an engine (loading libflutter, booting the Dart VM, running Dart's
 * main, opening the Drift database) takes noticeable time. [warmUp] does the
 * heavy part (FlutterLoader: native library, assets) on a background thread and
 * only then creates the engine on the main thread; `TodoViewModel` drives it
 * while the screen shows a splash. The engine is then kept in
 * [FlutterEngineCache]: later visits attach a new FlutterFragment to the same
 * running engine and keep Flutter-side UI state.
 *
 * [ensureStarted] is the synchronous path, kept for `TodoFlutterFragment`,
 * which the FragmentManager may restore after process death before any
 * ViewModel ran.
 *
 * The cost is memory: the engine stays alive for the rest of the process.
 */
internal object TodoFlutterEngine {

    const val ID = "kurs_todo"

    /** Dart entry point in flutter_todo/lib/main.dart (`@pragma('vm:entry-point')`). */
    private const val DART_ENTRYPOINT = "embeddedMain"

    /**
     * Idempotent. Runs FlutterLoader's initialization off the main thread, then
     * creates the engine. Everything after the suspension runs on the main
     * thread again, and [ensureStarted] re-checks the cache, so a concurrent
     * call (or the synchronous path) in between still yields one engine.
     *
     * Not everything can leave the main thread: `FlutterEngine(...)` and
     * `executeDartEntrypoint` must run there. In debug (JIT) the latter took
     * 0.5–1.2 s on an emulator, so the splash spinner may stall that long.
     */
    @MainThread
    suspend fun warmUp(context: Context) {
        if (FlutterEngineCache.getInstance().contains(ID)) return
        StartupTrace.mark("warmup-start")

        val appContext = context.applicationContext
        val loader = FlutterInjector.instance().flutterLoader()
        loader.startInitialization(appContext)
        suspendCancellableCoroutine { continuation ->
            loader.ensureInitializationCompleteAsync(
                appContext,
                null,
                Handler(Looper.getMainLooper()),
            ) {
                // The user may have left the screen meanwhile; the loader still
                // finishes and the next visit reuses its work.
                if (continuation.isActive) continuation.resume(Unit)
            }
        }
        StartupTrace.mark("loader-ready")

        ensureStarted(appContext)
    }

    /** Idempotent and synchronous. FlutterEngine must be created on the main thread. */
    @MainThread
    fun ensureStarted(context: Context) {
        val cache = FlutterEngineCache.getInstance()
        if (cache.contains(ID)) return

        val engine = FlutterEngine(context.applicationContext)
        StartupTrace.mark("engine-created")
        engine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint(
                FlutterInjector.instance().flutterLoader().findAppBundlePath(),
                DART_ENTRYPOINT,
            ),
        )
        StartupTrace.mark("dart-entrypoint-started")
        cache.put(ID, engine)
    }

    /** Whether the engine currently shows a Flutter frame. Requires a started engine. */
    fun flutterUiDisplayed(): Flow<Boolean> = callbackFlow {
        val renderer = checkNotNull(FlutterEngineCache.getInstance().get(ID)) {
            "TodoFlutterEngine is not started"
        }.renderer
        val listener = object : FlutterUiDisplayListener {
            override fun onFlutterUiDisplayed() {
                StartupTrace.mark("first-frame")
                trySend(true)
            }

            override fun onFlutterUiNoLongerDisplayed() {
                trySend(false)
            }
        }
        trySend(renderer.isDisplayingFlutterUi)
        renderer.addIsDisplayingFlutterUiListener(listener)
        awaitClose { renderer.removeIsDisplayingFlutterUiListener(listener) }
    }.distinctUntilChanged()
}
