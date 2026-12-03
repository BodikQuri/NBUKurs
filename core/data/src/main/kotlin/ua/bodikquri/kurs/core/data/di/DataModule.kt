package ua.bodikquri.kurs.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.data.repository.OfflineFirstExchangeRatesRepository
import ua.bodikquri.kurs.core.data.repository.OfflineFirstUserDataRepository
import ua.bodikquri.kurs.core.data.repository.UserDataRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    abstract fun bindExchangeRatesRepository(
        impl: OfflineFirstExchangeRatesRepository,
    ): ExchangeRatesRepository

    @Binds
    abstract fun bindUserDataRepository(
        impl: OfflineFirstUserDataRepository,
    ): UserDataRepository
}
