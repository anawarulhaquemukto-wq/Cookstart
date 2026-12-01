package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.GroceryItem
import com.example.data.local.UserRecipeState
import com.example.data.model.DietaryClassifier
import com.example.data.model.DietaryPreference
import com.example.data.model.Difficulty
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.model.RecipeIngredient
import com.example.data.remote.MealDbClient
import com.example.data.remote.MealDbRecipeMapper
import com.example.data.remote.TheMealDbApi
import com.example.data.repository.AiRecipeSuggestion
import com.example.data.repository.CuratedGeminiRecipeService
import com.example.data.repository.GeminiRecipeService
import com.example.data.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class TimerState(
  val totalSeconds: Int = 0,
  val remainingSeconds: Int = 0,
  val isRunning: Boolean = false,
  val isFinished: Boolean = false,
  val stepTitle: String = ""
) {
  val progress: Float
    get() = if (totalSeconds > 0) (totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat() else 0f

  val formattedTime: String
    get() {
      val mins = remainingSeconds / 60
      val secs = remainingSeconds % 60
      return String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: RecipeRepository
  private val mealDbApi: TheMealDbApi
  private val geminiService: GeminiRecipeService

  init {
    val database = AppDatabase.getDatabase(application)
    repository = RecipeRepository(database.recipeDao())
    mealDbApi = MealDbClient.api
    geminiService = CuratedGeminiRecipeService(repository, mealDbApi)
  }

  val repositoryRef: RecipeRepository get() = repository

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow(RecipeCategory.ALL)
  val selectedCategory: StateFlow<RecipeCategory> = _selectedCategory.asStateFlow()

  private val _onlineHomeRecipes = MutableStateFlow<List<Recipe>>(emptyList())
  val onlineHomeRecipes: StateFlow<List<Recipe>> = _onlineHomeRecipes.asStateFlow()

  private val _isHomeOnlineSearching = MutableStateFlow(false)
  val isHomeOnlineSearching: StateFlow<Boolean> = _isHomeOnlineSearching.asStateFlow()

  private val _homeSearchOfflineFallback = MutableStateFlow(false)
  val homeSearchOfflineFallback: StateFlow<Boolean> = _homeSearchOfflineFallback.asStateFlow()

  private val _selectedPantryItems = MutableStateFlow<Set<String>>(emptySet())
  val selectedPantryItems: StateFlow<Set<String>> = _selectedPantryItems.asStateFlow()

  // Ingredient-based search & Gemini suggestions state
  private val _ingredientSearchQuery = MutableStateFlow("")
  val ingredientSearchQuery: StateFlow<String> = _ingredientSearchQuery.asStateFlow()

  private val _geminiSuggestions = MutableStateFlow<List<AiRecipeSuggestion>>(emptyList())
  val geminiSuggestions: StateFlow<List<AiRecipeSuggestion>> = _geminiSuggestions.asStateFlow()

  private val _isGeminiLoading = MutableStateFlow(false)
  val isGeminiLoading: StateFlow<Boolean> = _isGeminiLoading.asStateFlow()

  private val _geminiErrorMessage = MutableStateFlow<String?>(null)
  val geminiErrorMessage: StateFlow<String?> = _geminiErrorMessage.asStateFlow()

  private val _searchTimeFilter = MutableStateFlow<Int?>(null)
  val searchTimeFilter: StateFlow<Int?> = _searchTimeFilter.asStateFlow()

  private val _searchDifficultyFilter = MutableStateFlow<Difficulty?>(null)
  val searchDifficultyFilter: StateFlow<Difficulty?> = _searchDifficultyFilter.asStateFlow()

  private val _pantryOnlyFilter = MutableStateFlow(false)
  val pantryOnlyFilter: StateFlow<Boolean> = _pantryOnlyFilter.asStateFlow()

  private val _selectedDietaryFilters = MutableStateFlow<Set<DietaryPreference>>(emptySet())
  val selectedDietaryFilters: StateFlow<Set<DietaryPreference>> = _selectedDietaryFilters.asStateFlow()

  private val _myKitchenTabIndex = MutableStateFlow(0)
  val myKitchenTabIndex: StateFlow<Int> = _myKitchenTabIndex.asStateFlow()

  private var homeSearchJob: Job? = null
  private var geminiSearchJob: Job? = null

  init {
    fetchGeminiSuggestions()
  }

  val userRecipeStates: StateFlow<Map<String, UserRecipeState>> =
    repository.userRecipeStates.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyMap()
    )

  val groceryList: StateFlow<List<GroceryItem>> =
    repository.groceryItems.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val filteredRecipes: StateFlow<List<Recipe>> =
    combine(_searchQuery, _selectedCategory, _selectedDietaryFilters) { query, category, dietary ->
      repository.searchRecipes(query, category, dietary).filter { !it.isAiGenerated && !it.id.startsWith("mealdb_") }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = repository.allRecipes.filter { !it.isAiGenerated && !it.id.startsWith("mealdb_") }
    )

  private val searchConstraintFlows = combine(
    _pantryOnlyFilter,
    _searchTimeFilter,
    _searchDifficultyFilter,
    _selectedDietaryFilters
  ) { pantryOnly, maxTime, diff, dietary ->
    SearchConstraints(pantryOnly, maxTime, diff, dietary)
  }

  private data class SearchConstraints(
    val pantryOnly: Boolean,
    val maxTime: Int?,
    val difficulty: Difficulty?,
    val dietaryFilters: Set<DietaryPreference>
  )

  val matchingIngredientRecipes: StateFlow<List<Recipe>> =
    combine(
      _ingredientSearchQuery,
      _selectedPantryItems,
      searchConstraintFlows
    ) { query, pantry, constraints ->
      val base = repository.allRecipes.filter { !it.isAiGenerated }
      val cleanQuery = query.trim().lowercase()
      val searchTerms = if (cleanQuery.isBlank()) {
        emptyList()
      } else {
        cleanQuery.split(",", " ", ";", "+")
          .map { it.trim().lowercase() }
          .filter { it.isNotBlank() }
      }

      base.filter { recipe ->
        val meetsTime = constraints.maxTime == null || recipe.totalTimeMinutes <= constraints.maxTime
        val meetsDiff = constraints.difficulty == null || recipe.difficulty == constraints.difficulty
        val meetsDiet = DietaryClassifier.matchesAll(recipe, constraints.dietaryFilters)
        if (!meetsTime || !meetsDiff || !meetsDiet) return@filter false

        val matchesQuery = if (searchTerms.isEmpty()) {
          true
        } else {
          searchTerms.any { term ->
            recipe.title.lowercase().contains(term) ||
                recipe.ingredients.any { it.name.lowercase().contains(term) } ||
                recipe.keyPantryItems.any { it.lowercase().contains(term) }
          }
        }

        val matchesPantry = if (constraints.pantryOnly && pantry.isNotEmpty()) {
          val normalizedPantry = pantry.map { it.lowercase() }.toSet()
          recipe.keyPantryItems.any { normalizedPantry.contains(it.lowercase()) }
        } else {
          true
        }

        matchesQuery && matchesPantry
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Guided Cooking Timer State
  private val _timerState = MutableStateFlow(TimerState())
  val timerState: StateFlow<TimerState> = _timerState.asStateFlow()
  private var timerJob: Job? = null

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
    runHomeSearch(debounceMs = 250L)
  }

  fun triggerImmediateHomeSearch() {
    runHomeSearch(debounceMs = 0L)
  }

  private fun runHomeSearch(debounceMs: Long) {
    homeSearchJob?.cancel()
    val clean = _searchQuery.value.trim()
    if (clean.length < 2) {
      _onlineHomeRecipes.value = emptyList()
      _isHomeOnlineSearching.value = false
      _homeSearchOfflineFallback.value = false
      return
    }

    val activeDiet = _selectedDietaryFilters.value
    // Immediately show instant matching / from-scratch recipes so the user never waits on network
    val instantRecipes = geminiService.suggestLocalInstant(
      query = clean,
      currentPantry = _selectedPantryItems.value,
      dietaryFilters = activeDiet
    ).map { it.toRecipe() }
    _onlineHomeRecipes.value = instantRecipes

    homeSearchJob = viewModelScope.launch {
      _isHomeOnlineSearching.value = true
      _homeSearchOfflineFallback.value = false
      if (debounceMs > 0L) delay(debounceMs)

      val normalized = clean.lowercase()
        .replace(Regex("""^(how\s+to\s+make|how\s+do\s+i\s+make|recipe\s+for|make\s+me|cook|make)\s+"""), "")
        .replace(Regex("""\s+(recipe|from\s+scratch)$"""), "")
        .trim()
        .ifBlank { clean.lowercase() }

      val results = mutableListOf<Recipe>()
      var hadNetworkError = false
      try {
        val byName = mealDbApi.searchMealsByName(normalized).meals.orEmpty()
        results.addAll(byName.take(12).map { MealDbRecipeMapper.toRecipe(it) })

        if (results.size < 4) {
          val firstWord = normalized.split(" ", ",").firstOrNull { it.length > 2 }
          if (firstWord != null) {
            val byIng = mealDbApi.filterMealsByIngredient(firstWord).meals.orEmpty().take(4)
            val hydrated = coroutineScope {
              byIng.filter { summary -> results.none { it.id == "mealdb_${summary.idMeal}" } }
                .map { summary ->
                  async {
                    try {
                      mealDbApi.lookupMealById(summary.idMeal).meals?.firstOrNull()
                    } catch (e: CancellationException) {
                      throw e
                    } catch (_: Exception) {
                      null
                    }
                  }
                }.awaitAll().filterNotNull()
            }
            results.addAll(hydrated.map { MealDbRecipeMapper.toRecipe(it) })
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        hadNetworkError = true
      }

      val filteredOnline = results.filter { DietaryClassifier.matchesAll(it, activeDiet) }
      filteredOnline.forEach { repository.addDynamicRecipe(it) }
      val combined = (filteredOnline + instantRecipes).distinctBy { it.id }
      _onlineHomeRecipes.value = combined
      _homeSearchOfflineFallback.value = hadNetworkError
      _isHomeOnlineSearching.value = false
    }
  }

  fun setCategory(category: RecipeCategory) {
    _selectedCategory.value = category
  }

  fun fetchGeminiSuggestions(debounceMs: Long = 0L) {
    geminiSearchJob?.cancel()

    // Show instant local/synthesized results immediately when user types a query
    val currentQuery = _ingredientSearchQuery.value.trim()
    val activeDiet = _selectedDietaryFilters.value
    if (currentQuery.isNotBlank()) {
      val instant = geminiService.suggestLocalInstant(
        query = currentQuery,
        currentPantry = _selectedPantryItems.value,
        maxMinutes = _searchTimeFilter.value,
        difficulty = _searchDifficultyFilter.value,
        dietaryFilters = activeDiet
      )
      _geminiSuggestions.value = instant
    }

    geminiSearchJob = viewModelScope.launch {
      _isGeminiLoading.value = true
      _geminiErrorMessage.value = null
      if (debounceMs > 0L) delay(debounceMs)
      val result = geminiService.suggestRecipes(
        query = _ingredientSearchQuery.value,
        currentPantry = _selectedPantryItems.value,
        maxMinutes = _searchTimeFilter.value,
        difficulty = _searchDifficultyFilter.value,
        dietaryFilters = _selectedDietaryFilters.value
      )
      result.onSuccess { suggestions ->
        _geminiSuggestions.value = suggestions
        _isGeminiLoading.value = false
      }.onFailure { error ->
        _geminiErrorMessage.value = error.localizedMessage ?: "Failed to generate recipe suggestions"
        _isGeminiLoading.value = false
      }
    }
  }

  fun setIngredientSearchQuery(query: String) {
    _ingredientSearchQuery.value = query
    fetchGeminiSuggestions(debounceMs = 250L)
  }

  fun setSearchTimeFilter(minutes: Int?) {
    _searchTimeFilter.value = minutes
    fetchGeminiSuggestions()
  }

  fun setSearchDifficultyFilter(difficulty: Difficulty?) {
    _searchDifficultyFilter.value = difficulty
    fetchGeminiSuggestions()
  }

  fun togglePantryOnlyFilter() {
    _pantryOnlyFilter.value = !_pantryOnlyFilter.value
  }

  fun toggleDietaryFilter(preference: DietaryPreference) {
    val current = _selectedDietaryFilters.value.toMutableSet()
    if (preference in current) {
      current.remove(preference)
    } else {
      current.add(preference)
    }
    _selectedDietaryFilters.value = current
    fetchGeminiSuggestions()
    if (_searchQuery.value.trim().length >= 2) {
      runHomeSearch(debounceMs = 0L)
    }
  }

  fun clearDietaryFilters() {
    if (_selectedDietaryFilters.value.isEmpty()) return
    _selectedDietaryFilters.value = emptySet()
    fetchGeminiSuggestions()
    if (_searchQuery.value.trim().length >= 2) {
      runHomeSearch(debounceMs = 0L)
    }
  }

  fun clearAllSearchFilters() {
    _searchTimeFilter.value = null
    _searchDifficultyFilter.value = null
    _pantryOnlyFilter.value = false
    _selectedDietaryFilters.value = emptySet()
    fetchGeminiSuggestions()
    if (_searchQuery.value.trim().length >= 2) {
      runHomeSearch(debounceMs = 0L)
    }
  }

  fun togglePantryItem(item: String) {
    val current = _selectedPantryItems.value.toMutableSet()
    if (current.contains(item)) {
      current.remove(item)
    } else {
      current.add(item)
    }
    _selectedPantryItems.value = current
    fetchGeminiSuggestions()
  }

  fun clearPantrySelection() {
    _selectedPantryItems.value = emptySet()
    fetchGeminiSuggestions()
  }

  fun toggleFavorite(recipeId: String) {
    viewModelScope.launch {
      val currentFav = userRecipeStates.value[recipeId]?.isFavorite == true
      repository.toggleFavorite(recipeId, currentFav)
    }
  }

  fun markMastered(recipeId: String, isMastered: Boolean) {
    viewModelScope.launch {
      repository.markRecipeMastered(recipeId, isMastered)
    }
  }

  fun saveNotesAndRating(recipeId: String, notes: String, rating: Int) {
    viewModelScope.launch {
      repository.saveNotesAndRating(recipeId, notes, rating)
    }
  }

  fun setMyKitchenTab(index: Int) {
    _myKitchenTabIndex.value = index.coerceIn(0, 1)
  }

  fun openShoppingListTab() {
    _myKitchenTabIndex.value = 1
  }

  fun addRecipeToGroceryList(recipe: Recipe, multiplier: Double) {
    viewModelScope.launch {
      repository.addIngredientsToGrocery(recipe, multiplier)
    }
  }

  fun addSelectedRecipeIngredientsToGrocery(
    recipe: Recipe,
    selectedIngredients: List<RecipeIngredient>,
    multiplier: Double
  ) {
    viewModelScope.launch {
      repository.addSelectedIngredientsToGrocery(recipe, selectedIngredients, multiplier)
    }
  }

  fun addCustomGroceryItem(name: String, amount: String = "") {
    if (name.isBlank()) return
    viewModelScope.launch {
      repository.addGroceryItem(GroceryItem(name = name.trim(), amount = amount.trim(), category = "Custom"))
    }
  }

  fun toggleGroceryItemChecked(item: GroceryItem) {
    viewModelScope.launch {
      repository.updateGroceryItem(item.copy(isChecked = !item.isChecked))
    }
  }

  fun deleteGroceryItem(id: Long) {
    viewModelScope.launch {
      repository.deleteGroceryItem(id)
    }
  }

  fun clearCheckedGroceryItems() {
    viewModelScope.launch {
      repository.clearCheckedGroceryItems()
    }
  }

  fun clearAllGroceryItems() {
    viewModelScope.launch {
      repository.clearAllGroceryItems()
    }
  }

  // Timer controls
  fun startTimer(durationSeconds: Int, title: String = "Cooking Step") {
    timerJob?.cancel()
    _timerState.value = TimerState(
      totalSeconds = durationSeconds,
      remainingSeconds = durationSeconds,
      isRunning = true,
      isFinished = false,
      stepTitle = title
    )
    runTimerLoop()
  }

  fun resumeTimer() {
    if (!_timerState.value.isRunning && _timerState.value.remainingSeconds > 0) {
      _timerState.value = _timerState.value.copy(isRunning = true)
      runTimerLoop()
    }
  }

  fun pauseTimer() {
    timerJob?.cancel()
    _timerState.value = _timerState.value.copy(isRunning = false)
  }

  fun resetTimer() {
    timerJob?.cancel()
    _timerState.value = _timerState.value.copy(
      remainingSeconds = _timerState.value.totalSeconds,
      isRunning = false,
      isFinished = false
    )
  }

  fun stopTimer() {
    timerJob?.cancel()
    _timerState.value = TimerState()
  }

  private fun runTimerLoop() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (_timerState.value.remainingSeconds > 0 && _timerState.value.isRunning) {
        delay(1000)
        val next = _timerState.value.remainingSeconds - 1
        if (next <= 0) {
          _timerState.value = _timerState.value.copy(
            remainingSeconds = 0,
            isRunning = false,
            isFinished = true
          )
        } else {
          _timerState.value = _timerState.value.copy(remainingSeconds = next)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    timerJob?.cancel()
  }
}
