package com.example.data.repository

import com.example.data.local.GroceryItem
import com.example.data.local.RecipeDao
import com.example.data.local.UserRecipeState
import com.example.data.model.DietaryClassifier
import com.example.data.model.DietaryPreference
import com.example.data.model.KitchenGlossaryTerm
import com.example.data.model.KnifeCutGuide
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.model.RecipeIngredient
import com.example.data.sample.RecipeSampleData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.CopyOnWriteArrayList

class RecipeRepository(private val recipeDao: RecipeDao) {

  private val _aiRecipes = CopyOnWriteArrayList<Recipe>()

  val allRecipes: List<Recipe>
    get() = RecipeSampleData.recipes + _aiRecipes

  fun addDynamicRecipe(recipe: Recipe) {
    if (_aiRecipes.none { it.id == recipe.id } && RecipeSampleData.recipes.none { it.id == recipe.id }) {
      _aiRecipes.add(recipe)
    }
  }

  val pantryStaples: List<String> = RecipeSampleData.commonPantryIngredients
  val glossary: List<KitchenGlossaryTerm> = RecipeSampleData.glossaryTerms
  val knifeCutGuides: List<KnifeCutGuide> = RecipeSampleData.knifeCutGuides
  val heatGuide = RecipeSampleData.heatGuide
  val flavorFixers = RecipeSampleData.flavorFixers

  fun getRecipeById(id: String): Recipe? {
    return allRecipes.find { it.id == id }
  }

  fun getRecipesByCategory(category: RecipeCategory): List<Recipe> {
    return if (category == RecipeCategory.ALL) {
      allRecipes
    } else {
      allRecipes.filter { it.category == category }
    }
  }

  fun searchRecipes(
    query: String,
    category: RecipeCategory = RecipeCategory.ALL,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): List<Recipe> {
    val base = getRecipesByCategory(category).filter {
      DietaryClassifier.matchesAll(it, dietaryFilters)
    }
    if (query.isBlank()) return base
    val cleanQuery = query.trim().lowercase()
    return base.filter { recipe ->
      recipe.title.lowercase().contains(cleanQuery) ||
          recipe.tagline.lowercase().contains(cleanQuery) ||
          recipe.ingredients.any { it.name.lowercase().contains(cleanQuery) } ||
          recipe.keyPantryItems.any { it.lowercase().contains(cleanQuery) }
    }
  }

  fun matchRecipesByPantry(selectedPantryItems: Set<String>): List<Pair<Recipe, Double>> {
    if (selectedPantryItems.isEmpty()) return emptyList()
    val normalizedSelected = selectedPantryItems.map { it.lowercase() }.toSet()

    return allRecipes.map { recipe ->
      val totalRequired = recipe.keyPantryItems.size.coerceAtLeast(1)
      val matchedCount = recipe.keyPantryItems.count { item ->
        normalizedSelected.contains(item.lowercase())
      }
      val matchPercentage = (matchedCount.toDouble() / totalRequired.toDouble()) * 100.0
      recipe to matchPercentage
    }.sortedByDescending { it.second }
  }

  // Room DB User State
  val userRecipeStates: Flow<Map<String, UserRecipeState>> =
    recipeDao.getAllUserRecipeStates().map { list ->
      list.associateBy { it.recipeId }
    }

  fun getUserRecipeState(recipeId: String): Flow<UserRecipeState?> =
    recipeDao.getUserRecipeState(recipeId)

  suspend fun toggleFavorite(recipeId: String, currentFavorite: Boolean) {
    val existing = recipeDao.getUserRecipeStateSync(recipeId)
    if (existing == null) {
      recipeDao.insertOrUpdateUserRecipeState(
        UserRecipeState(recipeId = recipeId, isFavorite = !currentFavorite)
      )
    } else {
      recipeDao.updateFavorite(recipeId, !currentFavorite)
    }
  }

  suspend fun markRecipeMastered(recipeId: String, isMastered: Boolean) {
    val existing = recipeDao.getUserRecipeStateSync(recipeId)
    val now = System.currentTimeMillis()
    if (existing == null) {
      recipeDao.insertOrUpdateUserRecipeState(
        UserRecipeState(
          recipeId = recipeId,
          isMastered = isMastered,
          cookCount = if (isMastered) 1 else 0,
          lastCookedTimestamp = now
        )
      )
    } else {
      recipeDao.markMastered(recipeId, isMastered, now)
    }
  }

  suspend fun saveNotesAndRating(recipeId: String, notes: String, rating: Int) {
    val existing = recipeDao.getUserRecipeStateSync(recipeId)
    if (existing == null) {
      recipeDao.insertOrUpdateUserRecipeState(
        UserRecipeState(
          recipeId = recipeId,
          personalNotes = notes,
          rating = rating
        )
      )
    } else {
      recipeDao.updateNotesAndRating(recipeId, notes, rating)
    }
  }

  // Grocery Flow
  val groceryItems: Flow<List<GroceryItem>> = recipeDao.getAllGroceryItems()

  suspend fun addGroceryItem(item: GroceryItem) = recipeDao.insertGroceryItem(item)

  suspend fun addIngredientsToGrocery(recipe: Recipe, multiplier: Double) {
    addSelectedIngredientsToGrocery(recipe, recipe.ingredients, multiplier)
  }

  suspend fun addSelectedIngredientsToGrocery(
    recipe: Recipe,
    selectedIngredients: List<RecipeIngredient>,
    multiplier: Double
  ) {
    if (selectedIngredients.isEmpty()) return
    val items = selectedIngredients.map { ingredient ->
      val formattedAmount = ingredient.formatAmount(multiplier)
      val displayAmount = if (formattedAmount.isNotBlank()) "$formattedAmount ${ingredient.unit}".trim() else ingredient.unit
      GroceryItem(
        recipeId = recipe.id,
        name = ingredient.name,
        amount = displayAmount,
        category = recipe.title
      )
    }
    recipeDao.insertGroceryItems(items)
  }

  suspend fun updateGroceryItem(item: GroceryItem) = recipeDao.updateGroceryItem(item)

  suspend fun deleteGroceryItem(id: Long) = recipeDao.deleteGroceryItem(id)

  suspend fun clearCheckedGroceryItems() = recipeDao.clearCheckedGroceryItems()

  suspend fun clearAllGroceryItems() = recipeDao.clearAllGroceryItems()
}
