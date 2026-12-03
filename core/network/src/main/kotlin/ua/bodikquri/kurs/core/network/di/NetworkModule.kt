package ua.bodikquri.kurs.core.network.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import ua.bodikquri.kurs.core.network.RatesNetworkDataSource
import ua.bodikquri.kurs.core.network.retrofit.NBU_BASE_URL
import ua.bodikquri.kurs.core.network.retrofit.NbuApi
import ua.bodikquri.kurs.core.network.retrofit.RetrofitRatesNetworkDataSource
import ua.bodikquri.kurs.core.network.retrofit.createNbuApi
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkModule {

    @Binds
    abstract fun bindRatesNetworkDataSource(
        impl: RetrofitRatesNetworkDataSource,
    ): RatesNetworkDataSource

    companion object {
        @Provides
        @Singleton
        fun provideJson(): Json = Json {
            // Don't break if NBU adds new fields.
            ignoreUnknownKeys = true
        }

        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        @Provides
        @Singleton
        fun provideNbuApi(client: OkHttpClient, json: Json): NbuApi =
            createNbuApi(NBU_BASE_URL, client, json)
    }
}
