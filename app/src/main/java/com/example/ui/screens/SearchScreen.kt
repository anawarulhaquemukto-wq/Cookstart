package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DietaryClassifier
import com.example.data.model.DietaryPreference
import com.example.data.model.Difficulty
import com.example.data.model.Recipe
import com.example.data.repository.AiRecipeSuggestion
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.MetricChip
import com.example.ui.components.RecipeImage
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.theme.WarningOrange
import com.example.ui.viewmodel.RecipeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
  viewModel: RecipeViewModel,
  onRecipeSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val searchQuery by viewModel.ingredientSearchQuery.collectAsStateWithLifecycle()
  val selectedPantry by viewModel.selectedPantryItems.collectAsStateWithLifecycle()
  val geminiSuggestions by viewModel.geminiSuggestions.collectAsStateWithLifecycle()
  val isGeminiLoading by viewModel.isGeminiLoading.collectAsStateWithLifecycle()
  val timeFilter by viewModel.searchTimeFilter.collectAsStateWithLifecycle()
  val diffFilter by viewModel.searchDifficultyFilter.collectAsStateWithLifecycle()
  val pantryOnly by viewModel.pantryOnlyFilter.collectAsStateWithLifecycle()
  val dietaryFilters by viewModel.selectedDietaryFilters.collectAsStateWithLifecycle()
  val matchingRecipes by viewModel.matchingIngredientRecipes.collectAsStateWithLifecycle()
  val allPantryStaples = viewModel.repositoryRef.pantryStaples
  val hasActiveFilters = timeFilter != null || diffFilter != null || pantryOnly || dietaryFilters.isNotEmpty()

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  var isPantrySectionExpanded by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("search_screen_list"),
      contentPadding = PaddingValues(bottom = 80.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Header Section
      item {
        SearchScreenHeader()
      }

      // Ingredient Search Input Field
      item {
        IngredientSearchBar(
          query = searchQuery,
          onQueryChange = { viewModel.setIngredientSearchQuery(it) },
          onSearchSubmit = { viewModel.fetchGeminiSuggestions(0L) },
          onClear = { viewModel.setIngredientSearchQuery("") },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }

      // Dietary Preferences Filter Bar (Vegan, Gluten-Free, Low-Carb, etc.)
      item {
        DietaryPreferenceFilterSection(
          selectedPreferences = dietaryFilters,
          hasAnyActiveFilters = hasActiveFilters,
          onTogglePreference = { viewModel.toggleDietaryFilter(it) },
          onClearAllFilters = { viewModel.clearAllSearchFilters() }
        )
      }

      // Pantry Staples Selector Section
      item {
        PantryStaplesSelectorCard(
          allStaples = allPantryStaples,
          selectedPantry = selectedPantry,
          isExpanded = isPantrySectionExpanded,
          onToggleExpand = { isPantrySectionExpanded = !isPantrySectionExpanded },
          onToggleItem = { viewModel.togglePantryItem(it) },
          onSelectStaples = {
            listOf("Eggs", "Butter", "Garlic", "Bread", "Cheese", "Pasta", "Rice").forEach { item ->
              if (!selectedPantry.contains(item)) viewModel.togglePantryItem(item)
            }
          },
          onClearAll = { viewModel.clearPantrySelection() },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }

      // Quick Filters (Time, Difficulty, Pantry-only)
      item {
        SearchFiltersRow(
          selectedTime = timeFilter,
          selectedDifficulty = diffFilter,
          pantryOnly = pantryOnly,
          onTimeSelected = { viewModel.setSearchTimeFilter(it) },
          onDifficultySelected = { viewModel.setSearchDifficultyFilter(it) },
          onTogglePantryOnly = { viewModel.togglePantryOnlyFilter() }
        )
      }

      // Gemini AI Recommendations Section Header & In-App Firebase Notice
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          GeminiAiNoticeBanner()

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Gemini AI Recipe Suggestions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
              )
            }

            if (selectedPantry.isNotEmpty()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
              ) {
                Text(
                  text = "${selectedPantry.size} Pantry Items Active",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }

      // Gemini AI Loading Indicator
      if (isGeminiLoading) {
        item {
          GeminiLoadingCard(modifier = Modifier.padding(horizontal = 16.dp))
        }
      } else if (geminiSuggestions.isEmpty()) {
        item {
          GeminiEmptySuggestionsCard(
            hasActiveFilters = hasActiveFilters,
            onClearFilters = { viewModel.clearAllSearchFilters() },
            onSuggestCombos = {
              viewModel.clearAllSearchFilters()
              viewModel.setIngredientSearchQuery("eggs, butter, garlic")
              viewModel.togglePantryItem("Eggs")
              viewModel.togglePantryItem("Butter")
              viewModel.togglePantryItem("Garlic")
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      } else {
        // Render Gemini AI Suggestions
        items(geminiSuggestions, key = { it.id }) { suggestion ->
          GeminiSuggestionCard(
            suggestion = suggestion,
            activeDietaryFilters = dietaryFilters,
            onCookNow = {
              onRecipeSelected(suggestion.id)
            },
            onAddMissingToGrocery = {
              if (suggestion.missingIngredients.isNotEmpty()) {
                suggestion.missingIngredients.forEach { missing ->
                  viewModel.addCustomGroceryItem(missing, "for ${suggestion.title}")
                }
                coroutineScope.launch {
                  snackbarHostState.showSnackbar("Added ${suggestion.missingIngredients.size} missing items to Grocery List!")
                }
              }
            },
            onAddAllToGrocery = {
              viewModel.addRecipeToGroceryList(suggestion.toRecipe(), 1.0)
              coroutineScope.launch {
                snackbarHostState.showSnackbar("Added all ${suggestion.ingredients.size} items for ${suggestion.title} to Grocery List!")
              }
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      }

      // Matching Existing Library Recipes Section
      item {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Restaurant,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Matching CookStart Recipes (${matchingRecipes.size})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
          }
        }
      }

      if (matchingRecipes.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "No standard library recipes matched all filters. Explore the Gemini AI suggestions above!",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      } else {
        items(matchingRecipes, key = { it.id }) { recipe ->
          LibraryRecipeMatchCard(
            recipe = recipe,
            selectedPantry = selectedPantry,
            activeDietaryFilters = dietaryFilters,
            onClick = { onRecipeSelected(recipe.id) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      }

      // Quick Beginner Ideas Footer
      item {
        QuickIdeasSection(
          onSelectIdea = { query, pantryItems ->
            viewModel.setIngredientSearchQuery(query)
            viewModel.clearPantrySelection()
            pantryItems.forEach { viewModel.togglePantryItem(it) }
          },
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 70.dp)
    )
  }
}

@Composable
private fun SearchScreenHeader() {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(40.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp)
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Make Anything",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Search pantry items or anything to make from scratch (e.g., peanut butter)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun IngredientSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = {
      Text("Type ingredients or anything to make: peanut butter, cookies, pasta...", fontSize = 13.sp)
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = "Search",
        tint = MaterialTheme.colorScheme.primary
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(
          onClick = onClear,
          modifier = Modifier.testTag("clear_search_btn")
        ) {
          Icon(Icons.Default.Clear, contentDescription = "Clear search")
        }
      }
    },
    singleLine = true,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions = KeyboardActions(
      onSearch = {
        focusManager.clearFocus()
        keyboardController?.hide()
        onSearchSubmit()
      }
    ),
    shape = RoundedCornerShape(16.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surface,
      unfocusedContainerColor = MaterialTheme.colorScheme.surface,
      focusedBorderColor = MaterialTheme.colorScheme.primary,
      unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    ),
    modifier = modifier
      .fillMaxWidth()
      .testTag("ingredient_search_input")
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PantryStaplesSelectorCard(
  allStaples: List<String>,
  selectedPantry: Set<String>,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  onToggleItem: (String) -> Unit,
  onSelectStaples: () -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.clickable(onClick = onToggleExpand)
        ) {
          Surface(
            shape = CircleShape,
            color = HerbSecondary.copy(alpha = 0.15f),
            modifier = Modifier.size(28.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Kitchen,
                contentDescription = null,
                tint = HerbSecondary,
                modifier = Modifier.size(16.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Your Current Pantry Staples (${selectedPantry.size})",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            modifier = Modifier.size(20.dp)
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedButton(
            onClick = onSelectStaples,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("search_chip_staples")
          ) {
            Text("Top Staples", fontSize = 11.sp)
          }

          if (selectedPantry.isNotEmpty()) {
            OutlinedButton(
              onClick = onClearAll,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text("Reset", fontSize = 11.sp)
            }
          }
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Tap ingredients currently in your kitchen to feed the Gemini recipe engine:",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            allStaples.forEach { staple ->
              val isSelected = selectedPantry.contains(staple)
              FilterChip(
                selected = isSelected,
                onClick = { onToggleItem(staple) },
                label = { Text(staple, fontSize = 11.sp) },
                leadingIcon = if (isSelected) {
                  { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("pantry_toggle_chip_$staple")
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DietaryPreferenceFilterSection(
  selectedPreferences: Set<DietaryPreference>,
  hasAnyActiveFilters: Boolean,
  onTogglePreference: (DietaryPreference) -> Unit,
  onClearAllFilters: () -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (selectedPreferences.isEmpty()) {
          "Dietary Preferences"
        } else {
          "Dietary: ${selectedPreferences.joinToString(" • ") { it.label }}"
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = if (selectedPreferences.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f)
      )

      if (hasAnyActiveFilters) {
        Text(
          text = "Reset Filters",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .clickable(onClick = onClearAllFilters)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("reset_search_filters_btn")
        )
      }
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
      items(DietaryPreference.entries) { pref ->
        val isSelected = pref in selectedPreferences
        FilterChip(
          selected = isSelected,
          onClick = { onTogglePreference(pref) },
          label = {
            Text(
              text = pref.label,
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
          },
          leadingIcon = if (isSelected) {
            {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
              )
            }
          } else null,
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
          ),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.testTag("filter_diet_${pref.name.lowercase()}")
        )
      }
    }
  }
}

@Composable
private fun SearchFiltersRow(
  selectedTime: Int?,
  selectedDifficulty: Difficulty?,
  pantryOnly: Boolean,
  onTimeSelected: (Int?) -> Unit,
  onDifficultySelected: (Difficulty?) -> Unit,
  onTogglePantryOnly: () -> Unit
) {
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(horizontal = 16.dp)
  ) {
    item {
      FilterChip(
        selected = pantryOnly,
        onClick = onTogglePantryOnly,
        label = { Text("Pantry-Ready Only", fontSize = 11.sp) },
        leadingIcon = if (pantryOnly) {
          { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
        } else null,
        shape = RoundedCornerShape(16.dp)
      )
    }

    item {
      FilterChip(
        selected = selectedTime == 15,
        onClick = { onTimeSelected(if (selectedTime == 15) null else 15) },
        label = { Text("⚡ < 15 Mins", fontSize = 11.sp) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("filter_time_15")
      )
    }

    item {
      FilterChip(
        selected = selectedTime == 30,
        onClick = { onTimeSelected(if (selectedTime == 30) null else 30) },
        label = { Text("⏱️ < 30 Mins", fontSize = 11.sp) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("filter_time_30")
      )
    }

    item {
      FilterChip(
        selected = selectedDifficulty == Difficulty.SUPER_EASY,
        onClick = { onDifficultySelected(if (selectedDifficulty == Difficulty.SUPER_EASY) null else Difficulty.SUPER_EASY) },
        label = { Text("Super Easy", fontSize = 11.sp) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("filter_diff_super_easy")
      )
    }
  }
}

@Composable
private fun GeminiAiNoticeBanner() {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(14.dp)
          )
        }
      }
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = "All-Recipe Search • World Database + Beginner Guide",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
          text = "Searches worldwide dishes, ingredients, and custom from-scratch recipes automatically.",
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
        )
      }
    }
  }
}

@Composable
private fun GeminiLoadingCard(modifier: Modifier = Modifier) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(24.dp),
        color = MaterialTheme.colorScheme.primary,
        strokeWidth = 2.5.dp
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column {
        Text(
          text = "Gemini is analyzing your pantry...",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Formulating foolproof beginner recipes from your ingredients",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun GeminiEmptySuggestionsCard(
  hasActiveFilters: Boolean,
  onClearFilters: () -> Unit,
  onSuggestCombos: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Icon(
        imageVector = Icons.Default.SoupKitchen,
        contentDescription = null,
        modifier = Modifier.size(36.dp),
        tint = MaterialTheme.colorScheme.primary
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "No recipes matched all active filters",
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
      )
      Text(
        text = "Try loosening a dietary/time filter or search any dish to customize it.",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (hasActiveFilters) {
          OutlinedButton(
            onClick = onClearFilters,
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("Reset Filters", fontSize = 12.sp)
          }
        }
        Button(
          onClick = onSuggestCombos,
          shape = RoundedCornerShape(8.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Try Classic Ideas", fontSize = 12.sp)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeminiSuggestionCard(
  suggestion: AiRecipeSuggestion,
  activeDietaryFilters: Set<DietaryPreference>,
  onCookNow: () -> Unit,
  onAddMissingToGrocery: () -> Unit,
  onAddAllToGrocery: () -> Unit,
  modifier: Modifier = Modifier
) {
  val hasAllItems = suggestion.missingIngredients.isEmpty()
  val displayTags = remember(suggestion.id, activeDietaryFilters) {
    val tags = suggestion.dietaryTags
    val prioritized = tags.sortedByDescending { it in activeDietaryFilters }
    prioritized.take(3)
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
      .fillMaxWidth()
      .testTag("gemini_suggestion_card_${suggestion.id}")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top image with overlay badges
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp)
      ) {
        RecipeImage(
          imageUrl = suggestion.imageUrl,
          fallbackRes = suggestion.imageRes,
          contentDescription = suggestion.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        // Gradient overlay
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
        )

        // Top Badges
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primary
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = suggestion.sourceLabel?.uppercase() ?: "CHEF RECIPE",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimary
              )
            }
          }

          // Pantry Match Badge
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (hasAllItems) HerbSecondary else MaterialTheme.colorScheme.surface
          ) {
            Text(
              text = if (hasAllItems) "100% Pantry Ready!" else "${suggestion.pantryMatchPercent}% Pantry Match",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (hasAllItems) Color.White else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }

      // Recipe Details
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = suggestion.title,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
              text = suggestion.tagline,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Time, Difficulty, and Dietary tags
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          DifficultyBadge(difficulty = suggestion.difficulty)

          MetricChip(
            icon = {
              Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = PaprikaPrimary
              )
            },
            label = "${suggestion.totalTimeMinutes} mins"
          )

          MetricChip(
            icon = {
              Icon(
                imageVector = Icons.Default.Kitchen,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = MaterialTheme.colorScheme.secondary
              )
            },
            label = "${suggestion.ingredients.size} items"
          )

          displayTags.forEach { diet ->
            val isHighlighted = diet in activeDietaryFilters
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer else HerbSecondary.copy(alpha = 0.14f)
            ) {
              Text(
                text = diet.label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) MaterialTheme.colorScheme.onPrimaryContainer else HerbSecondary,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Everything Needed Summary (Tools & Ingredients)
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "WHAT YOU NEED TO MAKE THIS",
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary
            )
            if (suggestion.equipment.isNotEmpty()) {
              Text(
                text = "Tools: ${suggestion.equipment.joinToString(", ")}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
            if (suggestion.ingredients.isNotEmpty()) {
              Text(
                text = "Ingredients: ${suggestion.ingredients.joinToString(", ") { it.name }}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Gemini Chef Tip Box
        if (suggestion.geminiChefTip.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(8.dp),
              verticalAlignment = Alignment.Top
            ) {
              Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = suggestion.geminiChefTip,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        // Missing Items Alert (if any)
        if (suggestion.missingIngredients.isNotEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Missing: ${suggestion.missingIngredients.joinToString(", ")}",
              fontSize = 11.sp,
              color = WarningOrange,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )

            Text(
              text = "+ Add Missing",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .clickable(onClick = onAddMissingToGrocery)
                .padding(horizontal = 4.dp, vertical = 6.dp)
                .testTag("gemini_grocery_btn_${suggestion.id}")
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = onAddAllToGrocery,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("gemini_add_all_grocery_btn_${suggestion.id}")
          ) {
            Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add All Items", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
          }

          Button(
            onClick = onCookNow,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
              .weight(1f)
              .testTag("gemini_cook_btn_${suggestion.id}")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Cook Recipe", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun LibraryRecipeMatchCard(
  recipe: Recipe,
  selectedPantry: Set<String>,
  activeDietaryFilters: Set<DietaryPreference>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val matchedCount = recipe.keyPantryItems.count { item ->
    selectedPantry.any { it.equals(item, ignoreCase = true) }
  }
  val dietaryBadges = remember(recipe.id, activeDietaryFilters) {
    DietaryClassifier.matchingPreferences(recipe)
      .sortedByDescending { it in activeDietaryFilters }
      .take(2)
  }

  Card(
    shape = RoundedCornerShape(14.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("library_recipe_card_${recipe.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      RecipeImage(
        imageUrl = recipe.imageUrl,
        fallbackRes = recipe.imageRes,
        contentDescription = recipe.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(72.dp)
          .clip(RoundedCornerShape(10.dp))
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            DifficultyBadge(difficulty = recipe.difficulty)
            dietaryBadges.forEach { diet ->
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
              ) {
                Text(
                  text = diet.shortBadge,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
              }
            }
          }

          if (matchedCount > 0) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = HerbSecondary.copy(alpha = 0.2f)
            ) {
              Text(
                text = "$matchedCount Pantry Match",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = HerbSecondary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = recipe.title,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = "⏱️ ${recipe.totalTimeMinutes} mins • ${recipe.ingredients.size} ingredients",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun QuickIdeasSection(
  onSelectIdea: (String, List<String>) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = "Popular Ideas & Homemade Staples:",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )

      Spacer(modifier = Modifier.height(8.dp))

      val ideas = listOf(
        Triple("🥜 Homemade Peanut Butter", "peanut butter", listOf("Peanuts", "Salt")),
        Triple("🍪 3-Ingredient PB Cookies", "peanut butter cookies", listOf("Peanut Butter", "Sugar", "Eggs")),
        Triple("🍳 The Morning Classic", "eggs, butter, bread", listOf("Eggs", "Butter", "Bread")),
        Triple("🍝 Quick Garlic Pasta", "pasta, garlic, butter, cheese", listOf("Pasta", "Garlic", "Butter", "Cheese")),
        Triple("🍗 High Protein Bowl", "chicken breast, rice, soy sauce", listOf("Chicken Breast", "Rice", "Soy Sauce")),
        Triple("🥦 Crispy Garlic Greens", "broccoli, garlic, olive oil", listOf("Broccoli", "Garlic", "Olive Oil"))
      )

      ideas.forEach { (label, query, staples) ->
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clickable { onSelectIdea(query, staples) }
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              Text(text = query, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
              text = "Try →",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
      }
    }
  }
}
