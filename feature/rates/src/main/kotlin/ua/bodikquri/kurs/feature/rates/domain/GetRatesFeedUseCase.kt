package ua.bodikquri.kurs.feature.rates.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import ua.bodikquri.kurs.core.model.ExchangeRate
import java.time.LocalDate
import javax.inject.Inject

/** A rate together with the user's favorite flag. */
data class UserExchangeRate(
    val rate: ExchangeRate,
    val isFavorite: Boolean,
)

/**
 * Latest rates split into the user's favorites and everything else.
 *
 * @property date the date of the rates, or null if nothing is cached yet.
 */
data class RatesFeed(
    val date: LocalDate?,
    val favorites: List<UserExchangeRate>,
    val others: List<UserExchangeRate>,
)

/**
 * Combines cached rates with the user's favorites. Lives in this feature until
 * another feature needs it; then it moves to a shared domain module.
 */
class GetRatesFeedUseCase @Inject constructor(
    private val ratesRepository: ExchangeRatesRepository,
    private val userDataRepository: UserDataRepository,
) {
    operator fun invoke(): Flow<RatesFeed> = combine(
        ratesRepository.observeLatestRates(),
        userDataRepository.userData,
    ) { rates, userData ->
        val (favorites, others) = rates
            .map { UserExchangeRate(it, isFavorite = it.currencyCode in userData.favoriteCurrencies) }
            .partition { it.isFavorite }
        RatesFeed(
            date = rates.firstOrNull()?.date,
            favorites = favorites,
            others = others,
        )
    }
}
