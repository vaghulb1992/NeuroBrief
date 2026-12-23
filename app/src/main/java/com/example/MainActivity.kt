package com.example

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.NewsArticle
import com.example.data.scraper.RssAtomParser
import com.example.ui.screens.ArticleReaderOverlay
import com.example.ui.screens.FlipMagazineScreen
import com.example.ui.screens.SavedAndSettingsScreen
import com.example.ui.screens.TopicStudioScreen
import com.example.ui.theme.NeuroBriefTheme
import com.example.ui.viewmodel.AppDestination
import com.example.ui.viewmodel.NeuroBriefViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: NeuroBriefViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val isDark = uiState.preferences.darkEditorialTheme
      val lifecycleOwner = LocalLifecycleOwner.current

      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_RESUME) {
            viewModel.checkHourlyRefreshIfDue()
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
          navigationBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
      }

      NeuroBriefTheme(darkTheme = isDark) {
        NeuroBriefAppShell(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun NeuroBriefAppShell(viewModel: NeuroBriefViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var currentDestination by rememberSaveable { mutableStateOf(AppDestination.FLIP) }
  val context = LocalContext.current

  // Return to Flip Magazine on Back press from secondary tabs
  BackHandler(enabled = currentDestination != AppDestination.FLIP && uiState.activeReader == null) {
    currentDestination = AppDestination.FLIP
  }

  fun shareArticle(article: NewsArticle) {
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, article.title)
        putExtra(Intent.EXTRA_TEXT, "${article.title}\n\n${article.originalUrl}")
      }
    try {
      context.startActivity(Intent.createChooser(shareIntent, "Share story"))
    } catch (_: ActivityNotFoundException) {
      // Ignore if no share handler available
    }
  }

  fun openExternalUrl(url: String) {
    if (!RssAtomParser.isSafeHttpUrl(url)) return
    val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
      context.startActivity(viewIntent)
    } catch (_: ActivityNotFoundException) {
      // Ignore if no browser available
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 680.dp

      val contentBody: @Composable (Modifier) -> Unit = { contentMod ->
        when (currentDestination) {
          AppDestination.FLIP ->
            FlipMagazineScreen(
              uiState = uiState,
              onSelectFilter = viewModel::selectFilter,
              onRefresh = viewModel::refreshNow,
              onOpenArticle = viewModel::openArticle,
              onToggleBookmark = viewModel::toggleBookmark,
              onShareArticle = ::shareArticle,
              onOpenTopics = { currentDestination = AppDestination.TOPICS },
              onDismissError = viewModel::dismissError,
              modifier = contentMod,
            )
          AppDestination.TOPICS ->
            TopicStudioScreen(
              uiState = uiState,
              onToggleTopic = viewModel::toggleTopic,
              onAddCustomKeyword = viewModel::addCustomKeyword,
              onRemoveCustomKeyword = viewModel::removeCustomKeyword,
              onApplyAndScrape = {
                viewModel.refreshNow()
                currentDestination = AppDestination.FLIP
              },
              modifier = contentMod,
            )
          AppDestination.SAVED ->
            SavedAndSettingsScreen(
              uiState = uiState,
              onOpenArticle = viewModel::openArticle,
              onToggleBookmark = viewModel::toggleBookmark,
              onToggleHourlyRefresh = viewModel::setHourlyRefreshEnabled,
              onToggleDarkTheme = viewModel::setDarkEditorialTheme,
              onRefreshNow = viewModel::refreshNow,
              modifier = contentMod,
            )
        }
      }

      if (useNavigationRail) {
        Row(
          modifier =
            Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .statusBarsPadding(),
        ) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            NeuroBriefNavDestinations.forEach { item ->
              val selected = currentDestination == item.destination
              NavigationRailItem(
                selected = selected,
                onClick = { currentDestination = item.destination },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(text = stringResource(item.labelRes)) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
          contentBody(Modifier.weight(1f).fillMaxHeight())
        }
      } else {
        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          bottomBar = {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              windowInsets = WindowInsets.navigationBars,
            ) {
              NeuroBriefNavDestinations.forEach { item ->
                val selected = currentDestination == item.destination
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentDestination = item.destination },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = stringResource(item.labelRes),
                    )
                  },
                  label = { Text(text = stringResource(item.labelRes)) },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }
          },
        ) { innerPadding ->
          contentBody(Modifier.fillMaxSize().padding(innerPadding))
        }
      }
    }

    // Full-Screen Editorial Article Reader Overlay
    AnimatedVisibility(
      visible = uiState.activeReader != null,
      enter = slideInVertically { it / 3 } + fadeIn(),
      exit = slideOutVertically { it / 3 } + fadeOut(),
    ) {
      uiState.activeReader?.let { readerState ->
        ArticleReaderOverlay(
          readerState = readerState,
          fontScale = uiState.preferences.readerFontScale,
          onClose = viewModel::closeReader,
          onToggleBookmark = viewModel::toggleBookmark,
          onShare = ::shareArticle,
          onOpenOriginalUrl = ::openExternalUrl,
          onAdjustFontScale = viewModel::adjustReaderFontScale,
        )
      }
    }
  }
}

private data class NavDestinationItem(
  val destination: AppDestination,
  val labelRes: Int,
  val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
  val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
  val testTag: String,
)

private val NeuroBriefNavDestinations =
  listOf(
    NavDestinationItem(
      destination = AppDestination.FLIP,
      labelRes = R.string.nav_flip,
      selectedIcon = Icons.Filled.AutoStories,
      unselectedIcon = Icons.Outlined.AutoStories,
      testTag = "nav_flip_tab",
    ),
    NavDestinationItem(
      destination = AppDestination.TOPICS,
      labelRes = R.string.nav_topics,
      selectedIcon = Icons.Filled.GridView,
      unselectedIcon = Icons.Outlined.GridView,
      testTag = "nav_topics_tab",
    ),
    NavDestinationItem(
      destination = AppDestination.SAVED,
      labelRes = R.string.nav_saved,
      selectedIcon = Icons.Filled.Bookmarks,
      unselectedIcon = Icons.Outlined.Bookmarks,
      testTag = "nav_saved_tab",
    ),
  )
