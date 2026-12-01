package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.OutdoorGrill
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.R
import com.example.data.model.DietaryClassifier
import com.example.data.model.DietaryPreference
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.ui.components.ApkDownloadBottomSheet
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.DownloadApkIconButton
import com.example.ui.components.MetricChip
import com.example.ui.components.RecipeImage
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.viewmodel.RecipeViewModel

@Composable
fun HomeScreen(
  viewModel: RecipeViewModel,
  onRecipeSelected: (String) -> Unit,
  onOpenKitchenGuide: () -> Unit,
  onOpenSearch: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val recipes by viewModel.filteredRecipes.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val dietaryFilters by viewModel.selectedDietaryFilters.collectAsStateWithLifecycle()
  val onlineRecipes by viewModel.onlineHomeRecipes.collectAsStateWithLifecycle()
  val isOnlineSearching by viewModel.isHomeOnlineSearching.collectAsStateWithLifecycle()
  val offlineFallback by viewModel.homeSearchOfflineFallback.collectAsStateWithLifecycle()
  val userStates by viewModel.userRecipeStates.collectAsStateWithLifecycle()

  val curatedIds = recipes.map { it.id }.toSet()
  val uniqueOnlineRecipes = onlineRecipes.filter { it.id !in curatedIds }

  val isSearching = searchQuery.isNotBlank()
  var showApkDownloadSheet by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("home_screen_list"),
    contentPadding = PaddingValues(top = if (isSearching) 12.dp else 0.dp, bottom = 80.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header Banner (hidden while actively searching so results appear immediately at the top)
    if (!isSearching) {
      item {
        HeroHeaderSection(
          onExploreGuide = onOpenKitchenGuide,
          onOpenApkDownload = { showApkDownloadSheet = true }
        )
      }
    }

    // Search Bar (+ quick Download APK icon when banner is collapsed during search)
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        SearchInputSection(
          query = searchQuery,
          onQueryChange = { viewModel.setSearchQuery(it) },
          onSearchSubmit = { viewModel.triggerImmediateHomeSearch() },
          modifier = Modifier.weight(1f)
        )
        if (isSearching) {
          DownloadApkIconButton(
            onClick = { showApkDownloadSheet = true },
            testTag = "home_search_download_apk_btn"
          )
        }
      }
    }

    // Quick Dish Discovery Chips (search anything worldwide or from scratch)
    item {
      QuickDishDiscoveryRow(
        activeQuery = searchQuery,
        onSelectDish = { dish -> viewModel.setSearchQuery(dish) }
      )
    }

    // Dietary Preference Filter Chips (Vegan, Gluten-Free, Low-Carb, etc.)
    item {
      HomeDietaryFiltersRow(
        selectedDietary = dietaryFilters,
        onToggleDietary = { viewModel.toggleDietaryFilter(it) },
        onClearDietary = { viewModel.clearDietaryFilters() }
      )
    }

    // AI Ingredient Search Banner & Category Filters (only when not actively searching)
    if (!isSearching) {
      item {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onOpenSearch)
            .testTag("home_open_ai_search_banner")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Make Anything & Pantry Search",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                  text = "Find world recipes by ingredient or create staples from scratch",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
              }
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Open ingredient search",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      item {
        CategoryPillsRow(
          selectedCategory = selectedCategory,
          onCategorySelect = { viewModel.setCategory(it) }
        )
      }

      item {
        QuickBeginnerTipBar(modifier = Modifier.padding(horizontal = 16.dp))
      }
    }

    // Curated Section Title (hide empty curated header if worldwide results exist)
    if (recipes.isNotEmpty() || searchQuery.isBlank()) {
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (searchQuery.isNotBlank()) "Beginner Essentials (${recipes.size})" else "Foolproof Beginner Recipes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
      }
    }

    if (recipes.isNotEmpty()) {
      items(recipes, key = { it.id }) { recipe ->
        val state = userStates[recipe.id]
        val isFav = state?.isFavorite == true
        val isMastered = state?.isMastered == true

        BeginnerRecipeCard(
          recipe = recipe,
          isFavorite = isFav,
          isMastered = isMastered,
          activeDietaryFilters = dietaryFilters,
          onFavoriteToggle = { viewModel.toggleFavorite(recipe.id) },
          onClick = { onRecipeSelected(recipe.id) },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }
    }

    // Worldwide & Custom Search Results Section
    if (searchQuery.trim().length >= 2) {
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = if (isOnlineSearching) "Searching All Recipes..." else "All Recipes for \"${searchQuery.trim()}\" (${uniqueOnlineRecipes.size})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            if (offlineFallback) {
              Text(
                text = "Offline mode: showing built-in & custom beginner recipes",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          if (isOnlineSearching) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
      }

      if (uniqueOnlineRecipes.isNotEmpty()) {
        items(uniqueOnlineRecipes, key = { it.id }) { recipe ->
          val state = userStates[recipe.id]
          val isFav = state?.isFavorite == true
          val isMastered = state?.isMastered == true

          BeginnerRecipeCard(
            recipe = recipe,
            isFavorite = isFav,
            isMastered = isMastered,
            activeDietaryFilters = dietaryFilters,
            onFavoriteToggle = { viewModel.toggleFavorite(recipe.id) },
            onClick = { onRecipeSelected(recipe.id) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      }
    }

    // Empty state only if both local and worldwide searches returned nothing and not loading
    if (recipes.isEmpty() && uniqueOnlineRecipes.isEmpty() && !isOnlineSearching) {
      item {
        EmptyRecipeState(onReset = {
          viewModel.setSearchQuery("")
          viewModel.setCategory(RecipeCategory.ALL)
          viewModel.clearAllSearchFilters()
        })
      }
    }
  }
  if (showApkDownloadSheet) {
    ApkDownloadBottomSheet(onDismiss = { showApkDownloadSheet = false })
  }
}

@Composable
private fun HeroHeaderSection(
  onExploreGuide: () -> Unit,
  onOpenApkDownload: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(200.dp)
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_cooking),
      contentDescription = "Beginner Cooking Banner",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize()
    )

    // Gradient Overlay for contrast
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Black.copy(alpha = 0.2f),
              Color.Black.copy(alpha = 0.75f)
            )
          )
        )
    )

    DownloadApkIconButton(
      onClick = onOpenApkDownload,
      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      contentColor = MaterialTheme.colorScheme.primary,
      testTag = "home_download_apk_btn",
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(12.dp)
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.Bottom
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary
      ) {
        Text(
          text = "BEGINNER ZERO-PRESSURE ZONE",
          color = MaterialTheme.colorScheme.onPrimary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Anyone Can Cook Delicious Food",
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.ExtraBold
      )

      Text(
        text = "Simple steps, exact cues, and no fancy chef jargon.",
        color = Color.White.copy(alpha = 0.9f),
        fontSize = 13.sp
      )
    }
  }
}

