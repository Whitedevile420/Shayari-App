package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ShayariApp
import com.example.audio.AmbientTrack
import com.example.data.ShayariCategory
import com.example.data.ShayariEntity
import com.example.data.ShayariLanguage
import com.example.data.UserPrefsState
import com.example.notifications.DailyShayariNotificationManager
import com.example.util.GitHubUpdateChecker
import com.example.util.ShareAndExportHelper
import com.example.util.ShareTarget
import com.example.util.UpdateCheckResult
import com.example.widget.ShayariWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppDestination {
    HOME,
    EXPLORE,
    STUDIO,
    FAVORITES,
    SETTINGS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ShayariApp
    private val repository = app.repository
    private val prefsRepo = app.preferences
    val musicPlayer = app.musicPlayer

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<String>("ALL")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _selectedLanguage = MutableStateFlow<ShayariLanguage>(ShayariLanguage.ALL)
    val selectedLanguage: StateFlow<ShayariLanguage> = _selectedLanguage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _isGlobalSearchActive = MutableStateFlow(false)
    val isGlobalSearchActive: StateFlow<Boolean> = _isGlobalSearchActive.asStateFlow()

    private val _globalSearchCategoryFilter = MutableStateFlow("ALL")
    val globalSearchCategoryFilter: StateFlow<String> = _globalSearchCategoryFilter.asStateFlow()

    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _favoritesSearchQuery = MutableStateFlow("")
    val favoritesSearchQuery: StateFlow<String> = _favoritesSearchQuery.asStateFlow()

    private val _randomCategoryFilter = MutableStateFlow("ALL")
    val randomCategoryFilter: StateFlow<String> = _randomCategoryFilter.asStateFlow()

    private val _randomShayari = MutableStateFlow<ShayariEntity?>(null)
    val randomShayari: StateFlow<ShayariEntity?> = _randomShayari.asStateFlow()

    private val _studioState = MutableStateFlow(StudioState())
    val studioState: StateFlow<StudioState> = _studioState.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _updateResult = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateResult: StateFlow<UpdateCheckResult> = _updateResult.asStateFlow()

    val userPrefs: StateFlow<UserPrefsState> = prefsRepo.prefsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPrefsState()
        )

    val allShayaris: StateFlow<List<ShayariEntity>> = repository.allShayaris
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favorites: StateFlow<List<ShayariEntity>> = repository.favorites
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredFavorites: StateFlow<List<ShayariEntity>> = combine(
        favorites,
        _favoritesSearchQuery
    ) { list, query ->
        if (query.isBlank()) list
        else {
            val q = query.trim().lowercase()
            list.filter {
                it.text.lowercase().contains(q) ||
                    it.author.lowercase().contains(q) ||
                    ShayariCategory.fromId(it.categoryId).title.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryCountsMap: StateFlow<Map<String, Int>> = repository.categoryCounts
        .combine(allShayaris) { counts, _ ->
            counts.associate { it.categoryId to it.count }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val filteredShayaris: StateFlow<List<ShayariEntity>> = combine(
        allShayaris,
        _selectedCategoryId,
        _selectedLanguage,
        _searchQuery
    ) { list, catId, lang, query ->
        list.filter { item ->
            val catMatch = catId == "ALL" || item.categoryId == catId
            val langMatch = lang == ShayariLanguage.ALL || item.language == lang.code
            val queryMatch = matchesKeywords(item, query)
            catMatch && langMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Matches across ALL categories by whitespace-separated keywords */
    private val globalKeywordMatches: StateFlow<List<ShayariEntity>> = combine(
        allShayaris,
        _globalSearchQuery
    ) { list, query ->
        if (query.isBlank()) emptyList()
        else list.filter { matchesKeywords(it, query) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalSearchCategoryCounts: StateFlow<Map<String, Int>> = globalKeywordMatches
        .combine(_globalSearchQuery) { matches, _ ->
            matches.groupingBy { it.categoryId }.eachCount()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val globalSearchResults: StateFlow<List<ShayariEntity>> = combine(
        globalKeywordMatches,
        _globalSearchCategoryFilter
    ) { matches, catFilter ->
        if (catFilter == "ALL") matches
        else matches.filter { it.categoryId == catFilter }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun matchesKeywords(item: ShayariEntity, rawQuery: String): Boolean {
        val trimmed = rawQuery.trim().lowercase()
        if (trimmed.isEmpty()) return true
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        val category = ShayariCategory.fromId(item.categoryId)
        val haystack = buildString {
            append(item.text.lowercase())
            append(' ')
            append(item.author.lowercase())
            append(' ')
            append(item.tags.lowercase())
            append(' ')
            append(category.title.lowercase())
            append(' ')
            append(category.hindiLabel.lowercase())
            append(' ')
            append(if (item.language == "HI") "hindi हिंदी" else "hinglish english")
        }
        return tokens.all { token -> haystack.contains(token) }
    }

    val dailyFeaturedShayari: StateFlow<ShayariEntity?> = allShayaris
        .combine(_selectedLanguage) { list, _ ->
            if (list.isEmpty()) null
            else {
                val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                list[dayIndex % list.size]
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val instagramFeedPreview: StateFlow<List<ShayariEntity>> = allShayaris
        .combine(_selectedLanguage) { list, _ ->
            list.filter {
                it.categoryId == ShayariCategory.INSTA_ROYAL.id ||
                    it.categoryId == ShayariCategory.INSTA_ATTITUDE.id ||
                    it.categoryId == ShayariCategory.TWO_LINE.id
            }.take(10)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val musicIsPlaying: StateFlow<Boolean> = musicPlayer.isPlaying
    val currentTrack: StateFlow<AmbientTrack> = musicPlayer.currentTrack

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _randomShayari.value = repository.getRandomShayari()
        }
        viewModelScope.launch {
            userPrefs.collect { prefs ->
                musicPlayer.setVolume(prefs.musicVolume)
                val track = AmbientTrack.entries.find { it.id == prefs.selectedMusicTrackId }
                if (track != null && musicPlayer.currentTrack.value != track) {
                    musicPlayer.selectTrack(track, autoPlay = musicPlayer.isPlaying.value)
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
    }

    fun openCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
        _searchQuery.value = ""
        _currentDestination.value = AppDestination.EXPLORE
    }

    fun selectCategoryFilter(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun selectLanguage(language: ShayariLanguage) {
        _selectedLanguage.value = language
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openGlobalSearch(initialQuery: String? = null) {
        _isGlobalSearchActive.value = true
        if (initialQuery != null) {
            _globalSearchQuery.value = initialQuery
            _globalSearchCategoryFilter.value = "ALL"
        }
    }

    fun closeGlobalSearch() {
        _isGlobalSearchActive.value = false
        _globalSearchQuery.value = ""
        _globalSearchCategoryFilter.value = "ALL"
    }

    fun updateGlobalSearchQuery(query: String) {
        _globalSearchQuery.value = query
        if (!_isGlobalSearchActive.value) {
            _isGlobalSearchActive.value = true
        }
        if (query.isBlank()) {
            _globalSearchCategoryFilter.value = "ALL"
        }
    }

    fun setGlobalSearchCategory(categoryId: String) {
        _globalSearchCategoryFilter.value = categoryId
    }

    fun submitGlobalSearchKeyword(keyword: String) {
        val clean = keyword.trim()
        if (clean.isEmpty()) return
        _globalSearchQuery.value = clean
        _globalSearchCategoryFilter.value = "ALL"
        _isGlobalSearchActive.value = true
        _recentSearches.update { current ->
            (listOf(clean) + current.filterNot { it.equals(clean, ignoreCase = true) }).take(6)
        }
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
    }

    fun updateFavoritesSearch(query: String) {
        _favoritesSearchQuery.value = query
    }

    fun setRandomCategoryFilter(categoryId: String) {
        _randomCategoryFilter.value = categoryId
        shuffleRandomShayari()
    }

    fun shuffleRandomShayari() {
        viewModelScope.launch {
            val current = _randomShayari.value
            val filter = _randomCategoryFilter.value
            var next = repository.getRandomShayari(filter)
            if (next != null && current != null && next.id == current.id) {
                next = repository.getRandomShayari(filter)
            }
            _randomShayari.value = next
        }
    }

    fun openShayariById(id: Int) {
        if (id <= 0) return
        viewModelScope.launch {
            repository.getById(id)?.let { item ->
                _randomShayari.value = item
                openInStudio(item)
            }
        }
    }

    fun toggleFavorite(shayari: ShayariEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(shayari.id, shayari.isFavorite)
            if (_randomShayari.value?.id == shayari.id) {
                _randomShayari.value = shayari.copy(isFavorite = !shayari.isFavorite)
            }
        }
    }

    fun addCustomShayari(text: String, author: String, category: ShayariCategory, language: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addCustomShayari(text, author, category.id, language)
            ShayariWidgetProvider.updateAllWidgets(app)
        }
    }

    fun deleteCustomShayari(id: Int) {
        viewModelScope.launch {
            repository.deleteCustomShayari(id)
        }
    }

    // ==================== STUDIO ====================
    fun openInStudio(shayari: ShayariEntity, preferredRatio: StudioAspectRatio? = null) {
        val cat = ShayariCategory.fromId(shayari.categoryId)
        val matchedBg = StudioPresets.backgrounds.find { it.imageRes == cat.backdropRes }
            ?: StudioPresets.backgrounds.first()
        val matchedFont = if (shayari.language == "HI") StudioFont.DEVANAGARI else StudioFont.PLAYFAIR
        _studioState.update {
            it.copy(
                text = shayari.text,
                author = shayari.author,
                categoryLabel = cat.title.uppercase(),
                background = matchedBg,
                font = matchedFont,
                aspectRatio = preferredRatio ?: it.aspectRatio
            )
        }
        _currentDestination.value = AppDestination.STUDIO
    }

    fun updateStudio(transform: (StudioState) -> StudioState) {
        _studioState.update(transform)
    }

    fun setStudioTextColor(color: Color) {
        _studioState.update { it.copy(textColor = color) }
    }

    fun saveStudioToGallery(context: Context, onResult: (Boolean) -> Unit) {
        if (_isExporting.value) return
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val bmp = ShareAndExportHelper.renderStudioBitmap(context, _studioState.value)
                val ok = ShareAndExportHelper.saveBitmapToGallery(context, bmp)
                bmp.recycle()
                onResult(ok)
            } finally {
                _isExporting.value = false
            }
        }
    }

    fun shareStudioImage(context: Context, target: ShareTarget) {
        if (_isExporting.value) return
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val bmp = ShareAndExportHelper.renderStudioBitmap(context, _studioState.value)
                ShareAndExportHelper.shareStudioImage(context, bmp, target)
            } finally {
                _isExporting.value = false
            }
        }
    }

    // ==================== MUSIC ====================
    fun selectAmbientTrack(track: AmbientTrack) {
        musicPlayer.selectTrack(track, autoPlay = true)
        viewModelScope.launch {
            prefsRepo.setMusicTrack(track.id)
        }
    }

    fun toggleMusic() {
        musicPlayer.togglePlayPause()
    }

    fun updateMusicVolume(volume: Float) {
        musicPlayer.setVolume(volume)
        viewModelScope.launch {
            prefsRepo.setMusicVolume(volume)
        }
    }

    // ==================== NOTIFICATIONS & PREFS ====================
    fun updateDailyNotification(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setDailyNotification(enabled, hour, minute)
            if (enabled) {
                DailyShayariNotificationManager.scheduleDaily(context, hour, minute)
            } else {
                DailyShayariNotificationManager.cancelDaily(context)
            }
        }
    }

    fun sendTestNotification(context: Context) {
        viewModelScope.launch {
            DailyShayariNotificationManager.showRandomDailyNotification(context)
        }
    }

    fun updateReadingFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setReadingFontScale(scale) }
    }

    fun updateDefaultLanguage(code: String) {
        viewModelScope.launch {
            prefsRepo.setDefaultLanguage(code)
            _selectedLanguage.value = ShayariLanguage.entries.find { it.code == code } ?: ShayariLanguage.ALL
        }
    }

    fun updateShowAuthorWatermark(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowAuthorWatermark(show)
            _studioState.update { it.copy(showAuthor = show) }
        }
    }

    fun saveAndCheckGithubUpdate(repoSlug: String) {
        viewModelScope.launch {
            prefsRepo.setGithubRepoSlug(repoSlug)
            _updateResult.value = UpdateCheckResult.Checking
            _updateResult.value = GitHubUpdateChecker.checkLatestRelease(
                repoInput = repoSlug,
                currentVersionName = BuildConfig.VERSION_NAME
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicPlayer.stop()
    }
}
