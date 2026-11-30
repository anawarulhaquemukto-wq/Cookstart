package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.RecipeImage
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.theme.WarningOrange
import com.example.ui.viewmodel.RecipeViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryMatcherScreen(
  viewModel: RecipeViewModel,
  onRecipeSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val selectedPantry by viewModel.selectedPantryItems.collectAsStateWithLifecycle()
  val allStaples = viewModel.repositoryRef.pantryStaples
  val matches = viewModel.repositoryRef.matchRecipesByPantry(selectedPantry)

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("pantry_matcher_screen"),
    contentPadding = PaddingValues(bottom = 80.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    item {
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
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Kitchen,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "What's in Your Fridge?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Select what you have at home to see instant beginner recipes.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }

    // Quick Actions
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = {
            listOf("Eggs", "Butter", "Bread", "Cheese", "Garlic", "Pasta").forEach {
              if (!selectedPantry.contains(it)) viewModel.togglePantryItem(it)
            }
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).testTag("select_staples_btn")
        ) {
          Text("Quick Staples", fontSize = 12.sp)
        }

        if (selectedPantry.isNotEmpty()) {
          OutlinedButton(
            onClick = { viewModel.clearPantrySelection() },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("clear_pantry_btn")
          ) {
            Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Clear", fontSize = 12.sp)
          }
        }
      }
    }

    // Pantry Ingredient Chips
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Tap ingredients currently in your kitchen:",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(12.dp))

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            allStaples.forEach { staple ->
              val isSelected = selectedPantry.contains(staple)
              FilterChip(
                selected = isSelected,
                onClick = { viewModel.togglePantryItem(staple) },
                label = { Text(staple, fontSize = 12.sp) },
                leadingIcon = if (isSelected) {
                  { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("pantry_chip_$staple")
              )
            }
          }
        }
      }
    }

    // Matched Recipes Section
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (selectedPantry.isEmpty()) "What You Can Cook" else "Matched Recipes (${matches.size})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
    }

    if (selectedPantry.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.Kitchen,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Select 1 or more ingredients above",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
            Text(
              text = "We will match them with beginner recipes you can make right away.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    } else {
      items(matches) { (recipe, matchPct) ->
        PantryMatchRecipeCard(
          recipe = recipe,
          matchPercentage = matchPct,
          selectedPantry = selectedPantry,
          onClick = { onRecipeSelected(recipe.id) },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }
    }
  }
}

@Composable
private fun PantryMatchRecipeCard(
  recipe: Recipe,
  matchPercentage: Double,
  selectedPantry: Set<String>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isFullMatch = matchPercentage >= 95.0
  val isHighMatch = matchPercentage >= 50.0

  val (badgeBg, badgeText, badgeLabel) = when {
    isFullMatch -> Triple(HerbSecondary, Color.White, "100% Match - Ready to Cook!")
    isHighMatch -> Triple(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, "${matchPercentage.toInt()}% Match")
    else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "${matchPercentage.toInt()}% Match")
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("pantry_matched_recipe_${recipe.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      RecipeImage(
        imageUrl = recipe.imageUrl,
        fallbackRes = recipe.imageRes,
        contentDescription = recipe.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(80.dp)
          .clip(RoundedCornerShape(12.dp))
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = badgeBg
        ) {
          Text(
            text = badgeLabel,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = badgeText,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = recipe.title,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = "⏱️ ${recipe.totalTimeMinutes}m • ${recipe.difficulty.label}",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
