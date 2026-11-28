package com.example.data.repository

import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.model.RecipeIngredient
import com.example.data.model.RecipeStep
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
  val geminiChefTip: String = ""
) {
  val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes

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
      isAiGenerated = true
    )
  }
}

interface GeminiRecipeService {
  suspend fun suggestRecipes(
    query: String,
    currentPantry: Set<String>,
    maxMinutes: Int? = null,
    difficulty: Difficulty? = null
  ): Result<List<AiRecipeSuggestion>>
}

class CuratedGeminiRecipeService(
  private val repository: RecipeRepository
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
    )
  )

  override suspend fun suggestRecipes(
    query: String,
    currentPantry: Set<String>,
    maxMinutes: Int?,
    difficulty: Difficulty?
  ): Result<List<AiRecipeSuggestion>> {
    // Curated AI intelligence: simulate low-latency processing
    delay(400)

    val cleanQuery = query.trim().lowercase()
    val searchTerms = if (cleanQuery.isBlank()) {
      emptyList()
    } else {
      cleanQuery.split(",", " ", ";", "&", "+")
        .map { it.trim().lowercase() }
        .filter { it.isNotBlank() && it.length > 1 }
    }

    val normalizedPantry = currentPantry.map { it.lowercase() }.toSet()

    // Score and filter each recipe template
    val scoredList = libraryAiRecipes.map { template ->
      val matchedPantry = template.keyPantryItems.filter { item ->
        normalizedPantry.contains(item.lowercase())
      }
      val missing = template.keyPantryItems.filter { item ->
        !normalizedPantry.contains(item.lowercase())
      }

      val queryMatchScore = if (searchTerms.isEmpty()) {
        0
      } else {
        searchTerms.sumOf { term ->
          var score = 0
          if (template.title.lowercase().contains(term)) score += 10
          if (template.tagline.lowercase().contains(term)) score += 5
          if (template.ingredients.any { it.name.lowercase().contains(term) }) score += 8
          if (template.keyPantryItems.any { it.lowercase().contains(term) }) score += 8
          score
        }
      }

      val pantryScore = matchedPantry.size * 5

      val enriched = template.copy(
        matchedPantryItems = matchedPantry,
        missingIngredients = missing
      )

      Triple(enriched, queryMatchScore, pantryScore)
    }

    // Filter by constraints
    var filtered = scoredList.filter { (recipe, _, _) ->
      val meetsTime = maxMinutes == null || recipe.totalTimeMinutes <= maxMinutes
      val meetsDifficulty = difficulty == null || recipe.difficulty == difficulty
      meetsTime && meetsDifficulty
    }

    // If query was specified, prioritize query matches
    val result = if (searchTerms.isNotEmpty()) {
      val matching = filtered.filter { it.second > 0 }
      if (matching.isNotEmpty()) {
        matching.sortedWith(compareByDescending<Triple<AiRecipeSuggestion, Int, Int>> { it.second }
          .thenByDescending { it.third })
          .map { it.first }
      } else {
        // Fallback or synthesize custom recipe
        val synthesized = synthesizeDynamicRecipe(searchTerms, currentPantry)
        listOf(synthesized) + filtered.sortedByDescending { it.third }.take(3).map { it.first }
      }
    } else {
      // Sort primarily by pantry match score
      filtered.sortedByDescending { it.third }
        .map { it.first }
    }

    // Register into RecipeRepository so user can immediately open, scale, cook with timers, and bookmark!
    result.forEach { suggestion ->
      repository.addDynamicRecipe(suggestion.toRecipe())
    }

    return Result.success(result)
  }

  private fun synthesizeDynamicRecipe(
    searchTerms: List<String>,
    currentPantry: Set<String>
  ): AiRecipeSuggestion {
    val capitalizedTerms = searchTerms.joinToString(" & ") { it.replaceFirstChar { char -> char.uppercase() } }
    val id = "ai_custom_${searchTerms.joinToString("_") { it.filter { c -> c.isLetterOrDigit() } }}"

    val ingredientsList = mutableListOf<RecipeIngredient>()
    searchTerms.forEach { term ->
      val cap = term.replaceFirstChar { char -> char.uppercase() }
      ingredientsList.add(RecipeIngredient(name = cap, baseAmount = 1.0, unit = "portion / cup", notes = "main fresh ingredient"))
    }
    ingredientsList.add(RecipeIngredient(name = "Butter or Olive Oil", baseAmount = 1.5, unit = "tbsp", notes = "cooking fat"))
    ingredientsList.add(RecipeIngredient(name = "Garlic", baseAmount = 2.0, unit = "cloves", notes = "minced for aroma"))
    ingredientsList.add(RecipeIngredient(name = "Salt & Black Pepper", baseAmount = 0.5, unit = "tsp", notes = "to taste"))

    val steps = listOf(
      RecipeStep(
        stepNumber = 1,
        shortTitle = "Prep & Dry Ingredients",
        instruction = "Clean and slice $capitalizedTerms into uniform, bite-sized pieces. Pat dry with paper towel.",
        visualCue = "Evenly cut pieces ensure identical cooking rates without raw or burnt spots.",
        timerSeconds = 180,
        beginnerAlert = "Uniform size is the #1 secret to even cooking for beginners."
      ),
      RecipeStep(
        stepNumber = 2,
        shortTitle = "Sauté with Aromatics",
        instruction = "Melt butter or warm olive oil in your skillet over MEDIUM heat. Sauté minced garlic for 45 seconds until fragrant, then add $capitalizedTerms.",
        visualCue = "Gentle sizzling sound with savory aroma filling the air.",
        timerSeconds = 180,
        beginnerAlert = "Keep heat moderate so delicate ingredients don't scorch before cooking through."
      ),
      RecipeStep(
        stepNumber = 3,
        shortTitle = "Season & Caramelize",
        instruction = "Season generously with salt and black pepper. Sauté for 3-5 minutes until tender-crisp and lightly golden on the edges.",
        visualCue = "Appetizing golden edges and tender texture.",
        timerSeconds = 240,
        beginnerAlert = "Taste a piece before turning off the heat — adjust salt to your preference!"
      )
    )

    return AiRecipeSuggestion(
      id = id,
      title = "Pan-Sautéed $capitalizedTerms with Garlic Butter",
      tagline = "A fast, foolproof beginner sauté highlighting your exact searched ingredients in 12 minutes.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 7,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf("Frying pan or skillet", "Cutting board & knife", "Spatula"),
      ingredients = ingredientsList,
      steps = steps,
      mistakesToAvoid = listOf(
        "Overcrowding the skillet produces steam instead of golden browning.",
        "Undersalting makes fresh ingredients taste bland."
      ),
      whyThisWorks = "Infusing cooking oil with garlic creates an aromatic foundation that naturally elevates any fresh produce or protein.",
      flavorFixers = listOf(
        "Finish with grated parmesan, chopped fresh herbs, or a squeeze of fresh lemon."
      ),
      keyPantryItems = searchTerms.map { it.replaceFirstChar { c -> c.uppercase() } } + listOf("Butter", "Garlic"),
      matchedPantryItems = searchTerms.filter { t -> currentPantry.any { p -> p.equals(t, ignoreCase = true) } },
      missingIngredients = searchTerms.filter { t -> currentPantry.none { p -> p.equals(t, ignoreCase = true) } },
      geminiChefTip = "Gemini Insight: Sautéing at medium heat with fat and salt extracts natural sweetness from fresh ingredients in under 8 minutes."
    )
  }
}
