package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NewsTopic
import com.example.data.model.TopicCatalog
import com.example.ui.theme.AlabasterInk
import com.example.ui.theme.GlassChipDark
import com.example.ui.viewmodel.NeuroBriefUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicStudioScreen(
  uiState: NeuroBriefUiState,
  onToggleTopic: (String) -> Unit,
  onAddCustomKeyword: (String) -> Unit,
  onRemoveCustomKeyword: (String) -> Unit,
  onApplyAndScrape: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var keywordInput by rememberSaveable { mutableStateOf("") }

  fun submitKeyword() {
    val trimmed = keywordInput.trim()
    if (trimmed.length >= 2) {
      onAddCustomKeyword(trimmed)
      keywordInput = ""
    }
  }

  Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 162.dp),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 12.dp,
          bottom = if (uiState.hasPendingTopicChanges) 96.dp else 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize().testTag("topics_grid"),
    ) {
      // Header Block
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(modifier = Modifier.padding(bottom = 4.dp)) {
          Text(
            text = "EDITION CURATION",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.topics_header_title),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.topics_header_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Custom Keyword Scraper Section
      item(span = { GridItemSpan(maxLineSpan) }) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Tag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Custom Keyword Feeds",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Track any topic, company, team, or city across live web news.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = keywordInput,
                onValueChange = { if (it.length <= 36) keywordInput = it },
                placeholder = {
                  Text(
                    text = stringResource(R.string.custom_keyword_placeholder),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitKeyword() }),
                shape = RoundedCornerShape(14.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  ),
                modifier = Modifier.weight(1f).testTag("custom_keyword_input"),
              )
              Button(
                onClick = { submitKeyword() },
                enabled = keywordInput.trim().length >= 2,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.testTag("add_keyword_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.custom_keyword_add))
              }
            }

            // Active Custom Keywords
            if (uiState.preferences.customKeywords.isNotEmpty()) {
              Spacer(modifier = Modifier.height(12.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                uiState.preferences.customKeywords.sorted().forEach { kw ->
                  InputChip(
                    selected = true,
                    onClick = { onRemoveCustomKeyword(kw) },
                    label = { Text(text = "#$kw", style = MaterialTheme.typography.labelLarge) },
                    trailingIcon = {
                      Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Remove $kw",
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    colors =
                      InputChipDefaults.inputChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      ),
                    modifier = Modifier.testTag("active_keyword_$kw"),
                  )
                }
              }
            }

            // Quick Keyword Suggestions
            val remainingSuggestions =
              TopicCatalog.suggestedCustomKeywords.filter { suggestion ->
                uiState.preferences.customKeywords.none { it.equals(suggestion, ignoreCase = true) }
              }
            if (remainingSuggestions.isNotEmpty()) {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "TRENDING KEYWORDS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                remainingSuggestions.take(6).forEach { suggestion ->
                  SuggestionChip(
                    onClick = { onAddCustomKeyword(suggestion) },
                    label = {
                      Text(
                        text = "+ $suggestion",
                        style = MaterialTheme.typography.labelMedium,
                      )
                    },
                    colors =
                      SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                      ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("suggest_keyword_$suggestion"),
                  )
                }
              }
            }
          }
        }
      }

      // Section label for Built-in Beats
      item(span = { GridItemSpan(maxLineSpan) }) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "EDITORIAL BEATS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${uiState.preferences.selectedTopicIds.size} selected",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Category Cards Grid
      items(TopicCatalog.allTopics, key = { it.id }) { topic ->
        val isSelected = topic.id in uiState.preferences.selectedTopicIds
        TopicSelectionTile(
          topic = topic,
          isSelected = isSelected,
          onClick = { onToggleTopic(topic.id) },
        )
      }
    }

    // Floating Apply & Scrape Banner whenever preferences were updated
    AnimatedVisibility(
      visible = uiState.hasPendingTopicChanges,
      enter = slideInVertically { it } + fadeIn(),
      exit = slideOutVertically { it } + fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
    ) {
      Button(
        onClick = onApplyAndScrape,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = Modifier.testTag("apply_topics_scrape_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Refresh,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Update & Scrape My Edition",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun TopicSelectionTile(
  topic: NewsTopic,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val accentColor = Color(topic.accentColorHex)
  val scale by
    animateFloatAsState(
      targetValue = if (isSelected) 1f else 0.98f,
      animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
      label = "topic_tile_scale",
    )

  Box(
    modifier =
      Modifier
        .scale(scale)
        .fillMaxWidth()
        .height(172.dp)
        .clip(RoundedCornerShape(20.dp))
        .border(
          width = if (isSelected) 2.dp else 1.dp,
          color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline,
          shape = RoundedCornerShape(20.dp),
        )
        .clickable { onClick() }
        .testTag("topic_card_${topic.id}"),
  ) {
    Image(
      painter = painterResource(id = topic.fallbackArtworkRes),
      contentDescription = topic.name,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colorStops =
                arrayOf(
                  0.0f to Color(0x990A0C10),
                  0.45f to Color(0xBB0A0C10),
                  1.0f to Color(0xF20A0C10),
                )
            )
          ),
    )

    // Top row: accent stripe + selected indicator
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp).align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = GlassChipDark,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
          Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(accentColor))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "${topic.feedUrls.size} FEEDS",
            style = MaterialTheme.typography.labelSmall,
            color = AlabasterInk,
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = if (isSelected) accentColor else GlassChipDark,
        border = BorderStroke(1.dp, if (isSelected) accentColor else Color(0x44FFFFFF)),
        modifier = Modifier.size(28.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isSelected) Icons.Filled.Check else Icons.Outlined.AutoAwesome,
            contentDescription = if (isSelected) "Selected" else "Not selected",
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    // Bottom title & tagline
    Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
      Text(
        text = topic.name,
        style = MaterialTheme.typography.headlineSmall,
        color = AlabasterInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = topic.tagline,
        style = MaterialTheme.typography.bodySmall,
        color = AlabasterInk.copy(alpha = 0.78f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
