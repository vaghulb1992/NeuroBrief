package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NewsArticle
import com.example.ui.components.CoverSpreadPage
import com.example.ui.components.FullBleedFeaturePage
import com.example.ui.components.MagazineLayoutBuilder
import com.example.ui.components.MagazinePage
import com.example.ui.components.SplitDuoPage
import com.example.ui.components.TypographicSpotlightPage
import com.example.ui.components.WideEditorialGridPage
import com.example.ui.theme.AlabasterInk
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassChipDark
import com.example.ui.viewmodel.NeuroBriefUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

@Composable
fun FlipMagazineScreen(
  uiState: NeuroBriefUiState,
  onSelectFilter: (String) -> Unit,
  onRefresh: () -> Unit,
  onOpenArticle: (NewsArticle) -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShareArticle: (NewsArticle) -> Unit,
  onOpenTopics: () -> Unit,
  onDismissError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val todayDateLabel = remember {
    SimpleDateFormat("EEE, MMM d", Locale.US).format(Date()).uppercase()
  }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // Original NeuroBrief Futuristic Masthead Bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
          painter = painterResource(id = R.drawable.img_launcher_brainnews_clean),
          contentDescription = stringResource(R.string.app_name),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(9.dp))
              .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text =
                buildAnnotatedString {
                  withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                    append("NEURO")
                  }
                  withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                    append("BRIEF")
                  }
                },
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = todayDateLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(11.dp),
            )
            val statusLine =
              when {
                uiState.refreshStatusText != null -> uiState.refreshStatusText
                uiState.preferences.lastRefreshEpochMs > 0L ->
                  "${uiState.filteredArticles.size} unique • ${uiState.preferences.lastDuplicatesFiltered} dupes cut • next ${uiState.minutesUntilNextRefresh}m"
                else -> "Live hourly neural news briefing"
              }
            Text(
              text = statusLine,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onOpenTopics,
          modifier = Modifier.testTag("masthead_topics_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Tune,
            contentDescription = stringResource(R.string.nav_topics),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        val spinTransition = rememberInfiniteTransition(label = "refresh_spin")
        val spinAngle by
          spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
            label = "refresh_angle",
          )
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("masthead_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = stringResource(R.string.action_refresh),
            tint =
              if (uiState.isRefreshing) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.rotate(if (uiState.isRefreshing) spinAngle else 0f),
          )
        }
      }
    }

    // Topic & Custom Keyword Filter Strip
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth().testTag("topic_filter_strip"),
    ) {
      items(uiState.filterChips, key = { it.id }) { chip ->
        val selected = chip.id == uiState.activeFilterId
        FilterChip(
          selected = selected,
          onClick = { onSelectFilter(chip.id) },
          label = {
            Text(
              text = chip.label,
              style = MaterialTheme.typography.labelLarge,
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              containerColor = MaterialTheme.colorScheme.surfaceContainer,
              labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = MaterialTheme.colorScheme.outline,
              selectedBorderColor = MaterialTheme.colorScheme.secondary,
            ),
          shape = RoundedCornerShape(50),
          modifier = Modifier.testTag("filter_chip_${chip.id}"),
        )
      }
    }

    if (uiState.isRefreshing) {
      LinearProgressIndicator(
        modifier = Modifier.fillMaxWidth().height(2.dp),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceContainer,
      )
    }

    // Error Banner
    AnimatedVisibility(visible = uiState.errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
      uiState.errorMessage?.let { msg ->
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp)
              .clickable { onDismissError() },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = msg,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "RETRY",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.clickable { onRefresh() }.padding(4.dp),
            )
          }
        }
      }
    }

    // NeuroBrief Kinetic Depth-Stack Briefing Deck
    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val isWideScreen = maxWidth >= 680.dp
      val pages =
        remember(uiState.filteredArticles, isWideScreen) {
          MagazineLayoutBuilder.buildPages(uiState.filteredArticles, isWideScreen)
        }

      if (pages.isEmpty()) {
        EmptyMagazineStage(
          isRefreshing = uiState.isRefreshing,
          statusText = uiState.refreshStatusText,
          onRefresh = onRefresh,
          onOpenTopics = onOpenTopics,
        )
      } else {
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })
        val progressFraction by
          animateFloatAsState(
            targetValue = (pagerState.currentPage + 1).toFloat() / pages.size.coerceAtLeast(1),
            animationSpec = tween(260),
            label = "deck_progress",
          )

        LaunchedEffect(uiState.activeFilterId) {
          if (pagerState.currentPage != 0) {
            pagerState.scrollToPage(0)
          }
        }

        LaunchedEffect(pagerState.settledPage) {
          if (pagerState.settledPage > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
        }

        Column(modifier = Modifier.fillMaxSize()) {
          // Signature NeuroBrief Edition Progress Rail
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(progressFraction)
                  .height(3.dp)
                  .clip(RoundedCornerShape(50))
                  .background(
                    Brush.horizontalGradient(
                      listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                      )
                    )
                  ),
            )
          }

          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            VerticalPager(
              state = pagerState,
              beyondViewportPageCount = 1,
              modifier = Modifier.fillMaxSize().testTag("magazine_vertical_pager"),
            ) { pageIndex ->
              val pageOffset =
                (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
              val absOffset = abs(pageOffset).coerceIn(0f, 1f)

              // NeuroBrief signature Kinetic Depth-Stack motion:
              // outgoing briefing tilts crisply upward while incoming card rises from behind
              Box(
                modifier =
                  Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                      cameraDistance = 20f * density
                      if (pageOffset > 0f) {
                        transformOrigin = TransformOrigin(0.5f, 0.15f)
                        rotationX = (pageOffset * 18f).coerceAtMost(22f)
                        scaleX = 1f - absOffset * 0.06f
                        scaleY = 1f - absOffset * 0.04f
                        alpha = (1f - absOffset * 0.5f).coerceIn(0.45f, 1f)
                      } else if (pageOffset < 0f) {
                        transformOrigin = TransformOrigin(0.5f, 0.85f)
                        scaleX = 0.90f + (1f - absOffset) * 0.10f
                        scaleY = 0.92f + (1f - absOffset) * 0.08f
                        alpha = 0.6f + (1f - absOffset) * 0.4f
                      }
                    },
              ) {
                when (val page = pages[pageIndex]) {
                  is MagazinePage.CoverSpread ->
                    CoverSpreadPage(
                      lead = page.lead,
                      sideStories = page.sideStories,
                      onOpenArticle = onOpenArticle,
                      onToggleBookmark = onToggleBookmark,
                      onShareArticle = onShareArticle,
                    )
                  is MagazinePage.FullBleedFeature ->
                    FullBleedFeaturePage(
                      article = page.article,
                      onOpenArticle = onOpenArticle,
                      onToggleBookmark = onToggleBookmark,
                      onShareArticle = onShareArticle,
                    )
                  is MagazinePage.SplitDuo ->
                    SplitDuoPage(
                      primary = page.primary,
                      secondary = page.secondary,
                      onOpenArticle = onOpenArticle,
                      onToggleBookmark = onToggleBookmark,
                      onShareArticle = onShareArticle,
                    )
                  is MagazinePage.TypographicSpotlight ->
                    TypographicSpotlightPage(
                      article = page.article,
                      issueNumber = page.issueNumber,
                      onOpenArticle = onOpenArticle,
                      onToggleBookmark = onToggleBookmark,
                      onShareArticle = onShareArticle,
                    )
                  is MagazinePage.WideEditorialGrid ->
                    WideEditorialGridPage(
                      lead = page.lead,
                      companions = page.companions,
                      variant = page.variant,
                      onOpenArticle = onOpenArticle,
                      onToggleBookmark = onToggleBookmark,
                      onShareArticle = onShareArticle,
                    )
                }

                if (absOffset > 0.02f) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxSize()
                        .background(
                          Color(0xFF040814).copy(alpha = (absOffset * 0.34f).coerceAtMost(0.36f))
                        ),
                  )
                }
              }
            }
          }

          if (pages.size > 1) {
            FlipControlBar(
              currentPage = pagerState.currentPage,
              totalPages = pages.size,
              onFlipPrevious = {
                if (pagerState.currentPage > 0) {
                  scope.launch {
                    pagerState.animateScrollToPage(
                      page = pagerState.currentPage - 1,
                      animationSpec = tween(durationMillis = 380),
                    )
                  }
                }
              },
              onFlipNext = {
                if (pagerState.currentPage < pages.lastIndex) {
                  scope.launch {
                    pagerState.animateScrollToPage(
                      page = pagerState.currentPage + 1,
                      animationSpec = tween(durationMillis = 380),
                    )
                  }
                }
              },
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FlipControlBar(
  currentPage: Int,
  totalPages: Int,
  onFlipPrevious: () -> Unit,
  onFlipNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.testTag("flip_control_capsule"),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onFlipPrevious,
      enabled = currentPage > 0,
      modifier = Modifier.testTag("flip_prev_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.KeyboardArrowUp,
        contentDescription = stringResource(R.string.action_flip_prev),
        tint =
          if (currentPage > 0) MaterialTheme.colorScheme.onBackground
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
      )
    }

    Text(
      text =
        "PAGE ${(currentPage + 1).toString().padStart(2, '0')} / ${totalPages.toString().padStart(2, '0')}  •  SWIPE OR TAP",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.secondary,
      textAlign = TextAlign.Center,
    )

    IconButton(
      onClick = onFlipNext,
      enabled = currentPage < totalPages - 1,
      modifier = Modifier.testTag("flip_next_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.KeyboardArrowDown,
        contentDescription = stringResource(R.string.action_flip_next),
        tint =
          if (currentPage < totalPages - 1) MaterialTheme.colorScheme.onBackground
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
      )
    }
  }
}

