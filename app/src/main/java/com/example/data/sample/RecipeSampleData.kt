package com.example.data.sample

import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.FlavorFixer
import com.example.data.model.HeatGuideItem
import com.example.data.model.KitchenGlossaryTerm
import com.example.data.model.KnifeCutGuide
import com.example.data.model.Recipe
import com.example.data.model.RecipeCategory
import com.example.data.model.RecipeIngredient
import com.example.data.model.RecipeStep

object RecipeSampleData {

  val commonPantryIngredients = listOf(
    "Eggs",
    "Butter",
    "Olive Oil",
    "Garlic",
    "Onion",
    "Pasta",
    "Rice",
    "Bread",
    "Cheese",
    "Tomato Sauce",
    "Chicken Breast",
    "Ground Beef",
    "Milk",
    "Soy Sauce",
    "Black Pepper",
    "Salt",
    "Bell Pepper",
    "Broccoli",
    "Flour",
    "Sugar",
    "Honey / Maple Syrup",
    "Peanuts",
    "Peanut Butter",
    "Oats",
    "Banana",
    "Lemon"
  )

  val recipes = listOf(
    Recipe(
      id = "garlic_butter_pasta",
      title = "Foolproof Garlic Butter Pasta",
      tagline = "The golden weeknight classic — aromatic, silky, and ready in 15 minutes.",
      category = RecipeCategory.QUICK_15,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 10,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_pasta,
      equipment = listOf(
        "Medium pot for pasta",
        "Large skillet or frying pan",
        "Tongs or slotted spoon",
        "Measuring cup or mug"
      ),
      ingredients = listOf(
        RecipeIngredient("Spaghetti or Fettuccine", 200.0, "g", "or about half a standard box"),
        RecipeIngredient("Butter", 2.0, "tbsp", "unsalted is best for controlling salt"),
        RecipeIngredient("Olive Oil", 1.0, "tbsp", "prevents butter from burning"),
        RecipeIngredient("Garlic Cloves", 3.0, "cloves", "thinly sliced or minced", "Slice garlic thinly so it cooks evenly without scorching"),
        RecipeIngredient("Parmesan Cheese", 3.0, "tbsp", "grated", "Freshly grated melts best"),
        RecipeIngredient("Pasta Water", 0.25, "cup", "reserved from boiling pot", "Liquid gold! The starch binds your silky sauce"),
        RecipeIngredient("Salt & Black Pepper", 0.5, "tsp", "to taste"),
        RecipeIngredient("Fresh Parsley or Red Chili Flakes", 1.0, "tbsp", "optional garnish")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Boil Water & Salt Generously",
          instruction = "Fill your pot 3/4 full with water and bring it to a rolling boil over HIGH heat. Add 1 generous teaspoon of salt.",
          visualCue = "Look for large, vigorous bubbling across the whole surface.",
          timerSeconds = 300,
          beginnerAlert = "Salting pasta water is your only chance to flavor the inside of the pasta noodles. Don't skip it!",
          equipmentNeeded = "Medium pot",
          stepIngredients = listOf("Spaghetti (200g)", "Salt")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Cook Pasta & Save Starch Water",
          instruction = "Drop pasta in boiling water. Stir once so strands don't stick. Cook for 8 minutes (check package for al dente). Scoop out 1/4 cup of the cooking water into a mug before draining!",
          visualCue = "Bite a strand: it should be tender with a tiny firm bite in the center.",
          timerSeconds = 480,
          beginnerAlert = "DO NOT RINSE the pasta with tap water! The starch on the noodles helps the sauce cling.",
          equipmentNeeded = "Mug, Colander",
          stepIngredients = listOf("Spaghetti", "Pasta water")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Gently Sauté Garlic in Butter & Oil",
          instruction = "While pasta cooks, place your skillet over MEDIUM-LOW heat. Add olive oil and butter. Once melted, add sliced garlic. Sauté gently for 1-2 minutes until fragrant.",
          visualCue = "Garlic turns very pale golden and smells heavenly. Turn heat down if it turns brown.",
          timerSeconds = 90,
          beginnerAlert = "Burnt garlic turns bitter and ruins the sauce. Keep the heat gentle and keep moving the garlic.",
          equipmentNeeded = "Large skillet, Spatula",
          stepIngredients = listOf("Butter (2 tbsp)", "Olive Oil (1 tbsp)", "Garlic (3 cloves)")
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Emulsify Sauce & Toss",
          instruction = "Pour the reserved 1/4 cup pasta water into the skillet. Swirl gently on medium heat for 30 seconds to create a creamy emulsified sauce. Toss in the drained pasta.",
          visualCue = "The butter and water merge into a glossy, velvety glaze instead of separating.",
          timerSeconds = 60,
          beginnerAlert = "If it looks too dry, add an extra splash of warm water.",
          equipmentNeeded = "Skillet, Tongs",
          stepIngredients = listOf("Reserved Pasta Water", "Cooked Pasta")
        ),
        RecipeStep(
          stepNumber = 5,
          shortTitle = "Finish with Cheese & Serve",
          instruction = "Turn OFF the heat. Sprinkle grated parmesan, black pepper, and chopped parsley. Toss vigorously until every noodle is glossy and coated.",
          visualCue = "Cheese melts instantly into the sauce with zero clumps.",
          timerSeconds = null,
          beginnerAlert = "Always add parmesan off the heat so it melts smoothly rather than getting stringy.",
          equipmentNeeded = "Tongs, Plates",
          stepIngredients = listOf("Parmesan Cheese", "Black Pepper", "Parsley")
        )
      ),
      mistakesToAvoid = listOf(
        "Burning garlic by using high heat instead of gentle medium-low heat",
        "Rinsing cooked pasta under faucet water, which washes off the sauce-binding starch",
        "Forgetting to scoop out pasta water before dumping the pot in the colander",
        "Adding cheese while the skillet is over raging heat"
      ),
      whyThisWorks = "Combining cooking pasta water with melted butter creates an 'emulsion' (natural bonding of fat and water) without needing heavy cream.",
      flavorFixers = listOf(
        "Too dry? Add 1 more tablespoon of warm pasta water or a drizzle of olive oil",
        "Too bland? Add an extra pinch of salt and another spoon of parmesan",
        "Needs brightness? Squeeze 1/4 fresh lemon wedge over the finished dish"
      ),
      keyPantryItems = listOf("Pasta", "Butter", "Olive Oil", "Garlic", "Cheese", "Black Pepper")
    ),

