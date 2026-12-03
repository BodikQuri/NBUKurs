package ua.bodikquri.kurs.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenNameTest {

    @Test
    fun objectRoute_isShortName() {
        assertEquals("Rates", screenNameOf("ua.bodikquri.kurs.feature.rates.navigation.RatesRoute"))
    }

    @Test
    fun routeWithArguments_dropsArguments() {
        assertEquals(
            "Details",
            screenNameOf("ua.bodikquri.kurs.feature.details.navigation.DetailsRoute/{currencyCode}"),
        )
        assertEquals("Search", screenNameOf("a.b.SearchRoute?query={query}"))
    }

    @Test
    fun missingRoute_isUnknown() {
        assertEquals("Unknown", screenNameOf(null))
        assertEquals("Unknown", screenNameOf("a.b.Route"))
    }
}
