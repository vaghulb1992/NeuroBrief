package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "articles",
  indices = [
    Index(value = ["canonicalUrl"], unique = true),
    Index(value = ["titleFingerprint"]),
    Index(value = ["topicId"]),
    Index(value = ["publishedAt"]),
  ],
)
data class NewsArticle(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val canonicalUrl: String,
  val originalUrl: String,
  val title: String,
  val titleFingerprint: String,
  val summary: String,
  val sourceName: String,
  val author: String = "",
  val topicId: String,
  val topicLabel: String,
  val imageUrl: String? = null,
  val publishedAt: Long,
  val scrapedAt: Long = System.currentTimeMillis(),
  val readTimeMinutes: Int = 3,
  val isBookmarked: Boolean = false,
  val isRead: Boolean = false,
  val fullContent: String? = null,
)
