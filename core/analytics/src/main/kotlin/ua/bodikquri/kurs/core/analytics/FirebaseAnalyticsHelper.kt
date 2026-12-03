package ua.bodikquri.kurs.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject

/** Sends [AnalyticsEvent]s to Google Analytics for Firebase. */
internal class FirebaseAnalyticsHelper @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics,
) : AnalyticsHelper {

    override fun logEvent(event: AnalyticsEvent) {
        val params = Bundle().apply {
            event.extras.forEach { param ->
                // Firebase silently drops values longer than 100 chars.
                putString(param.key.take(40), param.value.take(100))
            }
        }
        // Log an event (screen_view maps to FirebaseAnalytics.Event.SCREEN_VIEW)
        // https://firebase.google.com/docs/analytics/events
        // https://firebase.google.com/docs/analytics/screenviews#kotlin
        firebaseAnalytics.logEvent(event.type, params)
    }
}
