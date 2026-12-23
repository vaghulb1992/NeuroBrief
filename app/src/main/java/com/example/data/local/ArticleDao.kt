package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.NewsArticle
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
  @Query("SELECT * FROM articles ORDER BY publishedAt DESC, scrapedAt DESC")
  fun observeAllArticles(): Flow<List<NewsArticle>>

  @Query("SELECT * FROM articles WHERE isBookmarked = 1 ORDER BY scrapedAt DESC")
  fun observeBookmarkedArticles(): Flow<List<NewsArticle>>

  @Query("SELECT * FROM articles WHERE id = :articleId LIMIT 1")
  fun observeArticleById(articleId: Long): Flow<NewsArticle?>

  @Query("SELECT canonicalUrl FROM articles")
  suspend fun getAllCanonicalUrls(): List<String>

  @Query("SELECT title FROM articles ORDER BY publishedAt DESC LIMIT 500")
  suspend fun getRecentTitles(): List<String>

  @Query("SELECT titleFingerprint FROM articles ORDER BY publishedAt DESC LIMIT 500")
  suspend fun getRecentFingerprints(): List<String>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertArticles(articles: List<NewsArticle>): List<Long>

  @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE id = :articleId")
  suspend fun updateBookmark(articleId: Long, bookmarked: Boolean)

  @Query("UPDATE articles SET isRead = 1 WHERE id = :articleId")
  suspend fun markAsRead(articleId: Long)

  @Query("UPDATE articles SET fullContent = :content WHERE id = :articleId")
  suspend fun updateFullContent(articleId: Long, content: String)

  @Query("UPDATE articles SET imageUrl = :imageUrl WHERE id = :articleId AND (imageUrl IS NULL OR imageUrl = '')")
  suspend fun updateImageUrl(articleId: Long, imageUrl: String)

  @Query("DELETE FROM articles WHERE isBookmarked = 0 AND scrapedAt < :cutoffEpochMs")
  suspend fun pruneStaleUnbookmarked(cutoffEpochMs: Long)

  @Query("DELETE FROM articles WHERE isBookmarked = 0 AND topicId NOT IN (:activeTopicIds)")
  suspend fun pruneDeselectedTopicArticles(activeTopicIds: List<String>)
}
