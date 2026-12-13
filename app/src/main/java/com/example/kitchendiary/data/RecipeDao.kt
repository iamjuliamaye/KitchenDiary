package com.example.kitchendiary.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM recipes")
    fun observeAll(): Flow<List<Recipe>>

    @Query("SELECT COUNT(*) FROM recipes WHERE LOWER(title) = LOWER(:title) AND id != :excludeId")
    suspend fun countWithTitle(title: String, excludeId: Int): Int

    @Query("SELECT imageUri FROM recipes WHERE imageUri IS NOT NULL")
    suspend fun getAllPhotoPaths(): List<String>

    @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)

    @Insert
    suspend fun insert(recipe: Recipe)

    @Update
    suspend fun update(recipe: Recipe)

    @Delete
    suspend fun delete(recipe: Recipe)
}