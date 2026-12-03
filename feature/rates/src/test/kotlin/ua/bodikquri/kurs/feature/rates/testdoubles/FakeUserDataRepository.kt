package ua.bodikquri.kurs.feature.rates.testdoubles

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData

class FakeUserDataRepository(
    favorites: Set<String> = setOf("USD", "EUR"),
) : UserDataRepository {

    private val state = MutableStateFlow(UserData(ThemeConfig.FOLLOW_SYSTEM, favorites))

    override val userData: Flow<UserData> = state

    override suspend fun setThemeConfig(themeConfig: ThemeConfig) {
        state.update { it.copy(themeConfig = themeConfig) }
    }

    override suspend fun setCurrencyFavorite(currencyCode: String, favorite: Boolean) {
        state.update {
            val favorites = if (favorite) it.favoriteCurrencies + currencyCode else it.favoriteCurrencies - currencyCode
            it.copy(favoriteCurrencies = favorites)
        }
    }
}
