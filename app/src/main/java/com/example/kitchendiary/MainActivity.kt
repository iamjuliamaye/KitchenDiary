package com.example.kitchendiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.kitchendiary.ui.navigation.KitchenDiaryApp
import com.example.kitchendiary.ui.theme.KitchenDiaryTheme
import com.example.kitchendiary.viewmodel.RecipeViewModel

class MainActivity : ComponentActivity() {


    private val viewModel: RecipeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val savedPreference by viewModel.darkThemePreference.collectAsState()
            val isDarkTheme = savedPreference ?: isSystemInDarkTheme()

            KitchenDiaryTheme(darkTheme = isDarkTheme) {
                KitchenDiaryApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { viewModel.setDarkTheme(!isDarkTheme) }
                )
            }
        }
    }
}