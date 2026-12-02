package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.ApkDownloadBottomSheet
import com.example.ui.screens.GuidedCookingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KitchenGuideScreen
import com.example.ui.screens.MyKitchenScreen
import com.example.ui.screens.PantryMatcherScreen
import com.example.ui.screens.RecipeDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.CookStartTheme
import com.example.ui.viewmodel.RecipeViewModel
import com.example.util.ApkDownloadHelper

sealed class AppDestination(
  val route: String,
  val title: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
) {
  object Home : AppDestination("home", "Recipes", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "nav_tab_recipes")
  object Search : AppDestination("search", "AI Search", Icons.Filled.Search, Icons.Outlined.Search, "nav_tab_search")
  object KitchenGuide : AppDestination("guide", "Kitchen 101", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_tab_guide")
  object PantryMatcher : AppDestination("pantry", "Fridge Match", Icons.Filled.Kitchen, Icons.Outlined.Kitchen, "nav_tab_pantry")
  object MyKitchen : AppDestination("my_kitchen", "My Kitchen", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_tab_my_kitchen")

  companion object {
    val bottomTabs = listOf(Home, Search, PantryMatcher, KitchenGuide, MyKitchen)
  }
}

class MainActivity : ComponentActivity() {

  private val viewModel: RecipeViewModel by viewModels()
  private var downloadDeepLinkTrigger by mutableIntStateOf(0)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if (ApkDownloadHelper.isAppDownloadIntent(intent)) {
      downloadDeepLinkTrigger++
    }
    setContent {
      CookStartTheme {
        CookStartApp(
          viewModel = viewModel,
          downloadDeepLinkTrigger = downloadDeepLinkTrigger
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (ApkDownloadHelper.isAppDownloadIntent(intent)) {
      downloadDeepLinkTrigger++
    }
  }
}

@Composable
fun CookStartApp(
  viewModel: RecipeViewModel,
  downloadDeepLinkTrigger: Int = 0
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  var showDeepLinkDownloadSheet by remember { mutableStateOf(false) }
  LaunchedEffect(downloadDeepLinkTrigger) {
    if (downloadDeepLinkTrigger > 0) {
      showDeepLinkDownloadSheet = true
    }
  }

  val isBottomBarVisible = AppDestination.bottomTabs.any { it.route == currentRoute }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      AnimatedVisibility(
        visible = isBottomBarVisible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
      ) {
        NavigationBar(
          tonalElevation = 6.dp
        ) {
          AppDestination.bottomTabs.forEach { tab ->
            val isSelected = currentRoute == tab.route
            NavigationBarItem(
              selected = isSelected,
              onClick = {
                if (currentRoute != tab.route) {
                  navController.navigate(tab.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                      saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                  }
                }
              },
              icon = {
                Icon(
                  imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.title
                )
              },
              label = {
                Text(
                  text = tab.title,
                  fontSize = 11.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
              },
              modifier = Modifier.testTag(tab.testTag)
            )
          }
        }
      }
    }
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = AppDestination.Home.route,
      modifier = Modifier.padding(innerPadding)
    ) {
      composable(AppDestination.Home.route) {
        HomeScreen(
          viewModel = viewModel,
          onRecipeSelected = { recipeId ->
            navController.navigate("recipe_detail/$recipeId")
          },
          onOpenKitchenGuide = {
            navController.navigate(AppDestination.KitchenGuide.route)
          },
          onOpenSearch = {
            navController.navigate(AppDestination.Search.route)
          }
        )
      }

      composable(AppDestination.Search.route) {
        SearchScreen(
          viewModel = viewModel,
          onRecipeSelected = { recipeId ->
            navController.navigate("recipe_detail/$recipeId")
          }
        )
      }

      composable(AppDestination.KitchenGuide.route) {
        KitchenGuideScreen(viewModel = viewModel)
      }

      composable(AppDestination.PantryMatcher.route) {
        PantryMatcherScreen(
          viewModel = viewModel,
          onRecipeSelected = { recipeId ->
            navController.navigate("recipe_detail/$recipeId")
          }
        )
      }

      composable(AppDestination.MyKitchen.route) {
        MyKitchenScreen(
          viewModel = viewModel,
          onRecipeSelected = { recipeId ->
            navController.navigate("recipe_detail/$recipeId")
          }
        )
      }

      composable(
        route = "recipe_detail/{recipeId}",
        arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
      ) { backStackEntry ->
        val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
        RecipeDetailScreen(
          recipeId = recipeId,
          viewModel = viewModel,
          onNavigateBack = { navController.popBackStack() },
          onStartCooking = { rId, multiplier ->
            navController.navigate("guided_cooking/$rId/$multiplier")
          },
          onOpenShoppingList = {
            viewModel.openShoppingListTab()
            navController.navigate(AppDestination.MyKitchen.route) {
              popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
              }
              launchSingleTop = true
              restoreState = true
            }
          }
        )
      }

      composable(
        route = "guided_cooking/{recipeId}/{multiplier}",
        arguments = listOf(
          navArgument("recipeId") { type = NavType.StringType },
          navArgument("multiplier") { type = NavType.FloatType; defaultValue = 1.0f }
        )
      ) { backStackEntry ->
        val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
        val multiplier = backStackEntry.arguments?.getFloat("multiplier")?.toDouble() ?: 1.0
        GuidedCookingScreen(
          recipeId = recipeId,
          servingsMultiplier = multiplier,
          viewModel = viewModel,
          onFinishCooking = {
            navController.popBackStack()
          }
        )
      }
    }
  }

  if (showDeepLinkDownloadSheet) {
    ApkDownloadBottomSheet(onDismiss = { showDeepLinkDownloadSheet = false })
  }
}
