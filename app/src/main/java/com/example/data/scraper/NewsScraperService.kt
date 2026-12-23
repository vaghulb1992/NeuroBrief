package com.example.data.scraper

import com.example.data.model.FeedSource
import com.example.data.model.NewsArticle
import com.example.data.model.TopicCatalog
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class RawScrapeOutput(
  val articles: List<NewsArticle>,
  val sourcesAttempted: Int,
  val sourcesSucceeded: Int,
)

class NewsScraperService {
  private val client: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(7, TimeUnit.SECONDS)
      .readTimeout(9, TimeUnit.SECONDS)
      .followRedirects(true)
      .followSslRedirects(true)
      .build()

  private val ogImagePatterns =
    listOf(
      Regex(
        "<meta[^>]+(?:property|name)\\s*=\\s*[\"'](?:og:image|og:image:secure_url|twitter:image|twitter:image:src)[\"'][^>]+content\\s*=\\s*[\"']([^\"']+)[\"']",
        RegexOption.IGNORE_CASE,
      ),
      Regex(
        "<meta[^>]+content\\s*=\\s*[\"']([^\"']+)[\"'][^>]+(?:property|name)\\s*=\\s*[\"'](?:og:image|og:image:secure_url|twitter:image|twitter:image:src)[\"']",
        RegexOption.IGNORE_CASE,
      ),
    )

  private val userAgent =
    "Mozilla/5.0 (Linux; Android 15; Pixel 9) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 NeuroBriefReader/1.0"

  suspend fun scrapeForPreferences(
    selectedTopicIds: Set<String>,
    customKeywords: Set<String>,
    onProgress: ((String) -> Unit)? = null,
  ): RawScrapeOutput = withContext(Dispatchers.IO) {
    data class ScrapeTask(
      val feed: FeedSource,
      val topicId: String,
      val topicLabel: String,
      val maxItems: Int,
    )

    val tasks = mutableListOf<ScrapeTask>()

    // 1. Add all feeds for selected built-in categories
    for (topicId in selectedTopicIds) {
      val topic = TopicCatalog.findById(topicId) ?: continue
      topic.feedUrls.forEach { feed ->
        tasks.add(
          ScrapeTask(
            feed = feed,
            topicId = topic.id,
            topicLabel = topic.name,
            maxItems = 10,
          )
        )
      }
    }

    // 2. Add live web news search feeds for each custom keyword
    for (keyword in customKeywords) {
      val kwId = TopicCatalog.customKeywordTopicId(keyword)
      TopicCatalog.customKeywordFeeds(keyword).forEach { feed ->
        tasks.add(
          ScrapeTask(
            feed = feed,
            topicId = kwId,
            topicLabel = keyword,
            maxItems = 12,
          )
        )
      }
    }

    if (tasks.isEmpty()) {
      return@withContext RawScrapeOutput(emptyList(), 0, 0)
    }

    onProgress?.invoke("Scraping ${tasks.size} live sources across the web…")

    val semaphore = Semaphore(permits = 8)
    var succeeded = 0
    val scraped =
      coroutineScope {
        tasks
          .map { task ->
            async {
              semaphore.withPermit {
                val xml = fetchText(task.feed.url, maxBytes = 512 * 1024)
                if (xml != null) {
                  val parsed =
                    RssAtomParser.parseFeed(
                      xmlContent = xml,
                      defaultSourceName = task.feed.name,
                      topicId = task.topicId,
                      topicLabel = task.topicLabel,
                      maxItems = task.maxItems,
                    )
                  if (parsed.isNotEmpty()) {
                    synchronized(this@NewsScraperService) { succeeded++ }
                  }
                  parsed
                } else {
                  emptyList()
                }
              }
            }
          }
          .awaitAll()
          .flatten()
      }

    // Tag articles from selected topics that also match a custom keyword if desired,
    // and ensure custom keyword feeds actually contain relevant articles
    val normalizedKeywords = customKeywords.map { it.trim().lowercase() }.filter { it.length >= 2 }
    val filtered =
      scraped.filter { article ->
        val isCustomKeywordArticle = article.topicId.startsWith("kw_")
        if (!isCustomKeywordArticle) {
          true
        } else {
          // Keep articles from custom keyword feeds if title/summary contains any token of the keyword
          val kwTokens =
            article.topicLabel.lowercase().split(Regex("\\s+")).filter { it.length >= 2 }
          val haystack = "${article.title} ${article.summary}".lowercase()
          kwTokens.isEmpty() || kwTokens.any { haystack.contains(it) } || normalizedKeywords.any { haystack.contains(it) }
        }
      }

    // 3. Fast OpenGraph cover-image enrichment for top articles lacking images
    val needImages =
      filtered
        .filter { it.imageUrl.isNullOrBlank() && !it.originalUrl.contains("news.google.com") }
        .sortedByDescending { it.publishedAt }
        .take(12)

    if (needImages.isNotEmpty()) {
      onProgress?.invoke("Enriching editorial cover photography…")
    }

    val ogSemaphore = Semaphore(permits = 6)
    val enrichedUrlMap =
      coroutineScope {
        needImages
          .map { article ->
            async {
              ogSemaphore.withPermit {
                val ogImg = scrapeOpenGraphImage(article.originalUrl)
                article.canonicalUrl to ogImg
              }
            }
          }
          .awaitAll()
          .toMap()
      }

    val finalArticles =
      filtered.map { article ->
        val ogImg = enrichedUrlMap[article.canonicalUrl]
        if (article.imageUrl.isNullOrBlank() && !ogImg.isNullOrBlank()) {
          article.copy(imageUrl = ogImg)
        } else {
          article
        }
      }

    RawScrapeOutput(
      articles = finalArticles,
      sourcesAttempted = tasks.size,
      sourcesSucceeded = succeeded,
    )
  }

