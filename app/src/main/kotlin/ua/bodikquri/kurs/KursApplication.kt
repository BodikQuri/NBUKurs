package ua.bodikquri.kurs

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import ua.bodikquri.kurs.core.data.sync.RatesSync
import javax.inject.Inject

/**
 * Implements [Configuration.Provider] so WorkManager creates workers through Hilt
 * (needed for @HiltWorker). The default WorkManager initializer is removed in the
 * manifest; WorkManager is initialized on demand with this configuration.
 */
@HiltAndroidApp
class KursApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        RatesSync.initialize(this)
    }
}
