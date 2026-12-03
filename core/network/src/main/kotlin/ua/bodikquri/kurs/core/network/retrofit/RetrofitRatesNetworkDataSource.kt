package ua.bodikquri.kurs.core.network.retrofit

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import ua.bodikquri.kurs.core.network.RatesNetworkDataSource
import ua.bodikquri.kurs.core.network.model.NetworkExchangeRate
import ua.bodikquri.kurs.core.network.model.NetworkRateHistoryItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

internal const val NBU_BASE_URL = "https://bank.gov.ua/"

/** NBU expects dates as `yyyyMMdd`, e.g. 20261203. */
private val NbuRequestDateFormat: DateTimeFormatter = DateTimeFormatter.BASIC_ISO_DATE

internal interface NbuApi {
    // `json` is a valueless flag in the NBU API, so it is part of the static URL.
    @GET("NBUStatService/v1/statdirectory/exchange?json")
    suspend fun getRates(@Query("date") date: String?): List<NetworkExchangeRate>

    @GET("NBU_Exchange/exchange_site?sort=exchangedate&order=asc&json")
    suspend fun getRateHistory(
        @Query("valcode") currencyCode: String,
        @Query("start") start: String,
        @Query("end") end: String,
    ): List<NetworkRateHistoryItem>
}

internal fun createNbuApi(baseUrl: String, client: OkHttpClient, json: Json): NbuApi =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(NbuApi::class.java)

internal class RetrofitRatesNetworkDataSource @Inject constructor(
    private val api: NbuApi,
) : RatesNetworkDataSource {

    override suspend fun getRates(date: LocalDate?): List<NetworkExchangeRate> =
        api.getRates(date?.format(NbuRequestDateFormat))

    override suspend fun getRateHistory(
        currencyCode: String,
        from: LocalDate,
        to: LocalDate,
    ): List<NetworkExchangeRate> =
        api.getRateHistory(
            // The NBU site itself sends lowercase codes to this endpoint.
            currencyCode = currencyCode.lowercase(),
            start = from.format(NbuRequestDateFormat),
            end = to.format(NbuRequestDateFormat),
        ).map { it.asNetworkExchangeRate() }
}
