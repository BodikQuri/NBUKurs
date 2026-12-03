package ua.bodikquri.kurs.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData
import javax.inject.Inject

/** Reads and writes user settings stored in Preferences DataStore. */
class KursPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val userData: Flow<UserData> = dataStore.data.map { prefs ->
        UserData(
            themeConfig = prefs[Keys.THEME_CONFIG]
                ?.let { stored -> ThemeConfig.entries.firstOrNull { it.name == stored } }
                ?: ThemeConfig.FOLLOW_SYSTEM,
            // A missing key means "never changed": show the most popular currencies.
            // An empty stored set means the user removed all favorites.
            favoriteCurrencies = prefs[Keys.FAVORITE_CURRENCIES] ?: DEFAULT_FAVORITES,
        )
    }

    suspend fun setThemeConfig(themeConfig: ThemeConfig) {
        dataStore.edit { it[Keys.THEME_CONFIG] = themeConfig.name }
    }

    suspend fun setCurrencyFavorite(currencyCode: String, favorite: Boolean) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_CURRENCIES] ?: DEFAULT_FAVORITES
            prefs[Keys.FAVORITE_CURRENCIES] =
                if (favorite) current + currencyCode else current - currencyCode
        }
    }

    private object Keys {
        // Enum is stored by name, so reordering ThemeConfig doesn't break saved data.
        val THEME_CONFIG = stringPreferencesKey("theme_config")
        val FAVORITE_CURRENCIES = stringSetPreferencesKey("favorite_currencies")
    }

    companion object {
        val DEFAULT_FAVORITES: Set<String> = setOf("USD", "EUR")
    }
}
