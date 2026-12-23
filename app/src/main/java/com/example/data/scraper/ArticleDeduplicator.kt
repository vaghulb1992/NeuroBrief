package com.example.data.scraper

import com.example.data.model.NewsArticle
import java.net.URI
import kotlin.math.min

data class DeduplicationResult(
  val uniqueArticles: List<NewsArticle>,
  val duplicatesFiltered: Int,
)

object ArticleDeduplicator {
  private val trackingParamPrefixes =
    listOf("utm_", "at_", "fbclid", "gclid", "mc_", "ns_", "icid", "ito")

  private val trackingExactParams =
    setOf(
      "ref",
      "source",
      "oc",
      "cmpid",
      "guccounter",
      "guce_referrer",
      "guce_referrer_sig",
      "ncid",
      "taid",
      "smid",
      "s",
      "t",
      "rss",
      "partner",
      "mod",
    )

  private val stopWords =
    setOf(
      "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with", "by",
      "from", "up", "about", "into", "over", "after", "under", "is", "are", "was", "were", "be",
      "been", "being", "has", "have", "had", "as", "that", "this", "these", "those", "it", "its",
      "will", "would", "can", "could", "may", "might", "says", "said", "say", "new", "how", "why",
      "what", "when", "where", "who", "more", "most", "out", "now", "just", "report", "reports",
    )

  private val publisherSuffixRegex =
    Regex("\\s+[-–—|:]\\s+[A-Za-z0-9 .&'’]{2,35}$")

  fun canonicalizeUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return ""
    return try {
      val uri = URI(trimmed)
      val host = (uri.host ?: "").lowercase().removePrefix("www.").removePrefix("m.")
      val path = (uri.rawPath ?: "").trimEnd('/')
      val filteredQuery =
        uri.rawQuery
          ?.split("&")
          ?.filter { pair ->
            val key = pair.substringBefore("=").lowercase()
            key.isNotEmpty() &&
              key !in trackingExactParams &&
              trackingParamPrefixes.none { key.startsWith(it) }
          }
          ?.sorted()
          ?.joinToString("&")
          .orEmpty()
      buildString {
        append(host)
        append(path)
        if (filteredQuery.isNotEmpty()) {
          append("?")
          append(filteredQuery)
        }
      }
    } catch (_: Exception) {
      trimmed.lowercase().substringBefore("#").substringBefore("?").trimEnd('/')
    }
  }

  fun cleanHeadline(rawTitle: String): String {
    val collapsed = rawTitle.replace(Regex("\\s+"), " ").trim()
    val withoutSuffix = collapsed.replace(publisherSuffixRegex, "").trim()
    return if (withoutSuffix.length >= 16) withoutSuffix else collapsed
  }

  fun extractSignificantTokens(title: String): Set<String> {
    val cleaned = cleanHeadline(title).lowercase().replace(Regex("[^a-z0-9\\s]"), " ")
    return cleaned
      .split(Regex("\\s+"))
      .filter { it.length >= 3 && it !in stopWords }
      .toSet()
  }

  fun titleFingerprint(title: String): String {
    val tokens = extractSignificantTokens(title)
    if (tokens.isEmpty()) {
      return cleanHeadline(title).lowercase().replace(Regex("[^a-z0-9]"), "").take(48)
    }
    return tokens.sorted().take(10).joinToString("_")
  }

  fun areNearDuplicates(titleA: String, titleB: String): Boolean {
    val cleanA = cleanHeadline(titleA).lowercase().replace(Regex("[^a-z0-9\\s]"), "").trim()
    val cleanB = cleanHeadline(titleB).lowercase().replace(Regex("[^a-z0-9\\s]"), "").trim()
    if (cleanA.isEmpty() || cleanB.isEmpty()) return false
    if (cleanA == cleanB) return true

    val tokensA = extractSignificantTokens(titleA)
    val tokensB = extractSignificantTokens(titleB)
    if (tokensA.isNotEmpty() && tokensB.isNotEmpty()) {
      val intersection = tokensA.intersect(tokensB).size
      val union = tokensA.union(tokensB).size
      val minSize = min(tokensA.size, tokensB.size)
      val jaccard = intersection.toDouble() / union.toDouble()
      val overlapCoeff = intersection.toDouble() / minSize.toDouble()
      if (jaccard >= 0.60 || (minSize >= 4 && overlapCoeff >= 0.78)) {
        return true
      }
    }

    if (cleanA.length >= 24 && cleanB.length >= 24) {
      val dice = bigramDiceSimilarity(cleanA, cleanB)
      if (dice >= 0.76) return true
    }

    return false
  }

  private fun bigramDiceSimilarity(a: String, b: String): Double {
    val bigramsA = a.windowed(2).groupingBy { it }.eachCount()
    val bigramsB = b.windowed(2).groupingBy { it }.eachCount()
    var intersection = 0
    for ((bg, countA) in bigramsA) {
      val countB = bigramsB[bg] ?: 0
      intersection += min(countA, countB)
    }
    val total = (a.length - 1) + (b.length - 1)
    return if (total <= 0) 0.0 else (2.0 * intersection) / total.toDouble()
  }

  fun deduplicateBatch(
    incoming: List<NewsArticle>,
    existingCanonicalUrls: Set<String>,
    existingFingerprints: Set<String>,
    existingTitles: List<String>,
  ): DeduplicationResult {
    // Prefer richer articles first (has cover image, longer summary, fresher timestamp)
    val prioritized =
      incoming.sortedWith(
        compareByDescending<NewsArticle> { !it.imageUrl.isNullOrBlank() }
          .thenByDescending { it.summary.length.coerceAtMost(260) }
          .thenByDescending { it.publishedAt }
      )

    val seenUrls = existingCanonicalUrls.toMutableSet()
    val seenFingerprints = existingFingerprints.toMutableSet()
    val seenTitles = existingTitles.toMutableList()
    val unique = mutableListOf<NewsArticle>()
    var duplicates = 0

    for (article in prioritized) {
      if (article.canonicalUrl.isBlank() || article.title.isBlank()) {
        duplicates++
        continue
      }
      if (article.canonicalUrl in seenUrls) {
        duplicates++
        continue
      }
      if (article.titleFingerprint.isNotBlank() && article.titleFingerprint in seenFingerprints) {
        duplicates++
        continue
      }
      val isSimilarToExisting = seenTitles.any { areNearDuplicates(article.title, it) }
      if (isSimilarToExisting) {
        duplicates++
        continue
      }

      seenUrls.add(article.canonicalUrl)
      if (article.titleFingerprint.isNotBlank()) {
        seenFingerprints.add(article.titleFingerprint)
      }
      seenTitles.add(article.title)
      unique.add(article)
    }

    return DeduplicationResult(
      uniqueArticles = unique.sortedByDescending { it.publishedAt },
      duplicatesFiltered = duplicates,
    )
  }
}
