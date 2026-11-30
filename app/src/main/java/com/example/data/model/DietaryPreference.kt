package com.example.data.model

enum class DietaryPreference(val label: String, val shortBadge: String) {
  VEGAN("Vegan", "Vegan"),
  VEGETARIAN("Vegetarian", "Vegetarian"),
  GLUTEN_FREE("Gluten-Free", "GF"),
  LOW_CARB("Low-Carb", "Low-Carb"),
  DAIRY_FREE("Dairy-Free", "DF"),
  HIGH_PROTEIN("High-Protein", "High Protein")
}

object DietaryClassifier {

  private val meatOrSeafoodRegex = Regex(
    """\b(chicken|beef|pork|bacon|sausage|ham|turkey|lamb|duck|veal|steak|mince|pepperoni|prosciutto|salami|salmon|tuna|shrimp|prawn|fish|cod|tilapia|crab|lobster|anchovy|anchovies|worcestershire|gelatin|meat|venison|chorizo)\b"""
  )

  private val nonDairySubstitutes = listOf(
    "peanut butter", "almond butter", "cashew butter", "sunflower butter", "nut butter",
    "cocoa butter", "shea butter", "coconut milk", "almond milk", "oat milk",
    "soy milk", "cashew milk", "rice milk", "hemp milk", "coconut cream",
    "dairy-free", "dairy free", "vegan cheese", "vegan butter", "nutritional yeast",
    "plant milk", "plant-based milk", "coconut yogurt"
  )

  private val dairyRegex = Regex(
    """\b(milk|butter|cheese|cheddar|mozzarella|parmesan|cream|yogurt|ricotta|feta|ghee|whey|casein|buttermilk|brioche|challah|paneer|halloumi|queso|brie|gouda)\b"""
  )

  private val eggRegex = Regex("""\b(eggs?|egg\s+whites?|egg\s+yolks?|mayonnaise|mayo|custard|aioli)\b""")

  private val glutenFreeGrainTerms = listOf(
    "gluten-free", "gluten free", "almond flour", "coconut flour", "rice flour",
    "chickpea flour", "oat flour", "tapioca flour", "corn flour", "cornstarch",
    "corn starch", "corn tortilla", "rice noodle", "glass noodle", "zucchini noodle",
    "rice pasta", "cauliflower", "tamari"
  )

  private val glutenRegex = Regex(
    """\b(wheat|flour|pasta|spaghetti|penne|fettuccine|linguine|macaroni|noodles?|bread|baguette|sourdough|brioche|challah|buns?|tortillas?|pita|bagels?|croissants?|crackers?|couscous|barley|rye|seitan|panko|breadcrumbs?|soy\s+sauce|ramen)\b"""
  )

  private val lowCarbSafeSubstitutes = listOf(
    "cauliflower rice", "zucchini noodle", "zoodle", "shirataki", "almond flour",
    "coconut flour", "monk fruit", "stevia", "erythritol", "sugar-free", "sugar free",
    "unsweetened", "lettuce wrap"
  )

  private val highCarbRegex = Regex(
    """\b(pasta|spaghetti|penne|fettuccine|linguine|macaroni|noodles?|rice|bread|baguette|sourdough|brioche|buns?|tortillas?|pita|bagels?|croissants?|potato|potatoes|sweet\s+potato|flour|sugar|honey|maple\s+syrup|oats?|oatmeal|cereal|bananas?|cornstarch|chickpeas?|lentils?|black\s+beans?|beans|quinoa|couscous|pizza|ramen|cracker|crackers)\b"""
  )

  private val highProteinRegex = Regex(
    """\b(chicken|beef|pork|turkey|salmon|tuna|shrimp|fish|steak|eggs?|tofu|tempeh|edamame|chickpeas?|lentils?|black\s+beans?|greek\s+yogurt|cottage\s+cheese|peanuts?|peanut\s+butter|almonds?|almond\s+butter|protein|quinoa)\b"""
  )

  private fun sanitizeForDairyCheck(text: String): String {
    var result = text.lowercase()
    nonDairySubstitutes.forEach { safe ->
      result = result.replace(safe, " ")
    }
    return result
  }

  private fun sanitizeForGlutenCheck(text: String): String {
    var result = text.lowercase()
    glutenFreeGrainTerms.forEach { safe ->
      result = result.replace(safe, " ")
    }
    return result
  }

  private fun sanitizeForLowCarbCheck(text: String): String {
    var result = text.lowercase()
    lowCarbSafeSubstitutes.forEach { safe ->
      result = result.replace(safe, " ")
    }
    return result
  }

