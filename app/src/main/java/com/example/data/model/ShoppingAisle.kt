package com.example.data.model

import com.example.data.local.GroceryItem

enum class ShoppingAisle(val displayName: String, val sortOrder: Int) {
  PRODUCE("Produce", 1),
  DAIRY_EGGS("Dairy & Eggs", 2),
  MEAT_SEAFOOD("Meat & Seafood", 3),
  BAKERY("Bakery & Bread", 4),
  PANTRY("Pantry & Grains", 5),
  SPICES_OILS("Spices, Oils & Sauces", 6),
  OTHER("Other Items", 7)
}

object ShoppingAisleClassifier {

  private val produceKeywords = listOf(
    "garlic", "onion", "tomato", "spinach", "broccoli", "lemon", "lime", "banana",
    "apple", "avocado", "potato", "carrot", "celery", "pepper", "bell pepper",
    "jalapeno", "cilantro", "parsley", "basil", "scallion", "green onion", "ginger",
    "mushroom", "cucumber", "lettuce", "zucchini", "berry", "strawberry", "blueberry",
    "orange", "herb", "chive", "corn", "pea"
  )

  private val dairyEggsKeywords = listOf(
    "egg", "milk", "butter", "cheese", "cheddar", "mozzarella", "parmesan", "cream",
    "yogurt", "sour cream", "ricotta", "feta", "ghee"
  )

  private val meatSeafoodKeywords = listOf(
    "chicken", "beef", "pork", "turkey", "bacon", "sausage", "ham", "salmon",
    "shrimp", "tuna", "fish", "steak", "mince", "ground", "lamb", "thigh", "breast"
  )

  private val bakeryKeywords = listOf(
    "bread", "bun", "roll", "tortilla", "pita", "bagel", "toast", "croissant", "wrap"
  )

  private val pantryKeywords = listOf(
    "pasta", "spaghetti", "noodle", "rice", "flour", "sugar", "oat", "peanut",
    "almond", "cashew", "peanut butter", "honey", "maple", "chocolate", "cocoa",
    "bean", "chickpea", "lentil", "broth", "stock", "tomato paste", "canned",
    "baking powder", "baking soda", "vanilla", "yeast", "cracker", "cereal"
  )

  private val spicesOilsKeywords = listOf(
    "salt", "black pepper", "white pepper", "lemon pepper", "red pepper flake",
    "pepper flake", "crushed red pepper", "cayenne pepper", "peppercorn", "olive oil",
    "oil", "soy sauce", "vinegar", "paprika", "cumin", "oregano", "thyme", "cinnamon",
    "chili", "cayenne", "mustard", "ketchup", "mayo", "mayonnaise", "tahini",
    "worcestershire", "sesame", "seasoning", "spice", "garlic powder", "onion powder"
  )

  fun classify(ingredientName: String): ShoppingAisle {
    val lower = ingredientName.lowercase()
    return when {
      lower.contains("nut butter") || lower.contains("peanut butter") || lower.contains("almond butter") ||
          lower.contains("cashew butter") || lower.contains("sunflower butter") -> ShoppingAisle.PANTRY
      lower.contains("bell pepper") || lower.contains("sweet pepper") || lower.contains("green pepper") ||
          (lower.contains("red pepper") && !lower.contains("flake")) -> ShoppingAisle.PRODUCE
      dairyEggsKeywords.any { lower.contains(it) } -> ShoppingAisle.DAIRY_EGGS
      meatSeafoodKeywords.any { lower.contains(it) } -> ShoppingAisle.MEAT_SEAFOOD
      bakeryKeywords.any { lower.contains(it) } -> ShoppingAisle.BAKERY
      spicesOilsKeywords.any { lower.contains(it) } -> ShoppingAisle.SPICES_OILS
      produceKeywords.any { lower.contains(it) } -> ShoppingAisle.PRODUCE
      pantryKeywords.any { lower.contains(it) } -> ShoppingAisle.PANTRY
      else -> ShoppingAisle.OTHER
    }
  }

  fun groupByAisle(items: List<GroceryItem>): Map<ShoppingAisle, List<GroceryItem>> {
    return items.groupBy { classify(it.name) }
      .toSortedMap(compareBy { it.sortOrder })
  }

  fun formatStructuredChecklist(items: List<GroceryItem>): String {
    if (items.isEmpty()) return "Shopping List is empty."
    val grouped = groupByAisle(items)
    val sb = StringBuilder("CookStart Shopping List\n")
    sb.append("=======================\n\n")
    grouped.forEach { (aisle, aisleItems) ->
      sb.append("${aisle.displayName}:\n")
      aisleItems.forEach { item ->
        val box = if (item.isChecked) "[x]" else "[ ]"
        val qty = if (item.amount.isNotBlank()) " — ${item.amount}" else ""
        val source = if (item.category.isNotBlank() && item.category != "General" && item.category != "Custom") {
          " (${item.category})"
        } else ""
        sb.append("  $box ${item.name}$qty$source\n")
      }
      sb.append("\n")
    }
    return sb.toString().trim()
  }
}
