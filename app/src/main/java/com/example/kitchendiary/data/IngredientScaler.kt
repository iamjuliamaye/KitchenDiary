package com.example.kitchendiary.data

import java.util.Locale

fun scaleIngredient(ingredient: String, multiplier: Int): String {
    if (multiplier == 1) return ingredient

    val fractionRegex = Regex("""^(\d+)/(\d+)""")
    val numberRegex = Regex("""^(\d+(?:\.\d+)?)""")

    val fractionMatch = fractionRegex.find(ingredient)
    if (fractionMatch != null) {
        val num = fractionMatch.groupValues[1].toDoubleOrNull() ?: 1.0
        val den = fractionMatch.groupValues[2].toDoubleOrNull() ?: 1.0
        if (den == 0.0) return ingredient
        val scaledVal = (num / den) * multiplier
        val scaledStr = if (scaledVal % 1.0 == 0.0) scaledVal.toInt().toString() else String.format(Locale.US, "%.1f", scaledVal)
        return ingredient.replaceFirst(fractionRegex, scaledStr)
    }

    val numMatch = numberRegex.find(ingredient)
    if (numMatch != null) {
        val valNum = numMatch.groupValues[1].toDoubleOrNull() ?: return ingredient
        val scaledVal = valNum * multiplier
        val scaledStr = if (scaledVal % 1.0 == 0.0) scaledVal.toInt().toString() else String.format(Locale.US, "%.1f", scaledVal)
        return ingredient.replaceFirst(numberRegex, scaledStr)
    }

    return ingredient
}