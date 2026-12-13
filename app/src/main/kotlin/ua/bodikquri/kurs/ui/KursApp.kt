package ua.bodikquri.kurs.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import ua.bodikquri.kurs.core.analytics.AnalyticsHelper
import ua.bodikquri.kurs.feature.details.navigation.detailsScreen
import ua.bodikquri.kurs.feature.details.navigation.navigateToDetails
import ua.bodikquri.kurs.feature.rates.navigation.RatesRoute
import ua.bodikquri.kurs.feature.rates.navigation.ratesScreen
import ua.bodikquri.kurs.feature.settings.navigation.navigateToSettings
import ua.bodikquri.kurs.feature.settings.navigation.settingsScreen
import ua.bodikquri.kurs.feature.todo.navigation.navigateToTodo
import ua.bodikquri.kurs.feature.todo.navigation.todoScreen

/**
 * Root composable: the navigation graph. Features don't know about each other;
 * navigation between them is wired here.
 */
@Composable
fun KursApp(
    analyticsHelper: AnalyticsHelper,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navigateBack: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = RatesRoute,
        modifier = modifier,
    ) {
        ratesScreen(
            onRateClick = navController::navigateToDetails,
            onTodoClick = navController::navigateToTodo,
            onSettingsClick = navController::navigateToSettings,
        )
        detailsScreen(onBack = navigateBack)
        settingsScreen(onBack = navigateBack)
        todoScreen()
    }

    TrackScreenViews(navController, analyticsHelper)
}
