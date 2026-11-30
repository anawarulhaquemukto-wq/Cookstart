package com.example.data.remote

import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.model.RecipeIngredient
import com.example.data.model.RecipeStep
import com.example.data.repository.AiRecipeSuggestion

object MealDbRecipeMapper {

  private val unicodeFractions = mapOf(
    "½" to "1/2",
    "⅓" to "1/3",
    "⅔" to "2/3",
    "¼" to "1/4",
    "¾" to "3/4",
    "⅛" to "1/8",
    "⅜" to "3/8",
    "⅝" to "5/8",
    "⅞" to "7/8"
  )

  fun parseMeasure(rawMeasure: String): Pair<Double, String> {
    var normalized = rawMeasure.trim()
    if (normalized.isBlank()) return 1.0 to "to taste"

    unicodeFractions.forEach { (sym, ascii) ->
      if (normalized.contains(sym)) {
        normalized = normalized.replace(sym, " $ascii").trim()
      }
    }

    // Match leading mixed fraction ("1 1/2 cups"), fraction ("1/2 cup"), decimal/integer ("200g", "2 tbsp"), or range ("2-3 cloves")
    val mixedMatch = Regex("""^(\d+)\s+(\d+)/(\d+)\s*(.*)$""").find(normalized)
    if (mixedMatch != null) {
      val whole = mixedMatch.groupValues[1].toDoubleOrNull() ?: 0.0
      val num = mixedMatch.groupValues[2].toDoubleOrNull() ?: 0.0
      val den = mixedMatch.groupValues[3].toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
      val unit = mixedMatch.groupValues[4].trim().ifBlank { "unit" }
      return (whole + num / den) to unit
    }

    val fracMatch = Regex("""^(\d+)/(\d+)\s*(.*)$""").find(normalized)
    if (fracMatch != null) {
      val num = fracMatch.groupValues[1].toDoubleOrNull() ?: 0.0
      val den = fracMatch.groupValues[2].toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
      val unit = fracMatch.groupValues[3].trim().ifBlank { "unit" }
      return (num / den) to unit
    }

    val rangeMatch = Regex("""^(\d+(?:\.\d+)?)\s*[-–to]+\s*\d+(?:\.\d+)?\s*(.*)$""").find(normalized)
    if (rangeMatch != null) {
      val amt = rangeMatch.groupValues[1].toDoubleOrNull() ?: 1.0
      val unit = rangeMatch.groupValues[2].trim().ifBlank { "unit" }
      return amt to unit
    }

    val numMatch = Regex("""^(\d+(?:\.\d+)?)\s*(.*)$""").find(normalized)
    if (numMatch != null) {
      val amt = numMatch.groupValues[1].toDoubleOrNull() ?: 1.0
      val unit = numMatch.groupValues[2].trim().ifBlank { "unit" }
      return amt to unit
    }

    return 0.0 to normalized
  }

