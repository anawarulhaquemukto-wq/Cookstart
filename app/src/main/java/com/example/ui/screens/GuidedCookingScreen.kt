package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.KitchenGlossaryTerm
import com.example.data.model.Recipe
import com.example.data.model.RecipeStep
import com.example.ui.components.BeginnerTipCard
import com.example.ui.components.GlossaryTermDialog
import com.example.ui.components.InteractiveTimerBox
import com.example.ui.components.QuickTipCard
import com.example.ui.components.QuickTipTooltipOverlay
import com.example.ui.components.StarRatingBar
import com.example.ui.components.StepTechniquePillsRow
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.viewmodel.RecipeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedCookingScreen(
  recipeId: String,
  servingsMultiplier: Double,
  viewModel: RecipeViewModel,
  onFinishCooking: () -> Unit,
  modifier: Modifier = Modifier
) {
  val recipe = viewModel.repositoryRef.getRecipeById(recipeId)
  val userStates by viewModel.userRecipeStates.collectAsStateWithLifecycle()
  val timerState by viewModel.timerState.collectAsStateWithLifecycle()

  var currentStepIndex by remember { mutableIntStateOf(0) }
  var isCookComplete by remember { mutableStateOf(false) }
  var selectedGlossaryTerm by remember { mutableStateOf<KitchenGlossaryTerm?>(null) }
  var activeQuickTipStep by remember { mutableStateOf<RecipeStep?>(null) }

  // Completion Form state
  val existingState = userStates[recipeId]
  var personalNotes by remember { mutableStateOf(existingState?.personalNotes ?: "") }
  var rating by remember { mutableIntStateOf(existingState?.rating ?: 5) }
  var isMasteredChecked by remember { mutableStateOf(existingState?.isMastered ?: true) }

  if (recipe == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Text("Recipe not found")
    }
    return
  }

  val totalSteps = recipe.steps.size
  val currentStep = recipe.steps.getOrNull(currentStepIndex)
  val stepProgress = if (totalSteps > 0) ((currentStepIndex + 1).toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f) else 1f

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = recipe.title,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )
            if (!isCookComplete) {
              Text(
                text = "Step ${currentStepIndex + 1} of $totalSteps",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = {
              viewModel.stopTimer()
              onFinishCooking()
            },
            modifier = Modifier.testTag("guided_cooking_exit_btn")
          ) {
            Icon(Icons.Default.Close, contentDescription = "Exit Cooking Mode")
          }
        },
        actions = {
          // Context-aware Quick Tip & Technique Overlay Button
          IconButton(
            onClick = {
              if (!isCookComplete && currentStep != null) {
                activeQuickTipStep = currentStep
              } else {
                selectedGlossaryTerm = viewModel.repositoryRef.glossary.firstOrNull()
              }
            },
            modifier = Modifier.testTag("jargon_helper_btn")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "Cooking Terms Helper",
              tint = MaterialTheme.colorScheme.primary
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    },
    bottomBar = {
      if (!isCookComplete) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 8.dp,
          shadowElevation = 8.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            if (currentStepIndex > 0) {
              OutlinedButton(
                onClick = {
                  currentStepIndex--
                  viewModel.stopTimer()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("prev_step_btn")
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Previous")
              }
              Spacer(modifier = Modifier.width(12.dp))
            }

            Button(
              onClick = {
                if (currentStepIndex < totalSteps - 1) {
                  currentStepIndex++
                  viewModel.stopTimer()
                } else {
                  isCookComplete = true
                  viewModel.stopTimer()
                }
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .weight(1f)
                .testTag("next_step_btn")
            ) {
              Text(
                text = if (currentStepIndex < totalSteps - 1) "Next Step" else "Finish Cooking!",
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = if (currentStepIndex < totalSteps - 1) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }
    }
  ) { innerPadding ->
    Column(
      modifier = modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      if (!isCookComplete) {
        LinearProgressIndicator(
          progress = { stepProgress },
          modifier = Modifier.fillMaxWidth(),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
      }

      if (isCookComplete) {
        // Cooking Completion Celebration Screen
        CookingCompleteSection(
          recipe = recipe,
          rating = rating,
          onRatingChange = { rating = it },
          personalNotes = personalNotes,
          onNotesChange = { personalNotes = it },
          isMastered = isMasteredChecked,
          onMasteredChange = { isMasteredChecked = it },
          onSave = {
            viewModel.markMastered(recipe.id, isMasteredChecked)
            viewModel.saveNotesAndRating(recipe.id, personalNotes, rating)
            onFinishCooking()
          }
        )
      } else if (currentStep != null) {
        // Active Step Content
        AnimatedContent(
          targetState = currentStep,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "step_content_anim"
        ) { step ->
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            // Step Number & Title
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth()
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${step.stepNumber}",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = step.shortTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            // Main Large Instruction Text for High Readability
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = step.instruction,
                fontSize = 17.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(18.dp)
              )
            }

            // Interactive Technique & Quick Tip Tooltip Pills
            StepTechniquePillsRow(
              step = step,
              glossary = viewModel.repositoryRef.glossary,
              onTermClicked = { selectedGlossaryTerm = it },
              onQuickTipClicked = { activeQuickTipStep = step }
            )

            // Dedicated Quick Tip Card
            QuickTipCard(
              step = step,
              onOpenOverlay = { activeQuickTipStep = step }
            )

            // Visual Cue Callout ("Look for...")
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = "👀", fontSize = 22.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "VISUAL DONENESS CUE:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                  )
                  Text(
                    text = step.visualCue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                  )
                }
              }
            }

            // Step Ingredients Needed
            if (step.stepIngredients.isNotEmpty()) {
              Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.Restaurant,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Ingredients For This Step:",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  step.stepIngredients.forEach { ing ->
                    Text(
                      text = "• $ing",
                      fontSize = 13.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }
              }
            }

            // Beginner Alert (Watch-out tip)
            if (step.beginnerAlert != null) {
              BeginnerTipCard(
                title = "Beginner Watch-Out",
                text = step.beginnerAlert,
                isWarning = true
              )
            }

            // Step Timer if needed
            if (step.timerSeconds != null) {
              InteractiveTimerBox(
                timerState = timerState,
                onStart = { viewModel.startTimer(step.timerSeconds, step.shortTitle) },
                onResume = { viewModel.resumeTimer() },
                onPause = { viewModel.pauseTimer() },
                onReset = { viewModel.resetTimer() }
              )
            }

            Spacer(modifier = Modifier.height(20.dp))
          }
        }
      }
    }
  }

  // Jargon Glossary Dialog
  selectedGlossaryTerm?.let { term ->
    GlossaryTermDialog(
      term = term,
      onDismiss = { selectedGlossaryTerm = null }
    )
  }

  // Quick Tip & Technique Tooltip Overlay
  activeQuickTipStep?.let { tipStep ->
    val textLower = "${tipStep.shortTitle} ${tipStep.instruction}".lowercase()
    val matchedTerms = viewModel.repositoryRef.glossary.filter { term ->
      val keyword = term.term.substringBefore(" ").substringBefore("(").trim().lowercase()
      keyword.length >= 4 && textLower.contains(keyword)
    }
    QuickTipTooltipOverlay(
      step = tipStep,
      matchedGlossaryTerms = matchedTerms,
      onDismiss = { activeQuickTipStep = null }
    )
  }
}