  private fun isOptionalAnimalIngredient(ingredient: RecipeIngredient, targetRegex: Regex): Boolean {
    val nameLower = ingredient.name.lowercase()
    val notesLower = ingredient.notes.lowercase()
    // If marked optional (e.g., optional cheese garnish or optional honey)
    if (notesLower.contains("optional") && !nameLower.contains("egg")) {
      return true
    }
    // If explicit vegan/plant alternative is listed alongside ("Olive Oil or Butter", "Honey or Maple Syrup")
    if (nameLower.contains(" or ") && (
        nameLower.contains("olive oil") ||
            nameLower.contains("maple") ||
            nameLower.contains("almond") ||
            nameLower.contains("oat") ||
            nameLower.contains("coconut") ||
            nameLower.contains("tahini") ||
            nameLower.contains("flax")
        )
    ) {
      val parts = nameLower.split(" or ")
      if (parts.any { !targetRegex.containsMatchIn(it) && !dairyRegex.containsMatchIn(sanitizeForDairyCheck(it)) }) {
        return true
      }
    }
    return false
  }

  fun matchingPreferences(recipe: Recipe): Set<DietaryPreference> {
    return matchingPreferences(recipe.title, recipe.sourceLabel, recipe.ingredients)
  }

  fun matchingPreferences(
    title: String,
    sourceLabel: String?,
    ingredients: List<RecipeIngredient>
  ): Set<DietaryPreference> {
    if (ingredients.isEmpty()) return emptySet()

    val hasMeatOrSeafood = ingredients.any { ing ->
      val combined = "${ing.name} ${ing.notes}".lowercase()
      val isMeat = meatOrSeafoodRegex.containsMatchIn(combined)
      isMeat && !isOptionalAnimalIngredient(ing, meatOrSeafoodRegex)
    }

    val hasDairy = ingredients.any { ing ->
      val sanitized = sanitizeForDairyCheck(ing.name)
      val containsDairy = dairyRegex.containsMatchIn(sanitized)
      containsDairy && !isOptionalAnimalIngredient(ing, dairyRegex)
    }

    val hasEggs = ingredients.any { ing ->
      val lower = ing.name.lowercase()
      !lower.contains("flax egg") && !lower.contains("vegan") && eggRegex.containsMatchIn(lower)
    }

    val hasHoneyOnly = ingredients.any { ing ->
      val lower = ing.name.lowercase()
      val notes = ing.notes.lowercase()
      lower.contains("honey") &&
          !lower.contains("maple") &&
          !lower.contains("agave") &&
          !notes.contains("optional")
    }

    val hasGluten = ingredients.any { ing ->
      val sanitized = sanitizeForGlutenCheck(ing.name)
      glutenRegex.containsMatchIn(sanitized)
    }

    val hasHighCarb = ingredients.any { ing ->
      val notesLower = ing.notes.lowercase()
      if (notesLower.contains("optional")) return@any false
      val sanitized = sanitizeForLowCarbCheck(ing.name)
      highCarbRegex.containsMatchIn(sanitized)
    }

    val hasHighProtein = ingredients.any { ing ->
      val lower = ing.name.lowercase()
      highProteinRegex.containsMatchIn(lower)
    }

    val prefs = mutableSetOf<DietaryPreference>()
    val sourceLower = sourceLabel?.lowercase().orEmpty()
    val titleLower = title.lowercase()

    val isVegan = (!hasMeatOrSeafood && !hasDairy && !hasEggs && !hasHoneyOnly) ||
        (sourceLower.contains("vegan") && !hasMeatOrSeafood && !hasEggs)
    val isVegetarian = isVegan || !hasMeatOrSeafood || sourceLower.contains("vegetarian")
    val isDairyFree = !hasDairy
    val isGlutenFree = !hasGluten || titleLower.contains("gluten-free")
    val isLowCarb = !hasHighCarb || titleLower.contains("low-carb")

    if (isVegan) prefs.add(DietaryPreference.VEGAN)
    if (isVegetarian) prefs.add(DietaryPreference.VEGETARIAN)
    if (isGlutenFree) prefs.add(DietaryPreference.GLUTEN_FREE)
    if (isLowCarb) prefs.add(DietaryPreference.LOW_CARB)
    if (isDairyFree) prefs.add(DietaryPreference.DAIRY_FREE)
    if (hasHighProtein) prefs.add(DietaryPreference.HIGH_PROTEIN)

    return prefs
  }

  fun matchesAll(recipe: Recipe, required: Set<DietaryPreference>): Boolean {
    if (required.isEmpty()) return true
    val matched = matchingPreferences(recipe)
    return required.all { it in matched }
  }

  fun matchesAll(
    title: String,
    sourceLabel: String?,
    ingredients: List<RecipeIngredient>,
    required: Set<DietaryPreference>
  ): Boolean {
    if (required.isEmpty()) return true
    val matched = matchingPreferences(title, sourceLabel, ingredients)
    return required.all { it in matched }
  }
}
