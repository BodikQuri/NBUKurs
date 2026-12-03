package ua.bodikquri.kurs.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import ua.bodikquri.kurs.core.model.ThemeConfig
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class KursPreferencesDataSourceTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val testScope = TestScope(UnconfinedTestDispatcher())
    private lateinit var subject: KursPreferencesDataSource

    @Before
    fun setUp() {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = testScope.backgroundScope,
            produceFile = { File(tmpFolder.root, "test.preferences_pb") },
        )
        subject = KursPreferencesDataSource(dataStore)
    }

    @Test
    fun defaults_whenNothingStored() = testScope.runTest {
        val userData = subject.userData.first()

        assertEquals(ThemeConfig.FOLLOW_SYSTEM, userData.themeConfig)
        assertEquals(KursPreferencesDataSource.DEFAULT_FAVORITES, userData.favoriteCurrencies)
    }

    @Test
    fun setThemeConfig_isPersisted() = testScope.runTest {
        subject.setThemeConfig(ThemeConfig.DARK)

        assertEquals(ThemeConfig.DARK, subject.userData.first().themeConfig)
    }

    @Test
    fun setCurrencyFavorite_addsAndRemovesStartingFromDefaults() = testScope.runTest {
        subject.setCurrencyFavorite("PLN", favorite = true)
        assertEquals(setOf("USD", "EUR", "PLN"), subject.userData.first().favoriteCurrencies)

        subject.setCurrencyFavorite("USD", favorite = false)
        assertEquals(setOf("EUR", "PLN"), subject.userData.first().favoriteCurrencies)
    }

    @Test
    fun removingAllFavorites_keepsEmptySet_notDefaults() = testScope.runTest {
        subject.setCurrencyFavorite("USD", favorite = false)
        subject.setCurrencyFavorite("EUR", favorite = false)

        assertEquals(emptySet<String>(), subject.userData.first().favoriteCurrencies)
    }
}
