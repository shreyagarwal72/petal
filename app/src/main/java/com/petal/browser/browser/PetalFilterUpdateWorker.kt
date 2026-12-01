/*
 * PetalFilterUpdateWorker.kt
 * Keeps the ad-block filter lists fresh in the background, like Brave's automatic list updates.
 */

package com.petal.browser.browser

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

class PetalFilterUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        return try {
            // Only enabled lists are fetched. Unchanged lists answer 304 and cost almost no data,
            // and the engine is only rebuilt when a list really changed.
            runBlocking { PetalFilterSubscriptionManager.updateAllSubscriptions(applicationContext) }
            Result.success()
        } catch (_: Throwable) {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "petal_filter_list_update"
        const val FIRST_RUN_WORK_NAME = "petal_filter_list_first_download"
        private const val UPDATE_INTERVAL_HOURS = 12L

        /** Safe to call on every app start: existing schedules are kept. */
        @JvmStatic
        fun schedule(context: Context) {
            val appContext = context.applicationContext ?: context
            val workManager = WorkManager.getInstance(appContext)
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<PetalFilterUpdateWorker>(UPDATE_INTERVAL_HOURS, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .build()
            )

            // First launch, or a newly added default list: download right away instead of waiting
            // up to 12 hours for the periodic job.
            if (PetalFilterSubscriptionManager.hasMissingDownloads(appContext)) {
                workManager.enqueueUniqueWork(
                    FIRST_RUN_WORK_NAME,
                    ExistingWorkPolicy.KEEP,
                    OneTimeWorkRequestBuilder<PetalFilterUpdateWorker>()
                        .setConstraints(constraints)
                        .build()
                )
            }
        }
    }
}
