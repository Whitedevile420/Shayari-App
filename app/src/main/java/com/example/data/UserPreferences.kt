package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shayari_mahal_prefs")

data class UserPrefsState(
    val dailyNotifEnabled: Boolean = false,
    val notifHour: Int = 21,
    val notifMinute: Int = 0,
    val selectedMusicTrackId: String = "RAAT_KHAMOSHI",
    val musicVolume: Float = 0.45f,
    val readingFontScale: Float = 1.0f,
    val defaultLanguage: String = ShayariLanguage.ALL.code,
    val showAuthorWatermark: Boolean = true,
    val githubRepoSlug: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DAILY_NOTIF_ENABLED = booleanPreferencesKey("daily_notif_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
        val MUSIC_TRACK_ID = stringPreferencesKey("music_track_id")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val READING_FONT_SCALE = floatPreferencesKey("reading_font_scale")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val SHOW_AUTHOR_WATERMARK = booleanPreferencesKey("show_author_watermark")
        val GITHUB_REPO_SLUG = stringPreferencesKey("github_repo_slug")
    }

    val prefsFlow: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        UserPrefsState(
            dailyNotifEnabled = prefs[Keys.DAILY_NOTIF_ENABLED] ?: false,
            notifHour = prefs[Keys.NOTIF_HOUR] ?: 21,
            notifMinute = prefs[Keys.NOTIF_MINUTE] ?: 0,
            selectedMusicTrackId = prefs[Keys.MUSIC_TRACK_ID] ?: "RAAT_KHAMOSHI",
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.45f,
            readingFontScale = prefs[Keys.READING_FONT_SCALE] ?: 1.0f,
            defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE] ?: ShayariLanguage.ALL.code,
            showAuthorWatermark = prefs[Keys.SHOW_AUTHOR_WATERMARK] ?: true,
            githubRepoSlug = prefs[Keys.GITHUB_REPO_SLUG] ?: ""
        )
    }

    suspend fun setDailyNotification(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.DAILY_NOTIF_ENABLED] = enabled
            it[Keys.NOTIF_HOUR] = hour
            it[Keys.NOTIF_MINUTE] = minute
        }
    }

    suspend fun setMusicTrack(trackId: String) {
        context.dataStore.edit { it[Keys.MUSIC_TRACK_ID] = trackId }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.dataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setReadingFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.READING_FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setDefaultLanguage(code: String) {
        context.dataStore.edit { it[Keys.DEFAULT_LANGUAGE] = code }
    }

    suspend fun setShowAuthorWatermark(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_AUTHOR_WATERMARK] = show }
    }

    suspend fun setGithubRepoSlug(slug: String) {
        context.dataStore.edit { it[Keys.GITHUB_REPO_SLUG] = slug.trim() }
    }
}
