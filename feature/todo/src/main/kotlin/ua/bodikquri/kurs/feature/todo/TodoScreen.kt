package ua.bodikquri.kurs.feature.todo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.compose.AndroidFragment
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.flutter.embedding.android.FlutterFragment
import ua.bodikquri.kurs.feature.todo.engine.TodoFlutterEngine

@Composable
internal fun TodoRouteScreen(
    modifier: Modifier = Modifier,
    viewModel: TodoViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TodoScreen(uiState = uiState, modifier = modifier)
}

/**
 * Full-screen Flutter todo list. The Flutter side draws its own app bar with a
 * back button (it calls `SystemNavigator.pop()`).
 *
 * Splash: while the engine starts ([TodoUiState.Starting]) only [TodoSplash] is
 * shown; once it runs, the fragment is added underneath and the splash fades
 * out on Flutter's first frame. The splash is part of this destination, not a
 * separate one, so back during loading simply leaves the screen.
 *
 * Back handling: with `shouldAutomaticallyHandleOnBackPressed(true)` the
 * fragment registers an OnBackPressedCallback, so system back first pops
 * Flutter's own routes (bottom sheets, dialogs). When Flutter has nothing left
 * to pop, the fragment re-dispatches back to the Activity, and the NavController
 * leaves this destination. Without the flag Flutter would call
 * `Activity.finish()` and close the whole app.
 */
@Composable
internal fun TodoScreen(uiState: TodoUiState, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uiState is TodoUiState.Running) {
            val arguments = remember {
                // FlutterFragment is configured through its builder, which only
                // fills the fragment's arguments. AndroidFragment instantiates the
                // fragment itself (and re-creates it after process death), so
                // pass just those.
                FlutterFragment.withCachedEngine(TodoFlutterEngine.ID)
                    .shouldAutomaticallyHandleOnBackPressed(true)
                    .build<FlutterFragment>()
                    .requireArguments()
            }
            AndroidFragment<TodoFlutterFragment>(
                modifier = Modifier.fillMaxSize(),
                arguments = arguments,
            )
        }

        AnimatedVisibility(
            visible = uiState !is TodoUiState.Running || !uiState.flutterUiDisplayed,
            enter = EnterTransition.None,
            exit = fadeOut(),
        ) {
            TodoSplash(failed = uiState is TodoUiState.Failed)
        }
    }
}
