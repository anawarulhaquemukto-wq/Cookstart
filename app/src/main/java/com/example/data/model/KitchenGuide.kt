package com.example.data.model

data class KitchenGlossaryTerm(
  val term: String,
  val plainDefinition: String,
  val visualHowTo: String,
  val commonMistake: String
)

data class HeatGuideItem(
  val level: String,
  val tempRange: String,
  val whatItLooksLike: String,
  val bestUsedFor: String,
  val warning: String
)

data class KnifeCutGuide(
  val cutName: String,
  val targetSize: String,
  val bestKnife: String,
  val howToGuide: String,
  val exampleIngredients: List<String>
)

data class FlavorFixer(
  val problem: String,
  val rookieMistake: String,
  val quickFixSolutions: List<String>
)
