package ua.bodikquri.kurs.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import ua.bodikquri.kurs.feature.details.navigation.detailsScreen
import ua.bodikquri.kurs.feature.details.navigation.navigateToDetails
import ua.bodikquri.kurs.feature.rates.navigation.RatesRoute
import ua.bodikquri.kurs.feature.rates.navigation.ratesScreen

/**
 * Root composable: the navigation graph. Features don't know about each other;
 * navigation between them is wired here.
 */
@Composable
fun KursApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = RatesRoute,
        modifier = modifier,
    ) {
        ratesScreen(onRateClick = navController::navigateToDetails)
        detailsScreen(onBack = { navController.popBackStack() })
    }
}
