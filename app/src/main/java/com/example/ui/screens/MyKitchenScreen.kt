package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import android.content.Intent
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.GroceryItem
import com.example.data.model.Recipe
import com.example.data.model.ShoppingAisleClassifier
import com.example.ui.components.ApkDownloadBottomSheet
import com.example.ui.components.DownloadApkIconButton
import com.example.ui.components.RecipeImage
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.viewmodel.RecipeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyKitchenScreen(
  viewModel: RecipeViewModel,
  onRecipeSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val userStates by viewModel.userRecipeStates.collectAsStateWithLifecycle()
  val groceryItems by viewModel.groceryList.collectAsStateWithLifecycle()
  val selectedTab by viewModel.myKitchenTabIndex.collectAsStateWithLifecycle()
  val allRecipes = viewModel.repositoryRef.allRecipes

  val remainingCount = groceryItems.count { !it.isChecked }
  val tabs = listOf("Mastered & Saved", "Shopping List ($remainingCount)")

  val masteredRecipes = allRecipes.filter { userStates[it.id]?.isMastered == true }
  val favoriteRecipes = allRecipes.filter { userStates[it.id]?.isFavorite == true }
  val totalCookCount = userStates.values.sumOf { it.cookCount }
  var showApkDownloadSheet by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .testTag("my_kitchen_screen")
  ) {
    // Header & Stats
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
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "My Beginner Kitchen Hub",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Track your culinary skills, milestones, and shopping items.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          DownloadApkIconButton(
            onClick = { showApkDownloadSheet = true },
            testTag = "my_kitchen_download_apk_btn"
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Stats Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceAround
        ) {
          KitchenStatItem(
            count = "${masteredRecipes.size}",
            label = "Mastered",
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = HerbSecondary, modifier = Modifier.size(16.dp)) }
          )
          KitchenStatItem(
            count = "$totalCookCount",
            label = "Cook Sessions",
            icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)) }
          )
          KitchenStatItem(
            count = "${favoriteRecipes.size}",
            label = "Saved Recipes",
            icon = { Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp)) }
          )
        }
      }
    }

    // Tabs
    PrimaryTabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { viewModel.setMyKitchenTab(index) },
          text = {
            Text(
              text = title,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
              fontSize = 14.sp
            )
          },
          modifier = Modifier.testTag("my_kitchen_tab_$index")
        )
      }
    }

    // Tab content
    when (selectedTab) {
      0 -> SavedAndMasteredTab(
        mastered = masteredRecipes,
        favorites = favoriteRecipes,
        userStates = userStates,
        onRecipeSelected = onRecipeSelected
      )
      1 -> GroceryListTab(
        items = groceryItems,
        onToggleCheck = { viewModel.toggleGroceryItemChecked(it) },
        onDelete = { viewModel.deleteGroceryItem(it) },
        onClearChecked = { viewModel.clearCheckedGroceryItems() },
        onClearAll = { viewModel.clearAllGroceryItems() },
        onAddItem = { name, amount -> viewModel.addCustomGroceryItem(name, amount) }
      )
    }
  }

  if (showApkDownloadSheet) {
    ApkDownloadBottomSheet(onDismiss = { showApkDownloadSheet = false })
  }
}

