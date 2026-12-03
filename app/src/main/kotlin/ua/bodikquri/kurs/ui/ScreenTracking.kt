package ua.bodikquri.kurs.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.navigation.NavController
import ua.bodikquri.kurs.core.analytics.AnalyticsHelper
import ua.bodikquri.kurs.core.analytics.logScreenView

/**
 * Logs a screen_view every time [navController] moves to a destination.
 * Firebase can't see Compose navigation on its own, so this is done manually.
 */
@Composable
internal fun TrackScreenViews(
    navController: NavController,
    analyticsHelper: AnalyticsHelper,
) {
    DisposableEffect(navController, analyticsHelper) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            // Log a screen view event
            // https://firebase.google.com/docs/analytics/screenviews#kotlin
            analyticsHelper.logScreenView(screenNameOf(destination.route))
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
}

/**
 * Turns a type-safe route into a short, stable screen name:
 * `ua.bodikquri.kurs.feature.details.navigation.DetailsRoute/{currencyCode}` -> `Details`.
 * Arguments are dropped on purpose, so all currencies count as one screen.
 */
internal fun screenNameOf(route: String?): String =
    route
        ?.substringBefore('/')
        ?.substringBefore('?')
        ?.substringAfterLast('.')
        ?.removeSuffix("Route")
        ?.takeIf { it.isNotEmpty() }
        ?: "Unknown"
