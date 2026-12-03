package ua.bodikquri.kurs.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import ua.bodikquri.kurs.core.data.repository.ExchangeRatesRepository

/**
 * Keeps the cache fresh in the background, so the app opens with today's rates
 * even without a network at that moment.
 */
@HiltWorker
internal class RatesSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val ratesRepository: ExchangeRatesRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        ratesRepository.refresh()
        Result.success()
    } catch (e: CancellationException) {
        // WorkManager stopped us (constraints lost, app updated...); it reschedules itself.
        throw e
    } catch (e: Exception) {
        // Network/HTTP/parsing error: let WorkManager back off and try again, but
        // don't hammer the API forever; the next periodic run will try anyway.
        if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
    }

    private companion object {
        const val MAX_ATTEMPTS = 3
    }
}
