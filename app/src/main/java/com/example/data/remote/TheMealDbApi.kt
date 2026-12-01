package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class MealDbResponse(
  @param:Json(name = "meals") val meals: List<MealDbItem>? = null
)

@JsonClass(generateAdapter = true)
data class MealDbFilterResponse(
  @param:Json(name = "meals") val meals: List<MealDbFilterSummary>? = null
)

@JsonClass(generateAdapter = true)
data class MealDbFilterSummary(
  @param:Json(name = "idMeal") val idMeal: String,
  @param:Json(name = "strMeal") val strMeal: String,
  @param:Json(name = "strMealThumb") val strMealThumb: String? = null
)

@JsonClass(generateAdapter = true)
data class MealDbItem(
  @param:Json(name = "idMeal") val idMeal: String,
  @param:Json(name = "strMeal") val strMeal: String,
  @param:Json(name = "strCategory") val strCategory: String? = null,
  @param:Json(name = "strArea") val strArea: String? = null,
  @param:Json(name = "strInstructions") val strInstructions: String? = null,
  @param:Json(name = "strMealThumb") val strMealThumb: String? = null,
  @param:Json(name = "strTags") val strTags: String? = null,
  @param:Json(name = "strYoutube") val strYoutube: String? = null,
  val strIngredient1: String? = null,
  val strIngredient2: String? = null,
  val strIngredient3: String? = null,
  val strIngredient4: String? = null,
  val strIngredient5: String? = null,
  val strIngredient6: String? = null,
  val strIngredient7: String? = null,
  val strIngredient8: String? = null,
  val strIngredient9: String? = null,
  val strIngredient10: String? = null,
  val strIngredient11: String? = null,
  val strIngredient12: String? = null,
  val strIngredient13: String? = null,
  val strIngredient14: String? = null,
  val strIngredient15: String? = null,
  val strIngredient16: String? = null,
  val strIngredient17: String? = null,
  val strIngredient18: String? = null,
  val strIngredient19: String? = null,
  val strIngredient20: String? = null,
  val strMeasure1: String? = null,
  val strMeasure2: String? = null,
  val strMeasure3: String? = null,
  val strMeasure4: String? = null,
  val strMeasure5: String? = null,
  val strMeasure6: String? = null,
  val strMeasure7: String? = null,
  val strMeasure8: String? = null,
  val strMeasure9: String? = null,
  val strMeasure10: String? = null,
  val strMeasure11: String? = null,
  val strMeasure12: String? = null,
  val strMeasure13: String? = null,
  val strMeasure14: String? = null,
  val strMeasure15: String? = null,
  val strMeasure16: String? = null,
  val strMeasure17: String? = null,
  val strMeasure18: String? = null,
  val strMeasure19: String? = null,
  val strMeasure20: String? = null
) {
  fun ingredientPairs(): List<Pair<String, String>> {
    val ingredients = listOf(
      strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
      strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
      strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15,
      strIngredient16, strIngredient17, strIngredient18, strIngredient19, strIngredient20
    )
    val measures = listOf(
      strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
      strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
      strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15,
      strMeasure16, strMeasure17, strMeasure18, strMeasure19, strMeasure20
    )
    return ingredients.zip(measures).mapNotNull { (ing, meas) ->
      val cleanIng = ing?.trim().orEmpty()
      if (cleanIng.isBlank()) null else cleanIng to (meas?.trim().orEmpty())
    }
  }
}

interface TheMealDbApi {
  @GET("search.php")
  suspend fun searchMealsByName(@Query("s") query: String): MealDbResponse

  @GET("filter.php")
  suspend fun filterMealsByIngredient(@Query("i") ingredient: String): MealDbFilterResponse

  @GET("filter.php")
  suspend fun filterMealsByCategory(@Query("c") category: String): MealDbFilterResponse

  @GET("lookup.php")
  suspend fun lookupMealById(@Query("i") id: String): MealDbResponse

  @GET("search.php")
  suspend fun searchMealsByFirstLetter(@Query("f") letter: String): MealDbResponse
}

object MealDbClient {
  private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(4, TimeUnit.SECONDS)
      .readTimeout(5, TimeUnit.SECONDS)
      .build()
  }

  val api: TheMealDbApi by lazy {
    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(TheMealDbApi::class.java)
  }
}
