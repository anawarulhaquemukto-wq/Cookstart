package com.example.data.repository

import com.example.R
import com.example.data.model.DietaryClassifier
import com.example.data.model.DietaryPreference
import com.example.data.model.Difficulty
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.model.RecipeIngredient
import com.example.data.model.RecipeStep
import com.example.data.remote.MealDbRecipeMapper
import com.example.data.remote.TheMealDbApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

data class AiRecipeSuggestion(
  val id: String,
  val title: String,
  val tagline: String,
  val category: RecipeCategory,
  val difficulty: Difficulty,
  val prepTimeMinutes: Int,
  val cookTimeMinutes: Int,
  val baseServings: Int,
  val imageRes: Int,
  val equipment: List<String>,
  val ingredients: List<RecipeIngredient>,
  val steps: List<RecipeStep>,
  val mistakesToAvoid: List<String>,
  val whyThisWorks: String,
  val flavorFixers: List<String> = emptyList(),
  val keyPantryItems: List<String> = emptyList(),
  val matchedPantryItems: List<String> = emptyList(),
  val missingIngredients: List<String> = emptyList(),
  val geminiChefTip: String = "",
  val imageUrl: String? = null,
  val sourceLabel: String? = null
) {
  val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes

  val dietaryTags: Set<DietaryPreference>
    get() = DietaryClassifier.matchingPreferences(title, sourceLabel, ingredients)

  val pantryMatchPercent: Int
    get() {
      val total = keyPantryItems.size
      if (total == 0) return 100
      return ((matchedPantryItems.size.toDouble() / total) * 100).toInt().coerceIn(0, 100)
    }

  fun toRecipe(): Recipe {
    return Recipe(
      id = id,
      title = title,
      tagline = tagline,
      category = category,
      difficulty = difficulty,
      prepTimeMinutes = prepTimeMinutes,
      cookTimeMinutes = cookTimeMinutes,
      baseServings = baseServings,
      imageRes = imageRes,
      equipment = equipment,
      ingredients = ingredients,
      steps = steps,
      mistakesToAvoid = mistakesToAvoid,
      whyThisWorks = whyThisWorks,
      flavorFixers = flavorFixers,
      keyPantryItems = keyPantryItems,
      isAiGenerated = true,
      imageUrl = imageUrl,
      sourceLabel = sourceLabel
    )
  }
}

interface GeminiRecipeService {
  fun suggestLocalInstant(
    query: String,
    currentPantry: Set<String>,
    maxMinutes: Int? = null,
    difficulty: Difficulty? = null,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): List<AiRecipeSuggestion>

  suspend fun suggestRecipes(
    query: String,
    currentPantry: Set<String>,
    maxMinutes: Int? = null,
    difficulty: Difficulty? = null,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): Result<List<AiRecipeSuggestion>>
}

