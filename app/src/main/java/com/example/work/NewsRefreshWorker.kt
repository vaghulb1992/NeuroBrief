package com.example.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.NeuroBriefDatabase
import com.example.data.local.PreferencesStore
import com.example.data.repository.NewsRepository
import com.example.data.scraper.NewsScraperService

class NewsRefreshWorker(
  appContext: Context,
  workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    return try {
      val db = NeuroBriefDatabase.getInstance(applicationContext)
      val prefs = PreferencesStore(applicationContext)
      val repo = NewsRepository(db.articleDao(), prefs, NewsScraperService())
      val report = repo.refreshNews()
      if (report.sourcesSucceeded > 0 || report.errorMessage == null) {
        Result.success()
      } else {
        Result.retry()
      }
    } catch (_: Exception) {
      Result.retry()
    }
  }
}
