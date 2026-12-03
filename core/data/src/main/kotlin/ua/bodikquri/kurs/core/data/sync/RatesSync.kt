package ua.bodikquri.kurs.core.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Entry point the app calls once at startup. */
object RatesSync {

    private const val UNIQUE_WORK_NAME = "RatesSync"

    /**
     * Schedules a periodic background refresh. Safe to call on every app start:
     * KEEP leaves an already scheduled request (and its timing) untouched.
     *
     * NBU sets rates once a day, so every 6 hours is plenty and still catches
     * the new rate the same day it's published.
     */
    fun initialize(context: Context) {
        val request = PeriodicWorkRequestBuilder<RatesSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
