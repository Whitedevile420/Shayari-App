package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShayariDao {

    @Query("SELECT * FROM shayaris ORDER BY isCustom DESC, id ASC")
    fun getAllShayaris(): Flow<List<ShayariEntity>>

    @Query("SELECT * FROM shayaris WHERE isFavorite = 1 ORDER BY id DESC")
    fun getFavorites(): Flow<List<ShayariEntity>>

    @Query("SELECT categoryId, COUNT(*) as count FROM shayaris GROUP BY categoryId")
    fun getCategoryCounts(): Flow<List<CategoryCount>>

    @Query("SELECT COUNT(*) FROM shayaris")
    suspend fun getCount(): Int

    @Query("SELECT text FROM shayaris")
    suspend fun getAllTexts(): List<String>

    @Query("SELECT * FROM shayaris WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ShayariEntity?

    @Query("SELECT * FROM shayaris ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomShayari(): ShayariEntity?

    @Query("SELECT * FROM shayaris WHERE categoryId = :categoryId ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomByCategory(categoryId: String): ShayariEntity?

    @Query("UPDATE shayaris SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Int, favorite: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShayariEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ShayariEntity): Long

    @Query("DELETE FROM shayaris WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomById(id: Int)
}
