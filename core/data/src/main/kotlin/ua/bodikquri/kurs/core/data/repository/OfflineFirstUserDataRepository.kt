package ua.bodikquri.kurs.core.data.repository

import kotlinx.coroutines.flow.Flow
import ua.bodikquri.kurs.core.datastore.KursPreferencesDataSource
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData
import javax.inject.Inject

/**
 * Thin today, but it's the seam where analytics events for settings changes
 * will be logged, so features never talk to DataStore directly.
 */
internal class OfflineFirstUserDataRepository @Inject constructor(
    private val preferences: KursPreferencesDataSource,
) : UserDataRepository {

    override val userData: Flow<UserData> = preferences.userData

    override suspend fun setThemeConfig(themeConfig: ThemeConfig) =
        preferences.setThemeConfig(themeConfig)

    override suspend fun setCurrencyFavorite(currencyCode: String, favorite: Boolean) =
        preferences.setCurrencyFavorite(currencyCode, favorite)
}