  private fun scrapeOpenGraphImage(articleUrl: String): String? {
    val htmlHead = fetchText(articleUrl, maxBytes = 48 * 1024) ?: return null
    for (regex in ogImagePatterns) {
      val match = regex.find(htmlHead)
      val candidate = match?.groupValues?.getOrNull(1)?.trim()
      if (RssAtomParser.isValidImageUrl(candidate)) {
        return RssAtomParser.upgradeHttps(candidate!!)
      }
    }
    return null
  }

  suspend fun fetchReadableArticle(articleUrl: String): Pair<String?, String?> =
    withContext(Dispatchers.IO) {
      if (!RssAtomParser.isSafeHttpUrl(articleUrl)) return@withContext null to null
      val html = fetchText(articleUrl, maxBytes = 384 * 1024) ?: return@withContext null to null

      var foundOgImage: String? = null
      for (regex in ogImagePatterns) {
        val candidate = regex.find(html)?.groupValues?.getOrNull(1)?.trim()
        if (RssAtomParser.isValidImageUrl(candidate)) {
          foundOgImage = RssAtomParser.upgradeHttps(candidate!!)
          break
        }
      }

      val cleanedHtml =
        html
          .replace(Regex("<(script|style|noscript|svg|nav|header|footer|aside|form)[^>]*>.*?</\\1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")

      val scopeHtml =
        Regex("<article[^>]*>(.*?)</article>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
          .find(cleanedHtml)
          ?.groupValues
          ?.getOrNull(1)
          ?: Regex("<main[^>]*>(.*?)</main>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(cleanedHtml)
            ?.groupValues
            ?.getOrNull(1)
          ?: cleanedHtml

      val paragraphRegex =
        Regex("<p[^>]*>(.*?)</p>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
      val boilerplateSignals =
        listOf(
          "cookie",
          "subscribe to",
          "sign up for",
          "all rights reserved",
          "privacy policy",
          "terms of service",
          "javascript is disabled",
          "advertisement",
        )

      val paragraphs =
        paragraphRegex
          .findAll(scopeHtml)
          .map { RssAtomParser.cleanHtmlText(it.groupValues[1]) }
          .filter { text ->
            text.length >= 55 &&
              boilerplateSignals.none { signal -> text.lowercase().contains(signal) }
          }
          .distinct()
          .take(18)
          .toList()

      val body = if (paragraphs.size >= 2) paragraphs.joinToString("\n\n") else null
      body to foundOgImage
    }

  private fun fetchText(url: String, maxBytes: Int): String? {
    if (!RssAtomParser.isSafeHttpUrl(url)) return null
    return try {
      val request =
        Request.Builder()
          .url(url)
          .header("User-Agent", userAgent)
          .header("Cache-Control", "no-cache")
          .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, text/html;q=0.9, */*;q=0.8")
          .build()
      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return null
        val body = response.body ?: return null
        val source = body.source()
        source.request(maxBytes.toLong())
        val buffer = source.buffer.clone()
        val bytesToRead = minOf(buffer.size, maxBytes.toLong())
        buffer.readUtf8(bytesToRead)
      }
    } catch (_: Exception) {
      null
    }
  }
}
