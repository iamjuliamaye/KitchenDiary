package com.example.kitchendiary.ui.navigation

import com.example.kitchendiary.data.NEW_RECIPE_ID

object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val DETAIL = "detail/{recipeId}"
    const val ADD_EDIT = "add_edit?recipeId={recipeId}"

    const val ARG_RECIPE_ID = "recipeId"

    fun detail(recipeId: Int) = "detail/$recipeId"
    fun addEdit(recipeId: Int = NEW_RECIPE_ID) = "add_edit?recipeId=$recipeId"
}