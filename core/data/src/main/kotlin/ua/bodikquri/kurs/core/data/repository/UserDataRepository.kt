package ua.bodikquri.kurs.core.data.repository

import kotlinx.coroutines.flow.Flow
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData

interface UserDataRepository {
    val userData: Flow<UserData>

    suspend fun setThemeConfig(themeConfig: ThemeConfig)

    suspend fun setCurrencyFavorite(currencyCode: String, favorite: Boolean)
}
