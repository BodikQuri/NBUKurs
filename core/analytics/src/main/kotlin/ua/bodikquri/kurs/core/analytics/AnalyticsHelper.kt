package ua.bodikquri.kurs.core.analytics

/**
 * The only analytics API that feature modules see. Never log personal data
 * (there is none in this app, keep it that way).
 */
interface AnalyticsHelper {
    fun logEvent(event: AnalyticsEvent)
}

fun AnalyticsHelper.logScreenView(screenName: String) {
    logEvent(
        AnalyticsEvent(
            type = AnalyticsEvent.Types.SCREEN_VIEW,
            extras = listOf(AnalyticsEvent.Param(AnalyticsEvent.ParamKeys.SCREEN_NAME, screenName)),
        ),
    )
}
