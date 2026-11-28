package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_recipe_states")
data class UserRecipeState(
  @PrimaryKey val recipeId: String,
  val isFavorite: Boolean = false,
  val isMastered: Boolean = false,
  val cookCount: Int = 0,
  val lastCookedTimestamp: Long = 0L,
  val personalNotes: String = "",
  val rating: Int = 0
)

@Entity(tableName = "grocery_items")
data class GroceryItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val recipeId: String? = null,
  val name: String,
  val amount: String = "",
  val isChecked: Boolean = false,
  val category: String = "General"
)
