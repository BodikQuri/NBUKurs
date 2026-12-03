package ua.bodikquri.kurs.core.network.retrofit

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import java.time.LocalDate

class RetrofitRatesNetworkDataSourceTest {

    private lateinit var server: MockWebServer
    private lateinit var dataSource: RetrofitRatesNetworkDataSource

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = createNbuApi(
            baseUrl = server.url("/").toString(),
            client = OkHttpClient(),
            json = Json { ignoreUnknownKeys = true },
        )
        dataSource = RetrofitRatesNetworkDataSource(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getRates_parsesNbuResponse() = runTest {
        server.enqueue(MockResponse().setBody(SAMPLE_RESPONSE))

        val rates = dataSource.getRates()

        assertEquals(
            listOf(
                NetworkExchangeRate(840, "Долар США", 41.2345, "USD", "03.12.2026"),
                NetworkExchangeRate(978, "Євро", 44.9876, "EUR", "03.12.2026"),
            ),
            rates,
        )
    }

    @Test
    fun getRates_withoutDate_requestsTodayWithJsonFlag() = runTest {
        server.enqueue(MockResponse().setBody("[]"))

        dataSource.getRates()

        val url = server.takeRequest().requestUrl!!
        assertEquals("/NBUStatService/v1/statdirectory/exchange", url.encodedPath)
        assertEquals(true, "json" in url.queryParameterNames)
        assertNull(url.queryParameter("date"))
    }

    @Test
    fun getRates_withDate_sendsBasicIsoDate() = runTest {
        server.enqueue(MockResponse().setBody("[]"))

        dataSource.getRates(LocalDate.of(2026, 1, 5))

        val url = server.takeRequest().requestUrl!!
        assertEquals("20260105", url.queryParameter("date"))
        assertEquals(true, "json" in url.queryParameterNames)
    }

    private companion object {
        // Trimmed real response shape; "special" is an unknown field that must be ignored.
        const val SAMPLE_RESPONSE = """
            [
              {"r030":840,"txt":"Долар США","rate":41.2345,"cc":"USD","exchangedate":"03.12.2026"},
              {"r030":978,"txt":"Євро","rate":44.9876,"cc":"EUR","exchangedate":"03.12.2026","special":null}
            ]
        """
    }
}
