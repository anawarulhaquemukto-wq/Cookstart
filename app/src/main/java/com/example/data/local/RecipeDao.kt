package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
  @Query("SELECT * FROM user_recipe_states")
  fun getAllUserRecipeStates(): Flow<List<UserRecipeState>>

  @Query("SELECT * FROM user_recipe_states WHERE recipeId = :recipeId LIMIT 1")
  fun getUserRecipeState(recipeId: String): Flow<UserRecipeState?>

  @Query("SELECT * FROM user_recipe_states WHERE recipeId = :recipeId LIMIT 1")
  suspend fun getUserRecipeStateSync(recipeId: String): UserRecipeState?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdateUserRecipeState(state: UserRecipeState)

  @Query("UPDATE user_recipe_states SET isFavorite = :isFavorite WHERE recipeId = :recipeId")
  suspend fun updateFavorite(recipeId: String, isFavorite: Boolean)

  @Query("UPDATE user_recipe_states SET isMastered = :isMastered, cookCount = cookCount + 1, lastCookedTimestamp = :timestamp WHERE recipeId = :recipeId")
  suspend fun markMastered(recipeId: String, isMastered: Boolean, timestamp: Long)

  @Query("UPDATE user_recipe_states SET personalNotes = :notes, rating = :rating WHERE recipeId = :recipeId")
  suspend fun updateNotesAndRating(recipeId: String, notes: String, rating: Int)

  // Grocery DAO
  @Query("SELECT * FROM grocery_items ORDER BY isChecked ASC, id DESC")
  fun getAllGroceryItems(): Flow<List<GroceryItem>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGroceryItem(item: GroceryItem): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGroceryItems(items: List<GroceryItem>)

  @Update
  suspend fun updateGroceryItem(item: GroceryItem)

  @Query("DELETE FROM grocery_items WHERE id = :id")
  suspend fun deleteGroceryItem(id: Long)

  @Query("DELETE FROM grocery_items WHERE isChecked = 1")
  suspend fun clearCheckedGroceryItems()

  @Query("DELETE FROM grocery_items")
  suspend fun clearAllGroceryItems()
}
