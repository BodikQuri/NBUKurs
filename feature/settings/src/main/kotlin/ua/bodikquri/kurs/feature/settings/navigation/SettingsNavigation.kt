package ua.bodikquri.kurs.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import ua.bodikquri.kurs.feature.settings.SettingsRouteScreen

@Serializable
data object SettingsRoute

fun NavController.navigateToSettings() {
    navigate(SettingsRoute) {
        // Tapping the gear twice quickly must not stack two settings screens.
        launchSingleTop = true
    }
}

fun NavGraphBuilder.settingsScreen(onBack: () -> Unit) {
    composable<SettingsRoute> {
        SettingsRouteScreen(onBack = onBack)
    }
}
