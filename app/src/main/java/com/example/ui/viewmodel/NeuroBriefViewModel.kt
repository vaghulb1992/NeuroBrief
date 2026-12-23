package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NeuroBriefDatabase
import com.example.data.local.PreferencesStore
import com.example.data.local.UserPreferences
import com.example.data.model.NewsArticle
import com.example.data.model.TopicCatalog
import com.example.data.repository.NewsRepository
import com.example.data.scraper.ArticleDeduplicator
import com.example.data.scraper.NewsScraperService
import com.example.work.RefreshScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppDestination {
  FLIP,
  TOPICS,
  SAVED,
}

data class TopicFilterChip(
  val id: String,
  val label: String,
  val isCustomKeyword: Boolean = false,
)

data class ReaderState(
  val article: NewsArticle,
  val isLoadingFullText: Boolean = false,
  val extractedBody: String? = null,
)

data class NeuroBriefUiState(
  val articles: List<NewsArticle> = emptyList(),
  val filteredArticles: List<NewsArticle> = emptyList(),
  val bookmarkedArticles: List<NewsArticle> = emptyList(),
  val preferences: UserPreferences = UserPreferences(),
  val activeFilterId: String = FILTER_ALL,
  val filterChips: List<TopicFilterChip> = listOf(TopicFilterChip(FILTER_ALL, "For You")),
  val isRefreshing: Boolean = false,
  val refreshStatusText: String? = null,
  val errorMessage: String? = null,
  val minutesUntilNextRefresh: Int = 60,
  val nextRefreshClockLabel: String = "",
  val activeReader: ReaderState? = null,
  val hasPendingTopicChanges: Boolean = false,
) {
  companion object {
    const val FILTER_ALL = "all"
  }
}

class NeuroBriefViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: NewsRepository
  private val activeFilterId = MutableStateFlow(NeuroBriefUiState.FILTER_ALL)
  private val isRefreshing = MutableStateFlow(false)
  private val refreshStatusText = MutableStateFlow<String?>(null)
  private val errorMessage = MutableStateFlow<String?>(null)
  private val currentTimeMs = MutableStateFlow(System.currentTimeMillis())
  private val activeReader = MutableStateFlow<ReaderState?>(null)
  private val hasPendingTopicChanges = MutableStateFlow(false)

  val uiState: StateFlow<NeuroBriefUiState>

  init {
    val db = NeuroBriefDatabase.getInstance(application)
    val prefsStore = PreferencesStore(application)
    repository = NewsRepository(db.articleDao(), prefsStore, NewsScraperService())

    val dataFlow =
      combine(
        repository.allArticles,
        repository.bookmarkedArticles,
        repository.preferences,
        activeFilterId,
      ) { all, bookmarked, prefs, filterId ->
        QuadData(all, bookmarked, prefs, filterId)
      }

    val statusFlow =
      combine(
        isRefreshing,
        refreshStatusText,
        errorMessage,
        currentTimeMs,
        activeReader,
        hasPendingTopicChanges,
      ) { values ->
        StatusData(
          isRefreshing = values[0] as Boolean,
          refreshStatusText = values[1] as String?,
          errorMessage = values[2] as String?,
          nowMs = values[3] as Long,
          reader = values[4] as ReaderState?,
          pendingChanges = values[5] as Boolean,
        )
      }

    uiState =
      combine(dataFlow, statusFlow) { data, status ->
        val activeTopicIds = buildSet {
          addAll(data.prefs.selectedTopicIds)
          data.prefs.customKeywords.forEach { add(TopicCatalog.customKeywordTopicId(it)) }
        }

        val eligible = deduplicateForDisplay(data.all.filter { it.topicId in activeTopicIds })

        val chips = buildList {
          add(TopicFilterChip(NeuroBriefUiState.FILTER_ALL, "For You"))
          TopicCatalog.allTopics
            .filter { it.id in data.prefs.selectedTopicIds }
            .forEach { add(TopicFilterChip(it.id, it.name)) }
          data.prefs.customKeywords.sorted().forEach { kw ->
            add(
              TopicFilterChip(
                id = TopicCatalog.customKeywordTopicId(kw),
                label = "#$kw",
                isCustomKeyword = true,
              )
            )
          }
        }

        val resolvedFilter =
          if (chips.any { it.id == data.filterId }) data.filterId else NeuroBriefUiState.FILTER_ALL

        val filtered =
          if (resolvedFilter == NeuroBriefUiState.FILTER_ALL) {
            interleaveByTopic(eligible)
          } else {
            eligible.filter { it.topicId == resolvedFilter }
          }

        val syncedReader =
          status.reader?.let { currentReader ->
            val updated = data.all.firstOrNull { it.id == currentReader.article.id }
            if (updated != null) {
              currentReader.copy(
                article = updated,
                extractedBody = currentReader.extractedBody ?: updated.fullContent,
              )
            } else {
              currentReader
            }
          }

        val nextRefreshEpoch =
          if (data.prefs.lastRefreshEpochMs > 0L) {
            data.prefs.lastRefreshEpochMs + RefreshScheduler.REFRESH_INTERVAL_MS
          } else {
            status.nowMs + RefreshScheduler.REFRESH_INTERVAL_MS
          }
        val remainingMs = (nextRefreshEpoch - status.nowMs).coerceAtLeast(0L)
        val remainingMinutes = ((remainingMs + 59_999L) / 60_000L).toInt().coerceIn(0, 60)
        val nextClock = SimpleDateFormat("h:mm a", Locale.US).format(Date(nextRefreshEpoch))

        NeuroBriefUiState(
          articles = eligible,
          filteredArticles = filtered,
          bookmarkedArticles = data.bookmarked,
          preferences = data.prefs,
          activeFilterId = resolvedFilter,
          filterChips = chips,
          isRefreshing = status.isRefreshing,
          refreshStatusText = status.refreshStatusText,
          errorMessage = status.errorMessage,
          minutesUntilNextRefresh = remainingMinutes,
          nextRefreshClockLabel = nextClock,
          activeReader = syncedReader,
          hasPendingTopicChanges = status.pendingChanges,
        )
      }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NeuroBriefUiState(),
      )

    bootstrapHourlyAndInitialScrape()
    startCountdownTicker()
  }

  private fun bootstrapHourlyAndInitialScrape() {
    viewModelScope.launch {
      var didBootstrap = false
      repository.preferences.collect { current ->
        if (!didBootstrap) {
          didBootstrap = true
          if (current.hourlyRefreshEnabled) {
            RefreshScheduler.scheduleHourlyRefresh(getApplication(), forceUpdate = false)
          }
          val ageMs = System.currentTimeMillis() - current.lastRefreshEpochMs
          if (current.lastRefreshEpochMs == 0L || ageMs >= RefreshScheduler.REFRESH_INTERVAL_MS) {
            refreshNow()
          }
        }
      }
    }
  }

  private fun startCountdownTicker() {
    viewModelScope.launch {
      while (isActive) {
        delay(30_000L)
        checkHourlyRefreshIfDue()
      }
    }
  }

  fun checkHourlyRefreshIfDue() {
    viewModelScope.launch {
      val now = System.currentTimeMillis()
      currentTimeMs.value = now
      val prefs = repository.preferences.first()
      if (
        prefs.hourlyRefreshEnabled &&
          !isRefreshing.value &&
          (prefs.lastRefreshEpochMs == 0L ||
            now - prefs.lastRefreshEpochMs >= RefreshScheduler.REFRESH_INTERVAL_MS)
      ) {
        refreshNow()
      }
    }
  }

  fun selectFilter(filterId: String) {
    activeFilterId.value = filterId
  }

  fun refreshNow() {
    if (isRefreshing.value) return
    viewModelScope.launch {
      isRefreshing.value = true
      errorMessage.value = null
      hasPendingTopicChanges.value = false
      refreshStatusText.value = "Scanning live news sources…"
      val report =
        repository.refreshNews(
          onProgress = { msg -> refreshStatusText.value = msg },
        )
      isRefreshing.value = false
      currentTimeMs.value = System.currentTimeMillis()
      if (report.errorMessage != null) {
        errorMessage.value = report.errorMessage
        refreshStatusText.value = null
      } else {
        refreshStatusText.value =
          if (report.newArticlesAdded > 0) {
            "+${report.newArticlesAdded} fresh stories • ${report.duplicatesFiltered} dupes cut"
          } else {
            "Up to date • ${report.duplicatesFiltered} dupes cut"
          }
        delay(3_500L)
        refreshStatusText.value = null
      }
    }
  }

  fun dismissError() {
    errorMessage.value = null
  }

  fun toggleTopic(topicId: String) {
    viewModelScope.launch {
      repository.toggleTopic(topicId)
      hasPendingTopicChanges.value = true
    }
  }

  fun addCustomKeyword(keyword: String) {
    viewModelScope.launch {
      val added = repository.addCustomKeyword(keyword)
      if (added) {
        hasPendingTopicChanges.value = true
        refreshNow()
      }
    }
  }

  fun removeCustomKeyword(keyword: String) {
    viewModelScope.launch {
      repository.removeCustomKeyword(keyword)
      hasPendingTopicChanges.value = true
    }
  }

  fun toggleBookmark(article: NewsArticle) {
    viewModelScope.launch {
      repository.toggleBookmark(article.id, article.isBookmarked)
    }
  }

  fun openArticle(article: NewsArticle) {
    activeReader.value =
      ReaderState(
        article = article,
        isLoadingFullText = article.fullContent.isNullOrBlank(),
        extractedBody = article.fullContent,
      )
    viewModelScope.launch {
      repository.markAsRead(article.id)
      if (article.fullContent.isNullOrBlank()) {
        val body = repository.loadReaderContent(article)
        val current = activeReader.value
        if (current != null && current.article.id == article.id) {
          activeReader.value = current.copy(isLoadingFullText = false, extractedBody = body)
        }
      }
    }
  }

  fun closeReader() {
    activeReader.value = null
  }

  fun setHourlyRefreshEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.setHourlyRefreshEnabled(enabled)
      if (enabled) {
        RefreshScheduler.scheduleHourlyRefresh(getApplication(), forceUpdate = true)
      } else {
        RefreshScheduler.cancelHourlyRefresh(getApplication())
      }
    }
  }

  fun setDarkEditorialTheme(dark: Boolean) {
    viewModelScope.launch { repository.setDarkEditorialTheme(dark) }
  }

  fun adjustReaderFontScale(delta: Float) {
    viewModelScope.launch {
      val current = uiState.value.preferences.readerFontScale
      repository.setReaderFontScale(current + delta)
    }
  }

  private fun deduplicateForDisplay(articles: List<NewsArticle>): List<NewsArticle> {
    if (articles.size <= 1) return articles
    val seenUrls = HashSet<String>(articles.size)
    val seenFingerprints = HashSet<String>(articles.size)
    val acceptedTitles = ArrayList<String>(articles.size)
    val result = ArrayList<NewsArticle>(articles.size)

    for (article in articles) {
      if (!seenUrls.add(article.canonicalUrl)) continue
      if (article.titleFingerprint.isNotBlank() && !seenFingerprints.add(article.titleFingerprint)) {
        continue
      }
      if (acceptedTitles.any { ArticleDeduplicator.areNearDuplicates(article.title, it) }) {
        continue
      }
      acceptedTitles.add(article.title)
      result.add(article)
    }
    return result
  }

  private fun interleaveByTopic(articles: List<NewsArticle>): List<NewsArticle> {
    if (articles.size <= 3) return articles
    val cover = articles.firstOrNull { !it.imageUrl.isNullOrBlank() } ?: articles.first()
    val remaining = articles.filter { it.id != cover.id }
    val buckets =
      remaining
        .groupBy { it.topicId }
        .values
        .map { ArrayDeque(it.sortedByDescending { a -> a.publishedAt }) }
        .toMutableList()

    val result = mutableListOf(cover)
    while (buckets.isNotEmpty()) {
      val iterator = buckets.iterator()
      while (iterator.hasNext()) {
        val queue = iterator.next()
        if (queue.isNotEmpty()) {
          result.add(queue.removeFirst())
        }
        if (queue.isEmpty()) {
          iterator.remove()
        }
      }
    }
    return result
  }

  private data class QuadData(
    val all: List<NewsArticle>,
    val bookmarked: List<NewsArticle>,
    val prefs: UserPreferences,
    val filterId: String,
  )

  private data class StatusData(
    val isRefreshing: Boolean,
    val refreshStatusText: String?,
    val errorMessage: String?,
    val nowMs: Long,
    val reader: ReaderState?,
    val pendingChanges: Boolean,
  )
}
