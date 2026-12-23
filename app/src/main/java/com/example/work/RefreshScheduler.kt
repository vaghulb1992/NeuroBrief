package com.example.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object RefreshScheduler {
  const val UNIQUE_HOURLY_WORK_NAME = "neurobrief_hourly_news_scrape"
  const val REFRESH_INTERVAL_MS = 60L * 60L * 1000L

  fun scheduleHourlyRefresh(context: Context, forceUpdate: Boolean = false) {
    val constraints =
      Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val request =
      PeriodicWorkRequestBuilder<NewsRefreshWorker>(
          repeatInterval = 1,
          repeatIntervalTimeUnit = TimeUnit.HOURS,
          flexTimeInterval = 10,
          flexTimeIntervalUnit = TimeUnit.MINUTES,
        )
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
        .build()

    WorkManager.getInstance(context.applicationContext)
      .enqueueUniquePeriodicWork(
        UNIQUE_HOURLY_WORK_NAME,
        if (forceUpdate) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
  }

  fun cancelHourlyRefresh(context: Context) {
    WorkManager.getInstance(context.applicationContext)
      .cancelUniqueWork(UNIQUE_HOURLY_WORK_NAME)
  }
}
