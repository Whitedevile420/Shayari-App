package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shayaris")
data class ShayariEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val author: String = "Mahal Originals",
    val categoryId: String,
    val language: String = "HINGLISH", // "HINGLISH" or "HI"
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CategoryCount(
    val categoryId: String,
    val count: Int
)
