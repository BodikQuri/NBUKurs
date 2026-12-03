package ua.bodikquri.kurs.feature.rates.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import ua.bodikquri.kurs.feature.rates.RatesRouteScreen

/** Type-safe route of the rates list. */
@Serializable
data object RatesRoute

fun NavGraphBuilder.ratesScreen() {
    composable<RatesRoute> {
        RatesRouteScreen()
    }
}
