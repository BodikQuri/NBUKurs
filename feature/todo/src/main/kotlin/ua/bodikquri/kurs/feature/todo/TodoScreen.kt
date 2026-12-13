package ua.bodikquri.kurs.feature.todo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.compose.AndroidFragment
import io.flutter.embedding.android.FlutterFragment
import ua.bodikquri.kurs.feature.todo.engine.TodoFlutterEngine

/**
 * Full-screen Flutter todo list. The Flutter side draws its own app bar with a
 * back button (it calls `SystemNavigator.pop()`).
 *
 * Back handling: with `shouldAutomaticallyHandleOnBackPressed(true)` the
 * fragment registers an OnBackPressedCallback, so system back first pops
 * Flutter's own routes (bottom sheets, dialogs). When Flutter has nothing left
 * to pop, the fragment re-dispatches back to the Activity, and the NavController
 * leaves this destination. Without the flag Flutter would call
 * `Activity.finish()` and close the whole app.
 */
@Composable
internal fun TodoScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val arguments = remember {
        TodoFlutterEngine.ensureStarted(context)
        // FlutterFragment is configured through its builder, which only fills
        // the fragment's arguments. AndroidFragment instantiates the fragment
        // itself (and re-creates it after process death), so pass just those.
        FlutterFragment.withCachedEngine(TodoFlutterEngine.ID)
            .shouldAutomaticallyHandleOnBackPressed(true)
            .build<FlutterFragment>()
            .requireArguments()
    }

    AndroidFragment<FlutterFragment>(
        modifier = modifier.fillMaxSize(),
        arguments = arguments,
    )
}
