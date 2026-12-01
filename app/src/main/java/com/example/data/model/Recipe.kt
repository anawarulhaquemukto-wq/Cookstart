package com.example.data.model

import androidx.annotation.DrawableRes
import java.util.Locale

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
      String.format(Locale.US, "%.1f", scaled)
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
  val stepIngredients: List<String> = emptyList(),
  val quickTip: String? = null,
  val techniqueName: String? = null
) {
  fun resolvedQuickTip(): Pair<String, String> {
    if (!quickTip.isNullOrBlank()) {
      return (techniqueName ?: "Chef Technique") to quickTip
    }
    val lower = "$shortTitle $instruction".lowercase()
    return when {
      lower.contains("boil") || lower.contains("pasta water") ->
        "Salting & Boiling" to "Put a lid on the pot to bring water to a boil 30% faster, then remove the lid once pasta goes in so it doesn't foam over."
      lower.contains("emulsif") || lower.contains("pasta water") ->
        "Emulsifying Sauce" to "Starchy pasta water acts like natural glue — tossing briskly binds oil, butter, and water into a glossy restaurant sauce."
      lower.contains("garlic") ->
        "Gentle Aromatics" to "Add garlic to warm (not smoking!) fat and keep it moving. Once you smell it strongly, it's seconds away from browning."
      lower.contains("sear") || lower.contains("brown") || lower.contains("crust") ->
        "High-Heat Searing" to "Resist the urge to poke or flip early! Food naturally releases from the pan once a crisp golden crust forms."
      lower.contains("simmer") ->
        "Gentle Simmering" to "A true simmer has lazy bubbles breaking the surface every second or two — if it's splashing hard, turn the dial down one notch."
      lower.contains("whisk") || lower.contains("batter") || lower.contains("custard") ->
        "Whisking & Folding" to "Whisk with brisk circular wrist flicks to trap air evenly; if making batter, stop whisking as soon as dry streaks disappear so it stays tender."
      lower.contains("blend") || lower.contains("process") || lower.contains("pulse") ->
        "Blending & Scraping" to "Stop the blender or food processor every 45 seconds to scrape down the sides so everything turns silky smooth together."
      lower.contains("roast") || lower.contains("bake") || lower.contains("preheat") ->
        "Even Oven Heat" to "Place your tray on the middle oven rack for the most balanced heat circulation, and preheat fully before baking."
      lower.contains("chop") || lower.contains("slice") || lower.contains("dice") || lower.contains("mince") ->
        "Knife Control (Bear Claw)" to "Tuck your fingertips inward like a bear claw and rest the flat side of the knife blade gently against your middle knuckles."
      lower.contains("melt") || lower.contains("cheese") ->
        "Residual Heat Melt" to "Turn off the burner slightly before cheese is 100% melted — trapped residual pan heat finishes the melt without separating oils."
      else ->
        "Steady Temperature" to "Give your pan 60 seconds to preheat before adding ingredients, and taste as you go so you can adjust seasoning early."
    }
  }
}

data class Recipe(
  val id: String,
  val title: String,
  val tagline: String,
  val category: RecipeCategory,
  val difficulty: Difficulty,
  val prepTimeMinutes: Int,
  val cookTimeMinutes: Int,
  val baseServings: Int,
  @param:DrawableRes val imageRes: Int,
  val equipment: List<String>,
  val ingredients: List<RecipeIngredient>,
  val steps: List<RecipeStep>,
  val mistakesToAvoid: List<String>,
  val whyThisWorks: String,
  val flavorFixers: List<String> = emptyList(),
  val keyPantryItems: List<String> = emptyList(),
  val isAiGenerated: Boolean = false,
  val imageUrl: String? = null,
  val sourceLabel: String? = null
) {
  val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes
}
