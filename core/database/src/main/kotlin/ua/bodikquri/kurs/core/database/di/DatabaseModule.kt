package ua.bodikquri.kurs.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ua.bodikquri.kurs.core.database.KursDatabase
import ua.bodikquri.kurs.core.database.dao.ExchangeRateDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KursDatabase =
        Room.databaseBuilder(context, KursDatabase::class.java, "kurs-database").build()

    @Provides
    fun provideExchangeRateDao(database: KursDatabase): ExchangeRateDao =
        database.exchangeRateDao()
}
