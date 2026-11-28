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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Recipe
import com.example.data.model.RecipeIngredient
import com.example.ui.components.DifficultyBadge
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.viewmodel.RecipeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
  recipeId: String,
  viewModel: RecipeViewModel,
  onNavigateBack: () -> Unit,
  onStartCooking: (String, Double) -> Unit,
  modifier: Modifier = Modifier
) {
  val recipe = viewModel.repositoryRef.getRecipeById(recipeId)
  val userStates by viewModel.userRecipeStates.collectAsStateWithLifecycle()
  val isFavorite = userStates[recipeId]?.isFavorite == true
  val isMastered = userStates[recipeId]?.isMastered == true

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  if (recipe == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Recipe not found")
    }
    return
  }

  var currentServings by remember(recipe.baseServings) { mutableIntStateOf(recipe.baseServings) }
  val servingsMultiplier = currentServings.toDouble() / recipe.baseServings.toDouble()
  val checkedIngredients = remember { mutableStateMapOf<Int, Boolean>() }
  var showFlavorFixers by remember { mutableStateOf(false) }

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text(recipe.title, maxLines = 1) },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("recipe_back_btn")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = {
              viewModel.addRecipeToGroceryList(recipe, servingsMultiplier)
              scope.launch {
                snackbarHostState.showSnackbar("Added ${recipe.ingredients.size} ingredients to Grocery List!")
              }
            },
            modifier = Modifier.testTag("add_to_grocery_btn")
          ) {
            Icon(Icons.Default.AddShoppingCart, contentDescription = "Add to Grocery")
          }

          IconButton(
            onClick = { viewModel.toggleFavorite(recipe.id) },
            modifier = Modifier.testTag("detail_favorite_btn")
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "Favorite",
              tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Button(
            onClick = { onStartCooking(recipe.id, servingsMultiplier) },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("start_cooking_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Start Guided Cooking ($currentServings ${if (currentServings == 1) "serving" else "servings"})",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Hero Image & Overview
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
        ) {
          Image(
            painter = painterResource(id = recipe.imageRes),
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )

          if (isMastered) {
            Surface(
              shape = RoundedCornerShape(bottomStart = 12.dp),
              color = HerbSecondary,
              modifier = Modifier.align(Alignment.TopEnd)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Recipe Mastered!",
                  color = Color.White,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      // Title & Tagline & Metrics
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            DifficultyBadge(difficulty = recipe.difficulty)

            if (recipe.isAiGenerated) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Gemini AI Recipe",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = recipe.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = recipe.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Quick Time & Effort Stats
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            StatItem(label = "Prep Time", value = "${recipe.prepTimeMinutes}m")
            StatItem(label = "Cook Time", value = "${recipe.cookTimeMinutes}m")
            StatItem(label = "Total Time", value = "${recipe.totalTimeMinutes}m")
            StatItem(label = "Skill Level", value = recipe.difficulty.label)
          }
        }
      }

      // Necessary Kitchen Equipment
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Kitchen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Kitchen Equipment You'll Need",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              recipe.equipment.forEach { item ->
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.surface
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = item,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Dedicated Serving Scaler Tool Card
      item {
        ServingScalerToolCard(
          baseServings = recipe.baseServings,
          currentServings = currentServings,
          servingsMultiplier = servingsMultiplier,
          onServingsChanged = { newServings ->
            currentServings = newServings
          },
          onReset = {
            currentServings = recipe.baseServings
          },
          onSyncToGrocery = {
            viewModel.addRecipeToGroceryList(recipe, servingsMultiplier)
            scope.launch {
              snackbarHostState.showSnackbar("Synced ${recipe.ingredients.size} scaled ingredients ($currentServings servings) to Grocery List!")
            }
          },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }

      // Ingredients List Header
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Ingredients for $currentServings ${if (currentServings == 1) "Serving" else "Servings"}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            val checkedCount = checkedIngredients.values.count { it }
            if (checkedCount > 0) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = HerbSecondary.copy(alpha = 0.15f)
              ) {
                Text(
                  text = "$checkedCount of ${recipe.ingredients.size} Ready",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = HerbSecondary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "Quantities are dynamically adjusted for $currentServings ${if (currentServings == 1) "serving" else "servings"}. Tap to check off:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Ingredients List
      itemsIndexed(recipe.ingredients) { index, ingredient ->
        val isChecked = checkedIngredients[index] == true
        IngredientCheckableRow(
          ingredient = ingredient,
          servingsMultiplier = servingsMultiplier,
          isChecked = isChecked,
          onCheckedChange = { checkedIngredients[index] = it },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }

      // Rookie Mistakes to Avoid
      if (recipe.mistakesToAvoid.isNotEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Warning,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Common Rookie Mistakes to Avoid",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = MaterialTheme.colorScheme.onErrorContainer
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              recipe.mistakesToAvoid.forEach { mistake ->
                Row(
                  modifier = Modifier.padding(vertical = 3.dp),
                  verticalAlignment = Alignment.Top
                ) {
                  Text(
                    text = "• ",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                  )
                  Text(
                    text = mistake,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    lineHeight = 18.sp
                  )
                }
              }
            }
          }
        }
      }

      // Why This Works (Food Science in Plain English)
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Why This Recipe Works",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = recipe.whyThisWorks,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
              )
            }
          }
        }
      }

      // Flavor Rescue Expander
      if (recipe.flavorFixers.isNotEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clickable { showFlavorFixers = !showFlavorFixers }
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.SoupKitchen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Flavor Emergency Rescues",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                  )
                }
                Icon(
                  imageVector = if (showFlavorFixers) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                  contentDescription = null
                )
              }

              AnimatedVisibility(visible = showFlavorFixers) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                  recipe.flavorFixers.forEach { fix ->
                    Text(
                      text = "👉 $fix",
                      fontSize = 13.sp,
                      lineHeight = 18.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(vertical = 4.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatItem(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )
    Text(
      text = label,
      fontSize = 11.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun ServingScalerToolCard(
  baseServings: Int,
  currentServings: Int,
  servingsMultiplier: Double,
  onServingsChanged: (Int) -> Unit,
  onReset: () -> Unit,
  onSyncToGrocery: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isScaled = servingsMultiplier != 1.0

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("serving_scaler_tool_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(36.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Recipe Serving Scaler Tool",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Automatically scales every measurement",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        if (isScaled) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .clickable(onClick = onReset)
              .testTag("scaler_reset_btn")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.RestartAlt,
                contentDescription = "Reset",
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Reset ($baseServings)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        } else {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
          ) {
            Text(
              text = "Original: $baseServings",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Main Stepper & Servings Count
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Decrease button
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 1.dp,
          modifier = Modifier.size(48.dp)
        ) {
          IconButton(
            onClick = {
              if (currentServings > 1) {
                onServingsChanged(currentServings - 1)
              }
            },
            enabled = currentServings > 1,
            modifier = Modifier.testTag("scale_servings_decrease")
          ) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease Servings")
          }
        }

        // Serving Count & Multiplier
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "$currentServings",
              fontSize = 32.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (currentServings == 1) "SERVING" else "SERVINGS",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          val multiplierLabel = when {
            servingsMultiplier == 1.0 -> "1x Original"
            servingsMultiplier == 0.5 -> "0.5x (Half Portion)"
            servingsMultiplier == 2.0 -> "2.0x (Double Portion)"
            servingsMultiplier == 3.0 -> "3.0x (Triple Portion)"
            else -> String.format("%.2fx Scaled", servingsMultiplier)
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isScaled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
          ) {
            Text(
              text = multiplierLabel,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isScaled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
        }

        // Increase button
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 1.dp,
          modifier = Modifier.size(48.dp)
        ) {
          IconButton(
            onClick = {
              if (currentServings < 16) {
                onServingsChanged(currentServings + 1)
              }
            },
            enabled = currentServings < 16,
            modifier = Modifier.testTag("scale_servings_increase")
          ) {
            Icon(Icons.Default.Add, contentDescription = "Increase Servings")
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Servings Slider
      Slider(
        value = currentServings.toFloat(),
        onValueChange = { onServingsChanged(it.toInt().coerceIn(1, 12)) },
        valueRange = 1f..12f,
        steps = 10,
        colors = SliderDefaults.colors(
          thumbColor = MaterialTheme.colorScheme.primary,
          activeTrackColor = MaterialTheme.colorScheme.primary,
          inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp)
          .testTag("servings_slider")
      )

      // Quick Portions Preset Chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val presets = listOf(
          1 to "Solo (1)",
          baseServings to "Duo ($baseServings)",
          (baseServings * 2).coerceAtLeast(4) to "Family (${(baseServings * 2).coerceAtLeast(4)})",
          (baseServings * 3).coerceAtLeast(6) to "Party (${(baseServings * 3).coerceAtLeast(6)})"
        ).distinctBy { it.first }

        presets.forEach { (count, label) ->
          val isSelected = currentServings == count
          FilterChip(
            selected = isSelected,
            onClick = { onServingsChanged(count) },
            label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("scaler_preset_chip_$count")
          )
        }
      }

      // Beginner Cooking Tips based on scale
      Spacer(modifier = Modifier.height(10.dp))
      val tipText = when {
        servingsMultiplier >= 1.8 -> "💡 Skillet Tip: With $currentServings servings, use a 12-inch wide pan or sear in two batches so food browns nicely rather than steaming."
        servingsMultiplier <= 0.6 -> "💡 Skillet Tip: With half portions, pan sauces reduce twice as fast. Keep the flame lower and watch the timer closely!"
        else -> "💡 Balanced: Quantities updated automatically. Cooking times and visual cues remain identical."
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = tipText,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer
          )
        }
      }

      // Action: Sync to Grocery List with this scale
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedButton(
        onClick = onSyncToGrocery,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("sync_scaled_to_grocery_btn")
      ) {
        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Save $currentServings-Serving Quantities to Grocery List",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}

@Composable
private fun IngredientCheckableRow(
  ingredient: RecipeIngredient,
  servingsMultiplier: Double,
  isChecked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  val scaledAmount = ingredient.formatAmount(servingsMultiplier)
  val baseAmount = ingredient.formatAmount(1.0)
  val isScaled = servingsMultiplier != 1.0

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (isChecked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
    tonalElevation = if (isChecked) 0.dp else 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!isChecked) }
      .testTag("ingredient_row_${ingredient.name.replace(" ", "_")}")
  ) {
    Row(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Checkbox(
        checked = isChecked,
        onCheckedChange = onCheckedChange,
        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.testTag("ingredient_check_${ingredient.name.replace(" ", "_")}")
      )

      Spacer(modifier = Modifier.width(4.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Text(
              text = if (scaledAmount.isNotBlank()) "$scaledAmount ${ingredient.unit}" else ingredient.unit,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = if (isChecked) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = ingredient.name,
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = if (isChecked) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
            )
          }

          if (isScaled && baseAmount.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
              Text(
                text = "base: $baseAmount ${ingredient.unit}".trim(),
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        if (ingredient.notes.isNotBlank()) {
          Text(
            text = ingredient.notes,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        if (ingredient.beginnerTip != null) {
          Text(
            text = "💡 Tip: ${ingredient.beginnerTip}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }
  }
}
