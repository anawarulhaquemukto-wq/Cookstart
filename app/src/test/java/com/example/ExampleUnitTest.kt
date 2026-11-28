package com.example

import com.example.data.local.GroceryItem
import com.example.data.local.RecipeDao
import com.example.data.local.UserRecipeState
import com.example.data.repository.CuratedGeminiRecipeService
import com.example.data.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeRecipeDao : RecipeDao {
  override fun getAllUserRecipeStates(): Flow<List<UserRecipeState>> = flowOf(emptyList())
  override fun getUserRecipeState(recipeId: String): Flow<UserRecipeState?> = flowOf(null)
  override suspend fun getUserRecipeStateSync(recipeId: String): UserRecipeState? = null
  override suspend fun insertOrUpdateUserRecipeState(state: UserRecipeState) {}
  override suspend fun updateFavorite(recipeId: String, isFavorite: Boolean) {}
  override suspend fun markMastered(recipeId: String, isMastered: Boolean, timestamp: Long) {}
  override suspend fun updateNotesAndRating(recipeId: String, notes: String, rating: Int) {}
  override fun getAllGroceryItems(): Flow<List<GroceryItem>> = flowOf(emptyList())
  override suspend fun insertGroceryItem(item: GroceryItem): Long = 1L
  override suspend fun insertGroceryItems(items: List<GroceryItem>) {}
  override suspend fun updateGroceryItem(item: GroceryItem) {}
  override suspend fun deleteGroceryItem(id: Long) {}
  override suspend fun clearCheckedGroceryItems() {}
  override suspend fun clearAllGroceryItems() {}
}

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testGeminiRecipeServicePantryMatching() = runBlocking {
    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository)

    val pantry = setOf("Eggs", "Butter", "Cheese")
    val result = service.suggestRecipes(query = "", currentPantry = pantry)

    assertTrue(result.isSuccess)
    val suggestions = result.getOrNull()
    assertNotNull(suggestions)
    assertTrue("Should return suggestions", suggestions!!.isNotEmpty())

    // First suggestion should have high pantry match percentage
    val topSuggestion = suggestions.first()
    assertTrue("Should have matched pantry items", topSuggestion.matchedPantryItems.isNotEmpty())
  }

  @Test
  fun testGeminiRecipeServiceCustomQuery() = runBlocking {
    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository)

    val result = service.suggestRecipes(query = "pasta, garlic", currentPantry = setOf("Pasta", "Garlic", "Butter"))
    assertTrue(result.isSuccess)
    val suggestions = result.getOrNull()!!
    assertTrue(suggestions.isNotEmpty())

    val top = suggestions.first()
    assertTrue("Top recipe should mention pasta or garlic",
      top.title.contains("Pasta", ignoreCase = true) || top.title.contains("Garlic", ignoreCase = true))

    // Verify converted recipe can be retrieved from repository
    val recipe = top.toRecipe()
    repository.addDynamicRecipe(recipe)
    val retrieved = repository.getRecipeById(top.id)
    assertNotNull("Dynamic recipe should be retrievable from repository", retrieved)
    assertEquals(top.title, retrieved?.title)
  }

  @Test
  fun testIngredientScalingCalculations() {
    val ingredient = com.example.data.model.RecipeIngredient(
      name = "Spaghetti",
      baseAmount = 200.0,
      unit = "g"
    )

    // Base (1x)
    assertEquals("200", ingredient.formatAmount(1.0))
    // Doubled (2x)
    assertEquals("400", ingredient.formatAmount(2.0))
    // Halved (0.5x)
    assertEquals("100", ingredient.formatAmount(0.5))

    // Fractional ingredients
    val cupIngredient = com.example.data.model.RecipeIngredient(
      name = "Pasta Water",
      baseAmount = 0.25,
      unit = "cup"
    )
    // 0.25 * 1.0 = 1/4
    assertEquals("1/4", cupIngredient.formatAmount(1.0))
    // 0.25 * 2.0 = 1/2
    assertEquals("1/2", cupIngredient.formatAmount(2.0))
    // 0.25 * 3.0 = 3/4
    assertEquals("3/4", cupIngredient.formatAmount(3.0))
    // 0.25 * 4.0 = 1
    assertEquals("1", cupIngredient.formatAmount(4.0))
  }
}

