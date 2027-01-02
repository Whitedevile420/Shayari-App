package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ShayariRepository(
    private val dao: ShayariDao,
    private val appContext: Context? = null
) {

    val allShayaris: Flow<List<ShayariEntity>> = dao.getAllShayaris()
    val favorites: Flow<List<ShayariEntity>> = dao.getFavorites()
    val categoryCounts: Flow<List<CategoryCount>> = dao.getCategoryCounts()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val currentCount = dao.getCount()
        if (currentCount >= TARGET_TOTAL_SEEDED) return@withContext

        val existingTexts = if (currentCount == 0) {
            emptySet()
        } else {
            dao.getAllTexts().toHashSet()
        }

        val combined = mutableListOf<ShayariEntity>()
        combined.addAll(ShayariSeedHeart.entries)
        combined.addAll(ShayariSeedRoyal.entries)
        combined.addAll(loadExtraAssetEntries(appContext))

        val toInsert = combined.filter { entry ->
            existingTexts.isEmpty() || !existingTexts.contains(entry.text)
        }.distinctBy { it.text }

        if (toInsert.isNotEmpty()) {
            dao.insertAll(toInsert)
        }
    }

    private fun loadExtraAssetEntries(context: Context?): List<ShayariEntity> {
        if (context == null) return emptyList()
        return try {
            context.assets.open(EXTRA_ASSET_FILE).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.mapNotNull { rawLine ->
                    val line = rawLine.trim()
                    if (line.isEmpty()) return@mapNotNull null
                    val parts = line.split('|', limit = 4)
                    if (parts.size < 4) return@mapNotNull null
                    val categoryId = parts[0].trim()
                    val language = parts[1].trim()
                    val author = parts[2].trim().ifEmpty { "Dk Kalam" }
                    val text = parts[3].replace("\\n", "\n").trim()
                    val cat = ShayariCategory.fromId(categoryId)
                    ShayariEntity(
                        text = text,
                        author = author,
                        categoryId = categoryId,
                        language = language,
                        tags = buildString {
                            append(cat.title.lowercase())
                            append(' ')
                            append(cat.id.lowercase().replace('_', ' '))
                            append(' ')
                            append(if (language == "HI") "hindi हिंदी" else "hinglish")
                            append(' ')
                            append(author.lowercase())
                        }
                    )
                }.toList()
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    suspend fun getRandomShayari(categoryId: String? = null): ShayariEntity? {
        return if (categoryId.isNullOrBlank() || categoryId == "ALL") {
            dao.getRandomShayari()
        } else {
            dao.getRandomByCategory(categoryId) ?: dao.getRandomShayari()
        }
    }

    suspend fun getById(id: Int): ShayariEntity? = dao.getById(id)

    suspend fun toggleFavorite(id: Int, currentlyFavorite: Boolean) {
        dao.setFavorite(id, !currentlyFavorite)
    }

    suspend fun addCustomShayari(
        text: String,
        author: String,
        categoryId: String,
        language: String
    ): Long {
        val trimmedText = text.trim()
        val trimmedAuthor = author.trim().ifEmpty { "Meri Kalam" }
        return dao.insert(
            ShayariEntity(
                text = trimmedText,
                author = trimmedAuthor,
                categoryId = categoryId,
                language = language,
                isFavorite = true,
                isCustom = true,
                tags = "custom meri kalam"
            )
        )
    }

    suspend fun deleteCustomShayari(id: Int) {
        dao.deleteCustomById(id)
    }

    companion object {
        private const val EXTRA_ASSET_FILE = "shayari_extra.txt"
        private const val TARGET_TOTAL_SEEDED = 1100
    }
}
