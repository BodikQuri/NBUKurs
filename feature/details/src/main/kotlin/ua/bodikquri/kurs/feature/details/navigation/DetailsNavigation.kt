package ua.bodikquri.kurs.feature.details.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import ua.bodikquri.kurs.feature.details.DetailsRouteScreen

/**
 * Type-safe route of a currency's details.
 * Renaming [currencyCode] requires updating DetailsViewModel.CURRENCY_CODE_KEY.
 */
@Serializable
data class DetailsRoute(val currencyCode: String)

fun NavController.navigateToDetails(currencyCode: String) {
    navigate(DetailsRoute(currencyCode))
}

fun NavGraphBuilder.detailsScreen(onBack: () -> Unit) {
    composable<DetailsRoute> {
        DetailsRouteScreen(onBack = onBack)
    }
}
