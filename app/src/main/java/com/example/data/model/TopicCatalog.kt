package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class NewsTopic(
  val id: String,
  val name: String,
  val tagline: String,
  val accentColorHex: Long,
  @DrawableRes val fallbackArtworkRes: Int,
  val feedUrls: List<FeedSource>,
  val keywords: List<String>,
)

data class FeedSource(
  val name: String,
  val url: String,
)

object TopicCatalog {
  val allTopics: List<NewsTopic> =
    listOf(
      NewsTopic(
        id = "top_stories",
        name = "Top Stories",
        tagline = "Global headlines & breaking dispatches",
        accentColorHex = 0xFFE11D48,
        fallbackArtworkRes = R.drawable.img_editorial_world_1797759547411,
        feedUrls =
          listOf(
            FeedSource("BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml"),
            FeedSource("NPR News", "https://feeds.npr.org/1001/rss.xml"),
            FeedSource("The Guardian", "https://www.theguardian.com/world/rss"),
            FeedSource("Al Jazeera", "https://www.aljazeera.com/xml/rss/all.xml"),
            FeedSource("NY Times", "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml"),
          ),
        keywords = listOf("world", "global", "breaking", "international", "diplomacy"),
      ),
      NewsTopic(
        id = "technology",
        name = "Technology",
        tagline = "Silicon Valley, hardware & digital culture",
        accentColorHex = 0xFF38BDF8,
        fallbackArtworkRes = R.drawable.img_editorial_tech_1797759547185,
        feedUrls =
          listOf(
            FeedSource("The Verge", "https://www.theverge.com/rss/index.xml"),
            FeedSource("TechCrunch", "https://techcrunch.com/feed/"),
            FeedSource("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index"),
            FeedSource("Wired", "https://www.wired.com/feed/rss"),
            FeedSource("Hacker News", "https://hnrss.org/frontpage?count=15"),
          ),
        keywords = listOf("tech", "software", "hardware", "startup", "apple", "google", "chip"),
      ),
      NewsTopic(
        id = "finance",
        name = "Finance",
        tagline = "Markets, economy & corporate strategy",
        accentColorHex = 0xFF10B981,
        fallbackArtworkRes = R.drawable.img_editorial_world_1797759547411,
        feedUrls =
          listOf(
            FeedSource("CNBC", "https://www.cnbc.com/id/100003114/device/rss/rss.html"),
            FeedSource("BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml"),
            FeedSource("NYT Business", "https://rss.nytimes.com/services/xml/rss/nyt/Business.xml"),
            FeedSource("MarketWatch", "https://feeds.content.dowjones.io/public/rss/mw_topstories"),
          ),
        keywords = listOf("market", "stock", "economy", "bank", "fed", "earnings", "invest"),
      ),
      NewsTopic(
        id = "ai_future",
        name = "AI & Future",
        tagline = "Machine intelligence, robotics & frontier labs",
        accentColorHex = 0xFFA855F7,
        fallbackArtworkRes = R.drawable.img_editorial_tech_1797759547185,
        feedUrls =
          listOf(
            FeedSource("MIT Tech Review", "https://www.technologyreview.com/feed/"),
            FeedSource("VentureBeat AI", "https://venturebeat.com/category/ai/feed/"),
            FeedSource("The Verge AI", "https://www.theverge.com/rss/ai-artificial-intelligence/index.xml"),
            FeedSource(
              "Google News AI",
              "https://news.google.com/rss/search?q=artificial+intelligence+OR+robotics&hl=en-US&gl=US&ceid=US:en",
            ),
          ),
        keywords = listOf("ai", "artificial intelligence", "llm", "robot", "neural", "model"),
      ),
      NewsTopic(
        id = "science",
        name = "Science & Space",
        tagline = "Cosmos, physics & breakthroughs",
        accentColorHex = 0xFF6366F1,
        fallbackArtworkRes = R.drawable.img_editorial_tech_1797759547185,
        feedUrls =
          listOf(
            FeedSource("NASA", "https://www.nasa.gov/rss/dyn/breaking_news.rss"),
            FeedSource("ScienceDaily", "https://www.sciencedaily.com/rss/all.xml"),
            FeedSource("Quanta Magazine", "https://api.quantamagazine.org/feed/"),
            FeedSource("Phys.org", "https://phys.org/rss-feed/"),
          ),
        keywords = listOf("space", "nasa", "physics", "quantum", "biology", "research"),
      ),
      NewsTopic(
        id = "sports",
        name = "Sports",
        tagline = "Scores, rivalries & championship drama",
        accentColorHex = 0xFFF97316,
        fallbackArtworkRes = R.drawable.img_editorial_culture_1797759548002,
        feedUrls =
          listOf(
            FeedSource("ESPN", "https://www.espn.com/espn/rss/news"),
            FeedSource("BBC Sport", "https://feeds.bbci.co.uk/sport/rss.xml"),
            FeedSource("The Guardian Sport", "https://www.theguardian.com/uk/sport/rss"),
            FeedSource("Sky Sports", "https://www.skysports.com/rss/12040"),
          ),
        keywords = listOf("sport", "nba", "nfl", "football", "soccer", "tennis", "f1", "cricket"),
      ),
      NewsTopic(
        id = "design",
        name = "Design & Architecture",
        tagline = "Spaces, industrial craft & visual arts",
        accentColorHex = 0xFFF59E0B,
        fallbackArtworkRes = R.drawable.img_editorial_culture_1797759548002,
        feedUrls =
          listOf(
            FeedSource("Dezeen", "https://www.dezeen.com/feed/"),
            FeedSource("Colossal", "https://www.thisiscolossal.com/feed/"),
            FeedSource("Designboom", "https://www.designboom.com/feed/"),
            FeedSource("Fast Co Design", "https://www.fastcompany.com/co-design/rss"),
          ),
        keywords = listOf("design", "architecture", "typography", "interior", "art", "studio"),
      ),
      NewsTopic(
        id = "culture",
        name = "Culture & Film",
        tagline = "Cinema, music & modern society",
        accentColorHex = 0xFFEC4899,
        fallbackArtworkRes = R.drawable.img_editorial_culture_1797759548002,
        feedUrls =
          listOf(
            FeedSource("Variety", "https://variety.com/feed/"),
            FeedSource("IndieWire", "https://www.indiewire.com/feed/"),
            FeedSource("Guardian Culture", "https://www.theguardian.com/uk/culture/rss"),
            FeedSource("Rolling Stone", "https://www.rollingstone.com/feed/"),
          ),
        keywords = listOf("film", "movie", "music", "culture", "book", "television", "festival"),
      ),
      NewsTopic(
        id = "climate",
        name = "Climate & Earth",
        tagline = "Clean energy, ecology & planet watch",
        accentColorHex = 0xFF14B8A6,
        fallbackArtworkRes = R.drawable.img_editorial_world_1797759547411,
        feedUrls =
          listOf(
            FeedSource("Guardian Environment", "https://www.theguardian.com/uk/environment/rss"),
            FeedSource("Grist", "https://grist.org/feed/"),
            FeedSource("BBC Science & Env", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml"),
          ),
        keywords = listOf("climate", "energy", "solar", "carbon", "ocean", "environment"),
      ),
      NewsTopic(
        id = "gaming",
        name = "Gaming",
        tagline = "Releases, studios & interactive worlds",
        accentColorHex = 0xFF8B5CF6,
        fallbackArtworkRes = R.drawable.img_editorial_tech_1797759547185,
        feedUrls =
          listOf(
            FeedSource("IGN", "https://feeds.feedburner.com/ign/all"),
            FeedSource("Polygon", "https://www.polygon.com/rss/index.xml"),
            FeedSource("PC Gamer", "https://www.pcgamer.com/rss/"),
          ),
        keywords = listOf("game", "gaming", "playstation", "xbox", "nintendo", "steam", "indie"),
      ),
    )

  val defaultSelectedTopicIds: Set<String> =
    setOf("top_stories", "technology", "finance", "science")

  val suggestedCustomKeywords: List<String> =
    listOf("Robotics", "Formula 1", "Startups", "SpaceX", "Tokyo", "Quantum", "Cinema", "EVs")

  fun findById(id: String): NewsTopic? = allTopics.firstOrNull { it.id == id }

  fun customKeywordTopicId(keyword: String): String =
    "kw_${keyword.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_")}"

  fun customKeywordFeeds(keyword: String): List<FeedSource> {
    val encoded = java.net.URLEncoder.encode(keyword.trim(), "UTF-8")
    return listOf(
      FeedSource(
        name = "Google News",
        url = "https://news.google.com/rss/search?q=$encoded&hl=en-US&gl=US&ceid=US:en",
      ),
      FeedSource(
        name = "Bing News",
        url = "https://www.bing.com/news/search?q=$encoded&format=rss",
      ),
    )
  }

  @DrawableRes
  fun fallbackDrawableForTopic(topicId: String): Int {
    findById(topicId)?.let { return it.fallbackArtworkRes }
    val hash = kotlin.math.abs(topicId.hashCode()) % 3
    return when (hash) {
      0 -> R.drawable.img_editorial_world_1797759547411
      1 -> R.drawable.img_editorial_tech_1797759547185
      else -> R.drawable.img_editorial_culture_1797759548002
    }
  }
}
