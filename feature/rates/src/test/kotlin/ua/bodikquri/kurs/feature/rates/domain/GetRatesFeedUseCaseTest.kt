package ua.bodikquri.kurs.feature.rates.domain

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ua.bodikquri.kurs.core.model.ExchangeRate
import ua.bodikquri.kurs.feature.rates.testdoubles.FakeExchangeRatesRepository
import ua.bodikquri.kurs.feature.rates.testdoubles.FakeUserDataRepository
import java.time.LocalDate

class GetRatesFeedUseCaseTest {

    private val ratesRepository = FakeExchangeRatesRepository()
    private val userDataRepository = FakeUserDataRepository(favorites = setOf("USD"))
    private val subject = GetRatesFeedUseCase(ratesRepository, userDataRepository)

    @Test
    fun emptyCache_givesNullDateAndNoRates() = runTest {
        val feed = subject().first()

        assertNull(feed.date)
        assertEquals(emptyList<UserExchangeRate>(), feed.favorites + feed.others)
    }

    @Test
    fun splitsFavoritesFromOthers_keepingOrder() = runTest {
        ratesRepository.setCachedRates(listOf(EUR, PLN, USD))

        val feed = subject().first()

        assertEquals(DATE, feed.date)
        assertEquals(listOf(UserExchangeRate(USD, isFavorite = true)), feed.favorites)
        assertEquals(
            listOf(UserExchangeRate(EUR, isFavorite = false), UserExchangeRate(PLN, isFavorite = false)),
            feed.others,
        )
    }

    @Test
    fun favoriteChange_updatesFeed() = runTest {
        ratesRepository.setCachedRates(listOf(EUR, USD))

        userDataRepository.setCurrencyFavorite("EUR", favorite = true)

        assertEquals(listOf("EUR", "USD"), subject().first().favorites.map { it.rate.currencyCode })
    }

    private companion object {
        val DATE: LocalDate = LocalDate.of(2026, 12, 3)
        val EUR = ExchangeRate("EUR", 978, "Євро", 44.98, DATE)
        val PLN = ExchangeRate("PLN", 985, "Злотий", 10.45, DATE)
        val USD = ExchangeRate("USD", 840, "Долар США", 41.23, DATE)
    }
}
