package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NewsArticle
import com.example.ui.components.ArticleBylineRow
import com.example.ui.components.ArticleCoverImage
import com.example.ui.components.MagazineLayoutBuilder
import com.example.ui.components.TopicKickerBadge
import com.example.ui.viewmodel.NeuroBriefUiState

@Composable
fun SavedAndSettingsScreen(
  uiState: NeuroBriefUiState,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onToggleHourlyRefresh: (Boolean) -> Unit,
  onToggleDarkTheme: (Boolean) -> Unit,
  onRefreshNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 300.dp),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
  ) {
    // Header
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column {
        Text(
          text = "LIBRARY & ENGINE",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.saved_header_title),
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    // Hourly Auto-Refresh & Deduplication Dashboard Card
    item(span = { GridItemSpan(maxLineSpan) }) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.hourly_sync_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.hourly_sync_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
              checked = uiState.preferences.hourlyRefreshEnabled,
              onCheckedChange = onToggleHourlyRefresh,
              modifier = Modifier.testTag("hourly_refresh_switch"),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MetricPill(
              icon = Icons.Outlined.Schedule,
              label = "NEXT SYNC",
              value =
                if (uiState.preferences.hourlyRefreshEnabled) "${uiState.minutesUntilNextRefresh}m"
                else "Paused",
              modifier = Modifier.weight(1f),
            )
            MetricPill(
              icon = Icons.Outlined.Public,
              label = "LIVE FEEDS",
              value = "${uiState.preferences.lastSourcesScraped}",
              modifier = Modifier.weight(1f),
            )
            MetricPill(
              icon = Icons.Outlined.FilterAlt,
              label = "DUPES CUT",
              value = "${uiState.preferences.lastDuplicatesFiltered}",
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(12.dp))

          // Appearance Toggle Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector =
                  if (uiState.preferences.darkEditorialTheme) Icons.Outlined.DarkMode
                  else Icons.Outlined.LightMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Column {
                Text(
                  text = stringResource(R.string.theme_toggle_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    if (uiState.preferences.darkEditorialTheme) "Electric Blue & Black (Dark)"
                    else "Ice Blue Paper (Light)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Switch(
              checked = uiState.preferences.darkEditorialTheme,
              onCheckedChange = onToggleDarkTheme,
              modifier = Modifier.testTag("editorial_theme_switch"),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text =
                if (uiState.preferences.lastRefreshEpochMs > 0L) {
                  val last = MagazineLayoutBuilder.formatRelativeTime(uiState.preferences.lastRefreshEpochMs)
                  if (uiState.preferences.hourlyRefreshEnabled && uiState.nextRefreshClockLabel.isNotBlank()) {
                    "Updated $last • Next ${uiState.nextRefreshClockLabel}"
                  } else {
                    "Updated $last"
                  }
                } else {
                  "Not yet scraped"
                },
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Button(
              onClick = onRefreshNow,
              enabled = !uiState.isRefreshing,
              shape = RoundedCornerShape(50),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
              modifier = Modifier.testTag("settings_scrape_now_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = if (uiState.isRefreshing) "Scraping…" else "Scrape Now")
            }
          }
        }
      }
    }

    // Saved Stories Section Header
    item(span = { GridItemSpan(maxLineSpan) }) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "SAVED STORIES",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "${uiState.bookmarkedArticles.size} saved",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }

    if (uiState.bookmarkedArticles.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              modifier = Modifier.size(54.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.BookmarkBorder,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(26.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.empty_saved_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.empty_saved_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      items(uiState.bookmarkedArticles, key = { it.id }) { article ->
        SavedArticleCard(
          article = article,
          onOpen = { onOpenArticle(article) },
          onRemoveBookmark = { onToggleBookmark(article) },
        )
      }
    }
  }
}

@Composable
private fun MetricPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun SavedArticleCard(
  article: NewsArticle,
  onOpen: () -> Unit,
  onRemoveBookmark: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth().clickable { onOpen() }.testTag("saved_card_${article.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ArticleCoverImage(
        article = article,
        modifier = Modifier.size(86.dp).clip(RoundedCornerShape(12.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TopicKickerBadge(
            topicId = article.topicId,
            label = article.topicLabel,
            onDarkPhoto = false,
          )
          IconButton(onClick = onRemoveBookmark) {
            Icon(
              imageVector = Icons.Filled.Bookmark,
              contentDescription = stringResource(R.string.action_remove_bookmark),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Text(
          text = article.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        ArticleBylineRow(article = article, onDarkPhoto = false)
      }
    }
  }
}
