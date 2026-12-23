package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.NewsArticle
import com.example.data.model.TopicCatalog
import com.example.ui.theme.AlabasterInk
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassChipDark
import com.example.ui.theme.PhotoScrimBottom
import com.example.ui.theme.PhotoScrimMid
import com.example.ui.theme.PhotoScrimTop

@Composable
fun ArticleCoverImage(
  article: NewsArticle,
  modifier: Modifier = Modifier,
) {
  val fallbackRes = TopicCatalog.fallbackDrawableForTopic(article.topicId)
  if (article.imageUrl.isNullOrBlank()) {
    Image(
      painter = painterResource(id = fallbackRes),
      contentDescription = article.title,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    val context = LocalContext.current
    SubcomposeAsyncImage(
      model =
        ImageRequest.Builder(context)
          .data(article.imageUrl)
          .crossfade(300)
          .build(),
      contentDescription = article.title,
      contentScale = ContentScale.Crop,
      modifier = modifier,
      loading = {
        Image(
          painter = painterResource(id = fallbackRes),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      },
      error = {
        Image(
          painter = painterResource(id = fallbackRes),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      },
    )
  }
}

@Composable
fun TopicKickerBadge(
  topicId: String,
  label: String,
  onDarkPhoto: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val accentColor =
    TopicCatalog.findById(topicId)?.let { Color(it.accentColorHex) }
      ?: MaterialTheme.colorScheme.secondary
  val container =
    if (onDarkPhoto) GlassChipDark else MaterialTheme.colorScheme.surfaceContainerHigh
  val textColor = if (onDarkPhoto) AlabasterInk else MaterialTheme.colorScheme.onSurface
  val borderColor = if (onDarkPhoto) GlassBorderLight else MaterialTheme.colorScheme.outline

  Surface(
    shape = RoundedCornerShape(50),
    color = container,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(accentColor),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun CoverSpreadPage(
  lead: NewsArticle,
  sideStories: List<NewsArticle>,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShareArticle: (NewsArticle) -> Unit,
  modifier: Modifier = Modifier,
) {
  val signalGradient =
    Brush.horizontalGradient(
      listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )

  if (sideStories.isEmpty()) {
    Box(
      modifier =
        modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .clip(RoundedCornerShape(24.dp))
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
          .clickable { onOpenArticle(lead) }
          .testTag("cover_story_card"),
    ) {
      ArticleCoverImage(article = lead, modifier = Modifier.fillMaxSize())
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colorStops =
                  arrayOf(
                    0.0f to PhotoScrimTop.copy(alpha = 0.62f),
                    0.35f to PhotoScrimMid,
                    0.65f to Color(0xD6050811),
                    1.0f to PhotoScrimBottom,
                  )
              )
            ),
      )

      // Top overlay row: Lead Brief badge + actions
      Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(signalGradient)
                .padding(horizontal = 9.dp, vertical = 4.dp),
          ) {
            Text(
              text = "LEAD BRIEF",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
          TopicKickerBadge(topicId = lead.topicId, label = lead.topicLabel, onDarkPhoto = true)
        }

        Row {
          IconButton(
            onClick = { onToggleBookmark(lead) },
            modifier = Modifier.testTag("bookmark_cover_button"),
          ) {
            Icon(
              imageVector =
                if (lead.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription =
                stringResource(
                  if (lead.isBookmarked) R.string.action_remove_bookmark else R.string.action_bookmark
                ),
              tint = if (lead.isBookmarked) MaterialTheme.colorScheme.secondary else AlabasterInk,
            )
          }
          IconButton(
            onClick = { onShareArticle(lead) },
            modifier = Modifier.testTag("share_cover_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = AlabasterInk,
            )
          }
        }
      }

      // Bottom NeuroBrief editorial block
      Column(
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(22.dp),
      ) {
        Box(
          modifier =
            Modifier
              .width(52.dp)
              .height(3.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(signalGradient),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = lead.title,
          style = MaterialTheme.typography.displayMedium,
          color = AlabasterInk,
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = lead.summary,
          style = MaterialTheme.typography.bodyMedium,
          color = AlabasterInk.copy(alpha = 0.85f),
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ArticleBylineRow(article = lead, onDarkPhoto = true)
          Surface(
            shape = RoundedCornerShape(50),
            color = GlassChipDark,
            border = BorderStroke(1.dp, GlassBorderLight),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Text(
                text = "FULL STORY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary,
              )
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(13.dp),
              )
            }
          }
        }
      }
    }
  } else {
    Row(
      modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(modifier = Modifier.weight(0.58f).fillMaxHeight()) {
        CoverSpreadPage(
          lead = lead,
          sideStories = emptyList(),
          onOpenArticle = onOpenArticle,
          onToggleBookmark = onToggleBookmark,
          onShareArticle = onShareArticle,
          modifier = Modifier.fillMaxSize(),
        )
      }
      Column(
        modifier = Modifier.weight(0.42f).fillMaxHeight().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        sideStories.forEach { story ->
          CompactMagazineCard(
            article = story,
            onOpenArticle = onOpenArticle,
            onToggleBookmark = onToggleBookmark,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
fun FullBleedFeaturePage(
  article: NewsArticle,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShareArticle: (NewsArticle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(24.dp))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
        .clickable { onOpenArticle(article) }
        .testTag("feature_story_card"),
  ) {
    ArticleCoverImage(article = article, modifier = Modifier.fillMaxSize())
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colorStops =
                arrayOf(
                  0.0f to PhotoScrimTop.copy(alpha = 0.55f),
                  0.38f to Color.Transparent,
                  0.68f to Color(0xDC050811),
                  1.0f to PhotoScrimBottom,
                )
            )
          ),
    )

    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      TopicKickerBadge(topicId = article.topicId, label = article.topicLabel, onDarkPhoto = true)
      Row {
        IconButton(onClick = { onToggleBookmark(article) }) {
          Icon(
            imageVector =
              if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = stringResource(R.string.action_bookmark),
            tint = if (article.isBookmarked) MaterialTheme.colorScheme.secondary else AlabasterInk,
          )
        }
        IconButton(onClick = { onShareArticle(article) }) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = stringResource(R.string.action_share),
            tint = AlabasterInk,
          )
        }
      }
    }

    Column(
      modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(22.dp),
    ) {
      Text(
        text = article.title,
        style = MaterialTheme.typography.headlineLarge,
        color = AlabasterInk,
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = article.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = AlabasterInk.copy(alpha = 0.85f),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ArticleBylineRow(article = article, onDarkPhoto = true)
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun SplitDuoPage(
  primary: NewsArticle,
  secondary: NewsArticle,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShareArticle: (NewsArticle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier
          .weight(0.57f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
          .clickable { onOpenArticle(primary) }
          .testTag("split_primary_card"),
    ) {
      ArticleCoverImage(article = primary, modifier = Modifier.fillMaxSize())
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colorStops =
                  arrayOf(
                    0.0f to Color(0x88050811),
                    0.38f to Color(0x22050811),
                    0.72f to Color(0xDC050811),
                    1.0f to Color(0xF5050811),
                  )
              )
            ),
      )
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp).align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TopicKickerBadge(topicId = primary.topicId, label = primary.topicLabel, onDarkPhoto = true)
        IconButton(onClick = { onToggleBookmark(primary) }) {
          Icon(
            imageVector =
              if (primary.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = stringResource(R.string.action_bookmark),
            tint = if (primary.isBookmarked) MaterialTheme.colorScheme.secondary else AlabasterInk,
          )
        }
      }
      Column(
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(18.dp),
      ) {
        Text(
          text = primary.title,
          style = MaterialTheme.typography.headlineMedium,
          color = AlabasterInk,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = primary.summary,
          style = MaterialTheme.typography.bodySmall,
          color = AlabasterInk.copy(alpha = 0.82f),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(10.dp))
        ArticleBylineRow(article = primary, onDarkPhoto = true)
      }
    }

    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier =
        Modifier
          .weight(0.43f)
          .fillMaxWidth()
          .clickable { onOpenArticle(secondary) }
          .testTag("split_secondary_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TopicKickerBadge(
            topicId = secondary.topicId,
            label = secondary.topicLabel,
            onDarkPhoto = false,
          )
          Row {
            IconButton(onClick = { onToggleBookmark(secondary) }) {
              Icon(
                imageVector =
                  if (secondary.isBookmarked) Icons.Filled.Bookmark
                  else Icons.Outlined.BookmarkBorder,
                contentDescription = stringResource(R.string.action_bookmark),
                tint =
                  if (secondary.isBookmarked) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(onClick = { onShareArticle(secondary) }) {
              Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = stringResource(R.string.action_share),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(
          modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = secondary.title,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = secondary.summary,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          ArticleCoverImage(
            article = secondary,
            modifier =
              Modifier
                .width(104.dp)
                .fillMaxHeight(0.86f)
                .clip(RoundedCornerShape(14.dp)),
          )
        }

        Column {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(8.dp))
          ArticleBylineRow(article = secondary, onDarkPhoto = false)
        }
      }
    }
  }
}

@Composable
fun TypographicSpotlightPage(
  article: NewsArticle,
  issueNumber: Int,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShareArticle: (NewsArticle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier =
      modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .clickable { onOpenArticle(article) }
        .testTag("spotlight_story_card"),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      ArticleCoverImage(
        article = article,
        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.42f).align(Alignment.TopCenter),
      )
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colorStops =
                  arrayOf(
                    0.0f to MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    0.35f to MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    1.0f to MaterialTheme.colorScheme.surface,
                  )
              )
            ),
      )

      Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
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
          Text(
            text = "BRIEFING ${issueNumber.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }

        Column(modifier = Modifier.padding(vertical = 12.dp)) {
          Row(verticalAlignment = Alignment.Top) {
            Box(
              modifier =
                Modifier
                  .padding(top = 6.dp)
                  .width(4.dp)
                  .height(78.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(
                    Brush.verticalGradient(
                      listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                      )
                    )
                  ),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
              text = article.title,
              style = MaterialTheme.typography.displayMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 5,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = article.summary,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Column {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ArticleBylineRow(article = article, onDarkPhoto = false)
            Row {
              IconButton(onClick = { onToggleBookmark(article) }) {
                Icon(
                  imageVector =
                    if (article.isBookmarked) Icons.Filled.Bookmark
                    else Icons.Outlined.BookmarkBorder,
                  contentDescription = stringResource(R.string.action_bookmark),
                  tint =
                    if (article.isBookmarked) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(onClick = { onShareArticle(article) }) {
                Icon(
                  imageVector = Icons.Outlined.Share,
                  contentDescription = stringResource(R.string.action_share),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun WideEditorialGridPage(
  lead: NewsArticle,
  companions: List<NewsArticle>,
  variant: Int,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShareArticle: (NewsArticle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    val leadColumn: @Composable () -> Unit = {
      Box(modifier = Modifier.weight(0.54f).fillMaxHeight()) {
        FullBleedFeaturePage(
          article = lead,
          onOpenArticle = onOpenArticle,
          onToggleBookmark = onToggleBookmark,
          onShareArticle = onShareArticle,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
    val companionsColumn: @Composable () -> Unit = {
      Column(
        modifier = Modifier.weight(0.46f).fillMaxHeight().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        companions.forEach { item ->
          CompactMagazineCard(
            article = item,
            onOpenArticle = onOpenArticle,
            onToggleBookmark = onToggleBookmark,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      }
    }

    if (variant == 0) {
      leadColumn()
      companionsColumn()
    } else {
      companionsColumn()
      leadColumn()
    }
  }
}

@Composable
fun CompactMagazineCard(
  article: NewsArticle,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.clickable { onOpenArticle(article) },
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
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
          IconButton(onClick = { onToggleBookmark(article) }) {
            Icon(
              imageVector =
                if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = stringResource(R.string.action_bookmark),
              tint =
                if (article.isBookmarked) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Text(
          text = article.title,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        ArticleBylineRow(article = article, onDarkPhoto = false)
      }
      ArticleCoverImage(
        article = article,
        modifier =
          Modifier
            .width(108.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp)),
      )
    }
  }
}

@Composable
fun ArticleBylineRow(
  article: NewsArticle,
  onDarkPhoto: Boolean,
  modifier: Modifier = Modifier,
) {
  val textColor =
    if (onDarkPhoto) AlabasterInk.copy(alpha = 0.85f)
    else MaterialTheme.colorScheme.onSurfaceVariant
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier = modifier,
  ) {
    Text(
      text = article.sourceName.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = if (onDarkPhoto) AlabasterInk else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(text = "•", style = MaterialTheme.typography.labelSmall, color = textColor)
    Text(
      text = MagazineLayoutBuilder.formatRelativeTime(article.publishedAt),
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
    )
    Text(text = "•", style = MaterialTheme.typography.labelSmall, color = textColor)
    Icon(
      imageVector = Icons.Outlined.Schedule,
      contentDescription = null,
      tint = textColor,
      modifier = Modifier.size(12.dp),
    )
    Text(
      text = "${article.readTimeMinutes}m",
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
    )
  }
}
