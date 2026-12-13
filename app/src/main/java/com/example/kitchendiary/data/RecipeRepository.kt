package com.example.kitchendiary.data

import android.content.Context
import kotlinx.coroutines.flow.Flow


class RecipeRepository(
    private val dao: RecipeDao,
    private val context: Context
) {
    val recipes: Flow<List<Recipe>> = dao.observeAll()

    suspend fun isTitleTaken(title: String, excludeId: Int): Boolean =
        dao.countWithTitle(title.trim(), excludeId) > 0

    suspend fun add(recipe: Recipe) = dao.insert(recipe)


    suspend fun update(updated: Recipe, previousPhotoPath: String?) {
        dao.update(updated)
        if (previousPhotoPath != null && previousPhotoPath != updated.imageUri) {
            PhotoStorage.delete(context, previousPhotoPath)
        }
    }

    suspend fun delete(recipe: Recipe) {
        dao.delete(recipe)
        PhotoStorage.delete(context, recipe.imageUri)
    }

    suspend fun setFavorite(id: Int, isFavorite: Boolean) = dao.setFavorite(id, isFavorite)

    suspend fun cleanUpUnusedPhotos() {
        PhotoStorage.deleteUnreferenced(context, dao.getAllPhotoPaths().toSet())
    }
}