@Composable
private fun SearchInputSection(
  query: String,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  modifier: Modifier = Modifier
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = { Text("Search ANY recipe: tacos, curry, peanut butter, pasta...", fontSize = 13.sp) },
    leadingIcon = {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = "Search",
        tint = MaterialTheme.colorScheme.primary
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(onClick = { onQueryChange("") }) {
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
      unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    ),
    modifier = modifier
      .fillMaxWidth()
      .testTag("recipe_search_input")
  )
}

@Composable
private fun QuickDishDiscoveryRow(
  activeQuery: String,
  onSelectDish: (String) -> Unit
) {
  val popularSearches = listOf(
    "Tacos",
    "Ramen",
    "Peanut Butter",
    "Curry",
    "Lasagna",
    "Pancakes",
    "Chocolate Cake",
    "Soup"
  )
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(horizontal = 16.dp)
  ) {
    items(popularSearches) { dish ->
      val isSelected = activeQuery.equals(dish, ignoreCase = true)
      FilterChip(
        selected = isSelected,
        onClick = { onSelectDish(if (isSelected) "" else dish) },
        label = { Text(dish, fontSize = 11.sp) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("quick_dish_chip_${dish.lowercase().replace(" ", "_")}")
      )
    }
  }
}

@Composable
private fun HomeDietaryFiltersRow(
  selectedDietary: Set<DietaryPreference>,
  onToggleDietary: (DietaryPreference) -> Unit,
  onClearDietary: () -> Unit
) {
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(horizontal = 16.dp)
  ) {
    if (selectedDietary.isNotEmpty()) {
      item {
        FilterChip(
          selected = false,
          onClick = onClearDietary,
          label = { Text("Clear (${selectedDietary.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.testTag("home_clear_diet_filters")
        )
      }
    }

    items(DietaryPreference.entries) { pref ->
      val isSelected = pref in selectedDietary
      FilterChip(
        selected = isSelected,
        onClick = { onToggleDietary(pref) },
        label = {
          Text(
            text = pref.label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
          )
        },
        leadingIcon = if (isSelected) {
          { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(13.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.secondary,
          selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
          selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("home_diet_chip_${pref.name.lowercase()}")
      )
    }
  }
}

@Composable
private fun CategoryPillsRow(
  selectedCategory: RecipeCategory,
  onCategorySelect: (RecipeCategory) -> Unit
) {
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(horizontal = 16.dp)
  ) {
    items(RecipeCategory.values()) { category ->
      val isSelected = selectedCategory == category
      FilterChip(
        selected = isSelected,
        onClick = { onCategorySelect(category) },
        label = {
          Text(
            text = category.label,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primary,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.testTag("category_chip_${category.name}")
      )
    }
  }
}

@Composable
private fun QuickBeginnerTipBar(modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = CircleShape,
        color = HerbSecondary,
        modifier = Modifier.size(32.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.SoupKitchen,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
        }
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = "Rule #1 for Beginners:",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
          text = "Chop all ingredients before turning the stove on!",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSecondaryContainer
        )
      }
    }
  }
}

@Composable
fun BeginnerRecipeCard(
  recipe: Recipe,
  isFavorite: Boolean,
  isMastered: Boolean,
  onFavoriteToggle: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  activeDietaryFilters: Set<DietaryPreference> = emptySet()
) {
  val dietaryBadges = remember(recipe.id, activeDietaryFilters) {
    DietaryClassifier.matchingPreferences(recipe)
      .sortedByDescending { it in activeDietaryFilters }
      .take(2)
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("recipe_card_${recipe.id}")
  ) {
    Column {
      // Image with badges
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(160.dp)
      ) {
        RecipeImage(
          imageUrl = recipe.imageUrl,
          fallbackRes = recipe.imageRes,
          contentDescription = recipe.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        // Top Badges
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            DifficultyBadge(difficulty = recipe.difficulty)
            dietaryBadges.forEach { diet ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
              ) {
                Text(
                  text = diet.shortBadge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
              }
            }
            if (!recipe.sourceLabel.isNullOrBlank()) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.65f)
              ) {
                Text(
                  text = recipe.sourceLabel,
                  color = Color.White,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
              }
            }
          }

          Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.5f),
            modifier = Modifier.size(36.dp)
          ) {
            IconButton(
              onClick = onFavoriteToggle,
              modifier = Modifier.testTag("favorite_btn_${recipe.id}")
            ) {
              Icon(
                imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "Save recipe",
                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color.White
              )
            }
          }
        }

        if (isMastered) {
          Surface(
            shape = RoundedCornerShape(topStart = 8.dp),
            color = HerbSecondary,
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(end = 8.dp, bottom = 8.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Mastered!",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }
        }
      }

      // Content info
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = recipe.title,
          fontSize = 17.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = recipe.tagline,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Metrics Chips
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          MetricChip(
            icon = {
              Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = PaprikaPrimary
              )
            },
            label = "${recipe.totalTimeMinutes} mins"
          )

          MetricChip(
            icon = {
              Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.secondary
              )
            },
            label = "${recipe.ingredients.size} items"
          )

          MetricChip(
            icon = {
              Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.tertiary
              )
            },
            label = "${recipe.steps.size} steps"
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyRecipeState(onReset: () -> Unit) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    modifier = Modifier
      .fillMaxWidth()
      .padding(32.dp)
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = Icons.Default.SoupKitchen,
        contentDescription = null,
        modifier = Modifier.size(48.dp),
        tint = MaterialTheme.colorScheme.primary
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "No beginner recipes match your search",
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Try searching for pasta, eggs, rice, or reset filters.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(16.dp))
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable(onClick = onReset)
      ) {
        Text(
          text = "Reset All Filters",
          color = MaterialTheme.colorScheme.onPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
      }
    }
  }
}
