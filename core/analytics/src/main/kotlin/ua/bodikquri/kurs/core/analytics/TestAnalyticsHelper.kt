package ua.bodikquri.kurs.core.analytics

/**
 * Records events in memory for assertions in unit tests.
 *
 * Lives in main (not test) sources so every module's tests can use it without a
 * separate testing module; it's tiny and never bound in production.
 */
class TestAnalyticsHelper : AnalyticsHelper {

    private val _events = mutableListOf<AnalyticsEvent>()
    val events: List<AnalyticsEvent> get() = _events

    override fun logEvent(event: AnalyticsEvent) {
        _events += event
    }

    fun hasLogged(event: AnalyticsEvent): Boolean = event in _events
}
