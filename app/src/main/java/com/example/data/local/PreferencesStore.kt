package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.TopicCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.neuroBriefDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "neurobrief_prefs")

data class UserPreferences(
  val selectedTopicIds: Set<String> = TopicCatalog.defaultSelectedTopicIds,
  val customKeywords: Set<String> = emptySet(),
  val lastRefreshEpochMs: Long = 0L,
  val lastDuplicatesFiltered: Int = 0,
  val lastSourcesScraped: Int = 0,
  val hourlyRefreshEnabled: Boolean = true,
  val darkEditorialTheme: Boolean = true,
  val readerFontScale: Float = 1.0f,
)

class PreferencesStore(private val context: Context) {
  private object Keys {
    val SELECTED_TOPICS = stringSetPreferencesKey("selected_topics")
    val CUSTOM_KEYWORDS = stringSetPreferencesKey("custom_keywords")
    val LAST_REFRESH_MS = longPreferencesKey("last_refresh_ms")
    val LAST_DUPES_FILTERED = intPreferencesKey("last_dupes_filtered")
    val LAST_SOURCES_SCRAPED = intPreferencesKey("last_sources_scraped")
    val HOURLY_REFRESH_ENABLED = booleanPreferencesKey("hourly_refresh_enabled")
    val DARK_EDITORIAL_THEME = booleanPreferencesKey("dark_editorial_theme")
    val READER_FONT_SCALE = floatPreferencesKey("reader_font_scale")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.neuroBriefDataStore.data.map { prefs ->
      val storedTopics = prefs[Keys.SELECTED_TOPICS]
      UserPreferences(
        selectedTopicIds =
          if (storedTopics.isNullOrEmpty()) TopicCatalog.defaultSelectedTopicIds else storedTopics,
        customKeywords = prefs[Keys.CUSTOM_KEYWORDS] ?: emptySet(),
        lastRefreshEpochMs = prefs[Keys.LAST_REFRESH_MS] ?: 0L,
        lastDuplicatesFiltered = prefs[Keys.LAST_DUPES_FILTERED] ?: 0,
        lastSourcesScraped = prefs[Keys.LAST_SOURCES_SCRAPED] ?: 0,
        hourlyRefreshEnabled = prefs[Keys.HOURLY_REFRESH_ENABLED] ?: true,
        darkEditorialTheme = prefs[Keys.DARK_EDITORIAL_THEME] ?: true,
        readerFontScale = prefs[Keys.READER_FONT_SCALE] ?: 1.0f,
      )
    }

  suspend fun currentPreferences(): UserPreferences = preferencesFlow.first()

  suspend fun toggleTopic(topicId: String): Set<String> {
    var updated = TopicCatalog.defaultSelectedTopicIds
    context.neuroBriefDataStore.edit { prefs ->
      val current =
        (prefs[Keys.SELECTED_TOPICS] ?: TopicCatalog.defaultSelectedTopicIds).toMutableSet()
      val customKeywords = prefs[Keys.CUSTOM_KEYWORDS] ?: emptySet()
      if (current.contains(topicId)) {
        if (current.size + customKeywords.size > 1) {
          current.remove(topicId)
        }
      } else {
        current.add(topicId)
      }
      prefs[Keys.SELECTED_TOPICS] = current
      updated = current
    }
    return updated
  }

  suspend fun addCustomKeyword(rawKeyword: String): Boolean {
    val clean = rawKeyword.trim().replace(Regex("\\s+"), " ")
    if (clean.length < 2 || clean.length > 36) return false
    var added = false
    context.neuroBriefDataStore.edit { prefs ->
      val current = (prefs[Keys.CUSTOM_KEYWORDS] ?: emptySet()).toMutableSet()
      if (current.none { it.equals(clean, ignoreCase = true) }) {
        current.add(clean)
        prefs[Keys.CUSTOM_KEYWORDS] = current
        added = true
      }
    }
    return added
  }

  suspend fun removeCustomKeyword(keyword: String) {
    context.neuroBriefDataStore.edit { prefs ->
      val current = (prefs[Keys.CUSTOM_KEYWORDS] ?: emptySet()).toMutableSet()
      val topics = prefs[Keys.SELECTED_TOPICS] ?: TopicCatalog.defaultSelectedTopicIds
      if (current.size + topics.size > 1) {
        current.removeAll { it.equals(keyword, ignoreCase = true) }
        prefs[Keys.CUSTOM_KEYWORDS] = current
      }
    }
  }

  suspend fun recordScrapeStats(
    refreshEpochMs: Long,
    duplicatesFiltered: Int,
    sourcesScraped: Int,
  ) {
    context.neuroBriefDataStore.edit { prefs ->
      prefs[Keys.LAST_REFRESH_MS] = refreshEpochMs
      prefs[Keys.LAST_DUPES_FILTERED] = duplicatesFiltered
      prefs[Keys.LAST_SOURCES_SCRAPED] = sourcesScraped
    }
  }

  suspend fun setHourlyRefreshEnabled(enabled: Boolean) {
    context.neuroBriefDataStore.edit { prefs -> prefs[Keys.HOURLY_REFRESH_ENABLED] = enabled }
  }

  suspend fun setDarkEditorialTheme(dark: Boolean) {
    context.neuroBriefDataStore.edit { prefs -> prefs[Keys.DARK_EDITORIAL_THEME] = dark }
  }

  suspend fun setReaderFontScale(scale: Float) {
    context.neuroBriefDataStore.edit { prefs ->
      prefs[Keys.READER_FONT_SCALE] = scale.coerceIn(0.85f, 1.35f)
    }
  }
}
