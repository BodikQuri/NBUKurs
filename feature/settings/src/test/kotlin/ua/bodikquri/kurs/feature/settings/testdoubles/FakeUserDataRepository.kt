package ua.bodikquri.kurs.feature.settings.testdoubles

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData

class FakeUserDataRepository(
    themeConfig: ThemeConfig = ThemeConfig.FOLLOW_SYSTEM,
) : UserDataRepository {

    private val state = MutableStateFlow(UserData(themeConfig, setOf("USD", "EUR")))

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