@Composable
private fun CookingCompleteSection(
  recipe: Recipe,
  rating: Int,
  onRatingChange: (Int) -> Unit,
  personalNotes: String,
  onNotesChange: (String) -> Unit,
  isMastered: Boolean,
  onMasteredChange: (Boolean) -> Unit,
  onSave: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Surface(
      shape = CircleShape,
      color = HerbSecondary,
      modifier = Modifier.size(72.dp)
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(44.dp)
        )
      }
    }

    Text(
      text = "You Made It! 🎉",
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.ExtraBold,
      color = MaterialTheme.colorScheme.onSurface
    )

    Text(
      text = "Congratulations! You just cooked '${recipe.title}' from scratch.",
      textAlign = TextAlign.Center,
      fontSize = 14.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    // Rate your dish
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "How did it taste?",
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        StarRatingBar(
          rating = rating,
          onRatingChanged = onRatingChange
        )
      }
    }

    // Personal Chef Notes
    OutlinedTextField(
      value = personalNotes,
      onValueChange = onNotesChange,
      label = { Text("Your Cooking Notes (e.g. added more garlic, cooked 1m less)") },
      minLines = 3,
      maxLines = 5,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("recipe_notes_input"),
      shape = RoundedCornerShape(12.dp)
    )

    // Mastered Checkbox
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
      modifier = Modifier
        .fillMaxWidth()
        .clickable { onMasteredChange(!isMastered) }
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = if (isMastered) Icons.Default.CheckCircle else Icons.Default.Star,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Mark as Mastered in My Kitchen",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer
          )
          Text(
            text = "Adds a gold mastery badge and tracks your cooking journey.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Button(
      onClick = onSave,
      shape = RoundedCornerShape(14.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("save_cooked_recipe_btn")
    ) {
      Text(
        text = "Save & Finish",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
      )
    }
  }
}
