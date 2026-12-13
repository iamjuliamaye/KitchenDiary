package com.example.kitchendiary.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.kitchendiary.data.ALL_CATEGORIES
import com.example.kitchendiary.data.RecipeCategories
import com.example.kitchendiary.data.SortOption
import com.example.kitchendiary.ui.components.CuteChip
import com.example.kitchendiary.ui.components.CuteHeader
import com.example.kitchendiary.ui.components.EmptyState
import com.example.kitchendiary.ui.components.LoadingIndicator
import com.example.kitchendiary.ui.components.RecipeCard
import com.example.kitchendiary.ui.components.categoryColor
import com.example.kitchendiary.ui.components.categoryEmoji
import com.example.kitchendiary.ui.components.cuteFieldColors
import com.example.kitchendiary.ui.theme.DeepRose
import com.example.kitchendiary.ui.theme.RosePink
import com.example.kitchendiary.viewmodel.RecipeViewModel

@Composable
fun RecipeListScreen(
    viewModel: RecipeViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onRecipeClick: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    val query by viewModel.query.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedSort by viewModel.sortOption.collectAsState()
    val visibleRecipes by viewModel.visibleRecipes.collectAsState()
    val allRecipes by viewModel.allRecipes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var sortMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = CircleShape,
                containerColor = DeepRose,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add recipe")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CuteHeader(
                    title = "Kitchen Diary 🍓",
                    subtitle = "what are we cooking today?",
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleDarkTheme) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle theme",
                        tint = DeepRose
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Search your recipes...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RosePink) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = RosePink)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = cuteFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuteChip("✨ All", selectedCategory == ALL_CATEGORIES) {
                        viewModel.onCategorySelected(ALL_CATEGORIES)
                    }
                    RecipeCategories.all.forEach { category ->
                        CuteChip(
                            label = "${categoryEmoji(category)} $category",
                            selected = selectedCategory == category,
                            selectedColor = categoryColor(category)
                        ) { viewModel.onCategorySelected(category) }
                    }
                }

                Box {
                    IconButton(onClick = { sortMenuExpanded = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort options",
                            tint = DeepRose
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    viewModel.onSortSelected(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            when {
                isLoading -> LoadingIndicator()
                allRecipes.isEmpty() -> EmptyState(
                    emoji = "🍳",
                    title = "No recipes yet",
                    message = "Tap + to add your first recipe"
                )
                visibleRecipes.isEmpty() -> EmptyState(
                    emoji = "🔍",
                    title = "No matching recipes",
                    message = "Try a different search or category"
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(visibleRecipes, key = { it.id }) { recipe ->
                        RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                    }
                }
            }
        }
    }
}