  fun splitInstructionsIntoSteps(instructionsRaw: String?): List<RecipeStep> {
    val raw = instructionsRaw?.replace("\r\n", "\n")?.trim().orEmpty()
    if (raw.isBlank()) {
      return listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Prepare & Combine Ingredients",
          instruction = "Prep all measured ingredients and combine gently over medium heat until cooked through and fragrant.",
          visualCue = "Ingredients are tender, aromatic, and evenly coated.",
          timerSeconds = 300,
          equipmentNeeded = "Pan or mixing bowl"
        )
      )
    }

    // Split by paragraph / line breaks first, cleaning "STEP X" or "1." prefixes
    val rawLines = raw.split("\n")
      .map { it.trim() }
      .filter { it.isNotBlank() && !it.matches(Regex("""^(STEP\s*\d+:?|\d+\.?)$""", RegexOption.IGNORE_CASE)) }
      .map { line ->
        line.replace(Regex("""^(STEP\s*\d+\s*[-:.]?\s*|\d+[.)]\s+)""", RegexOption.IGNORE_CASE), "").trim()
      }
      .filter { it.length > 4 }

    // If the source put everything into 1-2 giant paragraphs, split cleanly by sentences into 2-sentence steps
    val blocks = if (rawLines.size <= 2 && raw.length > 260) {
      val sentences = raw.split(Regex("""(?<=[.!?])\s+"""))
        .map { it.trim() }
        .filter { it.isNotBlank() }
      sentences.chunked(2).map { it.joinToString(" ") }
    } else {
      rawLines
    }

    val mergedBlocks = if (blocks.size > 10) {
      blocks.chunked(2).map { it.joinToString(" ") }
    } else {
      blocks
    }

    return mergedBlocks.mapIndexed { idx, text ->
      RecipeStep(
        stepNumber = idx + 1,
        shortTitle = deriveStepTitle(text, idx + 1),
        instruction = text,
        visualCue = deriveVisualCue(text),
        timerSeconds = extractTimerSeconds(text),
        equipmentNeeded = inferStepEquipment(text),
        beginnerAlert = deriveBeginnerAlert(text)
      )
    }
  }

  private fun deriveStepTitle(text: String, stepNum: Int): String {
    val lower = text.lowercase()
    return when {
      lower.contains("preheat") -> "Preheat Oven & Prep Tray"
      lower.contains("boil") -> "Boil Until Tender"
      lower.contains("simmer") -> "Simmer Gently"
      lower.contains("chop") || lower.contains("dice") || lower.contains("slice") || lower.contains("mince") -> "Prep & Chop Ingredients"
      lower.contains("whisk") || lower.contains("beat") -> "Whisk Until Smooth"
      lower.contains("blend") || lower.contains("process") -> "Blend Until Creamy"
      lower.contains("bake") -> "Bake Until Golden"
      lower.contains("fry") || lower.contains("sauté") || lower.contains("saute") || lower.contains("heat oil") -> "Sauté & Build Flavor"
      lower.contains("serve") || lower.contains("garnish") -> "Plate & Serve Warm"
      else -> "Cooking Step $stepNum"
    }
  }

  private fun deriveVisualCue(text: String): String {
    val lower = text.lowercase()
    return when {
      lower.contains("golden") -> "Look for a light, warm golden-brown color on the edges."
      lower.contains("boil") -> "Steady bubbling across the surface."
      lower.contains("simmer") -> "Gentle lazy bubbles around the edges of the pot."
      lower.contains("thick") -> "Liquid coats the back of a spoon smoothly."
      lower.contains("tender") || lower.contains("soft") -> "Easily pierced with the tip of a fork."
      lower.contains("melt") -> "Smooth, glossy, and completely melted."
      else -> "Ingredients look evenly mixed and smell fragrant."
    }
  }

  private fun extractTimerSeconds(text: String): Int? {
    val minMatch = Regex("""(\d+)\s*(?:-\s*\d+\s*)?(?:minutes?|mins?)\b""", RegexOption.IGNORE_CASE).find(text)
    if (minMatch != null) {
      val mins = minMatch.groupValues[1].toIntOrNull()
      if (mins != null && mins in 1..180) return mins * 60
    }
    val secMatch = Regex("""(\d+)\s*(?:-\s*\d+\s*)?(?:seconds?|secs?)\b""", RegexOption.IGNORE_CASE).find(text)
    if (secMatch != null) {
      val secs = secMatch.groupValues[1].toIntOrNull()
      if (secs != null && secs in 5..300) return secs
    }
    return null
  }

  private fun inferStepEquipment(text: String): String? {
    val lower = text.lowercase()
    val tools = mutableListOf<String>()
    if (lower.contains("oven") || lower.contains("bake") || lower.contains("roast")) tools.add("Oven & baking dish")
    if (lower.contains("skillet") || lower.contains("frying pan") || lower.contains("pan")) tools.add("Skillet / Pan")
    if (lower.contains("pot") || lower.contains("saucepan") || lower.contains("boil")) tools.add("Pot")
    if (lower.contains("bowl")) tools.add("Mixing bowl")
    if (lower.contains("blender") || lower.contains("food processor")) tools.add("Blender / Processor")
    if (lower.contains("whisk")) tools.add("Whisk")
    return if (tools.isEmpty()) null else tools.distinct().joinToString(", ")
  }

  private fun deriveBeginnerAlert(text: String): String? {
    val lower = text.lowercase()
    return when {
      lower.contains("garlic") -> "Keep heat moderate so garlic turns fragrant instead of bitter dark brown."
      lower.contains("high heat") -> "Stay right next to the stove during high-heat cooking."
      lower.contains("bake") || lower.contains("oven") -> "Use oven mitts when checking or removing hot trays."
      else -> null
    }
  }

  fun inferEquipment(instructions: String?, category: String?): List<String> {
    val lower = (instructions ?: "").lowercase()
    val found = mutableListOf<String>()
    if (lower.contains("oven") || lower.contains("bake")) found.add("Oven & baking sheet/dish")
    if (lower.contains("pan") || lower.contains("skillet") || lower.contains("fry") || lower.contains("saute") || lower.contains("sauté")) found.add("Medium skillet or frying pan")
    if (lower.contains("pot") || lower.contains("saucepan") || lower.contains("boil") || lower.contains("simmer")) found.add("Saucepan or cooking pot")
    if (lower.contains("bowl")) found.add("Mixing bowl")
    if (lower.contains("blender") || lower.contains("food processor")) found.add("Blender or food processor")
    if (lower.contains("knife") || lower.contains("chop") || lower.contains("dice") || lower.contains("slice")) found.add("Chef's knife & cutting board")
    if (found.isEmpty()) {
      found.add("Cooking pan or bowl")
      found.add("Chef's knife & cutting board")
    }
    found.add("Measuring spoons & cups")
    return found.distinct()
  }

  private fun mapCategory(strCategory: String?, stepCount: Int, ingredientCount: Int): RecipeCategory {
    val lower = (strCategory ?: "").lowercase()
    return when {
      lower.contains("breakfast") -> RecipeCategory.BREAKFAST_EGGS
      lower.contains("pasta") || lower.contains("dessert") -> RecipeCategory.COMFORT_CLASSICS
      ingredientCount <= 5 -> RecipeCategory.FIVE_INGREDIENTS
      stepCount <= 4 -> RecipeCategory.QUICK_15
      else -> RecipeCategory.COMFORT_CLASSICS
    }
  }

  private fun fallbackDrawableFor(category: String?): Int {
    val lower = (category ?: "").lowercase()
    return when {
      lower.contains("pasta") -> R.drawable.img_recipe_pasta
      lower.contains("breakfast") || lower.contains("dessert") -> R.drawable.img_recipe_pancakes
      lower.contains("chicken") || lower.contains("beef") || lower.contains("pork") || lower.contains("vegetarian") -> R.drawable.img_recipe_stirfry
      else -> R.drawable.img_hero_cooking
    }
  }

  fun toRecipe(item: MealDbItem): Recipe {
    val pairs = item.ingredientPairs()
    val ingredients = pairs.map { (name, meas) ->
      val (amount, unit) = parseMeasure(meas)
      RecipeIngredient(
        name = name,
        baseAmount = amount,
        unit = unit,
        notes = if (meas.isNotBlank() && amount == 0.0) "" else ""
      )
    }
    val steps = splitInstructionsIntoSteps(item.strInstructions)
    val equipment = inferEquipment(item.strInstructions, item.strCategory)
    val estimatedMinutes = (steps.sumOf { it.timerSeconds ?: 180 } / 60).coerceIn(10, 60)
    val prepMins = (estimatedMinutes / 3).coerceAtLeast(5)
    val cookMins = (estimatedMinutes - prepMins).coerceAtLeast(5)

    val difficulty = when {
      steps.size <= 4 && ingredients.size <= 6 -> Difficulty.SUPER_EASY
      steps.size <= 7 -> Difficulty.EASY
      else -> Difficulty.CASUAL
    }

    val originParts = listOfNotNull(
      item.strArea?.takeIf { it.isNotBlank() },
      item.strCategory?.takeIf { it.isNotBlank() }
    )
    val originText = if (originParts.isNotEmpty()) originParts.joinToString(" • ") else "World Kitchen"

    return Recipe(
      id = "mealdb_${item.idMeal}",
      title = item.strMeal.trim(),
      tagline = "$originText recipe adapted into clear beginner steps with timers and Quick Tips.",
      category = mapCategory(item.strCategory, steps.size, ingredients.size),
      difficulty = difficulty,
      prepTimeMinutes = prepMins,
      cookTimeMinutes = cookMins,
      baseServings = 2,
      imageRes = fallbackDrawableFor(item.strCategory),
      equipment = equipment,
      ingredients = ingredients,
      steps = steps,
      mistakesToAvoid = listOf(
        "Read through all ${steps.size} steps and measure your ${ingredients.size} ingredients before turning on the heat.",
        "Taste gently near the final step so you can balance salt or seasoning before serving."
      ),
      whyThisWorks = "Breaking this $originText classic into numbered steps with visual cues makes restaurant-style cooking approachable even on your first try.",
      flavorFixers = listOf(
        "Need brightness? Add a small squeeze of lemon juice or splash of vinegar at the end.",
        "Too salty? Balance with a small splash of water, broth, or creamy dairy."
      ),
      keyPantryItems = ingredients.take(6).map { it.name },
      isAiGenerated = false,
      imageUrl = item.strMealThumb,
      sourceLabel = originText
    )
  }

  fun toAiSuggestion(item: MealDbItem, currentPantry: Set<String>): AiRecipeSuggestion {
    val recipe = toRecipe(item)
    val normalizedPantry = currentPantry.map { it.lowercase() }.toSet()
    val matched = recipe.keyPantryItems.filter { key ->
      normalizedPantry.any { p -> key.lowercase().contains(p) || p.contains(key.lowercase()) }
    }
    val missing = recipe.keyPantryItems.filter { key ->
      normalizedPantry.none { p -> key.lowercase().contains(p) || p.contains(key.lowercase()) }
    }
    return AiRecipeSuggestion(
      id = recipe.id,
      title = recipe.title,
      tagline = recipe.tagline,
      category = recipe.category,
      difficulty = recipe.difficulty,
      prepTimeMinutes = recipe.prepTimeMinutes,
      cookTimeMinutes = recipe.cookTimeMinutes,
      baseServings = recipe.baseServings,
      imageRes = recipe.imageRes,
      equipment = recipe.equipment,
      ingredients = recipe.ingredients,
      steps = recipe.steps,
      mistakesToAvoid = recipe.mistakesToAvoid,
      whyThisWorks = recipe.whyThisWorks,
      flavorFixers = recipe.flavorFixers,
      keyPantryItems = recipe.keyPantryItems,
      matchedPantryItems = matched,
      missingIngredients = missing,
      geminiChefTip = "World Recipe • ${recipe.sourceLabel ?: "Classic"}: Tap Cook Recipe for step-by-step timers, scaling, and Quick Tips!",
      imageUrl = recipe.imageUrl,
      sourceLabel = recipe.sourceLabel
    )
  }
}
