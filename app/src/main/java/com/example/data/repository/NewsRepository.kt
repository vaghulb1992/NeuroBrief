package com.example.data.repository

import com.example.data.local.ArticleDao
import com.example.data.local.PreferencesStore
import com.example.data.local.UserPreferences
import com.example.data.model.NewsArticle
import com.example.data.model.TopicCatalog
import com.example.data.scraper.ArticleDeduplicator
import com.example.data.scraper.NewsScraperService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class ScrapeReport(
  val newArticlesAdded: Int,
  val duplicatesFiltered: Int,
  val sourcesSucceeded: Int,
  val sourcesAttempted: Int,
  val completedAtEpochMs: Long,
  val errorMessage: String? = null,
)

class NewsRepository(
  private val articleDao: ArticleDao,
  private val preferencesStore: PreferencesStore,
  private val scraperService: NewsScraperService,
) {
  private val refreshMutex = Mutex()

  val allArticles: Flow<List<NewsArticle>> = articleDao.observeAllArticles()
  val bookmarkedArticles: Flow<List<NewsArticle>> = articleDao.observeBookmarkedArticles()
  val preferences: Flow<UserPreferences> = preferencesStore.preferencesFlow

  fun observeArticle(articleId: Long): Flow<NewsArticle?> = articleDao.observeArticleById(articleId)

  suspend fun refreshNews(
    onProgress: ((String) -> Unit)? = null,
  ): ScrapeReport = refreshMutex.withLock {
    val prefs = preferencesStore.currentPreferences()
    val activeTopicIds = buildActiveTopicIdList(prefs)

    // Prune stale unbookmarked articles older than 48h and deselected topics
    val cutoffMs = System.currentTimeMillis() - 48L * 60L * 60L * 1000L
    articleDao.pruneStaleUnbookmarked(cutoffMs)
    if (activeTopicIds.isNotEmpty()) {
      articleDao.pruneDeselectedTopicArticles(activeTopicIds)
    }

    val scrapeOutput =
      scraperService.scrapeForPreferences(
        selectedTopicIds = prefs.selectedTopicIds,
        customKeywords = prefs.customKeywords,
        onProgress = onProgress,
      )

    if (scrapeOutput.articles.isEmpty() && scrapeOutput.sourcesSucceeded == 0) {
      return@withLock ScrapeReport(
        newArticlesAdded = 0,
        duplicatesFiltered = 0,
        sourcesSucceeded = 0,
        sourcesAttempted = scrapeOutput.sourcesAttempted,
        completedAtEpochMs = System.currentTimeMillis(),
        errorMessage = "Could not reach news feeds. Check your internet connection and tap Refresh.",
      )
    }

    onProgress?.invoke("Filtering duplicate headlines & wire stories…")

    val existingUrls = articleDao.getAllCanonicalUrls().toSet()
    val existingFingerprints = articleDao.getRecentFingerprints().toSet()
    val existingTitles = articleDao.getRecentTitles()

    val deduped =
      ArticleDeduplicator.deduplicateBatch(
        incoming = scrapeOutput.articles,
        existingCanonicalUrls = existingUrls,
        existingFingerprints = existingFingerprints,
        existingTitles = existingTitles,
      )

    val insertedIds =
      if (deduped.uniqueArticles.isNotEmpty()) {
        articleDao.insertArticles(deduped.uniqueArticles)
      } else {
        emptyList()
      }
    val addedCount = insertedIds.count { it != -1L }
    val now = System.currentTimeMillis()

    preferencesStore.recordScrapeStats(
      refreshEpochMs = now,
      duplicatesFiltered = deduped.duplicatesFiltered,
      sourcesScraped = scrapeOutput.sourcesSucceeded,
    )

    ScrapeReport(
      newArticlesAdded = addedCount,
      duplicatesFiltered = deduped.duplicatesFiltered,
      sourcesSucceeded = scrapeOutput.sourcesSucceeded,
      sourcesAttempted = scrapeOutput.sourcesAttempted,
      completedAtEpochMs = now,
    )
  }

  suspend fun loadReaderContent(article: NewsArticle): String? {
    if (!article.fullContent.isNullOrBlank()) return article.fullContent
    val (extractedBody, ogImage) = scraperService.fetchReadableArticle(article.originalUrl)
    if (!ogImage.isNullOrBlank() && article.imageUrl.isNullOrBlank()) {
      articleDao.updateImageUrl(article.id, ogImage)
    }
    if (!extractedBody.isNullOrBlank()) {
      articleDao.updateFullContent(article.id, extractedBody)
    }
    return extractedBody
  }

  suspend fun toggleBookmark(articleId: Long, currentlyBookmarked: Boolean) {
    articleDao.updateBookmark(articleId, !currentlyBookmarked)
  }

  suspend fun markAsRead(articleId: Long) {
    articleDao.markAsRead(articleId)
  }

  suspend fun toggleTopic(topicId: String) {
    preferencesStore.toggleTopic(topicId)
  }

  suspend fun addCustomKeyword(keyword: String): Boolean {
    return preferencesStore.addCustomKeyword(keyword)
  }

  suspend fun removeCustomKeyword(keyword: String) {
    preferencesStore.removeCustomKeyword(keyword)
  }

  suspend fun setHourlyRefreshEnabled(enabled: Boolean) {
    preferencesStore.setHourlyRefreshEnabled(enabled)
  }

  suspend fun setDarkEditorialTheme(dark: Boolean) {
    preferencesStore.setDarkEditorialTheme(dark)
  }

  suspend fun setReaderFontScale(scale: Float) {
    preferencesStore.setReaderFontScale(scale)
  }

  private fun buildActiveTopicIdList(prefs: UserPreferences): List<String> {
    val ids = prefs.selectedTopicIds.toMutableList()
    prefs.customKeywords.forEach { kw -> ids.add(TopicCatalog.customKeywordTopicId(kw)) }
    return ids
  }
}