@Composable
private fun EmptyMagazineStage(
  isRefreshing: Boolean,
  statusText: String?,
  onRefresh: () -> Unit,
  onOpenTopics: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(16.dp)
        .clip(RoundedCornerShape(24.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_editorial_world_1797759547411),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(Color(0xC405070C), Color(0xEB05070C), Color(0xF705070C))
            )
          ),
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(32.dp),
    ) {
      if (isRefreshing) {
        CircularProgressIndicator(
          color = MaterialTheme.colorScheme.secondary,
          strokeWidth = 3.dp,
          modifier = Modifier.size(44.dp),
        )
      } else {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
          modifier = Modifier.size(64.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(30.dp),
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(20.dp))
      Text(
        text = stringResource(R.string.empty_feed_title),
        style = MaterialTheme.typography.headlineMedium,
        color = AlabasterInk,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = statusText ?: stringResource(R.string.empty_feed_body),
        style = MaterialTheme.typography.bodyMedium,
        color = AlabasterInk.copy(alpha = 0.78f),
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(24.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = onRefresh,
          enabled = !isRefreshing,
          modifier = Modifier.testTag("empty_scrape_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = if (isRefreshing) "Scanning…" else "Load Live News")
        }
        Surface(
          onClick = onOpenTopics,
          shape = RoundedCornerShape(50),
          color = GlassChipDark,
          border = BorderStroke(1.dp, GlassBorderLight),
          modifier = Modifier.testTag("empty_choose_topics_button"),
        ) {
          Text(
            text = "Choose Topics",
            style = MaterialTheme.typography.labelLarge,
            color = AlabasterInk,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
          )
        }
      }
    }
  }
}
