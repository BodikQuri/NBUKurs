package ua.bodikquri.kurs.feature.rates.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import ua.bodikquri.kurs.feature.rates.RatesRouteScreen

/** Type-safe route of the rates list. */
@Serializable
data object RatesRoute

/**
 * @param onRateClick called with the currency code; the app decides where to go,
 * so this feature doesn't depend on the details feature.
 */
fun NavGraphBuilder.ratesScreen(
    onRateClick: (currencyCode: String) -> Unit,
    onTodoClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    composable<RatesRoute> {
        RatesRouteScreen(
            onRateClick = onRateClick,
            onTodoClick = onTodoClick,
            onSettingsClick = onSettingsClick,
        )
    }
}
