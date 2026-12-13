package com.example.kitchendiary.data

import androidx.room.Entity
import androidx.room.PrimaryKey

const val NEW_RECIPE_ID = -1

object RecipeCategories {
    val all = listOf("Breakfast", "Main Course", "Dessert", "Snack")
}

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val isFavorite: Boolean = false,
    val imageUri: String? = null,
    val dateAdded: Long = System.currentTimeMillis()
)