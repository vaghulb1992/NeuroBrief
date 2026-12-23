package com.example

import com.example.data.model.NewsArticle
import com.example.data.scraper.ArticleDeduplicator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticleDeduplicatorTest {
  @Test
  fun canonicalizeUrl_stripsTrackingParamsAndWww() {
    val urlA = "https://www.theverge.com/2026/news/story-one/?utm_source=rss&fbclid=12345#top"
    val urlB = "http://theverge.com/2026/news/story-one"
    assertEquals(
      ArticleDeduplicator.canonicalizeUrl(urlA),
      ArticleDeduplicator.canonicalizeUrl(urlB),
    )
  }

  @Test
  fun nearDuplicateTitles_areDetectedAcrossPublishers() {
    val t1 = "NASA confirms new lunar south pole mission launch window - BBC News"
    val t2 = "NASA confirms new lunar south pole mission launch window | The Guardian"
    val t3 = "Central banks hold global interest rates steady amid inflation cooling"
    assertTrue(ArticleDeduplicator.areNearDuplicates(t1, t2))
    assertFalse(ArticleDeduplicator.areNearDuplicates(t1, t3))
  }

  @Test
  fun deduplicateBatch_keepsRicherArticleAndCountsDuplicates() {
    val bare =
      NewsArticle(
        canonicalUrl = "bbc.co.uk/news/ai-chip",
        originalUrl = "https://bbc.co.uk/news/ai-chip",
        title = "Next generation quantum chip achieves breakthrough error correction",
        titleFingerprint =
          ArticleDeduplicator.titleFingerprint(
            "Next generation quantum chip achieves breakthrough error correction"
          ),
        summary = "Short summary",
        sourceName = "BBC",
        topicId = "technology",
        topicLabel = "Technology",
        imageUrl = null,
        publishedAt = 1000L,
      )
    val illustrated =
      bare.copy(
        canonicalUrl = "theverge.com/quantum-chip-breakthrough",
        originalUrl = "https://theverge.com/quantum-chip-breakthrough",
        title = "Next-generation quantum chip achieves breakthrough error correction - The Verge",
        summary =
          "Researchers unveiled a major leap in fault-tolerant quantum computing with dramatically lower error rates.",
        sourceName = "The Verge",
        imageUrl = "https://cdn.theverge.com/photo.jpg",
        publishedAt = 1100L,
      )

    val result =
      ArticleDeduplicator.deduplicateBatch(
        incoming = listOf(bare, illustrated),
        existingCanonicalUrls = emptySet(),
        existingFingerprints = emptySet(),
        existingTitles = emptyList(),
      )

    assertEquals(1, result.uniqueArticles.size)
    assertEquals(1, result.duplicatesFiltered)
    assertEquals("The Verge", result.uniqueArticles.first().sourceName)
  }
}
