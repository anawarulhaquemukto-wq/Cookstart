package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.GroceryItem
import com.example.data.local.UserRecipeState
import com.example.data.model.Difficulty
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.repository.AiRecipeSuggestion
import com.example.data.repository.CuratedGeminiRecipeService
import com.example.data.repository.GeminiRecipeService
import com.example.data.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
      return String.format("%02d:%02d", mins, secs)
    }
}

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: RecipeRepository
  private val geminiService: GeminiRecipeService

  init {
    val database = AppDatabase.getDatabase(application)
    repository = RecipeRepository(database.recipeDao())
    geminiService = CuratedGeminiRecipeService(repository)
  }

  val repositoryRef: RecipeRepository get() = repository

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow(RecipeCategory.ALL)
  val selectedCategory: StateFlow<RecipeCategory> = _selectedCategory.asStateFlow()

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
    combine(_searchQuery, _selectedCategory) { query, category ->
      repository.searchRecipes(query, category)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = repository.allRecipes
    )

  val matchingIngredientRecipes: StateFlow<List<Recipe>> =
    combine(
      _ingredientSearchQuery,
      _selectedPantryItems,
      _pantryOnlyFilter,
      _searchTimeFilter,
      _searchDifficultyFilter
    ) { query, pantry, pantryOnly, maxTime, diff ->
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
        val meetsTime = maxTime == null || recipe.totalTimeMinutes <= maxTime
        val meetsDiff = diff == null || recipe.difficulty == diff
        if (!meetsTime || !meetsDiff) return@filter false

        val matchesQuery = if (searchTerms.isEmpty()) {
          true
        } else {
          searchTerms.any { term ->
            recipe.title.lowercase().contains(term) ||
                recipe.ingredients.any { it.name.lowercase().contains(term) } ||
                recipe.keyPantryItems.any { it.lowercase().contains(term) }
          }
        }

        val matchesPantry = if (pantryOnly && pantry.isNotEmpty()) {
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
  }

  fun setCategory(category: RecipeCategory) {
    _selectedCategory.value = category
  }

  fun fetchGeminiSuggestions() {
    viewModelScope.launch {
      _isGeminiLoading.value = true
      _geminiErrorMessage.value = null
      val result = geminiService.suggestRecipes(
        query = _ingredientSearchQuery.value,
        currentPantry = _selectedPantryItems.value,
        maxMinutes = _searchTimeFilter.value,
        difficulty = _searchDifficultyFilter.value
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
    fetchGeminiSuggestions()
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

  fun addRecipeToGroceryList(recipe: Recipe, multiplier: Double) {
    viewModelScope.launch {
      repository.addIngredientsToGrocery(recipe, multiplier)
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
