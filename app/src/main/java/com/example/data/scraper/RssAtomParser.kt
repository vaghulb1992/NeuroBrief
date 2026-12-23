package com.example.data.scraper

import android.text.Html
import android.util.Xml
import com.example.data.model.NewsArticle
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import org.xmlpull.v1.XmlPullParser

object RssAtomParser {
  private val imgSrcRegex =
    Regex("<img[^>]+src\\s*=\\s*[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)

  private val blockedImageFragments =
    listOf(
      "1x1",
      "pixel",
      "doubleclick",
      "feedburner",
      "scorecardresearch",
      "gravatar",
      "spacer",
      "blank.gif",
      "favicon",
      "logo-white",
      ".svg",
    )

  private val datePatterns =
    listOf(
      "EEE, dd MMM yyyy HH:mm:ss Z",
      "EEE, dd MMM yyyy HH:mm:ss zzz",
      "EEE, d MMM yyyy HH:mm:ss Z",
      "EEE, d MMM yyyy HH:mm:ss zzz",
      "yyyy-MM-dd'T'HH:mm:ssXXX",
      "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
      "yyyy-MM-dd'T'HH:mm:ss'Z'",
      "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
      "yyyy-MM-dd HH:mm:ss",
    )

  fun parseFeed(
    xmlContent: String,
    defaultSourceName: String,
    topicId: String,
    topicLabel: String,
    maxItems: Int = 14,
  ): List<NewsArticle> {
    if (xmlContent.isBlank()) return emptyList()
    val results = mutableListOf<NewsArticle>()
    val now = System.currentTimeMillis()

    try {
      val parser = Xml.newPullParser()
      parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
      parser.setInput(StringReader(xmlContent.trimStart('\uFEFF', ' ', '\n', '\r', '\t')))

      var eventType = parser.eventType
      var insideItem = false
      var title = ""
      var link = ""
      var description = ""
      var contentEncoded = ""
      var pubDate = ""
      var author = ""
      var sourceOverride = ""
      var imageUrl: String? = null

      while (eventType != XmlPullParser.END_DOCUMENT && results.size < maxItems) {
        when (eventType) {
          XmlPullParser.START_TAG -> {
            val tag = parser.name.lowercase(Locale.US)
            when (tag) {
              "item", "entry" -> {
                insideItem = true
                title = ""
                link = ""
                description = ""
                contentEncoded = ""
                pubDate = ""
                author = ""
                sourceOverride = ""
                imageUrl = null
              }
              "title" -> if (insideItem) title = safeNextText(parser)
              "link" ->
                if (insideItem) {
                  val href = parser.getAttributeValue(null, "href")
                  val rel = parser.getAttributeValue(null, "rel")
                  if (!href.isNullOrBlank()) {
                    if (rel.isNullOrBlank() || rel == "alternate") {
                      link = href.trim()
                    }
                  } else {
                    val text = safeNextText(parser).trim()
                    if (text.isNotBlank()) link = text
                  }
                }
              "description", "summary" ->
                if (insideItem && description.isBlank()) {
                  description = safeNextText(parser)
                }
              "content:encoded", "content" ->
                if (insideItem) {
                  contentEncoded = safeNextText(parser)
                }
              "pubdate", "published", "updated", "dc:date" ->
                if (insideItem && pubDate.isBlank()) {
                  pubDate = safeNextText(parser)
                }
              "author", "dc:creator" ->
                if (insideItem && author.isBlank()) {
                  author = safeNextText(parser)
                }
              "source" ->
                if (insideItem) {
                  sourceOverride = safeNextText(parser)
                }
              "media:content", "media:thumbnail", "enclosure" ->
                if (insideItem) {
                  val url = parser.getAttributeValue(null, "url")
                  val type = parser.getAttributeValue(null, "type").orEmpty().lowercase(Locale.US)
                  val medium = parser.getAttributeValue(null, "medium").orEmpty().lowercase(Locale.US)
                  val width = parser.getAttributeValue(null, "width")?.toIntOrNull() ?: 0
                  val isImage =
                    type.startsWith("image/") ||
                      medium == "image" ||
                      tag == "media:thumbnail" ||
                      url.orEmpty().contains(Regex("\\.(jpg|jpeg|png|webp)(\\?|$)", RegexOption.IGNORE_CASE))
                  if (isImage && isValidImageUrl(url)) {
                    // Prefer larger image over small thumbnail
                    if (imageUrl == null || width >= 400) {
                      imageUrl = upgradeHttps(url!!)
                    }
                  }
                }
            }
          }
          XmlPullParser.END_TAG -> {
            val tag = parser.name.lowercase(Locale.US)
            if (insideItem && (tag == "item" || tag == "entry")) {
              insideItem = false
              val cleanTitle = cleanHtmlText(title)
              val cleanLink = link.trim()
              if (cleanTitle.length >= 10 && isSafeHttpUrl(cleanLink)) {
                val rawBody = if (description.isNotBlank()) description else contentEncoded
                if (imageUrl == null) {
                  imageUrl = extractFirstImage(contentEncoded) ?: extractFirstImage(description)
                }
                val cleanSummary = buildSummary(rawBody, cleanTitle)
                val publishedEpoch = parseDate(pubDate) ?: now
                val source =
                  cleanHtmlText(sourceOverride).ifBlank {
                    extractSourceFromTitle(cleanTitle) ?: defaultSourceName
                  }
                val headlineWithoutSource = ArticleDeduplicator.cleanHeadline(cleanTitle)
                val wordCount =
                  (headlineWithoutSource.split(" ").size + cleanSummary.split(" ").size)
                val estMinutes = ((wordCount / 22).coerceIn(2, 8))

                results.add(
                  NewsArticle(
                    canonicalUrl = ArticleDeduplicator.canonicalizeUrl(cleanLink),
                    originalUrl = cleanLink,
                    title = headlineWithoutSource,
                    titleFingerprint = ArticleDeduplicator.titleFingerprint(headlineWithoutSource),
                    summary = cleanSummary,
                    sourceName = source.take(36),
                    author = cleanHtmlText(author).take(40),
                    topicId = topicId,
                    topicLabel = topicLabel,
                    imageUrl = imageUrl,
                    publishedAt = publishedEpoch.coerceAtMost(now),
                    scrapedAt = now,
                    readTimeMinutes = estMinutes,
                  )
                )
              }
            }
          }
        }
        eventType = parser.next()
      }
    } catch (_: Exception) {
      // Resiliently return whatever valid items were parsed before any malformed XML tag
    }

    return results
  }

  private fun safeNextText(parser: XmlPullParser): String {
    return try {
      if (parser.next() == XmlPullParser.TEXT) {
        val text = parser.text ?: ""
        parser.nextTag()
        text
      } else {
        ""
      }
    } catch (_: Exception) {
      ""
    }
  }

  fun cleanHtmlText(raw: String): String {
    if (raw.isBlank()) return ""
    val withoutScripts =
      raw.replace(Regex("<(script|style)[^>]*>.*?</\\1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
    val decoded =
      try {
        Html.fromHtml(withoutScripts, Html.FROM_HTML_MODE_LEGACY).toString()
      } catch (_: Exception) {
        withoutScripts.replace(Regex("<[^>]+>"), " ")
      }
    return decoded
      .replace('\u00A0', ' ')
      .replace('\uFFFC', ' ')
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  private fun buildSummary(rawBody: String, title: String): String {
    val clean = cleanHtmlText(rawBody)
    if (clean.isBlank() || clean.equals(title, ignoreCase = true)) {
      return "Tap to open the full dispatch and read the complete story in Reader Mode."
    }
    return if (clean.length > 260) {
      clean.take(257).substringBeforeLast(" ").plus("…")
    } else {
      clean
    }
  }

  private fun extractSourceFromTitle(title: String): String? {
    val separators = listOf(" - ", " | ", " — ")
    for (sep in separators) {
      val idx = title.lastIndexOf(sep)
      if (idx in 15 until title.length - 3) {
        val candidate = title.substring(idx + sep.length).trim()
        if (candidate.length in 2..28 && !candidate.contains("http", ignoreCase = true)) {
          return candidate
        }
      }
    }
    return null
  }

  private fun extractFirstImage(html: String): String? {
    if (html.isBlank()) return null
    val match = imgSrcRegex.find(html) ?: return null
    val url = match.groupValues.getOrNull(1)?.trim() ?: return null
    return if (isValidImageUrl(url)) upgradeHttps(url) else null
  }

  fun isValidImageUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val lower = url.trim().lowercase(Locale.US)
    if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
    if (blockedImageFragments.any { lower.contains(it) }) return false
    return true
  }

  fun upgradeHttps(url: String): String =
    if (url.startsWith("http://")) "https://" + url.removePrefix("http://") else url

  fun isSafeHttpUrl(url: String): Boolean {
    val lower = url.trim().lowercase(Locale.US)
    return lower.startsWith("https://") || lower.startsWith("http://")
  }

  private fun parseDate(raw: String): Long? {
    val clean = raw.trim()
    if (clean.isBlank()) return null
    for (pattern in datePatterns) {
      try {
        val sdf = SimpleDateFormat(pattern, Locale.US).apply {
          timeZone = TimeZone.getTimeZone("UTC")
          isLenient = true
        }
        val parsed = sdf.parse(clean)
        if (parsed != null) return parsed.time
      } catch (_: Exception) {
        // Try next pattern
      }
    }
    return null
  }
}
