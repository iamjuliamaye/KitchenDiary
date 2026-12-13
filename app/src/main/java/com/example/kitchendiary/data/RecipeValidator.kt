package com.example.kitchendiary.data


data class RecipeFormErrors(
    val title: String? = null,
    val ingredients: String? = null,
    val steps: String? = null
) {
    val hasErrors: Boolean get() = title != null || ingredients != null || steps != null
}

object RecipeValidator {

    const val MAX_TITLE_LENGTH = 60


    fun parseLines(text: String): List<String> =
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }

    fun validate(title: String, ingredientsText: String, stepsText: String): RecipeFormErrors =
        RecipeFormErrors(
            title = when {
                title.isBlank() -> "Please enter a recipe name 💕"
                title.trim().length > MAX_TITLE_LENGTH ->
                    "Recipe name is too long (max $MAX_TITLE_LENGTH characters)"
                else -> null
            },
            ingredients = if (parseLines(ingredientsText).isEmpty()) {
                "Add at least one ingredient 🥕"
            } else null,
            steps = if (parseLines(stepsText).isEmpty()) {
                "Add at least one step 👩‍🍳"
            } else null
        )
}