package com.marvapps.verodigitalsolutionsandroidtask
import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.marvapps.verodigitalsolutionsandroidtask.worker.SyncTaskWorker
import java.util.concurrent.TimeUnit


class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleHourlyWork()
    }

    private fun scheduleHourlyWork() {
        val workRequest = PeriodicWorkRequestBuilder<SyncTaskWorker>(1, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "syncTasks",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

}