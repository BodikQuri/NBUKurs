package ua.bodikquri.kurs.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository
import ua.bodikquri.kurs.core.data.repository.OfflineFirstExchangeRatesRepository
import ua.bodikquri.kurs.core.data.repository.OfflineFirstUserDataRepository
import ua.bodikquri.kurs.core.data.repository.UserDataRepository
import java.time.Clock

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

    companion object {
        /**
         * Source of "today" for the whole app. Inject it instead of calling
         * LocalDate.now(), so tests can use Clock.fixed().
         */
        @Provides
        fun provideClock(): Clock = Clock.systemDefaultZone()
    }
}
