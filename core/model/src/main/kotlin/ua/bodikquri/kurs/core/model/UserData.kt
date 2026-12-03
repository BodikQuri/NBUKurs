package ua.bodikquri.kurs.core.model

/** User settings persisted in DataStore. */
data class UserData(
    val themeConfig: ThemeConfig,
    val favoriteCurrencies: Set<String>,
)

enum class ThemeConfig {
    FOLLOW_SYSTEM,
    LIGHT,
    DARK,
}