@Composable
private fun KitchenStatItem(
  count: String,
  label: String,
  icon: @Composable () -> Unit
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      icon()
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = count,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
    Text(
      text = label,
      fontSize = 11.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun SavedAndMasteredTab(
  mastered: List<Recipe>,
  favorites: List<Recipe>,
  userStates: Map<String, com.example.data.local.UserRecipeState>,
  onRecipeSelected: (String) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Mastered Recipes Section
    item {
      Text(
        text = "🏆 Mastered Dishes (${mastered.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }

    if (mastered.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "No dishes mastered yet. Complete a guided cooking session to earn your first mastery badge!",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
          )
        }
      }
    } else {
      items(mastered) { recipe ->
        val state = userStates[recipe.id]
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onRecipeSelected(recipe.id) }
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RecipeImage(
                imageUrl = recipe.imageUrl,
                fallbackRes = recipe.imageRes,
                contentDescription = recipe.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(60.dp)
                  .clip(RoundedCornerShape(10.dp))
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = recipe.title,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                if (state?.rating != null && state.rating > 0) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..state.rating) {
                      Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                      )
                    }
                  }
                }
                Text(
                  text = "Cooked ${state?.cookCount ?: 1} time(s)",
                  fontSize = 12.sp,
                  color = HerbSecondary,
                  fontWeight = FontWeight.Medium
                )
              }
            }

            if (!state?.personalNotes.isNullOrBlank()) {
              Spacer(modifier = Modifier.height(8.dp))
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = "📝 Notes: ${state?.personalNotes}",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(8.dp)
                )
              }
            }
          }
        }
      }
    }

    // Bookmarked Recipes Section
    item {
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "🔖 Saved Favorites (${favorites.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }

    if (favorites.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "Tap the bookmark icon on any recipe card to save it for your next cooking session.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
          )
        }
      }
    } else {
      items(favorites) { recipe ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onRecipeSelected(recipe.id) }
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            RecipeImage(
              imageUrl = recipe.imageUrl,
              fallbackRes = recipe.imageRes,
              contentDescription = recipe.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = recipe.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
              Text(
                text = "⏱️ ${recipe.totalTimeMinutes}m • ${recipe.difficulty.label}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }
  }
}

private enum class ShoppingGroupingMode(val label: String) {
  BY_AISLE("By Aisle"),
  BY_RECIPE("By Recipe"),
  ALL_ITEMS("All Items")
}

@Composable
private fun GroceryListTab(
  items: List<GroceryItem>,
  onToggleCheck: (GroceryItem) -> Unit,
  onDelete: (Long) -> Unit,
  onClearChecked: () -> Unit,
  onClearAll: () -> Unit,
  onAddItem: (String, String) -> Unit
) {
  val context = LocalContext.current
  var newItemName by remember { mutableStateOf("") }
  var newItemAmount by remember { mutableStateOf("") }
  var groupingMode by remember { mutableStateOf(ShoppingGroupingMode.BY_AISLE) }
  var showAddItemCard by remember(items.isEmpty()) { mutableStateOf(items.isEmpty()) }
  var showCheckedSection by remember { mutableStateOf(true) }

  val activeItems = items.filter { !it.isChecked }
  val checkedItems = items.filter { it.isChecked }
  val progress = if (items.isNotEmpty()) checkedItems.size.toFloat() / items.size.toFloat() else 0f

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // In-Store Shopping Progress & Controls
    if (items.isNotEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = if (activeItems.isEmpty()) "All Items Checked Off!" else "In-Store Shopping Mode",
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 15.sp,
                  color = if (activeItems.isEmpty()) HerbSecondary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${checkedItems.size} of ${items.size} items in cart • ${activeItems.size} left",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                  onClick = {
                    val text = ShoppingAisleClassifier.formatStructuredChecklist(items)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                      type = "text/plain"
                      putExtra(Intent.EXTRA_SUBJECT, "CookStart Shopping List")
                      putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Shopping List"))
                  },
                  modifier = Modifier.testTag("share_full_grocery_list_btn")
                ) {
                  Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share Shopping List",
                    tint = MaterialTheme.colorScheme.primary
                  )
                }

                IconButton(
                  onClick = { showAddItemCard = !showAddItemCard },
                  modifier = Modifier.testTag("toggle_add_grocery_btn")
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Custom Item",
                    tint = MaterialTheme.colorScheme.primary
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
              progress = { progress },
              color = if (activeItems.isEmpty()) HerbSecondary else MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(ShoppingGroupingMode.values()) { mode ->
                FilterChip(
                  selected = groupingMode == mode,
                  onClick = { groupingMode = mode },
                  label = { Text(mode.label, fontSize = 11.sp) },
                  modifier = Modifier.testTag("shopping_group_${mode.name}")
                )
              }
            }
          }
        }
      }
    }

    // Add Custom Item Input Card
    if (showAddItemCard) {
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = "Add Shopping Item",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedTextField(
                value = newItemName,
                onValueChange = { newItemName = it },
                placeholder = { Text("Item (e.g. Eggs)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("grocery_item_name_input"),
                shape = RoundedCornerShape(10.dp)
              )
              OutlinedTextField(
                value = newItemAmount,
                onValueChange = { newItemAmount = it },
                placeholder = { Text("Qty (e.g. 1 dozen)") },
                singleLine = true,
                modifier = Modifier.width(115.dp).testTag("grocery_item_qty_input"),
                shape = RoundedCornerShape(10.dp)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
              onClick = {
                if (newItemName.isNotBlank()) {
                  onAddItem(newItemName, newItemAmount)
                  newItemName = ""
                  newItemAmount = ""
                }
              },
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_grocery_item_btn")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Add to List")
            }
          }
        }
      }
    }

    if (items.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.ShoppingCart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Your Shopping List is Empty",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
            Text(
              text = "Export ingredients from any recipe with 1 tap, organized by supermarket aisle for quick in-store shopping.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    } else {
      // Unchecked / Active Items
      when (groupingMode) {
        ShoppingGroupingMode.BY_AISLE -> {
          val grouped = ShoppingAisleClassifier.groupByAisle(activeItems)
          grouped.forEach { (aisle, aisleItems) ->
            item(key = "header_aisle_${aisle.name}") {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = aisle.displayName.uppercase(),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.primary
                )
                Text(
                  text = "${aisleItems.size} item${if (aisleItems.size == 1) "" else "s"}",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
            items(aisleItems, key = { it.id }) { item ->
              ShoppingChecklistItemRow(
                item = item,
                onToggleCheck = { onToggleCheck(item) },
                onDelete = { onDelete(item.id) }
              )
            }
          }
        }
        ShoppingGroupingMode.BY_RECIPE -> {
          val grouped = activeItems.groupBy { it.category.ifBlank { "Custom Items" } }
          grouped.forEach { (groupName, groupItems) ->
            item(key = "header_recipe_$groupName") {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = groupName.uppercase(),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Text(
                  text = "${groupItems.size}",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
            items(groupItems, key = { it.id }) { item ->
              ShoppingChecklistItemRow(
                item = item,
                onToggleCheck = { onToggleCheck(item) },
                onDelete = { onDelete(item.id) }
              )
            }
          }
        }
        ShoppingGroupingMode.ALL_ITEMS -> {
          items(activeItems, key = { it.id }) { item ->
            ShoppingChecklistItemRow(
              item = item,
              onToggleCheck = { onToggleCheck(item) },
              onDelete = { onDelete(item.id) }
            )
          }
        }
      }

      // Checked Off / In-Cart Section
      if (checkedItems.isNotEmpty()) {
        item(key = "in_cart_header") {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showCheckedSection = !showCheckedSection }
              .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (showCheckedSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = HerbSecondary,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "IN CART (${checkedItems.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HerbSecondary
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              TextButton(
                onClick = onClearChecked,
                modifier = Modifier.testTag("clear_checked_grocery_btn")
              ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear Checked", fontSize = 12.sp)
              }
            }
          }
        }

        if (showCheckedSection) {
          items(checkedItems, key = { "checked_${it.id}" }) { item ->
            ShoppingChecklistItemRow(
              item = item,
              onToggleCheck = { onToggleCheck(item) },
              onDelete = { onDelete(item.id) }
            )
          }
        }
      }

      item(key = "clear_all_footer") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
          horizontalArrangement = Arrangement.Center
        ) {
          OutlinedButton(
            onClick = onClearAll,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("clear_all_grocery_btn")
          ) {
            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Clear Entire Shopping List", fontSize = 12.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun ShoppingChecklistItemRow(
  item: GroceryItem,
  onToggleCheck: () -> Unit,
  onDelete: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (item.isChecked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
    tonalElevation = if (item.isChecked) 0.dp else 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onToggleCheck)
      .testTag("shopping_item_row_${item.id}")
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Checkbox(
        checked = item.isChecked,
        onCheckedChange = { onToggleCheck() },
        colors = CheckboxDefaults.colors(checkedColor = HerbSecondary),
        modifier = Modifier.testTag("shopping_item_checkbox_${item.id}")
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.name,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
          color = if (item.isChecked) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          if (item.amount.isNotBlank()) {
            Text(
              text = item.amount,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
              color = if (item.isChecked) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
            )
          }
          if (item.category.isNotBlank() && item.category != "General" && item.category != "Custom") {
            Text(
              text = "• ${item.category}",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.size(40.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Delete,
          contentDescription = "Delete",
          tint = MaterialTheme.colorScheme.outline,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

