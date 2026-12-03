package ua.bodikquri.kurs.core.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import ua.bodikquri.kurs.core.datastore.KursPreferencesDataSource
import ua.bodikquri.kurs.core.model.ThemeConfig
import ua.bodikquri.kurs.core.model.UserData
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class OfflineFirstUserDataRepositoryTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val testScope = TestScope(UnconfinedTestDispatcher())
    private lateinit var subject: OfflineFirstUserDataRepository

    @Before
    fun setUp() {
        // A real DataStore on a temp file: simpler and more faithful than a fake.
        val dataStore = PreferenceDataStoreFactory.create(
            scope = testScope.backgroundScope,
            produceFile = { File(tmpFolder.root, "test.preferences_pb") },
        )
        subject = OfflineFirstUserDataRepository(KursPreferencesDataSource(dataStore))
    }

    @Test
    fun userData_emitsEveryChange() = testScope.runTest {
        subject.userData.test {
            assertEquals(UserData(ThemeConfig.FOLLOW_SYSTEM, setOf("USD", "EUR")), awaitItem())

            subject.setThemeConfig(ThemeConfig.LIGHT)
            assertEquals(UserData(ThemeConfig.LIGHT, setOf("USD", "EUR")), awaitItem())

            subject.setCurrencyFavorite("GBP", favorite = true)
            assertEquals(UserData(ThemeConfig.LIGHT, setOf("USD", "EUR", "GBP")), awaitItem())
        }
    }
}
