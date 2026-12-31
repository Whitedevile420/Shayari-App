package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class UpdateAvailable(
        val latestVersion: String,
        val notes: String,
        val downloadUrl: String,
        val isDirectApk: Boolean
    ) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object GitHubUpdateChecker {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatestRelease(
        repoInput: String,
        currentVersionName: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleaned = normalizeRepoSlug(repoInput)
            ?: return@withContext UpdateCheckResult.Error(
                "Enter your GitHub repo as owner/repository (e.g. myname/shayari-mahal)."
            )

        val apiUrl = "https://api.github.com/repos/$cleaned/releases/latest"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "ShayariMahal-Android")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@withContext UpdateCheckResult.Error(
                        "No published GitHub release found for $cleaned yet."
                    )
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error(
                        "GitHub returned HTTP ${response.code}. Try again later."
                    )
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").trim()
                val latestVersion = tagName.removePrefix("v").removePrefix("V")
                val releaseNotes = json.optString("body", "New improvements and shayari updates.")
                    .take(220)
                val htmlUrl = json.optString("html_url", "https://github.com/$cleaned/releases")

                // Locate first .apk release asset if present
                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "")
                            if (apkUrl.isNotBlank()) break
                        }
                    }
                }

                if (latestVersion.isNotBlank() && isNewerVersion(latestVersion, currentVersionName)) {
                    UpdateCheckResult.UpdateAvailable(
                        latestVersion = latestVersion,
                        notes = releaseNotes,
                        downloadUrl = apkUrl?.ifBlank { htmlUrl } ?: htmlUrl,
                        isDirectApk = !apkUrl.isNullOrBlank()
                    )
                } else {
                    UpdateCheckResult.UpToDate(currentVersionName)
                }
            }
        } catch (t: Throwable) {
            UpdateCheckResult.Error("Offline or unreachable: ${t.localizedMessage ?: "Check internet"}")
        }
    }

    private fun normalizeRepoSlug(raw: String): String? {
        val trimmed = raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")
            .trim('/')
        val parts = trimmed.split('/')
        return if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            "${parts[0]}/${parts[1]}"
        } else {
            null
        }
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val cParts = current.split('.').mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
