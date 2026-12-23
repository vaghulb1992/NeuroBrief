package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.NewsArticle
import com.example.data.scraper.RssAtomParser
import com.example.ui.components.ArticleBylineRow
import com.example.ui.components.ArticleCoverImage
import com.example.ui.components.TopicKickerBadge
import com.example.ui.viewmodel.ReaderState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArticleReaderOverlay(
  readerState: ReaderState,
  fontScale: Float,
  onClose: () -> Unit,
  onToggleBookmark: (NewsArticle) -> Unit,
  onShare: (NewsArticle) -> Unit,
  onOpenOriginalUrl: (String) -> Unit,
  onAdjustFontScale: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val article = readerState.article
  // Opens the full web article immediately on click, with one-tap toggle to clean Reader Mode
  var isReaderMode by rememberSaveable(article.id) { mutableStateOf(false) }
  var webProgress by remember(article.id) { mutableIntStateOf(0) }
  var isPageLoading by remember(article.id) { mutableStateOf(true) }
  var webViewRef by remember(article.id) { mutableStateOf<WebView?>(null) }

  BackHandler {
    val wv = webViewRef
    if (!isReaderMode && wv != null && wv.canGoBack()) {
      wv.goBack()
    } else {
      onClose()
    }
  }

  DisposableEffect(article.id) {
    onDispose {
      webViewRef?.stopLoading()
      webViewRef?.destroy()
      webViewRef = null
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = modifier.fillMaxSize().testTag("article_reader_overlay"),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top Full-Article Action Bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          IconButton(onClick = onClose, modifier = Modifier.testTag("reader_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.action_close),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
            Text(
              text = article.sourceName,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (isReaderMode) "Clean Reader View" else "Full Live Article",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
              maxLines = 1,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          // One-tap Full Web / Reader Mode Switcher
          Surface(
            onClick = { isReaderMode = !isReaderMode },
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.testTag("reader_mode_toggle"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
              Icon(
                imageVector = if (isReaderMode) Icons.Outlined.Public else Icons.Outlined.MenuBook,
                contentDescription = stringResource(R.string.action_reader_mode),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = if (isReaderMode) "WEB" else "READER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          IconButton(
            onClick = { onToggleBookmark(article) },
            modifier = Modifier.testTag("reader_bookmark_button"),
          ) {
            Icon(
              imageVector =
                if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = stringResource(R.string.action_bookmark),
              tint =
                if (article.isBookmarked) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = { onShare(article) },
            modifier = Modifier.testTag("reader_share_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = stringResource(R.string.action_share),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = { onOpenOriginalUrl(article.originalUrl) },
            modifier = Modifier.testTag("reader_external_browser_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
              contentDescription = stringResource(R.string.action_open_original),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (!isReaderMode && isPageLoading) {
        LinearProgressIndicator(
          progress = { (webProgress.coerceIn(10, 100)) / 100f },
          modifier = Modifier.fillMaxWidth().height(2.5.dp),
          color = MaterialTheme.colorScheme.secondary,
          trackColor = MaterialTheme.colorScheme.surfaceContainer,
        )
      }

      if (!isReaderMode && RssAtomParser.isSafeHttpUrl(article.originalUrl)) {
        // Full Live Original Article WebView (sandboxed safely)
        AndroidView(
          factory = { context ->
            WebView(context).apply {
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              settings.loadWithOverviewMode = true
              settings.useWideViewPort = true
              settings.builtInZoomControls = true
              settings.displayZoomControls = false
              settings.allowFileAccess = false
              settings.allowContentAccess = false
              settings.setSupportMultipleWindows(false)
              settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

              webChromeClient =
                object : WebChromeClient() {
                  override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    webProgress = newProgress
                    isPageLoading = newProgress < 98
                  }
                }
              webViewClient =
                object : WebViewClient() {
                  override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    isPageLoading = true
                  }

                  override fun onPageFinished(view: WebView?, url: String?) {
                    isPageLoading = false
                    webProgress = 100
                  }

                  override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                  ): Boolean {
                    val targetUrl = request?.url?.toString().orEmpty()
                    // Allow safe http/https navigation inside full article viewer; block custom/unsafe schemes
                    return !RssAtomParser.isSafeHttpUrl(targetUrl)
                  }
                }
              loadUrl(article.originalUrl)
              webViewRef = this
            }
          },
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .navigationBarsPadding()
              .testTag("full_article_webview"),
        )
      } else {
        // Clean Distraction-Free Reader Mode
        CleanReaderContent(
          readerState = readerState,
          fontScale = fontScale,
          onAdjustFontScale = onAdjustFontScale,
          onOpenOriginalUrl = onOpenOriginalUrl,
          onSwitchToWeb = { isReaderMode = false },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun CleanReaderContent(
  readerState: ReaderState,
  fontScale: Float,
  onAdjustFontScale: (Float) -> Unit,
  onOpenOriginalUrl: (String) -> Unit,
  onSwitchToWeb: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val article = readerState.article
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier,
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 680.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onAdjustFontScale(-0.1f) },
          modifier = Modifier.testTag("reader_font_decrease"),
        ) {
          Icon(
            imageVector = Icons.Outlined.TextDecrease,
            contentDescription = "Decrease text size",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = { onAdjustFontScale(0.1f) },
          modifier = Modifier.testTag("reader_font_increase"),
        ) {
          Icon(
            imageVector = Icons.Outlined.TextIncrease,
            contentDescription = "Increase text size",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(22.dp)),
      ) {
        ArticleCoverImage(article = article, modifier = Modifier.fillMaxSize())
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x88050811)))),
        )
        TopicKickerBadge(
          topicId = article.topicId,
          label = article.topicLabel,
          onDarkPhoto = true,
          modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = article.title,
        style =
          MaterialTheme.typography.displayMedium.copy(
            fontSize = (28f * fontScale).sp,
            lineHeight = (35f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.onBackground,
      )

      Spacer(modifier = Modifier.height(12.dp))
      ArticleBylineRow(article = article, onDarkPhoto = false)
      if (article.author.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "By ${article.author}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = article.summary,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontSize = (17f * fontScale).sp,
            lineHeight = (27f * fontScale).sp,
          ),
        color = MaterialTheme.colorScheme.onBackground,
      )

      Spacer(modifier = Modifier.height(18.dp))

      when {
        readerState.isLoadingFullText -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp),
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = "Extracting clean Reader text…",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        !readerState.extractedBody.isNullOrBlank() -> {
          readerState.extractedBody.split("\n\n").forEach { paragraph ->
            Text(
              text = paragraph,
              style =
                MaterialTheme.typography.bodyLarge.copy(
                  fontSize = (16f * fontScale).sp,
                  lineHeight = (26f * fontScale).sp,
                ),
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
            )
            Spacer(modifier = Modifier.height(14.dp))
          }
        }
        else -> {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth().clickable { onSwitchToWeb() },
          ) {
            Text(
              text = "Tap here to switch back to Full Live Web View for the publisher's complete interactive article.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))
      Button(
        onClick = { onOpenOriginalUrl(article.originalUrl) },
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = Modifier.fillMaxWidth().testTag("reader_open_original_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Open in External Browser")
      }
      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}
