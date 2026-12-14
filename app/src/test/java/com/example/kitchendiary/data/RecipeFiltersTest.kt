package com.example.kitchendiary.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeFiltersTest {

    private fun recipe(id: Int, title: String, category: String, date: Long) = Recipe(
        id = id,
        title = title,
        category = category,
        ingredients = listOf("x"),
        steps = listOf("y"),
        dateAdded = date
    )

    private val pancakes = recipe(1, "Pancakes", "Breakfast", 100)
    private val carbonara = recipe(2, "Carbonara", "Main Course", 300)
    private val cheesecake = recipe(3, "Matcha Cheesecake", "Dessert", 200)
    private val all = listOf(pancakes, carbonara, cheesecake)

    private fun titles(list: List<Recipe>) = list.map { it.title }

    @Test
    fun blankQueryAndAllCategories_returnsEverything() {
        val result = filterAndSortRecipes(all, "", ALL_CATEGORIES, SortOption.TITLE_ASC)
        assertEquals(3, result.size)
    }

    @Test
    fun search_isCaseInsensitive() {
        val result = filterAndSortRecipes(all, "CHEESE", ALL_CATEGORIES, SortOption.TITLE_ASC)
        assertEquals(listOf("Matcha Cheesecake"), titles(result))
    }

    @Test
    fun search_ignoresSurroundingSpaces() {
        val result = filterAndSortRecipes(all, "  pan ", ALL_CATEGORIES, SortOption.TITLE_ASC)
        assertEquals(listOf("Pancakes"), titles(result))
    }

    @Test
    fun search_withNoMatch_returnsEmptyList() {
        assertTrue(filterAndSortRecipes(all, "sushi", ALL_CATEGORIES, SortOption.TITLE_ASC).isEmpty())
    }

    @Test
    fun categoryFilter_keepsOnlyThatCategory() {
        val result = filterAndSortRecipes(all, "", "Dessert", SortOption.TITLE_ASC)
        assertEquals(listOf("Matcha Cheesecake"), titles(result))
    }

    @Test
    fun searchAndCategory_workTogether() {
        val result = filterAndSortRecipes(all, "carbo", "Dessert", SortOption.TITLE_ASC)
        assertTrue(result.isEmpty())
    }

    @Test
    fun sortByTitle_ascendingAndDescending() {
        assertEquals(
            listOf("Carbonara", "Matcha Cheesecake", "Pancakes"),
            titles(filterAndSortRecipes(all, "", ALL_CATEGORIES, SortOption.TITLE_ASC))
        )
        assertEquals(
            listOf("Pancakes", "Matcha Cheesecake", "Carbonara"),
            titles(filterAndSortRecipes(all, "", ALL_CATEGORIES, SortOption.TITLE_DESC))
        )
    }

    @Test
    fun sortByDate_newestAndOldestFirst() {
        assertEquals(
            listOf("Carbonara", "Matcha Cheesecake", "Pancakes"),
            titles(filterAndSortRecipes(all, "", ALL_CATEGORIES, SortOption.DATE_NEWEST))
        )
        assertEquals(
            listOf("Pancakes", "Matcha Cheesecake", "Carbonara"),
            titles(filterAndSortRecipes(all, "", ALL_CATEGORIES, SortOption.DATE_OLDEST))
        )
    }

    @Test
    fun sortByCategory_groupsAlphabeticallyByCategory() {
        assertEquals(
            listOf("Pancakes", "Matcha Cheesecake", "Carbonara"),
            titles(filterAndSortRecipes(all, "", ALL_CATEGORIES, SortOption.CATEGORY))
        )
    }
}