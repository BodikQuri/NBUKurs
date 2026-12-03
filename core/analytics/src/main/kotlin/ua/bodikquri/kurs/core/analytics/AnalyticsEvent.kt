package ua.bodikquri.kurs.core.analytics

/**
 * A provider-independent analytics event. Features build these; only
 * [FirebaseAnalyticsHelper] knows how they map to Firebase.
 *
 * Firebase limits: names and param keys up to 40 chars ([a-zA-Z0-9_], starting
 * with a letter), string values up to 100 chars, up to 25 params per event.
 */
data class AnalyticsEvent(
    val type: String,
    val extras: List<Param> = emptyList(),
) {
    data class Param(val key: String, val value: String)

    /** Standard event types and keys. Prefer Firebase's recommended names where one exists. */
    object Types {
        const val SCREEN_VIEW = "screen_view"
        const val FAVORITE_CHANGED = "favorite_changed"
        const val HISTORY_PERIOD_SELECTED = "history_period_selected"
        const val THEME_CHANGED = "theme_changed"
    }

    object ParamKeys {
        const val SCREEN_NAME = "screen_name"
        const val CURRENCY_CODE = "currency_code"
        const val FAVORITE = "favorite"
        const val PERIOD = "period"
        const val THEME = "theme"
    }
}