class CuratedGeminiRecipeService(
  private val repository: RecipeRepository,
  private val mealDbApi: TheMealDbApi? = null
) : GeminiRecipeService {

  private val libraryAiRecipes = listOf(
    AiRecipeSuggestion(
      id = "ai_garlic_herb_butter_rice",
      title = "Fragrant Garlic Herb Butter Rice",
      tagline = "Turns plain white rice into a savory, glossy comfort bowl in just 10 minutes.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 3,
      cookTimeMinutes = 8,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Small or medium skillet", "Wooden spatula or spoon"),
      ingredients = listOf(
        RecipeIngredient("Cooked Rice (fresh or leftover)", 2.0, "cups", "cold or day-old separates best"),
        RecipeIngredient("Butter", 2.0, "tbsp", "unsalted preferred"),
        RecipeIngredient("Garlic", 3.0, "cloves", "thinly minced"),
        RecipeIngredient("Soy Sauce", 1.0, "tbsp", "adds umami richness"),
        RecipeIngredient("Black Pepper", 0.25, "tsp", "freshly cracked"),
        RecipeIngredient("Salt", 0.25, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Melt Butter & Sauté Garlic",
          instruction = "Place skillet over MEDIUM-LOW heat. Add 1 tbsp butter and minced garlic. Stir gently for 60 seconds until fragrant and very pale golden.",
          visualCue = "Small bubbling around garlic bits; sweet garlic aroma.",
          timerSeconds = 60,
          beginnerAlert = "Watch closely! Minced garlic can burn in under 30 seconds if the stove is on high.",
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Butter (1 tbsp)", "Garlic (3 cloves)")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Toss in Rice & Break Clumps",
          instruction = "Turn heat up to MEDIUM. Add cooked rice and remaining 1 tbsp butter. Use your spoon to gently press and break up cold rice clumps.",
          visualCue = "All rice grains become coated in butter and glisten with a light sheen.",
          timerSeconds = 120,
          beginnerAlert = "Use gentle slicing motions with the spatula rather than smashing down.",
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Rice", "Remaining butter")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Drizzle Soy Sauce & Crisp",
          instruction = "Drizzle soy sauce around the rim of the pan so it sizzles, then fold into the rice with black pepper and a pinch of salt. Let it rest untouched for 1 minute for light crispy edges.",
          visualCue = "Rice turns an even amber color with subtle golden toasted edges.",
          timerSeconds = 120,
          beginnerAlert = "Pouring sauce along the pan edge caramelizes the sugars for extra depth.",
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Soy sauce", "Black pepper", "Salt")
        )
      ),
      mistakesToAvoid = listOf(
        "Using freshly cooked steaming hot rice without letting steam escape first makes it gummy.",
        "High stove heat will scorch the garlic before the rice is warmed."
      ),
      whyThisWorks = "Coating cooked starch grains with fat before adding liquid prevents sogginess and seals in moisture.",
      flavorFixers = listOf(
        "Too dry? Fold in an extra pat of melted butter or a spoonful of broth.",
        "Needs brightness? Squeeze 3 drops of fresh lemon juice or sliced scallions."
      ),
      keyPantryItems = listOf("Rice", "Butter", "Garlic", "Soy Sauce"),
      geminiChefTip = "Gemini Insight: If you only have day-old cold rice in your fridge, this recipe uses the higher starch surface to give you restaurant-style wok-charred flavor with zero fuss."
    ),

    AiRecipeSuggestion(
      id = "ai_cheesy_egg_fold",
      title = "Velvety Cheesy Egg Fold",
      tagline = "Soft, custardy eggs folded gently around melted cheddar with zero browning.",
      category = RecipeCategory.BREAKFAST_EGGS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 2,
      cookTimeMinutes = 4,
      baseServings = 1,
      imageRes = R.drawable.img_recipe_pancakes,
      equipment = listOf("Small non-stick pan", "Heat-safe silicone spatula", "Fork or small whisk"),
      ingredients = listOf(
        RecipeIngredient("Eggs", 3.0, "whole", "large"),
        RecipeIngredient("Butter", 1.0, "tbsp", "cold"),
        RecipeIngredient("Cheddar or Mozzarella Cheese", 3.0, "tbsp", "shredded"),
        RecipeIngredient("Milk", 1.0, "tbsp", "optional for lighter curds"),
        RecipeIngredient("Salt & Black Pepper", 0.25, "tsp", "pinch")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Whisk Eggs Thoroughly",
          instruction = "Crack eggs into a bowl with milk and a tiny pinch of salt. Whisk vigorously for 30 seconds until completely uniform with no streaks of white.",
          visualCue = "Smooth, pale yellow liquid with micro-bubbles on top.",
          timerSeconds = 30,
          beginnerAlert = "Whisking incorporates air and blends the albumen, ensuring velvety tender curds.",
          equipmentNeeded = "Bowl, Fork",
          stepIngredients = listOf("Eggs", "Milk", "Salt")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Low Heat Gentle Push",
          instruction = "Melt butter in non-stick pan over LOW heat. Pour in eggs. Wait 20 seconds, then use your spatula to slowly push curds from the outer edge towards the center.",
          visualCue = "Soft ribbons of egg begin forming while the top stays wet and creamy.",
          timerSeconds = 90,
          beginnerAlert = "Keep heat low! High heat squeezes water out of eggs, making them rubbery.",
          equipmentNeeded = "Pan, Spatula",
          stepIngredients = listOf("Butter", "Whisked eggs")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Sprinkle Cheese & Fold",
          instruction = "When eggs are 80% set but still glossy, sprinkle cheese across the center. Turn OFF the stove and fold one side over. The residual pan heat will melt the cheese in 30 seconds.",
          visualCue = "Cheese stretches smoothly and eggs stay moist and custardy.",
          timerSeconds = 30,
          beginnerAlert = "Remove pan from the heat source while it still looks slightly underdone — eggs carry over cook!",
          equipmentNeeded = "Pan",
          stepIngredients = listOf("Cheese", "Black pepper")
        )
      ),
      mistakesToAvoid = listOf(
        "Cooking on medium or high heat which browns and dries out eggs.",
        "Over-stirring into tiny dry pebbles instead of sweeping broad, silky ribbons."
      ),
      whyThisWorks = "Eggs coagulate between 144°F and 158°F. Gentle residual heat yields soft protein gel rather than tough fibrous strands.",
      flavorFixers = listOf(
        "Too rich? Top with fresh chives, dill, or a dash of hot sauce.",
        "Needs salt? Season after plating to avoid weeping."
      ),
      keyPantryItems = listOf("Eggs", "Butter", "Cheese", "Milk"),
      geminiChefTip = "Gemini Insight: The secret to diner-quality eggs is removing them from the stove 30 seconds before you think they are done. Residual pan heat finishes the melt perfectly."
    ),

    AiRecipeSuggestion(
      id = "ai_crispy_garlic_cheese_toast",
      title = "Pan-Seared Golden Garlic Toast",
      tagline = "Crisp golden sourdough with rich garlic herb butter and gooey melted center.",
      category = RecipeCategory.FIVE_INGREDIENTS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 3,
      cookTimeMinutes = 6,
      baseServings = 2,
      imageRes = R.drawable.img_hero_cooking,
      equipment = listOf("Heavy skillet (cast iron or non-stick)", "Spatula"),
      ingredients = listOf(
        RecipeIngredient("Bread Slices", 4.0, "slices", "sourdough, sandwich bread, or baguette"),
        RecipeIngredient("Butter", 2.0, "tbsp", "softened at room temperature"),
        RecipeIngredient("Garlic", 2.0, "cloves", "grated or finely minced"),
        RecipeIngredient("Cheese", 0.5, "cup", "cheddar, mozzarella, or jack"),
        RecipeIngredient("Olive Oil", 1.0, "tsp", "optional to crisp bread"),
        RecipeIngredient("Black Pepper", 0.25, "tsp", "freshly ground")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Mix Quick Garlic Butter",
          instruction = "In a small cup, mash softened butter with minced garlic and a pinch of black pepper into an easy spreadable paste.",
          visualCue = "Evenly flecked, creamy garlic butter.",
          timerSeconds = 60,
          equipmentNeeded = "Small cup, Spoon",
          stepIngredients = listOf("Butter", "Garlic", "Black pepper")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Spread & Assemble",
          instruction = "Spread garlic butter liberally on one side of each bread slice. Place two slices butter-side DOWN in your cold skillet, then layer cheese on top. Cap with remaining slices, butter-side UP.",
          visualCue = "Both outer faces are covered edge-to-edge in garlic butter.",
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Bread", "Cheese", "Garlic butter")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Low-and-Slow Golden Sear",
          instruction = "Turn heat to MEDIUM-LOW. Cook for 3-4 minutes until bottom is deep golden. Flip with spatula and toast other side for 2-3 minutes until cheese melts completely.",
          visualCue = "Audible crunch when tapping the bread crust; gooey melted cheese seams.",
          timerSeconds = 210,
          beginnerAlert = "Do not rush with high heat! Bread will char before the cheese in the middle has a chance to liquefy.",
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = emptyList()
        )
      ),
      mistakesToAvoid = listOf(
        "Stove turned too high, scorching bread crust while cheese stays cold.",
        "Skipping butter on the edges leaves dry cardboard crusts."
      ),
      whyThisWorks = "Butter's milk solids brown at low temperatures into nuttiness (Maillard reaction), creating superior crunch compared to dry toasting.",
      flavorFixers = listOf(
        "Serve with warm tomato soup or a side salad for a complete comfort meal.",
        "Add a pinch of oregano or chili flakes for pizzeria flair."
      ),
      keyPantryItems = listOf("Bread", "Butter", "Garlic", "Cheese"),
      geminiChefTip = "Gemini Insight: Spreading the fat edge-to-edge creates a continuous thermal seal against the pan, guaranteeing an unbroken, ultra-crispy crust."
    ),

    AiRecipeSuggestion(
      id = "ai_one_pan_skillet_chicken_pepper",
      title = "Sizzling 15-Min Chicken & Bell Pepper Skillet",
      tagline = "Juicy tender chicken strips seared with sweet onions and bell peppers in a savory glaze.",
      category = RecipeCategory.ONE_PAN,
      difficulty = Difficulty.EASY,
      prepTimeMinutes = 6,
      cookTimeMinutes = 9,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Large frying pan or skillet", "Chef knife & cutting board", "Tongs"),
      ingredients = listOf(
        RecipeIngredient("Chicken Breast", 1.0, "large", "sliced into thin 1/2-inch strips"),
        RecipeIngredient("Bell Pepper", 1.0, "whole", "sliced into strips"),
        RecipeIngredient("Onion", 0.5, "medium", "sliced into crescent moons"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Olive Oil", 1.5, "tbsp", "for searing"),
        RecipeIngredient("Soy Sauce", 1.5, "tbsp", "flavor base"),
        RecipeIngredient("Honey or Maple Syrup", 1.0, "tsp", "balances savory heat"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "for seasoning")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Pat Dry & Season Chicken",
          instruction = "Pat chicken strips dry with paper towel. Season all over with salt and black pepper.",
          visualCue = "Dry meat surface ensures crisp browning rather than boiling in trapped liquid.",
          timerSeconds = 60,
          beginnerAlert = "Moisture is the enemy of browning! Always pat meat dry before it hits hot oil.",
          equipmentNeeded = "Cutting board, Paper towel",
          stepIngredients = listOf("Chicken breast", "Salt", "Black pepper")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "High-Heat Sear Chicken",
          instruction = "Heat 1 tbsp oil in skillet over MEDIUM-HIGH until shimmering. Lay chicken strips flat in a single layer. Sear untouched for 3 minutes until golden brown, then flip for 2 minutes. Transfer to plate.",
          visualCue = "Deep golden caramelized crust on the bottom face.",
          timerSeconds = 300,
          beginnerAlert = "Don't crowd the pan or stir constantly. Let the chicken sit so the crust forms.",
          equipmentNeeded = "Skillet, Tongs",
          stepIngredients = listOf("Chicken", "Olive oil")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Sauté Veggies & Glaze",
          instruction = "Add remaining 0.5 tbsp oil to pan. Toss in bell peppers and onions. Sauté for 3 minutes until tender-crisp. Return chicken to pan, add garlic, soy sauce, and honey. Toss for 1 minute until glazed.",
          visualCue = "Glossy sauce bubbling and coating all chicken and pepper pieces.",
          timerSeconds = 240,
          beginnerAlert = "Veggies cook very fast in the hot pan. Keep them moving with tongs.",
          equipmentNeeded = "Skillet, Tongs",
          stepIngredients = listOf("Bell pepper", "Onion", "Garlic", "Soy sauce", "Honey")
        )
      ),
      mistakesToAvoid = listOf(
        "Crowding the pan creates steam and prevents chicken from searing golden.",
        "Overcooking chicken strips beyond 6-7 minutes total will make them stringy."
      ),
      whyThisWorks = "Cooking chicken first at high heat locks in juices, while briefly finishing with vegetables keeps peppers vibrant and crunchy.",
      flavorFixers = listOf(
        "Too salty? Add a splash of water or a squeeze of fresh lime.",
        "Too bland? Add 1/2 tsp garlic powder or red pepper flakes."
      ),
      keyPantryItems = listOf("Chicken Breast", "Bell Pepper", "Onion", "Garlic", "Soy Sauce", "Olive Oil"),
      geminiChefTip = "Gemini Insight: Slicing chicken across the muscle grain keeps every bite tender and halves the cooking time compared to whole breasts."
    ),

    AiRecipeSuggestion(
      id = "ai_creamy_tomato_pasta_skillet",
      title = "Quick Rustic Tomato & Garlic Butter Penne",
      tagline = "Bright savory tomato sauce softened with melted butter and grated cheese.",
      category = RecipeCategory.COMFORT_CLASSICS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 11,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_pasta,
      equipment = listOf("Pot for pasta", "Large skillet", "Colander", "Mug"),
      ingredients = listOf(
        RecipeIngredient("Pasta (Penne or Spaghetti)", 200.0, "g", "half box"),
        RecipeIngredient("Tomato Sauce", 1.0, "cup", "canned or jarred marinara/passata"),
        RecipeIngredient("Butter", 2.0, "tbsp", "softens tomato acidity"),
        RecipeIngredient("Garlic", 3.0, "cloves", "thinly sliced"),
        RecipeIngredient("Olive Oil", 1.0, "tbsp", "base fat"),
        RecipeIngredient("Cheese (Parmesan or Cheddar)", 0.25, "cup", "grated"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Boil Pasta in Salted Water",
          instruction = "Boil pasta in vigorously boiling salted water for 9 minutes. Before draining, scoop out 1/2 cup pasta cooking water in your mug.",
          visualCue = "Firm yet tender bite (al dente).",
          timerSeconds = 540,
          equipmentNeeded = "Pot, Mug",
          stepIngredients = listOf("Pasta", "Salt")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Gently Infuse Garlic Butter",
          instruction = "In skillet, warm olive oil and 1 tbsp butter over MEDIUM heat. Sauté sliced garlic for 90 seconds until fragrant.",
          visualCue = "Garlic turns pale blonde and aroma fills the kitchen.",
          timerSeconds = 90,
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Olive oil", "Butter", "Garlic")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Simmer Sauce & Fold Pasta",
          instruction = "Pour in tomato sauce and 1/4 cup reserved pasta water. Simmer on medium-low for 3 minutes. Stir in drained pasta, remaining 1 tbsp butter, and cheese. Toss until glossy.",
          visualCue = "Sauce clings smoothly to the pasta tubes rather than pooling as watery liquid.",
          timerSeconds = 180,
          equipmentNeeded = "Skillet, Tongs",
          stepIngredients = listOf("Tomato sauce", "Pasta water", "Drained pasta", "Cheese", "Remaining butter")
        )
      ),
      mistakesToAvoid = listOf(
        "Rinsing pasta washes off the starch needed for the sauce to stick.",
        "Boiling tomato sauce violently causes messy kitchen splatters; keep heat at a gentle simmer."
      ),
      whyThisWorks = "Melting cold butter into warm tomato sauce mellows harsh acidity and naturally thickens the sauce without flour.",
      flavorFixers = listOf(
        "Too acidic? 1/4 tsp sugar or an extra pat of butter neutralizes acid instantly.",
        "Too thick? Splash 2 tablespoons of warm pasta water."
      ),
      keyPantryItems = listOf("Pasta", "Tomato Sauce", "Garlic", "Butter", "Cheese", "Olive Oil"),
      geminiChefTip = "Gemini Insight: Italian chefs finish tomato sauces with a knob of cold butter off the heat (called mantecare) — it turns basic jarred sauce into restaurant silkiness."
    ),

    AiRecipeSuggestion(
      id = "ai_comfort_skillet_beef_hash",
      title = "Speedy Cheesy Beef & Onion Skillet Hash",
      tagline = "Savory browned beef, tender caramelized onions, and gooey melted cheese in 15 minutes.",
      category = RecipeCategory.COMFORT_CLASSICS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 4,
      cookTimeMinutes = 11,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Large non-stick skillet", "Spatula"),
      ingredients = listOf(
        RecipeIngredient("Ground Beef", 250.0, "g", "lean or regular"),
        RecipeIngredient("Onion", 1.0, "medium", "diced"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Cheese", 0.5, "cup", "shredded cheddar or mozzarella"),
        RecipeIngredient("Soy Sauce or Worcestershire", 1.0, "tbsp", "enhances beef umami"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Brown Ground Beef",
          instruction = "Heat dry skillet over MEDIUM-HIGH heat. Add ground beef, breaking into chunks with your spatula. Let sear undisturbed for 3 minutes for deep browning, then stir.",
          visualCue = "Rich deep brown crust on the bottom bits.",
          timerSeconds = 240,
          beginnerAlert = "Ground beef releases its own fat, so you don't need extra oil to start.",
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = listOf("Ground beef")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Sauté Onions in Beef Drippings",
          instruction = "Push beef to one side of the pan. Add diced onions and garlic to the rendered fat. Sauté for 3 minutes until onions turn translucent and sweet.",
          visualCue = "Onions soften and pick up the golden brown beef fond from the pan.",
          timerSeconds = 180,
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = listOf("Onion", "Garlic")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Season & Melt Cheese",
          instruction = "Mix beef and onions together. Stir in soy sauce, salt, and black pepper. Turn off heat, scatter cheese evenly across the top, and cover with a lid or foil for 2 minutes to melt.",
          visualCue = "Gooey molten cheese blanket over savory beef hash.",
          timerSeconds = 120,
          equipmentNeeded = "Skillet, Lid",
          stepIngredients = listOf("Soy sauce", "Cheese", "Salt", "Black pepper")
        )
      ),
      mistakesToAvoid = listOf(
        "Constantly mashing and stirring ground beef prevents it from caramelizing.",
        "Over-draining all fat removes flavorful pan drippings that soften the onions."
      ),
      whyThisWorks = "Caramelizing meat sugars through direct high-heat pan contact builds deep savory flavor without complex spices.",
      flavorFixers = listOf(
        "Serve over toast, wrapped in warm tortillas, or spooned onto rice.",
        "Add hot sauce or pickled jalapeños for a spicy kick."
      ),
      keyPantryItems = listOf("Ground Beef", "Onion", "Garlic", "Cheese", "Soy Sauce"),
      geminiChefTip = "Gemini Insight: Sautéing onions directly in the meat drippings absorbs the browned sugars (fond) from the pan, saving dishes and amplifying savoriness."
    ),

    AiRecipeSuggestion(
      id = "ai_golden_fluffy_french_toast",
      title = "Custard-Dipped Golden French Toast",
      tagline = "Crisp buttery exterior with an airy, pillowy custard center sweetened with honey.",
      category = RecipeCategory.BREAKFAST_EGGS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 4,
      cookTimeMinutes = 6,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_pancakes,
      equipment = listOf("Wide shallow dish or pie plate", "Frying pan", "Spatula"),
      ingredients = listOf(
        RecipeIngredient("Bread Slices", 4.0, "thick slices", "brioche, white, or challah"),
        RecipeIngredient("Eggs", 2.0, "whole", "large"),
        RecipeIngredient("Milk", 0.5, "cup", "whole or 2%"),
        RecipeIngredient("Butter", 2.0, "tbsp", "for frying"),
        RecipeIngredient("Honey or Maple Syrup", 1.0, "tbsp", "in custard batter"),
        RecipeIngredient("Salt", 0.125, "tsp", "pinch to balance sweetness")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Whisk Silky Custard",
          instruction = "In a shallow dish, whisk eggs, milk, honey, and pinch of salt until thoroughly blended and froth appears.",
          visualCue = "Pale uniform golden custard.",
          timerSeconds = 45,
          equipmentNeeded = "Shallow dish, Whisk",
          stepIngredients = listOf("Eggs", "Milk", "Honey", "Salt")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Dip Bread (10 Sec Per Side)",
          instruction = "Place bread slices into custard. Let soak 10 seconds per side so bread absorbs liquid without collapsing into mush.",
          visualCue = "Bread feels noticeably heavier but still holds its shape.",
          timerSeconds = 30,
          beginnerAlert = "Do not leave bread sitting in liquid too long or it will fall apart when transferred.",
          equipmentNeeded = "Shallow dish",
          stepIngredients = listOf("Bread", "Custard")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Pan Fry Until Amber Crisp",
          instruction = "Melt 1 tbsp butter in skillet over MEDIUM heat. Lay soaked bread in pan. Cook 3 minutes until golden brown, flip, add remaining butter, and cook 2-3 minutes more.",
          visualCue = "Crust is deeply golden with fragrant toasted butter aroma; center puffs slightly.",
          timerSeconds = 300,
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = listOf("Butter")
        )
      ),
      mistakesToAvoid = listOf(
        "Frying on high heat cooks the outside before the egg center is set, resulting in raw custard inside.",
        "Skipping salt in sweet custard makes the flavor flat."
      ),
      whyThisWorks = "The ratio of 1 egg to 1/4 cup milk forms an ideal custard that coagulates gently while keeping the bread crumb tender.",
      flavorFixers = listOf(
        "Dust with powdered sugar or cinnamon.",
        "Serve with fresh berries or warm maple syrup."
      ),
      keyPantryItems = listOf("Bread", "Eggs", "Milk", "Butter", "Honey / Maple Syrup"),
      geminiChefTip = "Gemini Insight: Slightly stale or dry bread absorbs the custard better without getting soggy. If your bread is fresh, let it sit out on the counter for 15 minutes before dipping."
    ),

    AiRecipeSuggestion(
      id = "ai_crispy_sauteed_garlic_broccoli",
      title = "Crisp-Tender Sautéed Garlic Broccoli",
      tagline = "Vibrant green broccoli florets charred with garlic and finished with savory cheese.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 4,
      cookTimeMinutes = 7,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Skillet with lid", "Chef knife", "Tongs"),
      ingredients = listOf(
        RecipeIngredient("Broccoli", 1.0, "large crown", "cut into bite-sized florets"),
        RecipeIngredient("Garlic", 3.0, "cloves", "thinly sliced"),
        RecipeIngredient("Olive Oil", 1.5, "tbsp", "for frying"),
        RecipeIngredient("Butter", 1.0, "tbsp", "for richness"),
        RecipeIngredient("Water", 3.0, "tbsp", "to steam"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste"),
        RecipeIngredient("Cheese (Parmesan)", 2.0, "tbsp", "optional grated")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "High Heat Char Florets",
          instruction = "Heat olive oil in skillet over MEDIUM-HIGH until shimmering. Add dry broccoli florets. Sear undisturbed for 2 minutes to get light roasted char.",
          visualCue = "Bottom tips turn golden brown and smell nutty.",
          timerSeconds = 120,
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Broccoli", "Olive oil")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Steam with Water & Cover",
          instruction = "Add 3 tablespoons of water to skillet (it will sizzle loudly!) and immediately cover with lid. Steam for 3 minutes until bright emerald green.",
          visualCue = "Broccoli turns vibrant green and a fork pierces stems with slight resistance.",
          timerSeconds = 180,
          beginnerAlert = "Stand back slightly when adding water to avoid steam splatters.",
          equipmentNeeded = "Skillet, Lid",
          stepIngredients = listOf("Water")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Gloss with Garlic Butter",
          instruction = "Remove lid. Let excess moisture evaporate for 30 seconds. Add butter and sliced garlic. Toss for 1 minute until butter coats florets and garlic is fragrant.",
          visualCue = "Glossy florets glistening with melted garlic butter.",
          timerSeconds = 90,
          equipmentNeeded = "Skillet, Tongs",
          stepIngredients = listOf("Butter", "Garlic", "Salt", "Black pepper", "Cheese")
        )
      ),
      mistakesToAvoid = listOf(
        "Boiling broccoli in too much water makes it soggy, waterlogged, and dull green.",
        "Adding garlic at the start burns it during the high-heat searing phase."
      ),
      whyThisWorks = "The sear-and-steam method gives you the caramelized edges of roasting with the speed and juiciness of steaming in just 7 minutes.",
      flavorFixers = listOf(
        "Squeeze fresh lemon juice over hot broccoli to brighten the flavor.",
        "Add red pepper flakes for spicy garlic crunch."
      ),
      keyPantryItems = listOf("Broccoli", "Garlic", "Olive Oil", "Butter", "Cheese"),
      geminiChefTip = "Gemini Insight: Searing first builds flavor, while trapped steam quickly cooks the thick stems without turning the delicate florets to mush."
    ),

    AiRecipeSuggestion(
      id = "ai_homemade_peanut_butter",
      title = "Homemade Creamy Roasted Peanut Butter",
      tagline = "Rich, silky, 100% real peanut butter made from scratch in 8 minutes — no stabilizers needed.",
      category = RecipeCategory.FIVE_INGREDIENTS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 2,
      cookTimeMinutes = 6,
      baseServings = 8,
      imageRes = R.drawable.img_hero_cooking,
      equipment = listOf(
        "Food processor or high-speed blender",
        "Silicone or rubber spatula",
        "Baking sheet (only if roasting raw peanuts)",
        "Clean glass jar with lid for storage"
      ),
      ingredients = listOf(
        RecipeIngredient("Roasted Unsalted Peanuts", 2.0, "cups", "about 280g; warm peanuts blend twice as fast!", "If starting with raw peanuts, roast at 350°F for 10 mins first"),
        RecipeIngredient("Salt", 0.5, "tsp", "fine sea salt or kosher salt", "Skip if your peanuts are already salted"),
        RecipeIngredient("Honey or Maple Syrup", 1.0, "tbsp", "optional, for classic sweet-savory balance"),
        RecipeIngredient("Neutral Oil (Peanut or Canola)", 1.0, "tbsp", "optional, only if you want extra pourable smoothness")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Warm Peanuts for Fast Oil Release",
          instruction = "Place peanuts into your food processor bowl. If your peanuts are cold from the pantry, warm them in a dry skillet over medium-low heat for 2 minutes first so their natural oils flow easily.",
          visualCue = "Peanuts smell deeply nutty and feel slightly warm to the touch.",
          timerSeconds = 120,
          beginnerAlert = "Never skip warming cold nuts if you have a basic blender — warm oil blends effortlessly!",
          equipmentNeeded = "Food processor or blender",
          stepIngredients = listOf("Peanuts (2 cups)"),
          techniqueName = "Oil Release Warming",
          quickTip = "Warm nuts release their natural fats faster, cutting total blending time in half and saving your blender motor from overheating."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Process Stage 1: Crumbly Meal to Clumpy Ball",
          instruction = "Blend peanuts continuously for 2 minutes. They will first turn into fine sandy crumbs, then suddenly clump into a thick, dry-looking dough ball. Stop and scrape down the sides with your spatula.",
          visualCue = "Peanuts look like damp sand and then stick together in a thick paste ball.",
          timerSeconds = 120,
          beginnerAlert = "Don't panic when it looks dry and clumpy at minute 2 — this happens right before the oils break free!",
          equipmentNeeded = "Food processor, Silicone spatula",
          stepIngredients = listOf("Peanuts"),
          techniqueName = "Scraping & Pulsing",
          quickTip = "Every 45-60 seconds, pause the machine and scrape the walls and under the blade so no unblended chunks hide in the corners."
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Process Stage 2: Smooth & Glossy Transformation",
          instruction = "Keep blending for another 2-3 minutes. Suddenly the dry ball will collapse into a shiny, creamy swirl! Stop, add salt (and honey/oil if desired), and blend 30 seconds more until velvety smooth.",
          visualCue = "Silky, glossy ribbon swirls that slowly level out when you stop the blade.",
          timerSeconds = 180,
          beginnerAlert = "Wait until the peanut butter is ALREADY smooth before adding honey — adding liquid honey too early can make it seize up!",
          equipmentNeeded = "Food processor",
          stepIngredients = listOf("Salt (1/2 tsp)", "Honey (optional)", "Neutral oil (optional)"),
          techniqueName = "Emulsification Timing",
          quickTip = "Always add liquid sweeteners like honey AFTER the nuts turn completely creamy; adding sugar/liquid early causes proteins to clump."
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Jar, Cool & Store",
          instruction = "Scoop your warm, fresh peanut butter into a clean glass jar using your spatula. Let it cool uncovered for 15 minutes before sealing the lid so steam doesn't cause condensation.",
          visualCue = "Thickens slightly as it cools to room temperature into classic spreadable texture.",
          timerSeconds = 60,
          equipmentNeeded = "Glass jar, Spatula",
          stepIngredients = emptyList(),
          techniqueName = "Condensation-Free Cooling",
          quickTip = "Homemade peanut butter keeps fresh in the pantry for 2 weeks or in the fridge for up to 2 months. Stir if natural oil rises slightly."
        )
      ),
      mistakesToAvoid = listOf(
        "Stopping at the clumpy stage and assuming something went wrong — keep blending 2 more minutes!",
        "Adding honey or water while the peanuts are still crumbly, which causes seizing."
      ),
      whyThisWorks = "High-speed blades shear open microscopic oil cells inside roasted peanuts, turning solid nut meal into a fluid fat suspension without needing artificial palm oil.",
      flavorFixers = listOf(
        "Want crunchy peanut butter? Pulse 1/3 cup extra roasted peanuts for 3 seconds at the very end and fold in.",
        "Too thick? Blend in 1 teaspoon of neutral oil or melted coconut oil."
      ),
      keyPantryItems = listOf("Peanuts", "Salt", "Honey / Maple Syrup"),
      geminiChefTip = "Gemini Insight: All you truly need for homemade peanut butter is peanuts and a food processor. Patience past the 'clumpy ball' stage unlocks glossy, creamy perfection!"
    ),

    AiRecipeSuggestion(
      id = "ai_peanut_butter_cookies",
      title = "3-Ingredient Chewy Peanut Butter Cookies",
      tagline = "Crisp golden edges and soft, melt-in-your-mouth centers in 15 minutes — zero flour required.",
      category = RecipeCategory.FIVE_INGREDIENTS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 10,
      baseServings = 12,
      imageRes = R.drawable.img_recipe_pancakes,
      equipment = listOf(
        "Medium mixing bowl",
        "Baking sheet",
        "Parchment paper or lightly greased foil",
        "Fork (for classic crisscross pattern)",
        "Spoon or cookie scoop"
      ),
      ingredients = listOf(
        RecipeIngredient("Peanut Butter", 1.0, "cup", "creamy or crunchy"),
        RecipeIngredient("Sugar (White or Brown)", 0.75, "cup", "brown sugar makes them extra chewy"),
        RecipeIngredient("Egg", 1.0, "whole", "large, room temperature"),
        RecipeIngredient("Salt", 0.25, "tsp", "pinch if using unsalted peanut butter")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Preheat Oven & Line Tray",
          instruction = "Preheat your oven to 350°F (175°C). Line a baking sheet with parchment paper so cookies slide right off cleanly.",
          visualCue = "Oven light clicks off / thermometer hits 350°F.",
          timerSeconds = 60,
          equipmentNeeded = "Oven, Baking sheet, Parchment paper",
          stepIngredients = emptyList(),
          techniqueName = "Preheating & Lining",
          quickTip = "Parchment paper prevents burnt bottoms and makes cleanup effortless — never skip lining your baking sheet!"
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Mix Thick Cookie Dough",
          instruction = "In a mixing bowl, stir peanut butter, sugar, egg, and pinch of salt with a spoon or spatula for 1 minute until smooth, thick, and glossy.",
          visualCue = "Dough pulls away cleanly from the bowl walls like soft clay.",
          timerSeconds = 60,
          equipmentNeeded = "Mixing bowl, Spoon",
          stepIngredients = listOf("Peanut Butter (1 cup)", "Sugar (3/4 cup)", "Egg (1)", "Salt"),
          techniqueName = "Emulsion Dough Mixing",
          quickTip = "Stir until no streaks of raw egg remain; the egg protein binds with peanut butter fats to bake up chewy without any flour."
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Roll Balls & Fork Crisscross",
          instruction = "Roll dough into 1-inch balls and place 2 inches apart on the sheet. Dip a fork in a tiny bit of sugar and gently press each ball twice in a crisscross pattern.",
          visualCue = "Cookies flatten into 1/2-inch thick rounds with neat fork ridges.",
          timerSeconds = 120,
          beginnerAlert = "Don't skip flattening with the fork — these flourless cookies don't spread on their own in the oven!",
          equipmentNeeded = "Fork, Baking sheet",
          stepIngredients = emptyList(),
          techniqueName = "Crisscross Flattening",
          quickTip = "Dipping your fork tines in a pinch of sugar or water keeps them from sticking to the sticky dough."
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Bake & Cool on Sheet",
          instruction = "Bake for 9-10 minutes until edges turn lightly golden. Remove from oven and let them sit untouched on the hot tray for 5 full minutes to firm up!",
          visualCue = "Centers look slightly puffy and soft right out of the oven, then settle chewy as they cool.",
          timerSeconds = 600,
          beginnerAlert = "They will feel super soft hot out of the oven — do NOT move them for 5 minutes or they will crumble!",
          equipmentNeeded = "Oven mitts, Cooling tray",
          stepIngredients = emptyList(),
          techniqueName = "Carryover Baking",
          quickTip = "Cookies finish setting on the warm pan after leaving the oven; pulling them out slightly pale keeps the centers soft and chewy."
        )
      ),
      mistakesToAvoid = listOf(
        "Overbaking until dark brown makes cookies hard once cooled.",
        "Trying to lift cookies off the tray immediately before they cool for 5 minutes."
      ),
      whyThisWorks = "Egg proteins coagulate around sugar and peanut fats to create a naturally gluten-free, fudgy cookie structure.",
      flavorFixers = listOf(
        "Fold in 1/3 cup chocolate chips or sprinkle flaky sea salt on top right out of the oven."
      ),
      keyPantryItems = listOf("Peanut Butter", "Sugar", "Eggs", "Salt"),
      geminiChefTip = "Gemini Insight: Just 3 pantry staples make bakery-worthy cookies. Remember to let them rest 5 minutes on the tray so they set firm!"
    ),

    AiRecipeSuggestion(
      id = "ai_pb_banana_smoothie",
      title = "Creamy Peanut Butter Banana Smoothie",
      tagline = "Thick, cold, milkshake-like energy smoothie packed with protein in 3 minutes.",
      category = RecipeCategory.NO_OVEN,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 3,
      cookTimeMinutes = 0,
      baseServings = 1,
      imageRes = R.drawable.img_recipe_pancakes,
      equipment = listOf("Blender", "Measuring cup & spoons", "Tall glass"),
      ingredients = listOf(
        RecipeIngredient("Ripe Banana", 1.0, "large", "frozen slices make it extra thick like ice cream"),
        RecipeIngredient("Peanut Butter", 2.0, "tbsp", "creamy"),
        RecipeIngredient("Milk (Dairy or Almond/Oat)", 1.0, "cup", "cold"),
        RecipeIngredient("Honey or Maple Syrup", 1.0, "tsp", "optional if banana is very ripe"),
        RecipeIngredient("Ice Cubes", 0.5, "cup", "skip if using frozen banana"),
        RecipeIngredient("Oats", 2.0, "tbsp", "optional for extra creaminess & staying power")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Layer Liquid First in Blender",
          instruction = "Pour cold milk into the blender FIRST, then add peanut butter, banana chunks, oats, honey, and ice on top.",
          visualCue = "Liquid sits at the bottom right around the blades.",
          timerSeconds = 30,
          beginnerAlert = "Putting peanut butter at the very bottom can glue it under the blades! Always put milk in first.",
          equipmentNeeded = "Blender",
          stepIngredients = listOf("Milk (1 cup)", "Peanut Butter (2 tbsp)", "Banana", "Oats", "Ice"),
          techniqueName = "Blender Layering Order",
          quickTip = "Always load liquids first, soft spreads in the middle, and frozen fruit/ice on top so the blades form an effortless vortex."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Blend Low to High",
          instruction = "Start blender on LOW for 10 seconds to break up banana/ice, then ramp up to HIGH for 35 seconds until completely frothy and velvety.",
          visualCue = "Smooth swirling vortex with zero ice rattling sounds.",
          timerSeconds = 45,
          equipmentNeeded = "Blender",
          stepIngredients = emptyList(),
          techniqueName = "Vortex Blending",
          quickTip = "Starting slow prevents solid chunks from flying above the blades, giving you a smooth shake without needing to shake the pitcher."
        )
      ),
      mistakesToAvoid = listOf(
        "Putting ice or peanut butter in before milk, which stalls the blades."
      ),
      whyThisWorks = "Ripe banana pectin and peanut fats emulsify with cold milk to create a rich milkshake mouthfeel with zero added cream.",
      flavorFixers = listOf(
        "Add 1 tbsp cocoa powder for a chocolate-peanut butter cup shake.",
        "Too thick? Splash 2 tbsp more milk and pulse twice."
      ),
      keyPantryItems = listOf("Peanut Butter", "Banana", "Milk", "Oats", "Honey / Maple Syrup"),
      geminiChefTip = "Gemini Insight: Keep peeled, sliced ripe bananas in a freezer bag — frozen banana turns any smoothie into thick soft-serve texture!"
    ),

    AiRecipeSuggestion(
      id = "ai_homemade_hummus",
      title = "Velvety Homemade Garlic Lemon Hummus",
      tagline = "Creamy, restaurant-smooth chickpea dip whipped from scratch in 5 minutes.",
      category = RecipeCategory.NO_OVEN,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 0,
      baseServings = 4,
      imageRes = R.drawable.img_hero_cooking,
      equipment = listOf("Food processor or blender", "Colander / strainer", "Spatula", "Serving bowl"),
      ingredients = listOf(
        RecipeIngredient("Canned Chickpeas", 1.0, "can (15 oz)", "drained & rinsed, save 3 tbsp liquid"),
        RecipeIngredient("Olive Oil", 3.0, "tbsp", "plus extra for drizzling"),
        RecipeIngredient("Lemon Juice", 2.0, "tbsp", "freshly squeezed"),
        RecipeIngredient("Garlic", 1.0, "clove", "peeled"),
        RecipeIngredient("Peanut Butter or Tahini", 2.0, "tbsp", "tahini is classic; smooth unsweetened peanut butter works great in a pinch!"),
        RecipeIngredient("Cold Water or Ice Cube", 2.0, "tbsp", "secret to fluffy whip"),
        RecipeIngredient("Salt", 0.5, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Whip Paste, Lemon & Garlic First",
          instruction = "Blend tahini (or peanut butter), lemon juice, garlic, and salt for 45 seconds first before adding chickpeas. Scrape sides.",
          visualCue = "Pale, thick, fluffy creamy base.",
          timerSeconds = 45,
          equipmentNeeded = "Food processor",
          stepIngredients = listOf("Tahini/Peanut Butter", "Lemon", "Garlic", "Salt"),
          techniqueName = "Acid-Whipped Base",
          quickTip = "Blending garlic directly in lemon juice mellows raw garlic bite and whips the nut/seed paste ultra-airy before chickpeas ever touch the bowl."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Process Chickpeas Until Silky",
          instruction = "Add drained chickpeas and olive oil. Blend for 2 full minutes, streaming in cold water 1 tablespoon at a time until completely cloud-smooth.",
          visualCue = "No grainy bean specks remain; surface looks satiny and light.",
          timerSeconds = 120,
          equipmentNeeded = "Food processor, Spatula",
          stepIngredients = listOf("Chickpeas", "Olive oil", "Cold water"),
          techniqueName = "Cold Water Whipping",
          quickTip = "Streaming in ice-cold water while blending emulsifies the chickpea starches and olive oil into light, mousse-like hummus."
        )
      ),
      mistakesToAvoid = listOf(
        "Stopping the processor after 20 seconds leaves hummus gritty instead of whipped."
      ),
      whyThisWorks = "Pre-whipping the lemon and paste breaks down garlic pungency and creates an emulsion ready to carry olive oil smoothly.",
      flavorFixers = listOf(
        "Serve with warm pita, carrot sticks, cucumber slices, or spread on sandwiches."
      ),
      keyPantryItems = listOf("Olive Oil", "Lemon", "Garlic", "Salt", "Peanut Butter"),
      geminiChefTip = "Gemini Insight: Blending for a full 2 minutes with a splash of ice water transforms canned chickpeas into cloud-soft cafe hummus."
    ),

    AiRecipeSuggestion(
      id = "ai_vegan_chickpea_spinach_curry",
      title = "15-Min Creamy Coconut Chickpea & Spinach Curry",
      tagline = "Rich, comforting 100% plant-based and gluten-free chickpea curry simmered in coconut milk.",
      category = RecipeCategory.ONE_PAN,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 10,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Medium skillet or pot", "Wooden spoon", "Can opener"),
      ingredients = listOf(
        RecipeIngredient("Canned Chickpeas", 1.0, "can (15 oz)", "drained and rinsed"),
        RecipeIngredient("Coconut Milk", 1.0, "cup", "full-fat canned gives richest sauce"),
        RecipeIngredient("Fresh Spinach", 2.0, "cups", "wilts right into the warm curry"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Olive Oil", 1.0, "tbsp", "for sautéing"),
        RecipeIngredient("Curry Powder", 1.5, "tsp", "mild or medium"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Bloom Curry Powder & Garlic",
          instruction = "Warm olive oil in skillet over MEDIUM heat. Add minced garlic and curry powder and stir for 45 seconds until fragrant.",
          visualCue = "Spices darken slightly and smell warmly toasted.",
          timerSeconds = 45,
          equipmentNeeded = "Skillet, Spoon",
          stepIngredients = listOf("Olive Oil", "Garlic", "Curry Powder"),
          techniqueName = "Blooming Spices",
          quickTip = "Toasting spices in warm oil for 30-45 seconds unlocks fat-soluble aromas you never get by dumping spices into water."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Simmer Chickpeas & Wilt Spinach",
          instruction = "Pour in coconut milk, chickpeas, salt, and pepper. Simmer gently for 7 minutes until thickened. Stir in spinach for 1 minute until bright emerald.",
          visualCue = "Creamy golden curry sauce with tender wilted greens.",
          timerSeconds = 480,
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Coconut Milk", "Chickpeas", "Spinach", "Salt"),
          techniqueName = "Gentle Coconut Simmer",
          quickTip = "Keep the heat on medium-low so coconut milk simmers smoothly without separating."
        )
      ),
      mistakesToAvoid = listOf(
        "Boiling coconut milk furiously on high heat."
      ),
      whyThisWorks = "Full-fat coconut milk creates dairy-free velvety richness while spiced chickpeas bring hearty plant protein.",
      flavorFixers = listOf("Finish with a squeeze of fresh lime or lemon juice."),
      keyPantryItems = listOf("Garlic", "Olive Oil", "Salt", "Black Pepper"),
      geminiChefTip = "Gemini Insight: This one-pan meal is naturally Vegan, Dairy-Free, Gluten-Free, and packed with plant protein."
    ),

    AiRecipeSuggestion(
      id = "ai_vegan_crispy_tofu_broccoli",
      title = "Crispy Garlic Sesame Tofu & Broccoli",
      tagline = "Low-carb, gluten-free, and 100% vegan crispy skillet meal ready in 15 minutes.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 10,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Non-stick or cast-iron skillet", "Paper towels", "Spatula"),
      ingredients = listOf(
        RecipeIngredient("Extra-Firm Tofu", 250.0, "g", "pressed dry and cubed"),
        RecipeIngredient("Broccoli Florets", 2.0, "cups", "bite-sized"),
        RecipeIngredient("Tamari (Gluten-Free Soy Sauce)", 1.5, "tbsp", "savory glaze"),
        RecipeIngredient("Olive Oil or Sesame Oil", 1.5, "tbsp", "for crisping"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Black Pepper", 0.25, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Press & Sear Tofu Cubes",
          instruction = "Pat tofu dry with paper towels. Heat 1 tbsp oil over MEDIUM-HIGH and sear tofu undisturbed 3 minutes per side until crisp golden.",
          visualCue = "Golden crisp crust forms cleanly on tofu edges.",
          timerSeconds = 360,
          equipmentNeeded = "Skillet, Paper towel",
          stepIngredients = listOf("Extra-Firm Tofu", "Oil"),
          techniqueName = "Dry-Pan Tofu Crisp",
          quickTip = "Pressing excess water out of tofu with paper towels for 2 minutes stops splattering and guarantees crisp edges."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Toss Broccoli, Garlic & Tamari",
          instruction = "Add broccoli and 2 tbsp water; cover 2 minutes to steam bright green. Uncover, add garlic and tamari, and toss 1 minute until glazed.",
          visualCue = "Vibrant green florets and glossy savory-coated tofu.",
          timerSeconds = 180,
          equipmentNeeded = "Skillet, Lid",
          stepIngredients = listOf("Broccoli", "Garlic", "Tamari"),
          techniqueName = "Sear & Steam Glaze",
          quickTip = "Using gluten-free tamari instead of regular soy sauce gives full umami with zero gluten or added sugar."
        )
      ),
      mistakesToAvoid = listOf("Stirring tofu too early before a golden crust forms."),
      whyThisWorks = "Removing surface moisture lets plant protein caramelize cleanly in a single pan.",
      flavorFixers = listOf("Sprinkle toasted sesame seeds or crushed red pepper flakes."),
      keyPantryItems = listOf("Broccoli", "Garlic", "Olive Oil", "Black Pepper"),
      geminiChefTip = "Gemini Insight: Naturally Vegan, Gluten-Free, Dairy-Free, Low-Carb, and High-Protein all in one crisp 15-minute skillet!"
    ),

    AiRecipeSuggestion(
      id = "ai_low_carb_herb_garlic_salmon",
      title = "Pan-Seared Garlic Herb Salmon & Zucchini",
      tagline = "High-protein, low-carb, gluten-free, and dairy-free skillet dinner with crisp golden skin.",
      category = RecipeCategory.ONE_PAN,
      difficulty = Difficulty.EASY,
      prepTimeMinutes = 4,
      cookTimeMinutes = 8,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Non-stick or stainless skillet", "Fish spatula or wide spatula", "Paper towels"),
      ingredients = listOf(
        RecipeIngredient("Salmon Fillets", 2.0, "fillets", "pat dry"),
        RecipeIngredient("Zucchini", 1.0, "medium", "sliced into half-moons"),
        RecipeIngredient("Olive Oil", 1.5, "tbsp", "for searing"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Lemon Juice", 1.0, "tbsp", "freshly squeezed"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Season & Sear Salmon",
          instruction = "Pat salmon completely dry and season with salt and pepper. Sear in warm olive oil over MEDIUM-HIGH for 4 minutes undisturbed, then flip for 2-3 minutes.",
          visualCue = "Opaque flaky pink sides with crisp golden crust.",
          timerSeconds = 360,
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = listOf("Salmon", "Olive Oil", "Salt", "Black Pepper"),
          techniqueName = "Crisp Fish Searing",
          quickTip = "Press gently on the fillet with your spatula for the first 10 seconds so it stays flat and crisps evenly."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Sauté Zucchini & Lemon Garlic",
          instruction = "Move salmon to plate. Toss zucchini and garlic in the warm pan for 2 minutes until tender-crisp, splash with lemon juice, and serve alongside salmon.",
          visualCue = "Bright fragrant zucchini with zesty lemon aroma.",
          timerSeconds = 120,
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Zucchini", "Garlic", "Lemon Juice"),
          techniqueName = "Quick Pan Deglaze",
          quickTip = "Fresh lemon juice lifts the pan flavors and cuts through rich salmon effortlessly."
        )
      ),
      mistakesToAvoid = listOf("Overcooking salmon until dry and chalky."),
      whyThisWorks = "Quick pan-searing locks in omega-rich moisture while fresh lemon keeps it bright without heavy sauces.",
      flavorFixers = listOf("Add chopped fresh dill or parsley right before serving."),
      keyPantryItems = listOf("Olive Oil", "Garlic", "Lemon", "Salt", "Black Pepper"),
      geminiChefTip = "Gemini Insight: Salmon flakes gently when pressed with a fork at 125-130°F — pull it early for maximum juiciness."
    ),

    AiRecipeSuggestion(
      id = "ai_low_carb_spinach_cheddar_eggs",
      title = "10-Min Spinach, Garlic & Cheddar Egg Skillet",
      tagline = "High-protein, gluten-free, vegetarian, and low-carb breakfast skillet with melted cheese.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 3,
      cookTimeMinutes = 6,
      baseServings = 1,
      imageRes = R.drawable.img_hero_cooking,
      equipment = listOf("Small skillet with lid", "Spatula"),
      ingredients = listOf(
        RecipeIngredient("Eggs", 3.0, "large", "whole"),
        RecipeIngredient("Fresh Spinach", 1.5, "cups", "packed"),
        RecipeIngredient("Butter or Olive Oil", 1.0, "tbsp", "for sautéing"),
        RecipeIngredient("Garlic", 1.0, "clove", "minced"),
        RecipeIngredient("Cheddar Cheese", 2.0, "tbsp", "shredded"),
        RecipeIngredient("Salt & Black Pepper", 0.25, "tsp", "to taste")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Wilt Garlic Spinach",
          instruction = "Melt butter or warm olive oil over MEDIUM heat. Add garlic and spinach and toss 60 seconds until wilted.",
          visualCue = "Spinach shrinks down bright green and fragrant.",
          timerSeconds = 60,
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Spinach", "Butter", "Garlic"),
          techniqueName = "Quick Greens Wilt",
          quickTip = "Spinach shrinks by 80% in seconds — don't worry if the pan looks full at first!"
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Crack Eggs & Cover to Set",
          instruction = "Make 3 small nests in the greens, crack eggs in, season with salt and pepper, sprinkle cheese, and cover 3-4 minutes on LOW until whites set.",
          visualCue = "Whites turn opaque and cheese melts over glossy yolks.",
          timerSeconds = 210,
          equipmentNeeded = "Skillet, Lid",
          stepIngredients = listOf("Eggs", "Cheddar Cheese", "Salt", "Black Pepper"),
          techniqueName = "Covered Steam Set",
          quickTip = "Covering the skillet gently steams the top of the eggs so whites cook evenly without burning the bottom."
        )
      ),
      mistakesToAvoid = listOf("Cooking uncovered on high heat which chars the bottom before egg whites set."),
      whyThisWorks = "Trapped steam cooks eggs gently from above while spinach adds fiber and flavor without carbs.",
      flavorFixers = listOf("Top with sliced avocado or hot sauce."),
      keyPantryItems = listOf("Eggs", "Butter", "Garlic", "Cheese", "Salt", "Black Pepper"),
      geminiChefTip = "Gemini Insight: Naturally Low-Carb, Gluten-Free, Vegetarian, and High-Protein in under 10 minutes."
    )
  )

  private fun normalizeSearchQuery(raw: String): String {
    val trimmed = raw.trim().lowercase()
    if (trimmed.isBlank()) return ""
    val stripped = trimmed
      .replace(Regex("""^(how\s+to\s+make|how\s+do\s+i\s+make|recipe\s+for|make\s+me|i\s+want\s+to\s+make|cook|make)\s+"""), "")
      .replace(Regex("""\s+(recipe|from\s+scratch)$"""), "")
      .trim()
    return stripped.ifBlank { trimmed }
  }

  private fun scoreLocalTemplates(
    cleanQuery: String,
    searchTerms: List<String>,
    currentPantry: Set<String>,
    maxMinutes: Int?,
    difficulty: Difficulty?,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): List<Triple<AiRecipeSuggestion, Int, Int>> {
    val normalizedPantry = currentPantry.map { it.lowercase() }.toSet()

    val scoredList = libraryAiRecipes.map { template ->
      val matchedPantry = template.keyPantryItems.filter { item ->
        normalizedPantry.contains(item.lowercase())
      }
      val missing = template.keyPantryItems.filter { item ->
        !normalizedPantry.contains(item.lowercase())
      }

      val titleLower = template.title.lowercase()
      val taglineLower = template.tagline.lowercase()

      val queryMatchScore = if (cleanQuery.isBlank()) {
        0
      } else {
        var score = 0
        if (titleLower == cleanQuery || titleLower == "homemade $cleanQuery" || titleLower.endsWith(" $cleanQuery")) {
          score += 65
        }
        if (titleLower.contains(cleanQuery)) score += 45
        if (taglineLower.contains(cleanQuery)) score += 20
        if (template.keyPantryItems.any { it.lowercase() == cleanQuery }) score += 30

        val termHits = searchTerms.count { term ->
          titleLower.contains(term) ||
              template.ingredients.any { it.name.lowercase().contains(term) } ||
              template.keyPantryItems.any { it.lowercase().contains(term) }
        }
        searchTerms.forEach { term ->
          if (titleLower.contains(term)) score += 12
          if (taglineLower.contains(term)) score += 5
          if (template.ingredients.any { it.name.lowercase().contains(term) }) score += 8
          if (template.keyPantryItems.any { it.lowercase().contains(term) }) score += 8
        }
        if (searchTerms.size > 1 && termHits == searchTerms.size) {
          score += 25
        }
        score
      }

      val pantryScore = matchedPantry.size * 5
      val enriched = template.copy(
        matchedPantryItems = matchedPantry,
        missingIngredients = missing
      )
      Triple(enriched, queryMatchScore, pantryScore)
    }

    return scoredList.filter { (recipe, _, _) ->
      val meetsTime = maxMinutes == null || recipe.totalTimeMinutes <= maxMinutes
      val meetsDifficulty = difficulty == null || recipe.difficulty == difficulty
      val meetsDiet = DietaryClassifier.matchesAll(recipe.title, recipe.sourceLabel, recipe.ingredients, dietaryFilters)
      meetsTime && meetsDifficulty && meetsDiet
    }
  }

  override fun suggestLocalInstant(
    query: String,
    currentPantry: Set<String>,
    maxMinutes: Int?,
    difficulty: Difficulty?,
    dietaryFilters: Set<DietaryPreference>
  ): List<AiRecipeSuggestion> {
    val cleanQuery = normalizeSearchQuery(query)
    val searchTerms = if (cleanQuery.isBlank()) {
      emptyList()
    } else {
      cleanQuery.split(",", " ", ";", "&", "+")
        .map { it.trim().lowercase() }
        .filter { it.isNotBlank() && it.length > 1 }
    }
    val filtered = scoreLocalTemplates(cleanQuery, searchTerms, currentPantry, maxMinutes, difficulty, dietaryFilters)
    val result = if (cleanQuery.isNotBlank()) {
      val strongMatches = filtered.filter { it.second >= 25 }
      val partialMatches = filtered.filter { it.second in 1..24 }
      if (strongMatches.isNotEmpty()) {
        (strongMatches.sortedWith(
          compareByDescending<Triple<AiRecipeSuggestion, Int, Int>> { it.second }
            .thenByDescending { it.third }
        ) + partialMatches.sortedByDescending { it.second }).map { it.first }
      } else {
        val synthesized = synthesizeDynamicRecipe(cleanQuery, searchTerms, currentPantry, dietaryFilters)
        (listOf(synthesized) + filtered.sortedWith(
          compareByDescending<Triple<AiRecipeSuggestion, Int, Int>> { it.second }
            .thenByDescending { it.third }
        ).take(4).map { it.first }).distinctBy { it.id }
      }
    } else {
      filtered.sortedByDescending { it.third }.map { it.first }
    }

    result.forEach { repository.addDynamicRecipe(it.toRecipe()) }
    return result
  }

  override suspend fun suggestRecipes(
    query: String,
    currentPantry: Set<String>,
    maxMinutes: Int?,
    difficulty: Difficulty?,
    dietaryFilters: Set<DietaryPreference>
  ): Result<List<AiRecipeSuggestion>> {
    val cleanQuery = normalizeSearchQuery(query)
    if (cleanQuery.isBlank()) {
      delay(120)
    }

    val searchTerms = if (cleanQuery.isBlank()) {
      emptyList()
    } else {
      cleanQuery.split(",", " ", ";", "&", "+")
        .map { it.trim().lowercase() }
        .filter { it.isNotBlank() && it.length > 1 }
    }

    val filtered = scoreLocalTemplates(cleanQuery, searchTerms, currentPantry, maxMinutes, difficulty, dietaryFilters)

    val onlineMatches = fetchOnlineSuggestions(
      cleanQuery = cleanQuery,
      searchTerms = searchTerms,
      currentPantry = currentPantry,
      maxMinutes = maxMinutes,
      difficulty = difficulty,
      dietaryFilters = dietaryFilters
    )

    val result = if (cleanQuery.isNotBlank()) {
      val strongMatches = filtered.filter { it.second >= 25 }
      val partialMatches = filtered.filter { it.second in 1..24 }

      val combined = when {
        strongMatches.isNotEmpty() && onlineMatches.isNotEmpty() -> {
          val sortedStrong = strongMatches.sortedWith(
            compareByDescending<Triple<AiRecipeSuggestion, Int, Int>> { it.second }
              .thenByDescending { it.third }
          ).map { it.first }
          val sortedPartial = partialMatches.sortedByDescending { it.second }.map { it.first }
          (sortedStrong + onlineMatches + sortedPartial).distinctBy { it.id }
        }
        strongMatches.isNotEmpty() -> {
          (strongMatches.sortedWith(
            compareByDescending<Triple<AiRecipeSuggestion, Int, Int>> { it.second }
              .thenByDescending { it.third }
          ) + partialMatches.sortedByDescending { it.second })
            .map { it.first }
        }
        onlineMatches.isNotEmpty() -> {
          val sortedPartial = partialMatches.sortedByDescending { it.second }.map { it.first }
          (onlineMatches + sortedPartial).distinctBy { it.id }
        }
        else -> {
          val synthesized = synthesizeDynamicRecipe(cleanQuery, searchTerms, currentPantry, dietaryFilters)
          (listOf(synthesized) + filtered.sortedWith(
            compareByDescending<Triple<AiRecipeSuggestion, Int, Int>> { it.second }
              .thenByDescending { it.third }
          ).take(4).map { it.first })
        }
      }
      combined
    } else {
      val localSorted = filtered.sortedByDescending { it.third }.map { it.first }
      if (onlineMatches.isNotEmpty()) {
        (localSorted.take(4) + onlineMatches + localSorted.drop(4)).distinctBy { it.id }
      } else {
        localSorted
      }
    }

    // Register into RecipeRepository so user can immediately open, scale, cook with timers, and bookmark!
    result.forEach { suggestion ->
      repository.addDynamicRecipe(suggestion.toRecipe())
    }

    return Result.success(result)
  }

  private suspend fun fetchOnlineSuggestions(
    cleanQuery: String,
    searchTerms: List<String>,
    currentPantry: Set<String>,
    maxMinutes: Int?,
    difficulty: Difficulty?,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): List<AiRecipeSuggestion> {
    val api = mealDbApi ?: return emptyList()
    return try {
      val meals = mutableListOf<com.example.data.remote.MealDbItem>()
      if (cleanQuery.isNotBlank()) {
        val byName = api.searchMealsByName(cleanQuery).meals.orEmpty()
        meals.addAll(byName.take(8))

        // If exact phrase returned few results, also try ingredient filter on the first search term
        if (meals.size < 3 && searchTerms.isNotEmpty()) {
          val primaryTerm = searchTerms.first()
          val byIngredient = api.filterMealsByIngredient(primaryTerm).meals.orEmpty().take(4)
          val hydrated = coroutineScope {
            byIngredient.filter { summary -> meals.none { it.idMeal == summary.idMeal } }
              .map { summary ->
                async {
                  try {
                    api.lookupMealById(summary.idMeal).meals?.firstOrNull()
                  } catch (e: CancellationException) {
                    throw e
                  } catch (_: Exception) {
                    null
                  }
                }
              }.awaitAll().filterNotNull()
          }
          meals.addAll(hydrated)
        }
      } else if (DietaryPreference.VEGAN in dietaryFilters || DietaryPreference.VEGETARIAN in dietaryFilters) {
        val category = if (DietaryPreference.VEGAN in dietaryFilters) "Vegan" else "Vegetarian"
        val byCategory = api.filterMealsByCategory(category).meals.orEmpty().take(6)
        val hydrated = coroutineScope {
          byCategory.map { summary ->
            async {
              try {
                api.lookupMealById(summary.idMeal).meals?.firstOrNull()
              } catch (e: CancellationException) {
                throw e
              } catch (_: Exception) {
                null
              }
            }
          }.awaitAll().filterNotNull()
        }
        meals.addAll(hydrated)
      } else if (currentPantry.isNotEmpty()) {
        val primaryIngredient = currentPantry.first().lowercase()
        val byIngredient = api.filterMealsByIngredient(primaryIngredient).meals.orEmpty().take(4)
        val hydrated = coroutineScope {
          byIngredient.map { summary ->
            async {
              try {
                api.lookupMealById(summary.idMeal).meals?.firstOrNull()
              } catch (e: CancellationException) {
                throw e
              } catch (_: Exception) {
                null
              }
            }
          }.awaitAll().filterNotNull()
        }
        meals.addAll(hydrated)
      }

      meals.distinctBy { it.idMeal }
        .map { MealDbRecipeMapper.toAiSuggestion(it, currentPantry) }
        .filter { suggestion ->
          val meetsTime = maxMinutes == null || suggestion.totalTimeMinutes <= maxMinutes
          val meetsDiff = difficulty == null || suggestion.difficulty == difficulty
          val meetsDiet = DietaryClassifier.matchesAll(
            suggestion.title,
            suggestion.sourceLabel,
            suggestion.ingredients,
            dietaryFilters
          )
          meetsTime && meetsDiff && meetsDiet
        }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun synthesizeDynamicRecipe(
    rawQuery: String,
    searchTerms: List<String>,
    currentPantry: Set<String>,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): AiRecipeSuggestion {
    val cleanDisplay = rawQuery.split(",", ";", "+", "&")
      .joinToString(" & ") { part ->
        part.trim().split(" ").filter { it.isNotBlank() }
          .joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }
      }.ifBlank { "Custom Creation" }

    val dietSuffix = if (dietaryFilters.isEmpty()) "" else "_" + dietaryFilters.sortedBy { it.ordinal }.joinToString("_") { it.name.lowercase() }
    val id = "ai_make_${rawQuery.filter { it.isLetterOrDigit() }.take(28)}$dietSuffix"

    val q = rawQuery.lowercase()

    // 1. Nut / Seed Butters & Spreads (almond butter, cashew butter, hazelnut butter, sunflower butter, tahini, etc.)
    if (q.contains("butter") && (q.contains("peanut") || q.contains("almond") || q.contains("cashew") ||
          q.contains("hazelnut") || q.contains("walnut") || q.contains("pecan") ||
          q.contains("pistachio") || q.contains("sunflower") || q.contains("seed") || q.contains("nut")) ||
      q.contains("tahini") || q.contains("nutella")
    ) {
      val mainNut = cleanDisplay.replace("Butter", "", ignoreCase = true).trim().ifBlank { "Nut" }
      val ingredients = listOf(
        RecipeIngredient("Roasted $mainNut", 2.0, "cups", "unsalted preferred; warm nuts blend fastest", "Roast raw nuts at 350°F for 8-10 mins first for best flavor"),
        RecipeIngredient("Fine Sea Salt", 0.5, "tsp", "enhances natural nuttiness"),
        RecipeIngredient("Honey or Maple Syrup", 1.0, "tbsp", "optional natural sweetness"),
        RecipeIngredient("Neutral Oil", 1.0, "tbsp", "optional for extra-pourable smoothness")
      )
      val steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Warm $mainNut Gently",
          instruction = "If your $mainNut are cold, warm them in a dry skillet over medium-low heat for 2 minutes until fragrant so natural oils release faster.",
          visualCue = "Warm to the touch and richly aromatic.",
          timerSeconds = 120,
          equipmentNeeded = "Dry skillet or oven tray",
          stepIngredients = listOf("$mainNut (2 cups)"),
          techniqueName = "Oil Release Warming",
          quickTip = "Warm nuts shear into smooth butter twice as fast, protecting your blender or food processor motor."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Blend Through Clumpy Stage",
          instruction = "Place $mainNut in food processor. Blend 2 minutes until crumbly meal turns into a thick, clumpy dough ball. Pause and scrape down the sides.",
          visualCue = "Paste sticks into one solid ball around the blade.",
          timerSeconds = 120,
          beginnerAlert = "Don't add water! The clumpy ball is normal right before the oil frees up.",
          equipmentNeeded = "Food processor, Silicone spatula",
          stepIngredients = listOf("$mainNut"),
          techniqueName = "Scraping & Pulsing",
          quickTip = "Use a silicone spatula to push nut meal off the bowl walls back toward the center blades."
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Process to Silky Spread & Season",
          instruction = "Blend 2-3 more minutes until glossy and flowing. Add salt (and optional honey/oil) only AFTER it turns creamy, then blend 30 seconds.",
          visualCue = "Smooth glossy swirl that ribbons off a spoon.",
          timerSeconds = 180,
          equipmentNeeded = "Food processor",
          stepIngredients = listOf("Salt", "Honey (optional)", "Neutral oil (optional)"),
          techniqueName = "Post-Emulsion Seasoning",
          quickTip = "Adding liquid sweeteners after the butter becomes smooth prevents seizing or graininess."
        )
      )
      return buildCustomSuggestion(
        id = id,
        title = "Homemade Creamy $cleanDisplay",
        tagline = "Pure, rich $cleanDisplay made from scratch with every tool, step, and texture cue included.",
        category = RecipeCategory.FIVE_INGREDIENTS,
        difficulty = Difficulty.SUPER_EASY,
        prepTime = 3,
        cookTime = 7,
        baseServings = 8,
        imageRes = R.drawable.img_hero_cooking,
        equipment = listOf("Food processor or high-speed blender", "Silicone spatula", "Clean glass storage jar"),
        ingredients = ingredients,
        steps = steps,
        mistakes = listOf("Stopping during the clumpy stage instead of blending 2 minutes more.", "Adding honey or liquid before the nuts become smooth."),
        whyWorks = "High-speed blade friction breaks open nut oil cells, naturally creating a creamy suspension.",
        fixers = listOf("Too thick? Blend in 1 tsp neutral oil.", "Want crunch? Fold in chopped toasted nuts at the end."),
        keyPantry = listOf(mainNut, "Salt", "Honey / Maple Syrup"),
        currentPantry = currentPantry,
        dietaryFilters = dietaryFilters,
        chefTip = "Gemini Insight: Making nut and seed spreads from scratch takes only 1-2 pantry ingredients and beats store-bought flavor every time."
      )
    }

    // 2. Smoothies, Shakes & Drinks
    if (q.contains("smoothie") || q.contains("shake") || q.contains("lassi") || q.contains("lemonade") || q.contains("juice") || q.contains("latte")) {
      val ingredients = listOf(
        RecipeIngredient(cleanDisplay.replace("Smoothie", "", ignoreCase = true).trim().ifBlank { "Fresh Fruit" }, 1.0, "cup", "frozen or chilled chunks"),
        RecipeIngredient("Milk, Yogurt, or Cold Water", 1.0, "cup", "liquid base"),
        RecipeIngredient("Banana or Ice Cubes", 0.5, "cup", "for creamy cold thickness"),
        RecipeIngredient("Honey or Maple Syrup", 1.0, "tbsp", "to taste")
      )
      val steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Layer Liquid First",
          instruction = "Pour your cold liquid base into the blender FIRST, followed by $cleanDisplay ingredients, sweetener, and ice/frozen fruit on top.",
          visualCue = "Blades sit cleanly submerged in liquid.",
          timerSeconds = 30,
          equipmentNeeded = "Blender",
          stepIngredients = listOf("Cold liquid", "Fruit & ice"),
          techniqueName = "Blender Layering",
          quickTip = "Liquids on the bottom prevent thick or frozen ingredients from jamming the blades."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Blend Until Velvet Smooth",
          instruction = "Pulse 3 times to break ice, then blend on HIGH for 45 seconds until creamy and lump-free.",
          visualCue = "Smooth, frothy swirl with zero rattling ice chunks.",
          timerSeconds = 45,
          equipmentNeeded = "Blender, Tall glass",
          stepIngredients = emptyList(),
          techniqueName = "Vortex Blending",
          quickTip = "Taste right in the pitcher with a spoon before pouring — add a pinch of salt or squeeze of lemon to make fruit flavors pop!"
        )
      )
      return buildCustomSuggestion(
        id = id,
        title = "Homemade $cleanDisplay",
        tagline = "Refreshing, cold, made-from-scratch $cleanDisplay ready in 3 minutes.",
        category = RecipeCategory.NO_OVEN,
        difficulty = Difficulty.SUPER_EASY,
        prepTime = 3,
        cookTime = 0,
        baseServings = 1,
        imageRes = R.drawable.img_recipe_pancakes,
        equipment = listOf("Blender", "Measuring cup", "Tall serving glass"),
        ingredients = ingredients,
        steps = steps,
        mistakes = listOf("Adding ice before liquid stalls blender blades."),
        whyWorks = "High-speed blending emulsifies fruit fibers and cold liquid into a smooth micro-foam.",
        fixers = listOf("Too thick? Splash 2 tbsp cold milk or water.", "Too thin? Blend in 3 ice cubes or half a frozen banana."),
        keyPantry = listOf("Milk", "Banana", "Honey / Maple Syrup"),
        currentPantry = currentPantry,
        dietaryFilters = dietaryFilters,
        chefTip = "Gemini Insight: Freezing ripe fruit ahead of time gives homemade smoothies an ice-cream-shop thickness without watering them down."
      )
    }

    // 3. Baking & Desserts (cookies, brownies, cake, bread, muffins, biscuits, pie)
    if (q.contains("cookie") || q.contains("cake") || q.contains("brownie") || q.contains("muffin") ||
      q.contains("bread") || q.contains("biscuit") || q.contains("pie") || q.contains("scone") || q.contains("bake")
    ) {
      val ingredients = listOf(
        RecipeIngredient("All-Purpose Flour", 1.5, "cups", "spooned & leveled"),
        RecipeIngredient("Sugar (White or Brown)", 0.75, "cup", "for sweetness & golden edges"),
        RecipeIngredient("Butter (Softened or Melted)", 0.5, "cup", "1 stick"),
        RecipeIngredient("Eggs", 1.0, "large", "room temperature"),
        RecipeIngredient("Milk", 0.5, "cup", "or buttermilk"),
        RecipeIngredient("Baking Powder", 1.5, "tsp", "helps it rise light & fluffy"),
        RecipeIngredient("Salt", 0.25, "tsp", "balances sweetness"),
        RecipeIngredient("Flavor Highlight ($cleanDisplay)", 0.5, "cup", "your signature mix-in or spice")
      )
      val steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Preheat Oven & Prep Pan",
          instruction = "Preheat oven to 350°F (175°C). Line a baking sheet or cake pan with parchment paper or lightly coat with butter.",
          visualCue = "Oven fully heated before batter goes in.",
          timerSeconds = 120,
          equipmentNeeded = "Oven, Baking pan/sheet, Parchment paper",
          stepIngredients = emptyList(),
          techniqueName = "Preheating & Pan Prep",
          quickTip = "Never put batter into a cold oven — proper initial heat activates baking powder immediately for a light, airy rise."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Whisk Wet & Fold Dry",
          instruction = "Whisk butter, sugar, egg, and milk together until smooth. Gently fold in flour, baking powder, salt, and $cleanDisplay mix-ins just until no dry flour streaks remain.",
          visualCue = "Thick, uniform batter or soft dough; stop stirring the moment flour disappears.",
          timerSeconds = 180,
          beginnerAlert = "Do NOT over-mix after adding flour — over-stirring makes baked goods dense and chewy like rubber.",
          equipmentNeeded = "Mixing bowl, Whisk, Silicone spatula",
          stepIngredients = listOf("Butter", "Sugar", "Eggs", "Milk", "Flour", "Baking Powder", "Salt"),
          techniqueName = "Gentle Folding",
          quickTip = "Fold gently with a spatula from the bottom up rather than beating hard once flour enters the bowl."
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Bake & Toothpick Test",
          instruction = "Bake on the middle rack for 12-22 minutes (12 mins for cookies, 20+ for muffins/cake) until golden edges pull slightly from the pan and a toothpick comes out with moist crumbs.",
          visualCue = "Golden crust, fragrant sweet aroma, clean or moist-crumb toothpick.",
          timerSeconds = 900,
          equipmentNeeded = "Oven, Toothpick, Cooling rack",
          stepIngredients = emptyList(),
          techniqueName = "Toothpick Doneness Test",
          quickTip = "Pull baked goods when a toothpick has a few moist crumbs — if it comes out bone-dry, carryover heat will overbake it while cooling."
        )
      )
      return buildCustomSuggestion(
        id = id,
        title = "From-Scratch $cleanDisplay",
        tagline = "Complete beginner baking blueprint for $cleanDisplay — every ingredient, tool, and oven cue included.",
        category = RecipeCategory.COMFORT_CLASSICS,
        difficulty = Difficulty.EASY,
        prepTime = 10,
        cookTime = 15,
        baseServings = 8,
        imageRes = R.drawable.img_recipe_pancakes,
        equipment = listOf("Mixing bowls", "Whisk & spatula", "Measuring cups/spoons", "Baking pan/sheet", "Parchment paper"),
        ingredients = ingredients,
        steps = steps,
        mistakes = listOf("Over-mixing batter after adding flour.", "Baking on the bottom rack which burns the underside."),
        whyWorks = "Balancing fat (butter), structure (flour + egg), and leavening (baking powder) creates tender bakery crumb every time.",
        fixers = listOf("Top browning too fast? Loosely tent foil over the top for the last 5 minutes."),
        keyPantry = listOf("Flour", "Sugar", "Butter", "Eggs", "Milk", "Salt"),
        currentPantry = currentPantry,
        dietaryFilters = dietaryFilters,
        chefTip = "Gemini Insight: Spooning flour gently into your measuring cup (never scooping straight from the bag) keeps baked goods light instead of heavy."
      )
    }

    // 4. Sauces, Dips & Condiments (mayo, ketchup, dressing, pesto, salsa, guacamole, dip, glaze, sauce)
    if (q.contains("sauce") || q.contains("dip") || q.contains("mayo") || q.contains("pesto") ||
      q.contains("salsa") || q.contains("guac") || q.contains("hummus") || q.contains("dressing") || q.contains("vinaigrette")
    ) {
      val ingredients = listOf(
        RecipeIngredient("Base / Fresh Hero ($cleanDisplay)", 1.5, "cups", "freshly prepped or chopped"),
        RecipeIngredient("Olive Oil or Neutral Oil", 3.0, "tbsp", "gives glossy body"),
        RecipeIngredient("Lemon Juice or Vinegar", 1.5, "tbsp", "brightens flavor"),
        RecipeIngredient("Garlic", 1.0, "clove", "finely minced"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste")
      )
      val steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Prep & Mince Aromatics",
          instruction = "Finely mince garlic and prep your main $cleanDisplay ingredients uniformly so they blend or whisk cleanly.",
          visualCue = "Tiny even specks with fresh bright aroma.",
          timerSeconds = 120,
          equipmentNeeded = "Chef knife, Cutting board",
          stepIngredients = listOf("Garlic", "$cleanDisplay"),
          techniqueName = "Fine Mincing",
          quickTip = "Sprinkle a tiny pinch of salt onto chopped garlic and press with the flat side of your knife to mash it into an instant smooth paste."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Emulsify Oil & Acid",
          instruction = "Combine main ingredients, lemon juice/vinegar, and salt in a bowl or blender. Slowly drizzle in oil while whisking or blending until thick and glossy.",
          visualCue = "Silky uniform sauce that coats the back of a spoon without separating.",
          timerSeconds = 120,
          equipmentNeeded = "Blender or Whisk & Bowl, Glass jar",
          stepIngredients = listOf("Olive Oil", "Lemon", "Salt", "Black Pepper"),
          techniqueName = "Slow Oil Emulsification",
          quickTip = "Drizzling oil slowly while whisking breaks droplets down small enough to stay suspended cleanly instead of pooling on top."
        )
      )
      return buildCustomSuggestion(
        id = id,
        title = "Homemade $cleanDisplay",
        tagline = "Fresh, vibrant from-scratch $cleanDisplay in 5 minutes with zero preservatives.",
        category = RecipeCategory.NO_OVEN,
        difficulty = Difficulty.SUPER_EASY,
        prepTime = 5,
        cookTime = 0,
        baseServings = 4,
        imageRes = R.drawable.img_hero_cooking,
        equipment = listOf("Blender or mixing bowl + whisk", "Cutting board & knife", "Airtight jar"),
        ingredients = ingredients,
        steps = steps,
        mistakes = listOf("Dumping all oil in at once instead of whisking/blending gradually."),
        whyWorks = "Balancing fat, acid, and salt creates vibrant homemade condiment flavor that beats bottled versions.",
        fixers = listOf("Too sharp/tangy? Whisk in 1/2 tsp honey or extra olive oil."),
        keyPantry = listOf("Olive Oil", "Lemon", "Garlic", "Salt"),
        currentPantry = currentPantry,
        dietaryFilters = dietaryFilters,
        chefTip = "Gemini Insight: Homemade sauces and dips taste even better after resting 15 minutes in the fridge while flavors mingle."
      )
    }

    // 5. Sandwiches, Burgers, Tacos, Wraps & Toasts
    if (q.contains("sandwich") || q.contains("toast") || q.contains("burger") || q.contains("wrap") ||
      q.contains("taco") || q.contains("burrito") || q.contains("quesadilla")
    ) {
      val ingredients = listOf(
        RecipeIngredient("Bread, Tortillas, or Buns", 2.0, "pieces", "base vessel"),
        RecipeIngredient("Main Filling ($cleanDisplay)", 1.0, "portion", "sliced or spread"),
        RecipeIngredient("Butter or Olive Oil", 1.0, "tbsp", "for crisp golden toasting"),
        RecipeIngredient("Cheese (Optional)", 2.0, "slices", "acts as delicious edible glue"),
        RecipeIngredient("Salt & Black Pepper", 0.25, "tsp", "to season layers")
      )
      val steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Toast & Build Balanced Layers",
          instruction = "Spread butter or brush oil on outer bread/tortilla faces. Layer your $cleanDisplay filling evenly from edge to edge so every bite has flavor.",
          visualCue = "Even coverage to the corners without overstuffing.",
          timerSeconds = 60,
          equipmentNeeded = "Skillet, Spatula, Butter knife",
          stepIngredients = listOf("Bread/Tortilla", "Butter", "$cleanDisplay"),
          techniqueName = "Edge-to-Edge Layering",
          quickTip = "Putting a thin layer of spread or cheese against both bread slices acts as a moisture barrier so fillings never make bread soggy."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Low-Medium Golden Griddle",
          instruction = "Griddle in skillet over MEDIUM-LOW heat for 3 minutes per side until crisp golden brown and warm throughout.",
          visualCue = "Audible crispy tap on the crust and warmed, melted center.",
          timerSeconds = 300,
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = emptyList(),
          techniqueName = "Gentle Griddle Press",
          quickTip = "Press lightly with your spatula for 5 seconds right after flipping to lock layers together and crisp evenly."
        )
      )
      return buildCustomSuggestion(
        id = id,
        title = "Golden Crisp $cleanDisplay",
        tagline = "A hot, crispy, well-balanced $cleanDisplay built from scratch in 8 minutes.",
        category = RecipeCategory.QUICK_15,
        difficulty = Difficulty.SUPER_EASY,
        prepTime = 3,
        cookTime = 5,
        baseServings = 1,
        imageRes = R.drawable.img_hero_cooking,
        equipment = listOf("Skillet or frying pan", "Spatula", "Cutting board & knife"),
        ingredients = ingredients,
        steps = steps,
        mistakes = listOf("Using high stove heat which burns bread before the inside heats through."),
        whyWorks = "Moderate contact heat browns starches into nutty crispness while warming fillings gently.",
        fixers = listOf("Serve with a pickle, crispy chips, or quick soup."),
        keyPantry = listOf("Bread", "Butter", "Cheese"),
        currentPantry = currentPantry,
        dietaryFilters = dietaryFilters,
        chefTip = "Gemini Insight: Letting a hot sandwich rest 60 seconds on the cutting board before slicing prevents fillings from sliding out."
      )
    }

    // 6. Soups, Stews, Curries & Noodle Bowls
    if (q.contains("soup") || q.contains("stew") || q.contains("curry") || q.contains("chili") || q.contains("ramen") || q.contains("broth")) {
      val ingredients = listOf(
        RecipeIngredient("Main Star ($cleanDisplay)", 1.5, "cups", "bite-sized pieces"),
        RecipeIngredient("Onion", 0.5, "medium", "diced"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Olive Oil or Butter", 1.0, "tbsp", "for sautéing aromatics"),
        RecipeIngredient("Broth or Water", 2.5, "cups", "simmering base"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste")
      )
      val steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Sauté Aromatics Base",
          instruction = "Warm oil or butter in a pot over MEDIUM heat. Sauté diced onion and garlic for 3 minutes until soft and fragrant.",
          visualCue = "Translucent onions with sweet savory aroma.",
          timerSeconds = 180,
          equipmentNeeded = "Medium pot, Wooden spoon",
          stepIngredients = listOf("Olive Oil", "Onion", "Garlic"),
          techniqueName = "Sweating Aromatics",
          quickTip = "Sweating onions slowly with a pinch of salt draws out moisture and builds a sweet, savory flavor foundation for any soup or curry."
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Simmer Gently Until Tender",
          instruction = "Add $cleanDisplay and broth/water. Bring to a boil, then immediately turn down to MEDIUM-LOW and simmer covered for 10 minutes until tender.",
          visualCue = "Small gentle bubbles rising steadily; rich fragrant broth.",
          timerSeconds = 600,
          equipmentNeeded = "Pot with lid, Ladle",
          stepIngredients = listOf("$cleanDisplay", "Broth/Water", "Salt", "Black Pepper"),
          techniqueName = "Gentle Simmer",
          quickTip = "Boiling soups hard makes proteins tough and clouds broth — keep bubbles lazy and gentle!"
        )
      )
      return buildCustomSuggestion(
        id = id,
        title = "Cozy One-Pot $cleanDisplay",
        tagline = "Warm, comforting homemade $cleanDisplay simmered from scratch in one pot.",
        category = RecipeCategory.COMFORT_CLASSICS,
        difficulty = Difficulty.EASY,
        prepTime = 5,
        cookTime = 15,
        baseServings = 2,
        imageRes = R.drawable.img_recipe_stirfry,
        equipment = listOf("Medium soup pot with lid", "Chef knife & cutting board", "Wooden spoon & ladle"),
        ingredients = ingredients,
        steps = steps,
        mistakes = listOf("Boiling violently instead of simmering gently."),
        whyWorks = "Layering sautéed aromatics before adding liquid creates deep, rich homemade broth flavor in minutes.",
        fixers = listOf("Too watery? Simmer uncovered 3 minutes.", "Needs brightness? Squeeze fresh lemon juice before serving."),
        keyPantry = listOf("Onion", "Garlic", "Olive Oil", "Salt"),
        currentPantry = currentPantry,
        dietaryFilters = dietaryFilters,
        chefTip = "Gemini Insight: Always taste your broth right at the end with a clean spoon — one extra pinch of salt or splash of lemon wakes up the whole pot."
      )
    }

    // 7. Default Smart Savory Skillet / Meal Synthesis (for any proteins, veggies, pasta, rice combos)
    val termsForIngredients = if (searchTerms.isNotEmpty()) searchTerms else listOf(rawQuery)
    val ingredientsList = mutableListOf<RecipeIngredient>()
    termsForIngredients.distinct().forEach { term ->
      val cap = term.replaceFirstChar { char -> char.uppercase() }
      ingredientsList.add(RecipeIngredient(name = cap, baseAmount = 1.0, unit = "cup / portion", notes = "prepped into bite-sized pieces"))
    }
    ingredientsList.add(RecipeIngredient(name = "Butter or Olive Oil", baseAmount = 1.5, unit = "tbsp", notes = "cooking fat"))
    ingredientsList.add(RecipeIngredient(name = "Garlic", baseAmount = 2.0, unit = "cloves", notes = "minced for aroma"))
    ingredientsList.add(RecipeIngredient(name = "Salt & Black Pepper", baseAmount = 0.5, unit = "tsp", notes = "to taste"))

    val steps = listOf(
      RecipeStep(
        stepNumber = 1,
        shortTitle = "Prep & Dry Ingredients",
        instruction = "Clean and cut $cleanDisplay into uniform, bite-sized pieces. Pat dry with paper towel so they brown instead of steaming.",
        visualCue = "Evenly cut pieces ready in small piles before stove turns on (Mise en Place).",
        timerSeconds = 180,
        beginnerAlert = "Uniform size is the #1 secret to even cooking for beginners.",
        equipmentNeeded = "Cutting board, Chef knife",
        stepIngredients = termsForIngredients.map { it.replaceFirstChar { c -> c.uppercase() } },
        techniqueName = "Mise en Place & Pat Drying",
        quickTip = "Dry surfaces sear golden brown cleanly; damp surfaces create steam and boil food instead of caramelizing."
      ),
      RecipeStep(
        stepNumber = 2,
        shortTitle = "Sauté with Aromatics",
        instruction = "Melt butter or warm olive oil in your skillet over MEDIUM heat. Sauté minced garlic for 45 seconds until fragrant, then add $cleanDisplay.",
        visualCue = "Gentle sizzling sound with savory aroma filling the air.",
        timerSeconds = 180,
        beginnerAlert = "Keep heat moderate so delicate ingredients don't scorch before cooking through.",
        equipmentNeeded = "Skillet, Spatula",
        stepIngredients = listOf("Butter/Olive Oil", "Garlic"),
        techniqueName = "Moderate Heat Sautéing",
        quickTip = "Preheating the pan for 45 seconds before adding food prevents sticking and builds immediate sizzle."
      ),
      RecipeStep(
        stepNumber = 3,
        shortTitle = "Season & Caramelize",
        instruction = "Season generously with salt and black pepper. Sauté for 3-5 minutes until tender-crisp and lightly golden on the edges.",
        visualCue = "Appetizing golden edges and tender texture.",
        timerSeconds = 240,
        beginnerAlert = "Taste a piece before turning off the heat — adjust salt to your preference!",
        equipmentNeeded = "Skillet, Spatula",
        stepIngredients = listOf("Salt", "Black Pepper"),
        techniqueName = "Seasoning to Taste",
        quickTip = "Finish off the heat with a squeeze of fresh lemon or grated cheese to elevate simple skillet meals instantly."
      )
    )

    return buildCustomSuggestion(
      id = id,
      title = "Pan-Seared $cleanDisplay Skillet",
      tagline = "A fast, foolproof beginner dish highlighting $cleanDisplay with everything needed to make it in 12 minutes.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.SUPER_EASY,
      prepTime = 5,
      cookTime = 7,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Large frying pan or skillet", "Cutting board & knife", "Spatula or tongs"),
      ingredients = ingredientsList,
      steps = steps,
      mistakes = listOf(
        "Overcrowding the skillet produces steam instead of golden browning.",
        "Undersalting makes fresh ingredients taste bland."
      ),
      whyWorks = "Infusing cooking fat with aromatics creates an instant savory foundation that elevates fresh ingredients.",
      fixers = listOf("Finish with grated parmesan, chopped herbs, or a squeeze of fresh lemon."),
      keyPantry = termsForIngredients.map { it.replaceFirstChar { c -> c.uppercase() } } + listOf("Butter", "Garlic"),
      currentPantry = currentPantry,
      chefTip = "Gemini Insight: Sautéing at medium heat with fat and salt extracts natural sweetness from fresh ingredients in under 8 minutes.",
      dietaryFilters = dietaryFilters
    )
  }

  private fun adaptIngredientForDiet(
    ingredient: RecipeIngredient,
    dietaryFilters: Set<DietaryPreference>
  ): RecipeIngredient {
    if (dietaryFilters.isEmpty()) return ingredient
    var name = ingredient.name
    var unit = ingredient.unit
    var notes = ingredient.notes
    val lower = name.lowercase()

    val needsDairyFree = DietaryPreference.VEGAN in dietaryFilters || DietaryPreference.DAIRY_FREE in dietaryFilters
    val needsVegan = DietaryPreference.VEGAN in dietaryFilters
    val needsVegetarian = needsVegan || DietaryPreference.VEGETARIAN in dietaryFilters
    val needsGlutenFree = DietaryPreference.GLUTEN_FREE in dietaryFilters
    val needsLowCarb = DietaryPreference.LOW_CARB in dietaryFilters

    if (needsDairyFree) {
      if (lower.contains("butter") && !lower.contains("peanut") && !lower.contains("almond") &&
          !lower.contains("cashew") && !lower.contains("nut") && !lower.contains("sunflower")) {
        name = "Olive Oil or Vegan Butter"
      } else if (lower.contains("cheese")) {
        name = "Nutritional Yeast or Creamy Avocado"
      } else if (lower.contains("milk") && !lower.contains("coconut") && !lower.contains("almond") && !lower.contains("oat")) {
        name = "Unsweetened Almond or Oat Milk"
      } else if (lower.contains("yogurt") && !lower.contains("coconut")) {
        name = "Coconut Yogurt"
      }
    }

    if (needsVegan) {
      if (Regex("""\beggs?\b""").containsMatchIn(lower)) {
        name = "Flax Egg (1 tbsp ground flax + 3 tbsp water)"
      } else if (lower.contains("honey")) {
        name = "Pure Maple Syrup"
      }
    }

    if (needsVegetarian) {
      if (Regex("""\b(chicken|beef|pork|turkey|bacon|sausage|salmon|tuna|shrimp|fish|steak)\b""").containsMatchIn(lower)) {
        name = "Crispy Extra-Firm Tofu or Chickpeas"
      }
    }

    if (needsGlutenFree) {
      if (lower.contains("all-purpose flour") || lower.contains("flour")) {
        name = if (needsLowCarb) "Almond Flour" else "Gluten-Free 1:1 Flour"
      } else if (lower.contains("bread") || lower.contains("tortilla") || lower.contains("bun")) {
        name = if (needsLowCarb) "Crisp Romaine Lettuce Wraps" else "Gluten-Free Bread or Corn Tortillas"
      } else if (lower.contains("pasta") || lower.contains("spaghetti") || lower.contains("noodle")) {
        name = if (needsLowCarb) "Zucchini Noodles" else "Gluten-Free Rice Pasta"
      } else if (lower.contains("soy sauce")) {
        name = "Tamari (Gluten-Free Soy Sauce)"
      }
    }

    if (needsLowCarb) {
      val afterLower = name.lowercase()
      if (afterLower.contains("sugar") && !afterLower.contains("sugar-free")) {
        name = "Monk Fruit or Erythritol Sweetener"
      } else if (afterLower.contains("honey") || afterLower.contains("maple")) {
        name = "Sugar-Free Maple Syrup or Cinnamon"
      } else if (afterLower.contains("rice") && !afterLower.contains("cauliflower")) {
        name = "Cauliflower Rice"
      } else if (afterLower.contains("pasta") || afterLower.contains("noodle") && !afterLower.contains("zucchini")) {
        name = "Zucchini Noodles"
      } else if (afterLower.contains("bread") || afterLower.contains("tortilla") || afterLower.contains("bun")) {
        name = "Crisp Lettuce Wraps"
      } else if (afterLower.contains("flour") && !afterLower.contains("almond") && !afterLower.contains("coconut")) {
        name = "Almond Flour"
      } else if (afterLower.contains("potato")) {
        name = "Roasted Cauliflower Florets"
      } else if (afterLower.contains("oat")) {
        name = "Chia Seeds & Shredded Coconut"
        unit = "tbsp"
      }
    }

    if (name != ingredient.name && notes.isNotBlank()) {
      notes = "$notes (adapted for your dietary filters)"
    }
    return ingredient.copy(name = name, unit = unit, notes = notes)
  }

  private fun buildCustomSuggestion(
    id: String,
    title: String,
    tagline: String,
    category: RecipeCategory,
    difficulty: Difficulty,
    prepTime: Int,
    cookTime: Int,
    baseServings: Int,
    imageRes: Int,
    equipment: List<String>,
    ingredients: List<RecipeIngredient>,
    steps: List<RecipeStep>,
    mistakes: List<String>,
    whyWorks: String,
    fixers: List<String>,
    keyPantry: List<String>,
    currentPantry: Set<String>,
    chefTip: String,
    dietaryFilters: Set<DietaryPreference> = emptySet()
  ): AiRecipeSuggestion {
    val adaptedIngredients = ingredients.map { adaptIngredientForDiet(it, dietaryFilters) }.let { list ->
      if (DietaryPreference.HIGH_PROTEIN in dietaryFilters &&
          DietaryPreference.HIGH_PROTEIN !in DietaryClassifier.matchingPreferences(title, null, list)
      ) {
        val proteinBoost = if (DietaryPreference.VEGAN in dietaryFilters || DietaryPreference.VEGETARIAN in dietaryFilters) {
          RecipeIngredient("Extra-Firm Tofu or Hemp Seeds", 150.0, "g", "plant protein boost")
        } else {
          RecipeIngredient("Grilled Chicken Breast or Eggs", 150.0, "g", "high-protein boost")
        }
        list + proteinBoost
      } else {
        list
      }
    }

    val normalizedPantry = currentPantry.map { it.lowercase() }.toSet()
    val matched = keyPantry.filter { normalizedPantry.contains(it.lowercase()) }
    val missing = keyPantry.filter { !normalizedPantry.contains(it.lowercase()) }

    val dietLabels = dietaryFilters.joinToString(" • ") { it.label }
    val finalTitle = if (dietLabels.isNotBlank()) "$title ($dietLabels)" else title
    val finalTagline = if (dietLabels.isNotBlank()) "Tailored for $dietLabels — $tagline" else tagline
    val finalTip = if (dietLabels.isNotBlank()) "$chefTip Adapted cleanly for $dietLabels." else chefTip

    return AiRecipeSuggestion(
      id = id,
      title = finalTitle,
      tagline = finalTagline,
      category = category,
      difficulty = difficulty,
      prepTimeMinutes = prepTime,
      cookTimeMinutes = cookTime,
      baseServings = baseServings,
      imageRes = imageRes,
      equipment = equipment,
      ingredients = adaptedIngredients,
      steps = steps,
      mistakesToAvoid = mistakes,
      whyThisWorks = whyWorks,
      flavorFixers = fixers,
      keyPantryItems = keyPantry,
      matchedPantryItems = matched,
      missingIngredients = missing,
      geminiChefTip = finalTip
    )
  }
}
