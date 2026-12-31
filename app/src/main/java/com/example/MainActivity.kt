package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalFocusManager
import com.example.ui.components.DeveloperBottomRibbon
import com.example.ui.components.DeveloperTopRibbon
import com.example.ui.components.GlobalSearchBar
import com.example.ui.components.GlobalSearchResultsPanel
import com.example.ui.components.RoyalBookOpeningSplash
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppDestination
import com.example.ui.MainViewModel
import com.example.ui.components.AmbientMusicSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.ShayariMahalTheme
import com.example.ui.theme.VelvetCharcoal

private data class NavItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navItems = listOf(
    NavItem(AppDestination.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItem(AppDestination.EXPLORE, R.string.nav_explore, Icons.Rounded.CollectionsBookmark, Icons.Outlined.CollectionsBookmark, "nav_explore"),
    NavItem(AppDestination.STUDIO, R.string.nav_studio, Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_studio"),
    NavItem(AppDestination.FAVORITES, R.string.nav_favorites, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
    NavItem(AppDestination.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        handleWidgetOrNotificationIntent(intent)

        setContent {
            ShayariMahalTheme {
                ShayariMahalRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleWidgetOrNotificationIntent(intent)
    }

    private fun handleWidgetOrNotificationIntent(intent: Intent?) {
        val shayariId = intent?.getIntExtra("extra_shayari_id", -1) ?: -1
        if (shayariId > 0) {
            viewModel.openShayariById(shayariId)
        }
    }
}

@Composable
private fun ShayariMahalRoot(viewModel: MainViewModel) {
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val allShayaris by viewModel.allShayaris.collectAsStateWithLifecycle()
    val filteredShayaris by viewModel.filteredShayaris.collectAsStateWithLifecycle()
    val favorites by viewModel.filteredFavorites.collectAsStateWithLifecycle()
    val categoryCounts by viewModel.categoryCountsMap.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val globalSearchQuery by viewModel.globalSearchQuery.collectAsStateWithLifecycle()
    val isGlobalSearchActive by viewModel.isGlobalSearchActive.collectAsStateWithLifecycle()
    val globalSearchResults by viewModel.globalSearchResults.collectAsStateWithLifecycle()
    val globalSearchCategoryCounts by viewModel.globalSearchCategoryCounts.collectAsStateWithLifecycle()
    val globalSearchCategoryFilter by viewModel.globalSearchCategoryFilter.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val favoritesSearch by viewModel.favoritesSearchQuery.collectAsStateWithLifecycle()
    val dailyFeatured by viewModel.dailyFeaturedShayari.collectAsStateWithLifecycle()
    val randomShayari by viewModel.randomShayari.collectAsStateWithLifecycle()
    val randomCategoryFilter by viewModel.randomCategoryFilter.collectAsStateWithLifecycle()
    val instagramItems by viewModel.instagramFeedPreview.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val musicIsPlaying by viewModel.musicIsPlaying.collectAsStateWithLifecycle()
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val updateResult by viewModel.updateResult.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val focusManager = LocalFocusManager.current
    var showMusicSheet by remember { mutableStateOf(false) }
    var showBookSplash by remember { mutableStateOf(true) }

    // Back handler closes global search first, then returns to Home from secondary tabs
    if (isGlobalSearchActive) {
        BackHandler {
            focusManager.clearFocus()
            viewModel.closeGlobalSearch()
        }
    } else if (destination != AppDestination.HOME) {
        BackHandler {
            viewModel.navigateTo(AppDestination.HOME)
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MidnightBase,
            ObsidianVoid,
            Color(0xFF120D16)
        )
    )

    val mainBody: @Composable (Modifier) -> Unit = { bodyModifier ->
        Column(modifier = bodyModifier.fillMaxSize()) {
            DeveloperTopRibbon()

            GlobalSearchBar(
                query = globalSearchQuery,
                isActive = isGlobalSearchActive,
                onQueryChange = { viewModel.updateGlobalSearchQuery(it) },
                onFocusGained = { viewModel.openGlobalSearch() },
                onSubmit = { viewModel.submitGlobalSearchKeyword(it) },
                onClear = { viewModel.updateGlobalSearchQuery("") },
                onClose = { viewModel.closeGlobalSearch() }
            )

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                DestinationContent(
                    destination = destination,
                    viewModel = viewModel,
                    allShayarisSize = allShayaris.size,
                    trendingItems = allShayaris.take(8),
                    filteredShayaris = filteredShayaris,
                    favorites = favorites,
                    categoryCounts = categoryCounts,
                    selectedCategoryId = selectedCategoryId,
                    selectedLanguage = selectedLanguage,
                    searchQuery = searchQuery,
                    favoritesSearch = favoritesSearch,
                    dailyFeatured = dailyFeatured,
                    randomShayari = randomShayari,
                    randomCategoryFilter = randomCategoryFilter,
                    instagramItems = instagramItems,
                    studioState = studioState,
                    isExporting = isExporting,
                    userPrefs = userPrefs,
                    musicIsPlaying = musicIsPlaying,
                    currentTrack = currentTrack,
                    updateResult = updateResult,
                    context = context,
                    onOpenMusicSheet = { showMusicSheet = true }
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = isGlobalSearchActive,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    GlobalSearchResultsPanel(
                        query = globalSearchQuery,
                        results = globalSearchResults,
                        categoryCounts = globalSearchCategoryCounts,
                        selectedCategoryFilter = globalSearchCategoryFilter,
                        recentSearches = recentSearches,
                        totalLibraryCount = allShayaris.size,
                        fontScale = userPrefs.readingFontScale,
                        showAuthor = userPrefs.showAuthorWatermark,
                        onSelectCategoryFilter = { viewModel.setGlobalSearchCategory(it) },
                        onKeywordClick = { viewModel.submitGlobalSearchKeyword(it) },
                        onClearRecentSearches = { viewModel.clearRecentSearches() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onCustomize = { item ->
                            focusManager.clearFocus()
                            viewModel.closeGlobalSearch()
                            viewModel.openInStudio(item)
                        },
                        onDeleteCustom = { viewModel.deleteCustomShayari(it) }
                    )
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        if (useNavigationRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = VelvetCharcoal,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    navItems.forEach { item ->
                        val selected = !isGlobalSearchActive && destination == item.destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.closeGlobalSearch()
                                viewModel.navigateTo(item.destination)
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianVoid,
                                selectedTextColor = BrightGold,
                                indicatorColor = AntiqueGold,
                                unselectedIconColor = MutedParchment,
                                unselectedTextColor = MutedParchment
                            ),
                            modifier = Modifier.testTag(item.tag)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxHeight()) {
                        Box(modifier = Modifier.weight(1f)) {
                            mainBody(Modifier.fillMaxSize())
                        }
                        DeveloperBottomRibbon()
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .background(VelvetCharcoal)
                            .navigationBarsPadding()
                    ) {
                        NavigationBar(
                            containerColor = VelvetCharcoal,
                            windowInsets = WindowInsets(0, 0, 0, 0),
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = !isGlobalSearchActive && destination == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.closeGlobalSearch()
                                        viewModel.navigateTo(item.destination)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = BrightGold,
                                        indicatorColor = AntiqueGold,
                                        unselectedIconColor = MutedParchment,
                                        unselectedTextColor = MutedParchment
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                        DeveloperBottomRibbon()
                    }
                }
            ) { innerPadding ->
                mainBody(Modifier.padding(innerPadding))
            }
        }

        if (showBookSplash) {
            RoyalBookOpeningSplash(
                onFinished = { showBookSplash = false }
            )
        }
    }

    if (showMusicSheet) {
        AmbientMusicSheet(
            currentTrack = currentTrack,
            isPlaying = musicIsPlaying,
            volume = userPrefs.musicVolume,
            onSelectTrack = { viewModel.selectAmbientTrack(it) },
            onTogglePlay = { viewModel.toggleMusic() },
            onVolumeChange = { viewModel.updateMusicVolume(it) },
            onDismiss = { showMusicSheet = false }
        )
    }
}

@Composable
private fun DestinationContent(
    destination: AppDestination,
    viewModel: MainViewModel,
    allShayarisSize: Int,
    trendingItems: List<com.example.data.ShayariEntity>,
    filteredShayaris: List<com.example.data.ShayariEntity>,
    favorites: List<com.example.data.ShayariEntity>,
    categoryCounts: Map<String, Int>,
    selectedCategoryId: String,
    selectedLanguage: com.example.data.ShayariLanguage,
    searchQuery: String,
    favoritesSearch: String,
    dailyFeatured: com.example.data.ShayariEntity?,
    randomShayari: com.example.data.ShayariEntity?,
    randomCategoryFilter: String,
    instagramItems: List<com.example.data.ShayariEntity>,
    studioState: com.example.ui.StudioState,
    isExporting: Boolean,
    userPrefs: com.example.data.UserPrefsState,
    musicIsPlaying: Boolean,
    currentTrack: com.example.audio.AmbientTrack,
    updateResult: com.example.util.UpdateCheckResult,
    context: android.content.Context,
    onOpenMusicSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (destination) {
        AppDestination.HOME -> HomeScreen(
            dailyFeatured = dailyFeatured,
            randomShayari = randomShayari,
            randomCategoryFilter = randomCategoryFilter,
            instagramItems = instagramItems,
            trendingItems = trendingItems,
            categoryCounts = categoryCounts,
            totalCount = allShayarisSize,
            fontScale = userPrefs.readingFontScale,
            showAuthor = userPrefs.showAuthorWatermark,
            musicIsPlaying = musicIsPlaying,
            onOpenMusicSheet = onOpenMusicSheet,
            onOpenSearch = { viewModel.openCategory("ALL") },
            onOpenCategory = { viewModel.openCategory(it) },
            onSelectRandomCategory = { viewModel.setRandomCategoryFilter(it) },
            onShuffleRandom = { viewModel.shuffleRandomShayari() },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onOpenInStudio = { item, ratio -> viewModel.openInStudio(item, ratio) },
            modifier = modifier
        )

        AppDestination.EXPLORE -> ExploreScreen(
            items = filteredShayaris,
            selectedCategoryId = selectedCategoryId,
            selectedLanguage = selectedLanguage,
            searchQuery = searchQuery,
            fontScale = userPrefs.readingFontScale,
            showAuthor = userPrefs.showAuthorWatermark,
            onSelectCategory = { viewModel.selectCategoryFilter(it) },
            onSelectLanguage = { viewModel.selectLanguage(it) },
            onSearchChange = { viewModel.updateSearchQuery(it) },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onCustomize = { viewModel.openInStudio(it) },
            onDeleteCustom = { viewModel.deleteCustomShayari(it) },
            modifier = modifier
        )

        AppDestination.STUDIO -> StudioScreen(
            state = studioState,
            isExporting = isExporting,
            onUpdateStudio = { viewModel.updateStudio(it) },
            onSaveGallery = { cb -> viewModel.saveStudioToGallery(context, cb) },
            onShareImage = { target -> viewModel.shareStudioImage(context, target) },
            modifier = modifier
        )

        AppDestination.FAVORITES -> FavoritesScreen(
            favorites = favorites,
            searchQuery = favoritesSearch,
            fontScale = userPrefs.readingFontScale,
            showAuthor = userPrefs.showAuthorWatermark,
            onSearchChange = { viewModel.updateFavoritesSearch(it) },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onCustomize = { viewModel.openInStudio(it) },
            onAddCustomShayari = { text, author, cat, lang ->
                viewModel.addCustomShayari(text, author, cat, lang)
            },
            onDeleteCustom = { viewModel.deleteCustomShayari(it) },
            onBrowseLibrary = { viewModel.openCategory("ALL") },
            modifier = modifier
        )

        AppDestination.SETTINGS -> SettingsScreen(
            prefs = userPrefs,
            currentTrack = currentTrack,
            musicIsPlaying = musicIsPlaying,
            totalShayariCount = allShayarisSize,
            updateResult = updateResult,
            onUpdateDailyNotification = { enabled, hour, min ->
                viewModel.updateDailyNotification(context, enabled, hour, min)
            },
            onSendTestNotification = { viewModel.sendTestNotification(context) },
            onOpenMusicSheet = onOpenMusicSheet,
            onToggleMusic = { viewModel.toggleMusic() },
            onUpdateFontScale = { viewModel.updateReadingFontScale(it) },
            onUpdateDefaultLanguage = { viewModel.updateDefaultLanguage(it) },
            onUpdateShowAuthor = { viewModel.updateShowAuthorWatermark(it) },
            onCheckGithubUpdate = { slug -> viewModel.saveAndCheckGithubUpdate(slug) },
            modifier = modifier
        )
    }
}
