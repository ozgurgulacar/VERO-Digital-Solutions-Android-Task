package com.marvapps.verodigitalsolutionsandroidtask.worker

import android.content.Context
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.database.AppDatabase
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.PreferenceKey
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.repository.TaskRepository

class SyncTaskWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = Preferences(applicationContext)

        val isLogin = prefs.getBoolean(PreferenceKey.IS_LOGGED_IN)

        if (isLogin) {
            val db = AppDatabase.getInstance(applicationContext)
            val taskDao = db.taskDao()
            val repository = TaskRepository(taskDao)

            repository.getAllTasksFromApi(applicationContext)

        }

        return Result.success()
    }
}

