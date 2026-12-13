package com.example.kitchendiary.data

const val ALL_CATEGORIES = "All"

enum class SortOption(val label: String) {
    TITLE_ASC("A–Z 🔤"),
    TITLE_DESC("Z–A 🔤"),
    DATE_NEWEST("Newest 📅"),
    DATE_OLDEST("Oldest 📅"),
    CATEGORY("Category 🏷️")
}


fun filterAndSortRecipes(
    recipes: List<Recipe>,
    query: String,
    category: String,
    sortOption: SortOption
): List<Recipe> {
    val cleanQuery = query.trim()
    val filtered = recipes.filter { recipe ->
        (category == ALL_CATEGORIES || recipe.category == category) &&
                (cleanQuery.isEmpty() || recipe.title.contains(cleanQuery, ignoreCase = true))
    }
    return when (sortOption) {
        SortOption.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
        SortOption.TITLE_DESC -> filtered.sortedByDescending { it.title.lowercase() }
        SortOption.DATE_NEWEST -> filtered.sortedByDescending { it.dateAdded }
        SortOption.DATE_OLDEST -> filtered.sortedBy { it.dateAdded }
        SortOption.CATEGORY -> filtered.sortedWith(compareBy({ it.category }, { it.title.lowercase() }))
    }
}