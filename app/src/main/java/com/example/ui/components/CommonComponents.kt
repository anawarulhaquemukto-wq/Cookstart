package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Difficulty
import com.example.data.model.KitchenGlossaryTerm
import com.example.ui.theme.HerbSecondary
import com.example.ui.theme.HerbSecondaryContainer
import com.example.ui.theme.PaprikaPrimary
import com.example.ui.theme.WarningOrange
import com.example.ui.viewmodel.TimerState

@Composable
fun DifficultyBadge(difficulty: Difficulty, modifier: Modifier = Modifier) {
  val (bgColor, textColor) = when (difficulty) {
    Difficulty.SUPER_EASY -> HerbSecondaryContainer to HerbSecondary
    Difficulty.EASY -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.tertiary
    Difficulty.CASUAL -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
  }

  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bgColor,
    modifier = modifier
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
      Text(
        text = difficulty.label,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = textColor
      )
    }
  }
}

@Composable
fun MetricChip(icon: @Composable () -> Unit, label: String, modifier: Modifier = Modifier) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    icon()
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
fun BeginnerTipCard(
  title: String = "Beginner Tip",
  text: String,
  modifier: Modifier = Modifier,
  isWarning: Boolean = false
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isWarning) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
      } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
      }
    ),
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top
    ) {
      Icon(
        imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.Lightbulb,
        contentDescription = null,
        tint = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = if (isWarning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = text,
          fontSize = 13.sp,
          lineHeight = 18.sp,
          color = if (isWarning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
        )
      }
    }
  }
}

@Composable
fun InteractiveTimerBox(
  timerState: TimerState,
  onStart: () -> Unit,
  onResume: () -> Unit,
  onPause: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (timerState.isFinished) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        MaterialTheme.colorScheme.surfaceVariant
      }
    ),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Timer,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Step Timer",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
        }

        if (timerState.isFinished) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary
          ) {
            Text(
              text = "TIME'S UP!",
              color = MaterialTheme.colorScheme.onPrimary,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Timer Display
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(100.dp)
      ) {
        CircularProgressIndicator(
          progress = { if (timerState.totalSeconds > 0) timerState.progress else 0f },
          modifier = Modifier.size(100.dp),
          strokeWidth = 6.dp,
          color = if (timerState.isFinished) MaterialTheme.colorScheme.primary else PaprikaPrimary,
          trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        )
        Text(
          text = timerState.formattedTime,
          fontSize = 24.sp,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        if (timerState.totalSeconds == 0 || timerState.remainingSeconds == 0 && !timerState.isFinished) {
          Button(
            onClick = onStart,
            modifier = Modifier.testTag("start_timer_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Start Timer")
          }
        } else if (timerState.isRunning) {
          Button(
            onClick = onPause,
            modifier = Modifier.testTag("pause_timer_btn")
          ) {
            Icon(Icons.Default.Pause, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Pause")
          }
        } else if (!timerState.isFinished) {
          Button(
            onClick = onResume,
            modifier = Modifier.testTag("resume_timer_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Resume")
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (timerState.totalSeconds > 0) {
          IconButton(
            onClick = onReset,
            modifier = Modifier.testTag("reset_timer_btn")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset Timer")
          }
        }
      }
    }
  }
}

@Composable
fun GlossaryTermDialog(
  term: KitchenGlossaryTerm,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(term.term, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = term.plainDefinition,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.Medium
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "👀 Visual Cue:",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
              text = term.visualHowTo,
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSecondaryContainer
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "⚠️ Avoid this rookie mistake:",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
              text = term.commonMistake,
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Got It!")
      }
    }
  )
}

@Composable
fun StarRatingBar(
  rating: Int,
  onRatingChanged: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    for (i in 1..5) {
      IconButton(
        onClick = { onRatingChanged(i) },
        modifier = Modifier.size(36.dp)
      ) {
        Icon(
          imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarOutline,
          contentDescription = "Rating $i",
          tint = if (i <= rating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
        )
      }
    }
  }
}
