package ua.bodikquri.kurs.feature.todo.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import ua.bodikquri.kurs.feature.todo.TodoRouteScreen

/** Todo list implemented in Flutter (flutter_todo module, add-to-app). */
@Serializable
data object TodoRoute

fun NavController.navigateToTodo() {
    navigate(TodoRoute) {
        launchSingleTop = true
    }
}

/**
 * No onBack parameter: leaving the screen goes through the system back
 * dispatcher (see TodoScreen), both for the gesture and for Flutter's own
 * back button.
 */
fun NavGraphBuilder.todoScreen() {
    composable<TodoRoute> {
        TodoRouteScreen()
    }
}
