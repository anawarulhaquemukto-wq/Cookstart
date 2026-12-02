package com.example

import com.example.data.local.GroceryItem
import com.example.data.local.RecipeDao
import com.example.data.local.UserRecipeState
import com.example.data.remote.MealDbFilterResponse
import com.example.data.remote.MealDbItem
import com.example.data.remote.MealDbRecipeMapper
import com.example.data.remote.MealDbResponse
import com.example.data.remote.TheMealDbApi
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

  @Test
  fun testQuickTipResolutionForSteps() {
    val customStep = com.example.data.model.RecipeStep(
      stepNumber = 1,
      shortTitle = "Blend Peanuts",
      instruction = "Process until smooth.",
      visualCue = "Glossy butter",
      techniqueName = "Emulsifying Nuts",
      quickTip = "Wait through the crumbly stage so natural peanut oils release."
    )
    val (customTitle, customBody) = customStep.resolvedQuickTip()
    assertEquals("Emulsifying Nuts", customTitle)
    assertEquals("Wait through the crumbly stage so natural peanut oils release.", customBody)

    val fallbackStep = com.example.data.model.RecipeStep(
      stepNumber = 2,
      shortTitle = "Whisk Eggs Gently",
      instruction = "Whisk the eggs in a bowl until smooth.",
      visualCue = "Even pale yellow"
    )
    val (fallbackTitle, fallbackBody) = fallbackStep.resolvedQuickTip()
    assertTrue("Fallback technique title should not be blank", fallbackTitle.isNotBlank())
    assertTrue("Fallback tip body should explain whisking", fallbackBody.contains("whisk", ignoreCase = true))
  }

  @Test
  fun testPeanutButterFromScratchRecipeSearch() = runBlocking {
    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository)

    val result = service.suggestRecipes(query = "peanut butter", currentPantry = emptySet())
    assertTrue(result.isSuccess)
    val suggestions = result.getOrNull()!!
    assertTrue(suggestions.isNotEmpty())

    val top = suggestions.first()
    assertEquals("ai_homemade_peanut_butter", top.id)
    assertTrue("Peanut butter recipe should include equipment needed", top.equipment.isNotEmpty())
    assertTrue("Peanut butter recipe should include peanuts", top.ingredients.any { it.name.contains("Peanut", ignoreCase = true) })
    assertTrue("Peanut butter steps should provide Quick Tips", top.steps.all { it.resolvedQuickTip().second.isNotBlank() })
  }

  @Test
  fun testUniversalSynthesisMakesEverything() = runBlocking {
    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository)

    val queries = listOf("almond butter", "chocolate chip cookies", "strawberry smoothie", "tomato soup")
    for (q in queries) {
      val result = service.suggestRecipes(query = q, currentPantry = emptySet())
      assertTrue("Query '$q' should succeed", result.isSuccess)
      val top = result.getOrNull()!!.first()
      assertTrue("'$q' should include equipment", top.equipment.isNotEmpty())
      assertTrue("'$q' should include ingredients", top.ingredients.isNotEmpty())
      assertTrue("'$q' should include steps", top.steps.isNotEmpty())
      assertTrue("'$q' should include Quick Tips", top.steps.all { it.resolvedQuickTip().second.isNotBlank() })
    }
  }

  @Test
  fun testMealDbMeasureParsingAndRecipeMapping() {
    val (mixedAmt, mixedUnit) = MealDbRecipeMapper.parseMeasure("1 1/2 cups")
    assertEquals(1.5, mixedAmt, 0.01)
    assertEquals("cups", mixedUnit)

    val (uniAmt, uniUnit) = MealDbRecipeMapper.parseMeasure("½ tsp")
    assertEquals(0.5, uniAmt, 0.01)
    assertEquals("tsp", uniUnit)

    val (attachedAmt, attachedUnit) = MealDbRecipeMapper.parseMeasure("200g")
    assertEquals(200.0, attachedAmt, 0.01)
    assertEquals("g", attachedUnit)

    val sampleMeal = MealDbItem(
      idMeal = "52772",
      strMeal = "Teriyaki Chicken Casserole",
      strCategory = "Chicken",
      strArea = "Japanese",
      strInstructions = "Preheat oven to 350F. Simmer soy sauce and honey in a saucepan for 5 minutes until thick. Bake chicken for 30 minutes until golden.",
      strMealThumb = "https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg",
      strIngredient1 = "Soy Sauce",
      strMeasure1 = "3/4 cup",
      strIngredient2 = "Chicken Thighs",
      strMeasure2 = "500g"
    )

    val recipe = MealDbRecipeMapper.toRecipe(sampleMeal)
    assertEquals("mealdb_52772", recipe.id)
    assertEquals("Teriyaki Chicken Casserole", recipe.title)
    assertEquals("Japanese • Chicken", recipe.sourceLabel)
    assertEquals("https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg", recipe.imageUrl)
    assertEquals(2, recipe.ingredients.size)
    assertEquals("1 1/2", recipe.ingredients.first().formatAmount(2.0))
    assertTrue("Mapped steps should include extracted timers", recipe.steps.any { it.timerSeconds != null })
    assertTrue("Mapped steps should have Quick Tips", recipe.steps.all { it.resolvedQuickTip().second.isNotBlank() })
  }

  @Test
  fun testOnlineAllRecipeSearchIntegration() = runBlocking {
    val fakeApi = object : TheMealDbApi {
      override suspend fun searchMealsByName(query: String): MealDbResponse {
        return if (query.contains("tikka", ignoreCase = true)) {
          MealDbResponse(
            meals = listOf(
              MealDbItem(
                idMeal = "52795",
                strMeal = "Chicken Handi Tikka",
                strCategory = "Chicken",
                strArea = "Indian",
                strInstructions = "Sauté onions and garlic for 5 minutes. Simmer spiced tomato sauce for 15 minutes.",
                strMealThumb = "https://www.themealdb.com/images/media/meals/wyxwsp1486979827.jpg",
                strIngredient1 = "Chicken",
                strMeasure1 = "500g",
                strIngredient2 = "Garlic",
                strMeasure2 = "3 cloves"
              )
            )
          )
        } else {
          MealDbResponse(meals = emptyList())
        }
      }

      override suspend fun filterMealsByIngredient(ingredient: String) = MealDbFilterResponse(emptyList())
      override suspend fun filterMealsByCategory(category: String) = MealDbFilterResponse(emptyList())
      override suspend fun lookupMealById(id: String) = MealDbResponse(emptyList())
      override suspend fun searchMealsByFirstLetter(letter: String) = MealDbResponse(emptyList())
    }

    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository, fakeApi)

    val result = service.suggestRecipes(query = "tikka masala", currentPantry = setOf("Garlic"))
    assertTrue(result.isSuccess)
    val suggestions = result.getOrNull()!!
    assertTrue(suggestions.any { it.id == "mealdb_52795" })

    val tikka = suggestions.first { it.id == "mealdb_52795" }
    assertEquals("Indian • Chicken", tikka.sourceLabel)
    assertNotNull("Online recipe should be registered in RecipeRepository", repository.getRecipeById("mealdb_52795"))
  }

  @Test
  fun testInstantSearchNaturalLanguageAccess() {
    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository)

    val pbInstant = service.suggestLocalInstant("how to make peanut butter", emptySet())
    assertTrue("Instant search should return results immediately", pbInstant.isNotEmpty())
    assertEquals("ai_homemade_peanut_butter", pbInstant.first().id)
    assertNotNull("Instant result must be accessible in repository right away", repository.getRecipeById("ai_homemade_peanut_butter"))

    val lasagnaInstant = service.suggestLocalInstant("lasagna recipe", emptySet())
    assertTrue("Custom dish query should immediately yield a cookable recipe", lasagnaInstant.isNotEmpty())
    val top = lasagnaInstant.first()
    assertNotNull("Custom instant result must be accessible in repository right away", repository.getRecipeById(top.id))
  }

  @Test
  fun testShoppingAisleClassificationAndStructuredChecklist() {
    val classifier = com.example.data.model.ShoppingAisleClassifier

    assertEquals(com.example.data.model.ShoppingAisle.PRODUCE, classifier.classify("Fresh Garlic"))
    assertEquals(com.example.data.model.ShoppingAisle.PRODUCE, classifier.classify("Red Bell Pepper"))
    assertEquals(com.example.data.model.ShoppingAisle.DAIRY_EGGS, classifier.classify("Large Eggs"))
    assertEquals(com.example.data.model.ShoppingAisle.MEAT_SEAFOOD, classifier.classify("Chicken Breast"))
    assertEquals(com.example.data.model.ShoppingAisle.BAKERY, classifier.classify("Sourdough Bread"))
    assertEquals(com.example.data.model.ShoppingAisle.PANTRY, classifier.classify("Creamy Peanut Butter"))
    assertEquals(com.example.data.model.ShoppingAisle.SPICES_OILS, classifier.classify("Extra Virgin Olive Oil"))
    assertEquals(com.example.data.model.ShoppingAisle.SPICES_OILS, classifier.classify("Red Pepper Flakes"))

    val items = listOf(
      GroceryItem(id = 1, recipeId = "r1", name = "Peanut Butter", amount = "1/2 cup", isChecked = true, category = "PB Toast"),
      GroceryItem(id = 2, recipeId = "r1", name = "Garlic", amount = "2 cloves", isChecked = false, category = "Pasta"),
      GroceryItem(id = 3, recipeId = "r2", name = "Large Eggs", amount = "4 large", isChecked = false, category = "Scrambled Eggs")
    )

    val grouped = classifier.groupByAisle(items)
    val aisleOrder = grouped.keys.toList()
    assertEquals(
      listOf(
        com.example.data.model.ShoppingAisle.PRODUCE,
        com.example.data.model.ShoppingAisle.DAIRY_EGGS,
        com.example.data.model.ShoppingAisle.PANTRY
      ),
      aisleOrder
    )

    val checklist = classifier.formatStructuredChecklist(items)
    assertTrue(checklist.contains("Produce:"))
    assertTrue(checklist.contains("[ ] Garlic — 2 cloves (Pasta)"))
    assertTrue(checklist.contains("Dairy & Eggs:"))
    assertTrue(checklist.contains("[ ] Large Eggs — 4 large (Scrambled Eggs)"))
    assertTrue(checklist.contains("Pantry & Grains:"))
    assertTrue(checklist.contains("[x] Peanut Butter — 1/2 cup (PB Toast)"))
  }

  @Test
  fun testSelectiveScaledExportToShoppingList() = runBlocking {
    val captured = mutableListOf<GroceryItem>()
    val capturingDao = object : RecipeDao {
      override fun getAllUserRecipeStates(): Flow<List<UserRecipeState>> = flowOf(emptyList())
      override fun getUserRecipeState(recipeId: String): Flow<UserRecipeState?> = flowOf(null)
      override suspend fun getUserRecipeStateSync(recipeId: String): UserRecipeState? = null
      override suspend fun insertOrUpdateUserRecipeState(state: UserRecipeState) {}
      override suspend fun updateFavorite(recipeId: String, isFavorite: Boolean) {}
      override suspend fun markMastered(recipeId: String, isMastered: Boolean, timestamp: Long) {}
      override suspend fun updateNotesAndRating(recipeId: String, notes: String, rating: Int) {}
      override fun getAllGroceryItems(): Flow<List<GroceryItem>> = flowOf(captured.toList())
      override suspend fun insertGroceryItem(item: GroceryItem): Long {
        captured.add(item)
        return captured.size.toLong()
      }
      override suspend fun insertGroceryItems(items: List<GroceryItem>) {
        captured.addAll(items)
      }
      override suspend fun updateGroceryItem(item: GroceryItem) {}
      override suspend fun deleteGroceryItem(id: Long) {}
      override suspend fun clearCheckedGroceryItems() {}
      override suspend fun clearAllGroceryItems() {
        captured.clear()
      }
    }

    val repository = RecipeRepository(capturingDao)
    val recipe = com.example.data.sample.RecipeSampleData.recipes.first()
    val subset = recipe.ingredients.take(2)

    repository.addSelectedIngredientsToGrocery(recipe, subset, multiplier = 2.0)

    assertEquals(2, captured.size)
    assertTrue(captured.all { it.recipeId == recipe.id && it.category == recipe.title && !it.isChecked })
    val firstExpectedAmount = "${subset[0].formatAmount(2.0)} ${subset[0].unit}".trim()
    assertEquals(firstExpectedAmount, captured[0].amount)
  }

  @Test
  fun testDietaryClassifierAccuracyAndEdgeCases() {
    val classifier = com.example.data.model.DietaryClassifier
    val prefs = com.example.data.model.DietaryPreference.entries

    // Eggplant & Peanut Butter should NOT trigger Eggs or Dairy Butter
    val eggplantPeanutDish = listOf(
      com.example.data.model.RecipeIngredient("Roasted Eggplant", 1.0, "whole"),
      com.example.data.model.RecipeIngredient("Peanut Butter", 2.0, "tbsp"),
      com.example.data.model.RecipeIngredient("Coconut Milk", 1.0, "cup"),
      com.example.data.model.RecipeIngredient("Tamari", 1.0, "tbsp")
    )
    val matchedPlant = classifier.matchingPreferences("Thai Eggplant Satay", null, eggplantPeanutDish)
    assertTrue("Should be Vegan", com.example.data.model.DietaryPreference.VEGAN in matchedPlant)
    assertTrue("Should be Dairy-Free", com.example.data.model.DietaryPreference.DAIRY_FREE in matchedPlant)
    assertTrue("Should be Gluten-Free", com.example.data.model.DietaryPreference.GLUTEN_FREE in matchedPlant)
    assertTrue("Should be Low-Carb", com.example.data.model.DietaryPreference.LOW_CARB in matchedPlant)
    assertTrue("Should be High-Protein", com.example.data.model.DietaryPreference.HIGH_PROTEIN in matchedPlant)

    // Classic Garlic Butter Pasta should be Vegetarian, NOT Vegan, Gluten-Free, Low-Carb, or Dairy-Free
    val pastaRecipe = com.example.data.sample.RecipeSampleData.recipes.first { it.id == "garlic_butter_pasta" }
    val pastaTags = classifier.matchingPreferences(pastaRecipe)
    assertTrue(com.example.data.model.DietaryPreference.VEGETARIAN in pastaTags)
    assertTrue(com.example.data.model.DietaryPreference.VEGAN !in pastaTags)
    assertTrue(com.example.data.model.DietaryPreference.GLUTEN_FREE !in pastaTags)
    assertTrue(com.example.data.model.DietaryPreference.LOW_CARB !in pastaTags)
    assertTrue(com.example.data.model.DietaryPreference.DAIRY_FREE !in pastaTags)
    assertEquals(6, prefs.size)
  }

  @Test
  fun testDietaryFilteringInRecipeSearchAndSynthesis() = runBlocking {
    val repository = RecipeRepository(FakeRecipeDao())
    val service = CuratedGeminiRecipeService(repository)

    // 1. Vegan + Gluten-Free filter on curated templates
    val veganGfFilters = setOf(
      com.example.data.model.DietaryPreference.VEGAN,
      com.example.data.model.DietaryPreference.GLUTEN_FREE
    )
    val veganGfResults = service.suggestRecipes(query = "", currentPantry = emptySet(), dietaryFilters = veganGfFilters).getOrNull()!!
    assertTrue("Should return Vegan & Gluten-Free recipes", veganGfResults.isNotEmpty())
    assertTrue(
      "Every returned recipe must satisfy Vegan & Gluten-Free",
      veganGfResults.all { com.example.data.model.DietaryClassifier.matchesAll(it.title, it.sourceLabel, it.ingredients, veganGfFilters) }
    )

    // 2. Low-Carb filter should exclude high-carb pasta/rice/cookies and include low-carb recipes
    val lowCarbFilters = setOf(com.example.data.model.DietaryPreference.LOW_CARB)
    val lowCarbResults = service.suggestRecipes(query = "", currentPantry = emptySet(), dietaryFilters = lowCarbFilters).getOrNull()!!
    assertTrue("Should return Low-Carb recipes", lowCarbResults.isNotEmpty())
    assertTrue(
      "Every returned recipe must satisfy Low-Carb",
      lowCarbResults.all { com.example.data.model.DietaryClassifier.matchesAll(it.title, it.sourceLabel, it.ingredients, lowCarbFilters) }
    )

    // 3. Dynamic synthesis adapts custom dish searches to active dietary filters
    val customVeganLowCarb = service.suggestLocalInstant(
      query = "tacos",
      currentPantry = emptySet(),
      dietaryFilters = setOf(
        com.example.data.model.DietaryPreference.VEGAN,
        com.example.data.model.DietaryPreference.LOW_CARB
      )
    )
    assertTrue(customVeganLowCarb.isNotEmpty())
    val adapted = customVeganLowCarb.first()
    assertTrue(
      "Synthesized custom recipe should satisfy Vegan + Low-Carb",
      com.example.data.model.DietaryClassifier.matchesAll(
        adapted.title,
        adapted.sourceLabel,
        adapted.ingredients,
        setOf(
          com.example.data.model.DietaryPreference.VEGAN,
          com.example.data.model.DietaryPreference.LOW_CARB
        )
      )
    )

    // 4. Repository searchRecipes respects dietary filters
    val repoLowCarb = repository.searchRecipes(query = "", dietaryFilters = lowCarbFilters)
    assertTrue(
      repoLowCarb.all { com.example.data.model.DietaryClassifier.matchesAll(it, lowCarbFilters) }
    )
  }

  @Test
  fun testGitHubApkUrlBuilderAndRepoNormalization() {
    val helper = com.example.util.ApkDownloadHelper

    assertEquals("alice/CookStart", helper.normalizeGitHubRepoInput("alice/CookStart"))
    assertEquals("alice/CookStart", helper.normalizeGitHubRepoInput("https://github.com/alice/CookStart"))
    assertEquals("alice/CookStart", helper.normalizeGitHubRepoInput("https://github.com/alice/CookStart.git"))
    assertEquals("alice/CookStart", helper.normalizeGitHubRepoInput("https://github.com/alice/CookStart/releases/latest"))
    assertEquals(null, helper.normalizeGitHubRepoInput("invalid"))
    assertEquals(null, helper.normalizeGitHubRepoInput(""))

    assertEquals("alice/CookStart", helper.normalizeGitHubRepoInput("HTTPS://WWW.GITHUB.COM/alice/CookStart"))
    assertEquals(
      "https://github.com/alice/CookStart/releases/latest/download/CookStart.apk",
      helper.buildGitHubReleaseApkUrl("alice/CookStart")
    )
    assertEquals(
      "https://github.com/alice/CookStart/releases/download/cook-start/CookStart.apk",
      helper.buildGitHubCookStartTagApkUrl("alice/CookStart")
    )
    assertEquals(
      "https://github.com/alice/CookStart/releases",
      helper.buildGitHubReleasesPageUrl("alice/CookStart")
    )
    assertEquals(
      "https://github.com/alice/CookStart/releases/tag/cook-start",
      helper.buildGitHubCookStartTagUrl("alice/CookStart")
    )
    assertEquals("cookstart://download", helper.APP_DOWNLOAD_DEEP_LINK)
    val shareWithRepo = helper.buildShareDownloadMessage("https://github.com/alice/CookStart")
    assertTrue(shareWithRepo.contains("CookStart.apk"))
    assertTrue(shareWithRepo.contains("cookstart://download"))
    val shareWithoutRepo = helper.buildShareDownloadMessage(null)
    assertTrue(shareWithoutRepo.contains("cookstart://download"))
  }

  @Test
  fun testGitHubReleaseApiLookupResolution() {
    val helper = com.example.util.ApkDownloadHelper

    // 1. Parses real GitHub releases JSON and prioritizes CookStart.apk inside CookStart release
    val sampleJson = """
      [
        {
          "tag_name": "v1.0",
          "name": "cook start",
          "html_url": "https://github.com/alice/CookStart/releases/tag/v1.0",
          "draft": false,
          "prerelease": false,
          "assets": [
            {
              "name": "CookStart-debug.apk",
              "browser_download_url": "https://github.com/alice/CookStart/releases/download/v1.0/CookStart-debug.apk",
              "size": 27000000
            },
            {
              "name": "CookStart.apk",
              "browser_download_url": "https://github.com/alice/CookStart/releases/download/v1.0/CookStart.apk",
              "size": 27593967
            }
          ]
        }
      ]
    """.trimIndent()

    val parsed = helper.parseReleasesJson(sampleJson)
    val state = helper.resolveBestApkRelease(parsed)
    assertTrue(state is com.example.util.GitHubReleaseLookupState.Found)
    val found = state as com.example.util.GitHubReleaseLookupState.Found
    assertEquals("CookStart.apk", found.apkAssetName)
    assertEquals("https://github.com/alice/CookStart/releases/download/v1.0/CookStart.apk", found.apkDownloadUrl)
    assertEquals("cook start", found.releaseTitle)

    // 2. Empty releases list returns helpful NeedsAction guidance
    val emptyState = helper.resolveBestApkRelease(emptyList())
    assertTrue(emptyState is com.example.util.GitHubReleaseLookupState.NeedsAction)
  }
}

