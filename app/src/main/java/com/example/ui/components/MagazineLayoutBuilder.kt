package com.example.ui.components

import com.example.data.model.NewsArticle

sealed interface MagazinePage {
  /** Lead Briefing Cover: 1 Hero on phone, or 1 Hero + 2 Side Cards on tablet/desktop */
  data class CoverSpread(
    val lead: NewsArticle,
    val sideStories: List<NewsArticle> = emptyList(),
  ) : MagazinePage

  /** Full-bleed edge-to-edge photojournalism dispatch */
  data class FullBleedFeature(
    val article: NewsArticle,
  ) : MagazinePage

  /** Dual-story vertical editorial split spread (mobile) */
  data class SplitDuo(
    val primary: NewsArticle,
    val secondary: NewsArticle,
  ) : MagazinePage

  /** High-contrast typographic briefing spotlight */
  data class TypographicSpotlight(
    val article: NewsArticle,
    val issueNumber: Int,
  ) : MagazinePage

  /** Responsive multi-card Bento editorial spread for medium/expanded screens */
  data class WideEditorialGrid(
    val lead: NewsArticle,
    val companions: List<NewsArticle>,
    val variant: Int,
  ) : MagazinePage
}

object MagazineLayoutBuilder {
  fun buildPages(
    articles: List<NewsArticle>,
    isWideScreen: Boolean,
  ): List<MagazinePage> {
    if (articles.isEmpty()) return emptyList()
    return if (isWideScreen) buildWidePages(articles) else buildCompactPages(articles)
  }

  private fun buildCompactPages(articles: List<NewsArticle>): List<MagazinePage> {
    val pages = mutableListOf<MagazinePage>()
    pages.add(MagazinePage.CoverSpread(lead = articles.first()))

    var index = 1
    var patternStep = 0
    while (index < articles.size) {
      val current = articles[index]
      val next = articles.getOrNull(index + 1)

      when {
        current.imageUrl.isNullOrBlank() && patternStep % 2 == 1 -> {
          pages.add(MagazinePage.TypographicSpotlight(current, issueNumber = pages.size + 1))
          index += 1
        }
        next != null && patternStep % 3 != 1 -> {
          pages.add(MagazinePage.SplitDuo(primary = current, secondary = next))
          index += 2
        }
        else -> {
          pages.add(MagazinePage.FullBleedFeature(current))
          index += 1
        }
      }
      patternStep++
    }
    return pages
  }

  private fun buildWidePages(articles: List<NewsArticle>): List<MagazinePage> {
    val pages = mutableListOf<MagazinePage>()
    val firstLead = articles.first()
    val coverSides = articles.drop(1).take(2)
    pages.add(MagazinePage.CoverSpread(lead = firstLead, sideStories = coverSides))

    var index = 1 + coverSides.size
    var variant = 0
    while (index < articles.size) {
      val lead = articles[index]
      val companions = articles.drop(index + 1).take(3)
      if (companions.isEmpty()) {
        pages.add(MagazinePage.FullBleedFeature(lead))
        index += 1
      } else {
        pages.add(
          MagazinePage.WideEditorialGrid(
            lead = lead,
            companions = companions,
            variant = variant % 2,
          )
        )
        index += 1 + companions.size
      }
      variant++
    }
    return pages
  }

  fun formatRelativeTime(publishedAtMs: Long): String {
    val diffMs = (System.currentTimeMillis() - publishedAtMs).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    return when {
      minutes < 2 -> "Just now"
      minutes < 60 -> "${minutes}m ago"
      minutes < 1_440 -> "${minutes / 60}h ago"
      else -> "${minutes / 1_440}d ago"
    }
  }
}
