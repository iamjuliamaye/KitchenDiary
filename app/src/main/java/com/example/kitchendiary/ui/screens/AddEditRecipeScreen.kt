package com.example.kitchendiary.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.kitchendiary.data.NEW_RECIPE_ID
import com.example.kitchendiary.data.Recipe
import com.example.kitchendiary.data.RecipeCategories
import com.example.kitchendiary.data.RecipeValidator
import com.example.kitchendiary.ui.components.CuteChip
import com.example.kitchendiary.ui.components.EmptyState
import com.example.kitchendiary.ui.components.LoadingIndicator
import com.example.kitchendiary.ui.components.categoryColor
import com.example.kitchendiary.ui.components.categoryEmoji
import com.example.kitchendiary.ui.components.cuteFieldColors
import com.example.kitchendiary.ui.theme.DeepRose
import com.example.kitchendiary.viewmodel.RecipeViewModel
import com.example.kitchendiary.viewmodel.SaveResult
import kotlinx.coroutines.launch

/**
 * Screen for adding a new recipe ([recipeId] == [NEW_RECIPE_ID]) or editing an existing one.
 * It waits for the saved recipes to load before showing the form, so edit fields are
 * never pre-filled with empty values.
 */
@Composable
fun AddEditRecipeScreen(
    recipeId: Int,
    viewModel: RecipeViewModel,
    onBack: () -> Unit
) {
    val allRecipes by viewModel.allRecipes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isEditing = recipeId != NEW_RECIPE_ID
    val existing = allRecipes.find { it.id == recipeId }

    when {
        isEditing && existing == null && isLoading -> LoadingIndicator()
        isEditing && existing == null -> EmptyState(
            emoji = "🥲",
            title = "Recipe not found",
            message = "It may have been deleted."
        )
        else -> RecipeForm(existing = existing, viewModel = viewModel, onBack = onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeForm(
    existing: Recipe?,
    viewModel: RecipeViewModel,
    onBack: () -> Unit
) {
    val isEditing = existing != null

    // rememberSaveable keeps what the user typed when the phone is rotated
    var title by rememberSaveable { mutableStateOf(existing?.title ?: "") }
    var category by rememberSaveable { mutableStateOf(existing?.category ?: RecipeCategories.all.first()) }
    var ingredients by rememberSaveable { mutableStateOf(existing?.ingredients?.joinToString("\n") ?: "") }
    var steps by rememberSaveable { mutableStateOf(existing?.steps?.joinToString("\n") ?: "") }
    var photoPath by rememberSaveable { mutableStateOf(existing?.imageUri) }

    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var ingredientsError by rememberSaveable { mutableStateOf<String?>(null) }
    var stepsError by rememberSaveable { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onPhotoPicked(uri) { path -> if (path != null) photoPath = path }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Recipe ✏️" else "New Recipe 🍓",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepRose
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepRose
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it.take(RecipeValidator.MAX_TITLE_LENGTH)
                    titleError = null
                },
                label = { Text("🍽️ Recipe name") },
                isError = titleError != null,
                supportingText = {
                    Text(titleError ?: "${title.length}/${RecipeValidator.MAX_TITLE_LENGTH}")
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = cuteFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Category", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecipeCategories.all.forEach { c ->
                    CuteChip(
                        label = "${categoryEmoji(c)} $c",
                        selected = category == c,
                        selectedColor = categoryColor(c)
                    ) { category = c }
                }
            }

            Text("Recipe Photo 📷", style = MaterialTheme.typography.titleMedium)
            if (!photoPath.isNullOrEmpty()) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = photoPath,
                            contentDescription = "Recipe photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(26.dp))
                        )
                        IconButton(
                            onClick = { photoPath = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Remove photo",
                                tint = Color.White
                            )
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = DeepRose)
                    Spacer(Modifier.width(8.dp))
                    Text("Select Photo from Gallery 🖼️", color = DeepRose)
                }
            }

            OutlinedTextField(
                value = ingredients,
                onValueChange = {
                    ingredients = it
                    ingredientsError = null
                },
                label = { Text("🥕 Ingredients (one per line)") },
                isError = ingredientsError != null,
                supportingText = { ingredientsError?.let { Text(it) } },
                minLines = 4,
                shape = RoundedCornerShape(22.dp),
                colors = cuteFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = steps,
                onValueChange = {
                    steps = it
                    stepsError = null
                },
                label = { Text("👩‍🍳 Steps (one per line)") },
                isError = stepsError != null,
                supportingText = { stepsError?.let { Text(it) } },
                minLines = 4,
                shape = RoundedCornerShape(22.dp),
                colors = cuteFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Summary right next to the Save button, so the problem is visible wherever the user scrolled
            val fieldsToFix = listOfNotNull(
                if (titleError != null) "recipe name" else null,
                if (ingredientsError != null) "ingredients" else null,
                if (stepsError != null) "steps" else null
            )
            if (fieldsToFix.isNotEmpty()) {
                Text(
                    text = "Please check: ${fieldsToFix.joinToString(", ")} 👆",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    isSaving = true
                    viewModel.saveRecipe(
                        editingId = existing?.id,
                        title = title,
                        category = category,
                        ingredientsText = ingredients,
                        stepsText = steps,
                        photoPath = photoPath
                    ) { result ->
                        isSaving = false
                        when (result) {
                            SaveResult.Success -> onBack()
                            is SaveResult.Invalid -> {
                                titleError = result.errors.title
                                ingredientsError = result.errors.ingredients
                                stepsError = result.errors.steps
                                // The name field is at the top, so bring it back into view
                                if (result.errors.title != null) {
                                    scope.launch { scrollState.animateScrollTo(0) }
                                }
                            }
                            SaveResult.DuplicateTitle -> {
                                titleError = "You already have a recipe with this name 💕"
                                scope.launch { scrollState.animateScrollTo(0) }
                            }
                            SaveResult.Failed -> Unit // the ViewModel already showed a message
                        }
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepRose),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    if (isEditing) "Update Recipe 💕" else "Save Recipe 💕",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}