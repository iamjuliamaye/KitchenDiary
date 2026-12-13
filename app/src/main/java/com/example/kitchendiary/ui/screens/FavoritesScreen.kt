package com.example.kitchendiary.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kitchendiary.ui.components.CuteHeader
import com.example.kitchendiary.ui.components.EmptyState
import com.example.kitchendiary.ui.components.LoadingIndicator
import com.example.kitchendiary.ui.components.RecipeCard
import com.example.kitchendiary.viewmodel.RecipeViewModel

@Composable
fun FavoritesScreen(
    viewModel: RecipeViewModel,
    onRecipeClick: (Int) -> Unit
) {
    val favorites by viewModel.favoriteRecipes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            CuteHeader(title = "My Favorites 💖", subtitle = "your most-loved dishes")

            when {
                isLoading -> LoadingIndicator()
                favorites.isEmpty() -> EmptyState(
                    emoji = "🧁",
                    title = "No favorites yet",
                    message = "Tap the heart on a recipe to save it here"
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(favorites, key = { it.id }) { recipe ->
                        RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                    }
                }
            }
        }
    }
}