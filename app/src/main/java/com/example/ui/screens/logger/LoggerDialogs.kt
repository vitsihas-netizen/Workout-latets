package com.example.ui.screens.logger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppAlertDialog
import com.example.ui.components.AppChoiceChip
import com.example.ui.components.AppDestructiveButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppTextButton
import com.example.ui.components.AppTextField
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.NumericTabularSmall
import com.example.ui.theme.SlateSecondaryText
import com.example.ui.theme.SoftMistSurface
import com.example.ui.viewmodel.ActiveExerciseBlock

private val TEMPO_REGEX = Regex("^\\d-\\d-(\\d|[xX])-\\d$")

@Composable
fun TempoEditorDialog(
  block: ActiveExerciseBlock,
  onApplyTempo: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val currentTempo = block.sets.firstOrNull()?.tempo ?: block.exercise.defaultTempo
  var tempoDraft by remember(block.exercise.id) { mutableStateOf(currentTempo) }
  val presets = listOf("2-0-1-0", "3-0-1-0", "3-1-1-0", "2-1-1-0", "1-0-1-0")
  val trimmed = tempoDraft.trim()
  val isValid = trimmed.isEmpty() || TEMPO_REGEX.matches(trimmed)

  AppAlertDialog(
    onDismissRequest = onDismiss,
    eyebrow = "Cadence & Eccentric",
    title = "Tempo • ${block.exercise.name}",
    body = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Seconds: Lowering – Stretch Pause – Lifting – Top Pause",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSecondaryText,
        )
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(presets) { preset ->
            AppChoiceChip(
              label = preset,
              selected = tempoDraft == preset,
              onClick = { tempoDraft = preset },
              textStyle = NumericTabularSmall,
            )
          }
        }
        AppTextField(
          value = tempoDraft,
          onValueChange = { raw ->
            tempoDraft = raw.filter { it.isDigit() || it == '-' || it == 'x' || it == 'X' }.take(7)
          },
          label = "Custom Tempo (e.g. 3-1-1-0)",
          isError = !isValid,
          supportingText = {
            if (!isValid) {
              Text("Use 4-part format like 3-1-1-0 or 2-0-X-0")
            }
          },
          containerColor = SoftMistSurface,
          modifier = Modifier.testTag("tempo_custom_input"),
        )
      }
    },
    confirmButton = {
      AppPrimaryButton(
        enabled = isValid,
        onClick = {
          val normalized = trimmed.ifBlank { block.exercise.defaultTempo }
          onApplyTempo(normalized)
        },
      ) {
        Text("Apply to Sets")
      }
    },
    dismissButton = {
      AppTextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun EmptyFinishDialog(
  onSaveAnyway: () -> Unit,
  onDismiss: () -> Unit,
) {
  AppAlertDialog(
    onDismissRequest = onDismiss,
    eyebrow = "No Completed Sets",
    eyebrowColor = AmberWarning,
    title = "No Sets Checked Off Yet",
    body = {
      Text(
        text =
          "Tap the checkmark circle on the right of each set as you finish it so it counts toward your volume and history. Save an empty session anyway?",
        style = MaterialTheme.typography.bodyMedium,
        color = SlateSecondaryText,
      )
    },
    confirmButton = {
      AppTextButton(onClick = onSaveAnyway) {
        Text("Save Anyway")
      }
    },
    dismissButton = {
      AppPrimaryButton(onClick = onDismiss) { Text("Keep Lifting") }
    },
  )
}

@Composable
fun DiscardWorkoutDialog(
  onConfirmDiscard: () -> Unit,
  onDismiss: () -> Unit,
) {
  AppAlertDialog(
    onDismissRequest = onDismiss,
    eyebrow = "End Session",
    eyebrowColor = CrimsonDanger,
    title = "Discard Workout?",
    body = {
      Text(
        text = "Logged sets in this active session will not be saved to history.",
        style = MaterialTheme.typography.bodyMedium,
        color = SlateSecondaryText,
      )
    },
    confirmButton = {
      AppDestructiveButton(onClick = onConfirmDiscard) {
        Text("Discard")
      }
    },
    dismissButton = {
      AppTextButton(onClick = onDismiss) { Text("Keep Lifting") }
    },
  )
}
