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

    @Test
    fun getRateHistory_sendsRangeAndLowercaseCode() = runTest {
        server.enqueue(MockResponse().setBody("[]"))

        dataSource.getRateHistory("USD", LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 3))

        val url = server.takeRequest().requestUrl!!
        assertEquals("/NBU_Exchange/exchange_site", url.encodedPath)
        assertEquals("usd", url.queryParameter("valcode"))
        assertEquals("20261125", url.queryParameter("start"))
        assertEquals("20261203", url.queryParameter("end"))
        assertEquals("asc", url.queryParameter("order"))
        assertEquals(true, "json" in url.queryParameterNames)
    }

    @Test
    fun getRateHistory_usesRatePerUnit() = runTest {
        server.enqueue(MockResponse().setBody(HISTORY_RESPONSE))

        val rates = dataSource.getRateHistory("JPY", LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 3))

        assertEquals(
            listOf(
                NetworkExchangeRate(392, "Єна", 0.29, "JPY", "02.12.2026"),
                NetworkExchangeRate(392, "Єна", 0.291, "JPY", "03.12.2026"),
            ),
            rates,
        )
    }

    private companion object {
        // History response: `rate` is for `units` (10 here); `rate_per_unit` is what we store.
        const val HISTORY_RESPONSE = """
            [
              {"exchangedate":"02.12.2026","r030":392,"cc":"JPY","txt":"Єна","enname":"Yen","rate":2.9,"units":10,"rate_per_unit":0.29,"group":"2","calcdate":"01.12.2026","special":"N"},
              {"exchangedate":"03.12.2026","r030":392,"cc":"JPY","txt":"Єна","enname":"Yen","rate":2.91,"units":10,"rate_per_unit":0.291,"group":"2","calcdate":"02.12.2026","special":"N"}
            ]
        """

        // Trimmed real response shape; "special" is an unknown field that must be ignored.
        const val SAMPLE_RESPONSE = """
            [
              {"r030":840,"txt":"Долар США","rate":41.2345,"cc":"USD","exchangedate":"03.12.2026"},
              {"r030":978,"txt":"Євро","rate":44.9876,"cc":"EUR","exchangedate":"03.12.2026","special":null}
            ]
        """
    }
}
