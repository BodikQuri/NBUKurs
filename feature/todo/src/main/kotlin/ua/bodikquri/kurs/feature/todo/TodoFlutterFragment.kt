package ua.bodikquri.kurs.feature.todo

import android.content.Context
import io.flutter.embedding.android.FlutterFragment
import ua.bodikquri.kurs.feature.todo.engine.TodoFlutterEngine

/**
 * FlutterFragment that makes sure its cached engine exists before attaching.
 *
 * After process death the FragmentManager restores this fragment in
 * `Activity.onCreate`, before any ViewModel ran, and a plain FlutterFragment
 * would throw because the cached engine "kurs_todo" doesn't exist in the new
 * process. Here it's started synchronously in that rare case. On a normal visit
 * TodoViewModel has already warmed the engine up, so this is a no-op.
 */
internal class TodoFlutterFragment : FlutterFragment() {

    override fun onAttach(context: Context) {
        TodoFlutterEngine.ensureStarted(context)
        super.onAttach(context)
    }
}