    Recipe(
      id = "crispy_vegetable_chicken_stirfry",
      title = "10-Minute Skillet Chicken & Veggie Stir-Fry",
      tagline = "Juicy chicken bites and crisp-tender veggies in a savory beginner glaze.",
      category = RecipeCategory.ONE_PAN,
      difficulty = Difficulty.EASY,
      prepTimeMinutes = 7,
      cookTimeMinutes = 8,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf(
        "Large frying pan or skillet",
        "Cutting board & Chef's knife",
        "Small bowl for sauce mixing",
        "Wooden spatula"
      ),
      ingredients = listOf(
        RecipeIngredient("Chicken Breast", 1.0, "large breast (approx 250g)", "cut into bite-sized 1-inch cubes", "Pat meat dry with paper towel first for better browning"),
        RecipeIngredient("Broccoli Florets", 1.5, "cups", "cut into bite-size pieces"),
        RecipeIngredient("Bell Pepper", 1.0, "medium", "sliced into strips"),
        RecipeIngredient("Cooking Oil", 1.5, "tbsp", "vegetable or olive oil"),
        RecipeIngredient("Soy Sauce", 2.0, "tbsp", "low sodium is great"),
        RecipeIngredient("Honey or Brown Sugar", 1.0, "tbsp", "balances the savory soy sauce"),
        RecipeIngredient("Garlic", 2.0, "cloves", "minced"),
        RecipeIngredient("Cornstarch (or Flour)", 1.0, "tsp", "mixed with 2 tbsp water to thicken sauce"),
        RecipeIngredient("Cooked Rice", 2.0, "cups", "for serving")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Prep Ingredients First (Mise en Place)",
          instruction = "Cut chicken into bite-sized 1-inch chunks. Chop broccoli and bell peppers. In a small bowl, whisk soy sauce, honey, minced garlic, cornstarch, and 2 tbsp water.",
          visualCue = "All ingredients are prepped in bowls near your stove before you turn on any heat.",
          timerSeconds = 300,
          beginnerAlert = "Stir-fries cook super fast! Never try to chop veggies while the pan is already blazing hot.",
          equipmentNeeded = "Cutting board, Knife, Small bowl",
          stepIngredients = listOf("Chicken", "Broccoli", "Bell Pepper", "Soy sauce", "Honey", "Garlic", "Cornstarch")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Sear the Chicken",
          instruction = "Heat 1 tbsp oil in skillet over MEDIUM-HIGH heat. Add chicken pieces in a single layer. Let sizzle without touching for 2 minutes, then stir-fry for 3 more minutes until no pink remains.",
          visualCue = "Chicken develops a light golden crust on the bottom. Interior turns opaque white.",
          timerSeconds = 300,
          beginnerAlert = "Don't crowd the chicken in a heap; spread it out so it sears instead of steams.",
          equipmentNeeded = "Large skillet, Spatula",
          stepIngredients = listOf("Chicken", "Oil (1 tbsp)")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Sauté Vegetables",
          instruction = "Add vegetables directly into the pan with the chicken. Drizzle remaining 0.5 tbsp oil. Stir-fry constantly for 2-3 minutes until bright and tender-crisp.",
          visualCue = "Broccoli turns vibrant bright emerald green and bell peppers soften slightly.",
          timerSeconds = 150,
          beginnerAlert = "If veggies seem dry, add 1 tablespoon of water to generate a quick steam puff.",
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = listOf("Broccoli", "Bell Pepper", "Oil (0.5 tbsp)")
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Pour Sauce & Thicken",
          instruction = "Give your sauce mixture a quick restir and pour it over the sizzling pan. Cook for 1 minute while tossing everything together.",
          visualCue = "Sauce bubbles and turns into a shiny, thick glaze that coats the chicken and veggies.",
          timerSeconds = 60,
          beginnerAlert = "The cornstarch activates immediately upon boiling. Turn heat down once glossy.",
          equipmentNeeded = "Skillet, Spatula",
          stepIngredients = listOf("Prepared sauce mixture")
        ),
        RecipeStep(
          stepNumber = 5,
          shortTitle = "Serve Over Rice",
          instruction = "Remove from heat. Spoon hot stir fry over warm cooked rice. Enjoy right away while hot and crisp!",
          visualCue = "Steaming bowl with glossy glazed chicken and crunchy colorful veggies.",
          timerSeconds = null,
          beginnerAlert = "Leftovers keep in the fridge for up to 3 days and reheat wonderfully.",
          equipmentNeeded = "Bowls",
          stepIngredients = listOf("Cooked Rice")
        )
      ),
      mistakesToAvoid = listOf(
        "Chopping veggies while chicken is already cooking (leads to burnt food)",
        "Overcooking vegetables into soggy mush instead of crunchy tender",
        "Moving the chicken constantly instead of letting it sit for 2 minutes to get golden color"
      ),
      whyThisWorks = "High heat and pre-mixed cornstarch sauce create restaurant-quality glaze in under 60 seconds of sauce cooking.",
      flavorFixers = listOf(
        "Too salty? Add a splash of water and a squeeze of lime or lemon juice",
        "Want some heat? Add a pinch of red chili flakes or sriracha",
        "Too sweet? Add 1 teaspoon more soy sauce or rice vinegar"
      ),
      keyPantryItems = listOf("Chicken Breast", "Broccoli", "Bell Pepper", "Soy Sauce", "Honey / Maple Syrup", "Garlic", "Rice")
    ),

    Recipe(
      id = "fluffy_golden_pancakes",
      title = "Fluffy Golden Beginner Pancakes",
      tagline = "Tender, melt-in-your-mouth breakfast pancakes made with basic pantry staples.",
      category = RecipeCategory.BREAKFAST_EGGS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 8,
      baseServings = 2,
      imageRes = R.drawable.img_recipe_pancakes,
      equipment = listOf(
        "Large mixing bowl",
        "Whisk or fork",
        "Flat skillet or non-stick pan",
        "Wide spatula",
        "Measuring cups"
      ),
      ingredients = listOf(
        RecipeIngredient("All-Purpose Flour", 1.0, "cup", "leveled"),
        RecipeIngredient("Baking Powder", 2.0, "tsp", "gives the magical fluffy rise", "Make sure your baking powder isn't expired!"),
        RecipeIngredient("Sugar", 1.5, "tbsp", "adds subtle sweetness and golden browning"),
        RecipeIngredient("Salt", 0.25, "tsp", "balances sweetness"),
        RecipeIngredient("Milk", 0.75, "cup", "dairy or plant milk"),
        RecipeIngredient("Egg", 1.0, "large", "room temp or straight from fridge"),
        RecipeIngredient("Melted Butter", 2.0, "tbsp", "plus extra for greasing pan"),
        RecipeIngredient("Maple Syrup / Honey", 2.0, "tbsp", "for serving")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Whisk Dry Ingredients",
          instruction = "In your bowl, combine flour, baking powder, sugar, and salt. Stir with a whisk or fork so baking powder is evenly distributed.",
          visualCue = "Even, powdery mixture without lumps of baking powder.",
          timerSeconds = 60,
          beginnerAlert = "Even mixing ensures every single pancake puffs up equally.",
          equipmentNeeded = "Large bowl, Whisk",
          stepIngredients = listOf("Flour", "Baking Powder", "Sugar", "Salt")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Add Wet Ingredients & Gently Mix",
          instruction = "Pour in milk, crack the egg, and add melted butter. Stir gently until just combined. Small lumps are totally OK!",
          visualCue = "Batter is thick and pourable, with a few small visible lumps.",
          timerSeconds = 45,
          beginnerAlert = "DO NOT OVERMIX! Overmixing develops gluten and makes pancakes rubbery instead of fluffy.",
          equipmentNeeded = "Bowl, Whisk/Spoon",
          stepIngredients = listOf("Milk", "Egg", "Melted Butter")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Preheat Pan on Medium-Low",
          instruction = "Place skillet over MEDIUM-LOW heat. Rub a tiny dab of butter or oil across the surface using a paper towel.",
          visualCue = "A drop of water flicked on the pan should sizzle gently and evaporate, not smoke aggressively.",
          timerSeconds = 90,
          beginnerAlert = "High heat will burn the outside before the inside cooks through. Medium-low is the sweet spot.",
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Butter dab")
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Pour & Wait for Bubbles",
          instruction = "Pour 1/4 cup batter for each pancake. Cook undisturbed for 2-3 minutes until bubbles form on top and pop open.",
          visualCue = "Look for: Top is covered with popped bubble holes, and edges look set and matte (not wet).",
          timerSeconds = 150,
          beginnerAlert = "Don't rush the flip! Wait until the bubbles stay open as little craters.",
          equipmentNeeded = "Skillet, 1/4 cup measure",
          stepIngredients = listOf("Pancake batter")
        ),
        RecipeStep(
          stepNumber = 5,
          shortTitle = "Flip & Cook 1-2 More Minutes",
          instruction = "Slide your wide spatula all the way underneath and flip in one smooth wrist motion. Cook for 1-2 more minutes until golden underneath.",
          visualCue = "Both sides are golden brown; pancake springs back when gently pressed in the center.",
          timerSeconds = 90,
          beginnerAlert = "Never press down on pancakes with the spatula — that squashes out the fluffy air pockets!",
          equipmentNeeded = "Wide spatula, Plate",
          stepIngredients = listOf("Butter pat", "Maple syrup")
        )
      ),
      mistakesToAvoid = listOf(
        "Whisking the batter until completely smooth (causes tough, rubbery pancakes)",
        "Cooking on high heat (burns the bottom while leaving the middle raw)",
        "Flipping back and forth multiple times (pancakes only need ONE flip)",
        "Squashing the pancake down with the spatula"
      ),
      whyThisWorks = "The reaction between baking powder and liquid creates carbon dioxide bubbles. Gentle mixing keeps those pockets intact for maximum fluffiness.",
      flavorFixers = listOf(
        "Want fruit? Drop fresh blueberries or banana slices directly onto the wet batter right after pouring into pan",
        "Add warm spices: 1/2 tsp cinnamon and 1/2 tsp vanilla extract elevates the flavor immediately"
      ),
      keyPantryItems = listOf("Flour", "Milk", "Eggs", "Butter", "Honey / Maple Syrup", "Salt")
    ),

    Recipe(
      id = "classic_creamy_scrambled_eggs",
      title = "Silky Soft-Scrambled Eggs on Toast",
      tagline = "Restaurant-style velvety eggs with zero dry sponginess.",
      category = RecipeCategory.BREAKFAST_EGGS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 2,
      cookTimeMinutes = 4,
      baseServings = 1,
      imageRes = R.drawable.img_hero_cooking,
      equipment = listOf(
        "Small non-stick skillet",
        "Silicone or rubber spatula",
        "Fork or small whisk",
        "Toaster"
      ),
      ingredients = listOf(
        RecipeIngredient("Eggs", 2.0, "large"),
        RecipeIngredient("Butter", 1.0, "tbsp", "cold, cut in half"),
        RecipeIngredient("Salt", 0.25, "tsp", "pinch"),
        RecipeIngredient("Black Pepper", 0.25, "tsp", "freshly cracked"),
        RecipeIngredient("Bread Slices", 1.0, "slice", "sourdough or brioche toasted"),
        RecipeIngredient("Fresh Chives or Cheese", 1.0, "tbsp", "optional topping")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Beat Eggs Thoroughly",
          instruction = "Crack 2 eggs into a small bowl. Whisk vigorously with a fork for 30 seconds until the yolk and white are completely uniform with no streaks.",
          visualCue = "One consistent golden yellow liquid with fine froth on top.",
          timerSeconds = 30,
          beginnerAlert = "Well-beaten eggs cook much more evenly without chewy white patches.",
          equipmentNeeded = "Bowl, Fork",
          stepIngredients = listOf("2 Eggs")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Melt Butter on Low Heat",
          instruction = "Place small non-stick pan over LOW heat. Add half of the butter (1/2 tbsp). Let it melt gently without browning.",
          visualCue = "Butter coats the pan with a soft foamy sheen.",
          timerSeconds = 30,
          beginnerAlert = "Low heat is the secret to creamy eggs. If the pan smokes, it's way too hot!",
          equipmentNeeded = "Non-stick pan",
          stepIngredients = listOf("Butter (1/2 tbsp)")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Pour & Gently Sweep Curds",
          instruction = "Pour in eggs and drop remaining 1/2 tbsp butter directly in. Using your spatula, push the eggs slowly from the edges to the center in long, sweeping motions.",
          visualCue = "Soft, glossy ribbons and curds begin forming as you stir.",
          timerSeconds = 120,
          beginnerAlert = "Keep the spatula moving slowly across the bottom of the pan.",
          equipmentNeeded = "Silicone spatula",
          stepIngredients = listOf("Beaten eggs", "Remaining butter")
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Take Off Heat While Still Shiny",
          instruction = "When eggs are 85% cooked and still look slightly wet and custardy, take the pan OFF the burner. The lingering pan heat finishes them in 15 seconds.",
          visualCue = "Eggs look glossy, pillowy, and soft like custard — NOT dry or rubbery.",
          timerSeconds = 20,
          beginnerAlert = "Eggs continue cooking even after removing from heat. If they look done in the pan, they will be overcooked on the plate!",
          equipmentNeeded = "Pan",
          stepIngredients = listOf("Salt", "Black Pepper")
        ),
        RecipeStep(
          stepNumber = 5,
          shortTitle = "Season & Plate on Warm Toast",
          instruction = "Sprinkle salt, pepper, and optional chives. Spoon softly over warm buttered toast and serve immediately.",
          visualCue = "Steaming, cloud-like scrambled eggs glistening on golden crisp bread.",
          timerSeconds = null,
          beginnerAlert = "Salting at the end prevents moisture from drawing out during cooking.",
          equipmentNeeded = "Plate",
          stepIngredients = listOf("Toasted bread", "Chives")
        )
      ),
      mistakesToAvoid = listOf(
        "Cracking eggs straight into a blazing hot pan without beating",
        "Using high heat which squeezes moisture out and makes eggs rubbery",
        "Waiting until eggs look completely dry in the pan before serving",
        "Using a metal fork on a non-stick pan (scratches the coating!)"
      ),
      whyThisWorks = "Gentle low heat and folding in cold butter emulsifies the egg proteins, keeping them tender and silky.",
      flavorFixers = listOf(
        "Want extra richness? Stir in 1 tablespoon of shredded cheddar or cream cheese during the last 30 seconds",
        "Need a savory kick? Add a drop of hot sauce or sriracha over the toast"
      ),
      keyPantryItems = listOf("Eggs", "Butter", "Bread", "Salt", "Black Pepper")
    ),

    Recipe(
      id = "classic_grilled_cheese_tomato_soup",
      title = "Ultimate Crispy Golden Grilled Cheese",
      tagline = "Crisp buttery exterior with an irresistible molten cheese pull.",
      category = RecipeCategory.FIVE_INGREDIENTS,
      difficulty = Difficulty.SUPER_EASY,
      prepTimeMinutes = 3,
      cookTimeMinutes = 6,
      baseServings = 1,
      imageRes = R.drawable.img_hero_cooking,
      equipment = listOf(
        "Frying pan / skillet",
        "Butter knife",
        "Flat spatula"
      ),
      ingredients = listOf(
        RecipeIngredient("Bread Slices", 2.0, "slices", "white, sourdough, or whole wheat"),
        RecipeIngredient("Cheddar or American Cheese", 2.0, "slices", "sharp cheddar or American melts best"),
        RecipeIngredient("Mozzarella or Jack Cheese", 1.0, "slice", "gives the epic cheese pull"),
        RecipeIngredient("Butter or Mayonnaise", 1.5, "tbsp", "spread evenly on the outside of bread", "Secret pro tip: Mayonnaise on outer crust browns super evenly without burning!")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Spread Butter on Outer Sides",
          instruction = "Lay both bread slices flat. Spread butter (or mayo) evenly across ONE side of each slice all the way to the edges.",
          visualCue = "Thin, even coat across the entire surface of each slice.",
          timerSeconds = 60,
          beginnerAlert = "Spread edge-to-edge so the corners don't stay dry and pale.",
          equipmentNeeded = "Butter knife",
          stepIngredients = listOf("Bread", "Butter")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Assemble Sandwich in Cold Pan",
          instruction = "Place pan on stove over MEDIUM-LOW heat. Place one slice butter-side-DOWN. Layer cheeses on top, then cap with second slice butter-side-UP.",
          visualCue = "Cheese is safely tucked between the two dry inner sides of bread.",
          timerSeconds = 30,
          beginnerAlert = "Starting on medium-low allows the cheese to melt at the exact same pace the bread toasts.",
          equipmentNeeded = "Skillet",
          stepIngredients = listOf("Bread", "Cheeses")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Toast Bottom & Cover with Lid",
          instruction = "Cook for 3 minutes. Place a pot lid or foil over the pan for 1 minute to trap steam and accelerate cheese melting.",
          visualCue = "Lift corner with spatula: bottom should be deep golden amber brown.",
          timerSeconds = 180,
          beginnerAlert = "Covering with a lid melts stubborn cheese fast without scorching the crust.",
          equipmentNeeded = "Pan lid, Spatula",
          stepIngredients = emptyList()
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Flip & Toast Second Side",
          instruction = "Slide spatula underneath and flip carefully. Cook for 2-3 more minutes until the second side matches the golden brown crust.",
          visualCue = "Both sides are crunchy, and cheese is visibly oozing from the sides.",
          timerSeconds = 150,
          beginnerAlert = "Press gently once with spatula to seal the melted cheese.",
          equipmentNeeded = "Spatula",
          stepIngredients = emptyList()
        ),
        RecipeStep(
          stepNumber = 5,
          shortTitle = "Rest 1 Minute & Slice Diagonally",
          instruction = "Transfer to cutting board. Let rest for 60 seconds so cheese sets slightly, then slice diagonally across for the ultimate cheese pull!",
          visualCue = "Crisp crunch sound when the knife cuts through.",
          timerSeconds = 60,
          beginnerAlert = "Cutting diagonally is scientifically proven to taste better and makes dipping in tomato soup easier!",
          equipmentNeeded = "Knife, Cutting board",
          stepIngredients = emptyList()
        )
      ),
      mistakesToAvoid = listOf(
        "Using high heat which turns bread black before cheese melts",
        "Skipping edge-to-edge buttering",
        "Slicing immediately while boiling hot (cheese oozes out onto cutting board)"
      ),
      whyThisWorks = "Medium-low heat plus a pan lid creates an oven-like environment that warms cheese uniformly before the bread over-toasts.",
      flavorFixers = listOf(
        "Add garlic powder to the butter for garlic-bread style crust",
        "Add sliced tomato or a pinch of crushed black pepper inside"
      ),
      keyPantryItems = listOf("Bread", "Cheese", "Butter")
    ),

    Recipe(
      id = "one_pot_taco_rice_skillet",
      title = "One-Pot Cheesy Beef & Rice Skillet",
      tagline = "Hearty, comforting Mexican-style skillet meal made in one single pan.",
      category = RecipeCategory.COMFORT_CLASSICS,
      difficulty = Difficulty.EASY,
      prepTimeMinutes = 5,
      cookTimeMinutes = 20,
      baseServings = 3,
      imageRes = R.drawable.img_recipe_stirfry,
      equipment = listOf(
        "Deep skillet with lid (or medium pot)",
        "Wooden spoon",
        "Measuring cup"
      ),
      ingredients = listOf(
        RecipeIngredient("Ground Beef or Ground Turkey", 300.0, "g"),
        RecipeIngredient("Taco Seasoning", 1.0, "packet (or 2 tbsp)", "chili powder, cumin, garlic blend"),
        RecipeIngredient("White Rice", 1.0, "cup", "uncooked, rinsed"),
        RecipeIngredient("Tomato Sauce or Salsa", 1.0, "cup"),
        RecipeIngredient("Water or Broth", 1.5, "cups"),
        RecipeIngredient("Shredded Cheese", 0.75, "cup", "cheddar or Mexican blend"),
        RecipeIngredient("Canned Corn or Black Beans", 0.5, "cup", "drained, optional")
      ),
      steps = listOf(
        RecipeStep(
          stepNumber = 1,
          shortTitle = "Brown the Meat",
          instruction = "Place deep skillet over MEDIUM-HIGH heat. Add ground meat. Break it up with wooden spoon and cook for 4-5 minutes until fully browned.",
          visualCue = "No pink meat left; sizzling gently.",
          timerSeconds = 300,
          beginnerAlert = "Drain excess oil from the pan with a spoon if the beef released a lot of grease.",
          equipmentNeeded = "Deep skillet, Wooden spoon",
          stepIngredients = listOf("Ground Beef")
        ),
        RecipeStep(
          stepNumber = 2,
          shortTitle = "Add Seasoning, Rice & Liquids",
          instruction = "Stir in taco seasoning. Add uncooked rice, tomato sauce/salsa, water/broth, and optional corn/beans. Stir thoroughly to combine.",
          visualCue = "Everything is blended in a flavorful reddish broth; rice is submerged.",
          timerSeconds = 60,
          beginnerAlert = "Make sure no rice grains are stuck to the sides of the pan above the liquid line.",
          equipmentNeeded = "Skillet, Measuring cup",
          stepIngredients = listOf("Taco Seasoning", "Rice", "Tomato Sauce", "Water", "Corn/Beans")
        ),
        RecipeStep(
          stepNumber = 3,
          shortTitle = "Simmer Covered for 15 Minutes",
          instruction = "Bring to a gentle boil, then turn heat down to LOW. Cover tightly with the lid. Let simmer undisturbed for 15 minutes.",
          visualCue = "Gentle steam escaping lid edges; tiny bubbling sound inside.",
          timerSeconds = 900,
          beginnerAlert = "RESIST THE URGE TO OPEN THE LID! Opening lets steam escape and prevents rice from cooking evenly.",
          equipmentNeeded = "Pan lid",
          stepIngredients = emptyList()
        ),
        RecipeStep(
          stepNumber = 4,
          shortTitle = "Check Rice & Top with Cheese",
          instruction = "Remove lid. Taste a grain of rice from the top — it should be tender. Sprinkle shredded cheese over the surface. Cover with lid for 2 minutes off heat to melt.",
          visualCue = "Liquid is absorbed, rice is fluffy, cheese is gooey and melted across the top.",
          timerSeconds = 120,
          beginnerAlert = "If rice is still slightly crunchy, add 2 tbsp hot water and cover for 3 more minutes.",
          equipmentNeeded = "Pan lid",
          stepIngredients = listOf("Shredded Cheese")
        ),
        RecipeStep(
          stepNumber = 5,
          shortTitle = "Garnish & Enjoy",
          instruction = "Scoop onto plates or eat straight from the skillet. Top with sour cream, salsa, or fresh cilantro if desired.",
          visualCue = "Gooey melted cheese stretching as you scoop out warm taco rice.",
          timerSeconds = null,
          beginnerAlert = "Easy cleanup: only 1 pan used for the entire meal!",
          equipmentNeeded = "Spoon, Plates",
          stepIngredients = emptyList()
        )
      ),
      mistakesToAvoid = listOf(
        "Peeking and lifting the lid constantly during rice simmering",
        "Simmering on high heat which burns the bottom rice before cooking through",
        "Using cooked rice instead of uncooked (this recipe cooks raw rice in the sauce)"
      ),
      whyThisWorks = "Cooking the rice directly in the broth and tomato sauce infuses deep flavor into every grain while saving dishwashing.",
      flavorFixers = listOf(
        "Want tang? Add a dollop of sour cream or plain yogurt on top",
        "Too thick? Stir in 2 tablespoons warm water or salsa"
      ),
      keyPantryItems = listOf("Ground Beef", "Rice", "Tomato Sauce", "Cheese", "Black Pepper", "Salt")
    )
  )

  // Kitchen 101 Guides
  val glossaryTerms = listOf(
    KitchenGlossaryTerm(
      term = "Al Dente",
      plainDefinition = "Cooked until tender but still slightly firm to the bite when you chew.",
      visualHowTo = "Cut a piece of pasta: you should see a tiny white pin-dot in the very center core.",
      commonMistake = "Cooking pasta until limp and mushy. Always test 2 minutes before the box time!"
    ),
    KitchenGlossaryTerm(
      term = "Sauté",
      plainDefinition = "Cooking food quickly in a small amount of oil/fat over medium to medium-high heat while tossing or stirring.",
      visualHowTo = "Food sizzles pleasantly upon touching the pan and turns golden in a few minutes.",
      commonMistake = "Overcrowding the pan, which traps moisture and steams the food instead of browning."
    ),
    KitchenGlossaryTerm(
      term = "Simmer vs. Boil",
      plainDefinition = "Boiling = violent, large bursting bubbles. Simmering = gentle, small lazy bubbles breaking occasionally.",
      visualHowTo = "Simmer looks like a fizzy soda stream with small bubbles rising from the bottom.",
      commonMistake = "Leaving sauces on a violent boil, which splashes and burns the bottom."
    ),
    KitchenGlossaryTerm(
      term = "Mise en Place (Everything in its Place)",
      plainDefinition = "Chopping, measuring, and placing all your ingredients in small bowls BEFORE turning on the stove.",
      visualHowTo = "Your cooking station looks like a cooking show: all chopped and ready within arm's reach.",
      commonMistake = "Trying to mince garlic or measure sauce while oil is already smoking on the stove."
    ),
    KitchenGlossaryTerm(
      term = "Deglaze",
      plainDefinition = "Adding a splash of liquid (water, broth, or wine) to a hot pan to dissolve tasty browned bits stuck to the bottom.",
      visualHowTo = "Liquid sizzles vigorously and wooden spoon easily scrapes up golden bits into rich sauce.",
      commonMistake = "Thinking the brown bits on the pan are 'burnt' — they are pure concentrated flavor (fond)!"
    ),
    KitchenGlossaryTerm(
      term = "Resting Meat",
      plainDefinition = "Leaving cooked meat on a board undisturbed for 3-5 minutes before slicing.",
      visualHowTo = "Juices redistribute back inside the muscle fibers instead of gushing out onto the cutting board.",
      commonMistake = "Slicing steak or chicken immediately off the pan, resulting in dry, chewy meat."
    )
  )

  val heatGuide = listOf(
    HeatGuideItem(
      level = "Low Heat (Level 1-3)",
      tempRange = "Gentle warmth (~200°F - 250°F)",
      whatItLooksLike = "Butter melts quietly without foaming. Barely visible steam.",
      bestUsedFor = "Scrambled eggs, melting chocolate/cheese, sweating onions without browning.",
      warning = "Patience is key. Turning heat up ruins creamy eggs and burns delicate butter."
    ),
    HeatGuideItem(
      level = "Medium-Low Heat (Level 3-4)",
      tempRange = "Slow steady cook (~275°F - 325°F)",
      whatItLooksLike = "Butter foams softly. Small gentle bubbles in sauces and soups.",
      bestUsedFor = "Grilled cheese, pancakes, gentle tomato sauce simmer, warming tortillas.",
      warning = "Great safety zone for beginners to prevent accidental burning."
    ),
    HeatGuideItem(
      level = "Medium Heat (Level 5-6)",
      tempRange = "The everyday standard (~350°F)",
      whatItLooksLike = "Ingredients sizzle steadily when they hit the pan. Oil shimmers.",
      bestUsedFor = "Sautéing veggies, browning ground beef, pan-frying chicken tenders, reheating food.",
      warning = "Stir every 30-45 seconds so garlic or onion pieces don't scorch."
    ),
    HeatGuideItem(
      level = "Medium-High & High (Level 7-10)",
      tempRange = "Searing & Boiling (~400°F+)",
      whatItLooksLike = "Oil moves like water with slight ripples. Rolling, aggressive boiling in water pots.",
      bestUsedFor = "Boiling pasta water, fast stir-fries, searing steak or burger patties for a crisp crust.",
      warning = "Never leave pan unattended on high! Oil can ignite or smoke within 30 seconds."
    )
  )

  val knifeCutGuides = listOf(
    KnifeCutGuide(
      cutName = "Chop (Rough Cut)",
      targetSize = "Approx 1/2 to 3/4 inch chunks",
      bestKnife = "8-inch Chef's Knife",
      howToGuide = "Hold ingredient with 'The Bear Claw' (fingertips curled inward like a claw). Cut in steady downward slices. Uniformity doesn't need to be perfect.",
      exampleIngredients = listOf("Potatoes", "Broccoli", "Chicken", "Beef", "Tomatoes for stew")
    ),
    KnifeCutGuide(
      cutName = "Dice (Neat Cubes)",
      targetSize = "Approx 1/4 inch neat squares",
      bestKnife = "Chef's Knife or Santoku",
      howToGuide = "First cut into flat planks, then lengthwise strips (matchsticks), then crosswise into uniform cubes.",
      exampleIngredients = listOf("Onions", "Bell Peppers", "Carrots", "Zucchini")
    ),
    KnifeCutGuide(
      cutName = "Mince (Tiny Specks)",
      targetSize = "Tiny 1mm specks",
      bestKnife = "Chef's Knife",
      howToGuide = "Finely chop, then place non-dominant hand palm flat on the knife tip and rock the handle up and down across the pile in a fan motion.",
      exampleIngredients = listOf("Garlic", "Ginger", "Fresh Herbs", "Shallots")
    ),
    KnifeCutGuide(
      cutName = "Slice (Thin Ribbons)",
      targetSize = "1/8 inch flat rounds or strips",
      bestKnife = "Serrated Knife or Chef's Knife",
      howToGuide = "Let the blade do the work with a smooth forward-and-down gliding motion rather than smashing straight down.",
      exampleIngredients = listOf("Cucumbers", "Tomatoes (use serrated knife!)", "Mushrooms", "Bread")
    )
  )

  val flavorFixers = listOf(
    FlavorFixer(
      problem = "Food Tastes Too Salty",
      rookieMistake = "Adding salt before tasting, or reducing a salty broth down too much.",
      quickFixSolutions = listOf(
        "Add a splash of water, unsalted broth, or milk/cream to dilute",
        "Add an acid (squeeze of fresh lemon juice or teaspoon of mild vinegar) to counterbalance saltiness",
        "Add raw potato chunks or extra unsalted veggies to absorb excess salt, then remove or enjoy"
      )
    ),
    FlavorFixer(
      problem = "Food Tastes Flat or Boring (Missing Something)",
      rookieMistake = "Assuming only salt adds flavor when what it really needs is acid or freshness.",
      quickFixSolutions = listOf(
        "Add a squeeze of fresh lemon, lime, or 1/2 tsp apple cider vinegar (brightens instantly!)",
        "Add a pinch of salt if you haven't salted yet",
        "Sprinkle fresh chopped herbs or grated parmesan at the very end"
      )
    ),
    FlavorFixer(
      problem = "Food Tastes Too Sour or Acidic",
      rookieMistake = "Overcooking canned tomato sauce without balancing the natural acidity.",
      quickFixSolutions = listOf(
        "Add 1/2 teaspoon of sugar or honey",
        "Stir in a dollop of butter or a splash of cream/milk to soften the sharpness",
        "Add a pinch of baking soda (neutralizes acid with gentle fizz)"
      )
    ),
    FlavorFixer(
      problem = "Sauce or Soup is Too Watery / Thin",
      rookieMistake = "Adding too much liquid at once without reducing.",
      quickFixSolutions = listOf(
        "Mix 1 tsp cornstarch with 1 tbsp COLD water in a cup, then stir into boiling sauce (thickens in 30s!)",
        "Simmer uncovered on medium heat for 5-10 minutes to let steam evaporate naturally",
        "Stir in a handful of grated cheese or 1 tbsp butter"
      )
    )
  )
}
