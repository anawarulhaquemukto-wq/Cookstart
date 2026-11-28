package com.example.data.model

import androidx.annotation.DrawableRes

enum class Difficulty(val label: String, val levelText: String) {
  SUPER_EASY("Super Easy", "Zero experience needed"),
  EASY("Easy", "Simple 1-2 techniques"),
  CASUAL("Comfortable", "A few basic steps")
}

enum class RecipeCategory(val label: String, val iconName: String) {
  ALL("All Recipes", "Restaurant"),
  QUICK_15("Under 15 Mins", "Timer"),
  ONE_PAN("1 Pan Only", "Skillet"),
  FIVE_INGREDIENTS("<= 5 Ingredients", "Kitchen"),
  BREAKFAST_EGGS("Eggs & Morning", "Egg"),
  COMFORT_CLASSICS("Comfort Food", "SoupKitchen"),
  NO_OVEN("No-Oven Meals", "Bolt")
}

data class RecipeIngredient(
  val name: String,
  val baseAmount: Double, // Amount for base servings
  val unit: String,
  val notes: String = "",
  val beginnerTip: String? = null // e.g. "Finely minced means tiny specks"
) {
  fun formatAmount(servingsMultiplier: Double): String {
    val scaled = baseAmount * servingsMultiplier
    if (scaled == 0.0) return ""
    if (scaled % 1.0 == 0.0) return "${scaled.toInt()}"

    val whole = scaled.toInt()
    val frac = scaled - whole
    val fracStr = when {
      frac in 0.11..0.14 -> "1/8"
      frac in 0.23..0.27 -> "1/4"
      frac in 0.31..0.35 -> "1/3"
      frac in 0.47..0.53 -> "1/2"
      frac in 0.64..0.69 -> "2/3"
      frac in 0.72..0.78 -> "3/4"
      frac in 0.86..0.89 -> "7/8"
      else -> null
    }

    return if (fracStr != null) {
      if (whole > 0) "$whole $fracStr" else fracStr
    } else {
      String.format("%.1f", scaled)
    }
  }
}

data class RecipeStep(
  val stepNumber: Int,
  val shortTitle: String,
  val instruction: String,
  val visualCue: String, // e.g. "Look for: Light golden edges and bubbling center"
  val timerSeconds: Int? = null,
  val beginnerAlert: String? = null, // e.g. "Watch out: Garlic burns in 30 seconds! Keep stirring."
  val equipmentNeeded: String? = null,
  val stepIngredients: List<String> = emptyList()
)

data class Recipe(
  val id: String,
  val title: String,
  val tagline: String,
  val category: RecipeCategory,
  val difficulty: Difficulty,
  val prepTimeMinutes: Int,
  val cookTimeMinutes: Int,
  val baseServings: Int,
  @DrawableRes val imageRes: Int,
  val equipment: List<String>,
  val ingredients: List<RecipeIngredient>,
  val steps: List<RecipeStep>,
  val mistakesToAvoid: List<String>,
  val whyThisWorks: String,
  val flavorFixers: List<String> = emptyList(),
  val keyPantryItems: List<String> = emptyList(),
  val isAiGenerated: Boolean = false
) {
  val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes
}
