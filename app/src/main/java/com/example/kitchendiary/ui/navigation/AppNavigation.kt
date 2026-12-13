package com.example.kitchendiary.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kitchendiary.data.NEW_RECIPE_ID
import com.example.kitchendiary.ui.screens.AddEditRecipeScreen
import com.example.kitchendiary.ui.screens.FavoritesScreen
import com.example.kitchendiary.ui.screens.RecipeDetailScreen
import com.example.kitchendiary.ui.screens.RecipeListScreen
import com.example.kitchendiary.ui.theme.Blush
import com.example.kitchendiary.ui.theme.CocoaSoft
import com.example.kitchendiary.ui.theme.DeepRose
import com.example.kitchendiary.viewmodel.RecipeViewModel
import kotlinx.coroutines.launch

@Composable
fun KitchenDiaryApp(
    viewModel: RecipeViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }


    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            launch { snackbarHostState.showSnackbar(message) }
        }
    }

    val showBottomBar = currentRoute == Routes.HOME || currentRoute == Routes.FAVORITES

    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = DeepRose,
        selectedTextColor = DeepRose,
        indicatorColor = Blush,
        unselectedIconColor = CocoaSoft,
        unselectedTextColor = CocoaSoft
    )

    Scaffold(

        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Recipes") },
                        label = { Text("Recipes") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.FAVORITES,
                        onClick = {
                            navController.navigate(Routes.FAVORITES) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                        label = { Text("Favorites") },
                        colors = navColors
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                RecipeListScreen(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    onRecipeClick = { id -> navController.navigate(Routes.detail(id)) },
                    onAddClick = { navController.navigate(Routes.addEdit()) }
                )
            }

            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    viewModel = viewModel,
                    onRecipeClick = { id -> navController.navigate(Routes.detail(id)) }
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt(Routes.ARG_RECIPE_ID) ?: NEW_RECIPE_ID
                RecipeDetailScreen(
                    recipeId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.addEdit(id)) },
                    onDeleted = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.ADD_EDIT,
                arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) {
                    type = NavType.IntType
                    defaultValue = NEW_RECIPE_ID
                })
            ) { entry ->
                val id = entry.arguments?.getInt(Routes.ARG_RECIPE_ID) ?: NEW_RECIPE_ID
                AddEditRecipeScreen(
                    recipeId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}