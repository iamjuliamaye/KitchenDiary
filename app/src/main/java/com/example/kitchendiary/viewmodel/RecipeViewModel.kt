package com.example.kitchendiary.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteException
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchendiary.data.ALL_CATEGORIES
import com.example.kitchendiary.data.KitchenDatabase
import com.example.kitchendiary.data.PhotoStorage
import com.example.kitchendiary.data.Recipe
import com.example.kitchendiary.data.RecipeFormErrors
import com.example.kitchendiary.data.RecipeRepository
import com.example.kitchendiary.data.RecipeValidator
import com.example.kitchendiary.data.SettingsStore
import com.example.kitchendiary.data.SortOption
import com.example.kitchendiary.data.filterAndSortRecipes
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


sealed interface SaveResult {
    data object Success : SaveResult
    data class Invalid(val errors: RecipeFormErrors) : SaveResult
    data object DuplicateTitle : SaveResult
    data object Failed : SaveResult
}

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository(
        dao = KitchenDatabase.getInstance(application).recipeDao(),
        context = application
    )
    private val settings = SettingsStore(application)



    private val _isLoading = MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val allRecipes: StateFlow<List<Recipe>> = repository.recipes
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())



    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ALL_CATEGORIES)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.TITLE_ASC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    val visibleRecipes: StateFlow<List<Recipe>> = combine(
        allRecipes, _query, _selectedCategory, _sortOption
    ) { recipes, query, category, sort ->
        filterAndSortRecipes(recipes, query, category, sort)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favoriteRecipes: StateFlow<List<Recipe>> = allRecipes
        .map { recipes -> recipes.filter { it.isFavorite }.sortedBy { it.title.lowercase() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun onQueryChange(query: String) { _query.value = query }
    fun onCategorySelected(category: String) { _selectedCategory.value = category }
    fun onSortSelected(option: SortOption) { _sortOption.value = option }



    private val _darkThemePreference = MutableStateFlow(settings.readDarkTheme())

    val darkThemePreference: StateFlow<Boolean?> = _darkThemePreference.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        settings.saveDarkTheme(enabled)
        _darkThemePreference.value = enabled
    }

    // ---- One-off messages shown as snackbars ----------------------------------------------

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private fun showMessage(message: String) {
        _messages.tryEmit(message)
    }

    init {
        viewModelScope.launch { repository.cleanUpUnusedPhotos() }
    }


    fun saveRecipe(
        editingId: Int?,
        title: String,
        category: String,
        ingredientsText: String,
        stepsText: String,
        photoPath: String?,
        onResult: (SaveResult) -> Unit
    ) {
        viewModelScope.launch {
            val errors = RecipeValidator.validate(title, ingredientsText, stepsText)
            if (errors.hasErrors) {
                showMessage("Please fill in the required fields 💕")
                onResult(SaveResult.Invalid(errors))
                return@launch
            }

            val cleanTitle = title.trim()
            val ingredients = RecipeValidator.parseLines(ingredientsText)
            val steps = RecipeValidator.parseLines(stepsText)

            try {
                if (repository.isTitleTaken(cleanTitle, editingId ?: -1)) {
                    showMessage("A recipe with that name already exists 💕")
                    onResult(SaveResult.DuplicateTitle)
                    return@launch
                }

                if (editingId == null) {
                    repository.add(
                        Recipe(
                            title = cleanTitle,
                            category = category,
                            ingredients = ingredients,
                            steps = steps,
                            imageUri = photoPath
                        )
                    )
                    showMessage("'$cleanTitle' added to your diary 🍓")
                } else {
                    val original = allRecipes.value.find { it.id == editingId }
                    if (original == null) {
                        showMessage("That recipe no longer exists 🥲")
                        onResult(SaveResult.Failed)
                        return@launch
                    }
                    repository.update(
                        original.copy(
                            title = cleanTitle,
                            category = category,
                            ingredients = ingredients,
                            steps = steps,
                            imageUri = photoPath
                        ),
                        previousPhotoPath = original.imageUri
                    )
                    showMessage("'$cleanTitle' updated ✏️")
                }
                onResult(SaveResult.Success)
            } catch (e: SQLiteException) {
                showMessage("Couldn't save the recipe. Please try again 🥺")
                onResult(SaveResult.Failed)
            }
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            try {
                repository.delete(recipe)
                showMessage("'${recipe.title}' deleted 🗑️")
            } catch (e: SQLiteException) {
                showMessage("Couldn't delete the recipe. Please try again 🥺")
            }
        }
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            try {
                repository.setFavorite(recipe.id, !recipe.isFavorite)
                showMessage(
                    if (recipe.isFavorite) "Removed from Favorites 💔" else "Added to Favorites 💖"
                )
            } catch (e: SQLiteException) {
                showMessage("Couldn't update favorites. Please try again 🥺")
            }
        }
    }


    fun onPhotoPicked(uri: Uri, onCopied: (String?) -> Unit) {
        viewModelScope.launch {
            val path = PhotoStorage.copyToInternalStorage(getApplication<Application>(), uri)
            if (path == null) showMessage("Couldn't use that photo. Please try another one 📷")
            onCopied(path)
        }
    }
}