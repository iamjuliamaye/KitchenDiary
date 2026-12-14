package com.example.kitchendiary.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeValidatorTest {

    @Test
    fun validRecipe_hasNoErrors() {
        val errors = RecipeValidator.validate("Adobo", "1 kg chicken", "Simmer for 40 minutes")
        assertFalse(errors.hasErrors)
    }

    @Test
    fun blankTitle_isRejected() {
        val errors = RecipeValidator.validate("   ", "1 kg chicken", "Simmer")
        assertNotNull(errors.title)
        assertTrue(errors.hasErrors)
    }

    @Test
    fun tooLongTitle_isRejected() {
        val longTitle = "a".repeat(RecipeValidator.MAX_TITLE_LENGTH + 1)
        assertNotNull(RecipeValidator.validate(longTitle, "x", "y").title)
    }

    @Test
    fun titleAtMaxLength_isAccepted() {
        val title = "a".repeat(RecipeValidator.MAX_TITLE_LENGTH)
        assertNull(RecipeValidator.validate(title, "x", "y").title)
    }

    @Test
    fun emptyIngredients_areRejected() {
        val errors = RecipeValidator.validate("Adobo", " \n  \n", "Simmer")
        assertNotNull(errors.ingredients)
        assertNull(errors.steps)
    }

    @Test
    fun emptySteps_areRejected() {
        val errors = RecipeValidator.validate("Adobo", "chicken", "")
        assertNotNull(errors.steps)
        assertNull(errors.ingredients)
    }

    @Test
    fun allFieldsEmpty_reportsEveryError() {
        val errors = RecipeValidator.validate("", "", "")
        assertNotNull(errors.title)
        assertNotNull(errors.ingredients)
        assertNotNull(errors.steps)
    }

    @Test
    fun parseLines_trimsAndDropsBlankLines() {
        val lines = RecipeValidator.parseLines("  flour \n\n egg\n   \nmilk")
        assertEquals(listOf("flour", "egg", "milk"), lines)
    }
}