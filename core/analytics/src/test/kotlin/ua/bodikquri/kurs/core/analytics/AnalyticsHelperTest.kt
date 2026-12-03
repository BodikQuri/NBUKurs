package ua.bodikquri.kurs.core.analytics

import org.junit.Assert.assertEquals
import org.junit.Test

class AnalyticsHelperTest {

    @Test
    fun logScreenView_buildsStandardScreenViewEvent() {
        val helper = TestAnalyticsHelper()

        helper.logScreenView("Rates")

        assertEquals(
            listOf(
                AnalyticsEvent(
                    type = "screen_view",
                    extras = listOf(AnalyticsEvent.Param("screen_name", "Rates")),
                ),
            ),
            helper.events,
        )
    }
}
