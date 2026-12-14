package com.example.kitchendiary.data

import org.junit.Assert.assertEquals
import org.junit.Test

class IngredientScalerTest {

    @Test
    fun multiplierOfOne_leavesIngredientUnchanged() {
        assertEquals("1 cup Flour", scaleIngredient("1 cup Flour", 1))
    }

    @Test
    fun wholeNumber_isMultiplied() {
        assertEquals("2 cup Flour", scaleIngredient("1 cup Flour", 2))
        assertEquals("600g Spaghetti", scaleIngredient("200g Spaghetti", 3))
    }

    @Test
    fun fraction_isScaledToWholeOrDecimal() {
        assertEquals("1 cup Milk", scaleIngredient("1/2 cup Milk", 2))
        assertEquals("1.5 cup Milk", scaleIngredient("1/2 cup Milk", 3))
    }

    @Test
    fun ingredientWithoutQuantity_isUnchanged() {
        assertEquals("Fresh Strawberries", scaleIngredient("Fresh Strawberries", 4))
    }

    @Test
    fun zeroDenominator_doesNotProduceInfinity() {
        assertEquals("1/0 cup Milk", scaleIngredient("1/0 cup Milk", 2))
    }
}