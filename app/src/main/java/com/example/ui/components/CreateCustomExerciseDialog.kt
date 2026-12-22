package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.MuscleGroup
import com.example.ui.theme.AlabasterBackground
import com.example.ui.theme.AppTheme
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NumericTabularLarge
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentLight
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlatePrimaryText
import com.example.ui.theme.SlateSecondaryText

private val EquipmentQuickPresets =
  listOf("Dumbbells", "Barbell", "Cable Machine", "Bodyweight", "Machine")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCustomExerciseDialog(
  initialMuscleGroup: MuscleGroup? = null,
  onSave: (
    name: String,
    muscleGroup: MuscleGroup,
    equipment: String,
    primaryMuscles: List<String>,
    baseSets: Int,
    repMin: Int,
    repMax: Int,
    isBarbell: Boolean,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var selectedGroup by remember { mutableStateOf(initialMuscleGroup ?: MuscleGroup.ABS) }
  var equipment by remember { mutableStateOf("Bodyweight") }
  var selectedMuscles by remember(selectedGroup) {
    mutableStateOf(listOf(AnatomyCatalogSeed.suggestedMuscleLabelsFor(selectedGroup).first()))
  }
  var baseSets by remember { mutableIntStateOf(4) }
  var repMin by remember { mutableIntStateOf(10) }
  var repMax by remember { mutableIntStateOf(15) }
  var isBarbell by remember { mutableStateOf(false) }

  val suggestedMuscles = remember(selectedGroup) {
    AnatomyCatalogSeed.suggestedMuscleLabelsFor(selectedGroup)
  }

  AppModalBottomSheet(
    onDismissRequest = onDismiss,
    fillMaxHeight = true,
    containerColor = AlabasterBackground,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AppSheetHeader(
        eyebrow = "CUSTOM EXERCISE BUILDER",
        title = "Add Your Own Exercise",
        onClose = onDismiss,
        closeButtonTag = "close_create_custom_ex_btn",
      )

      BentoCard {
        Text(
          text = "Exercise Name",
          style = MaterialTheme.typography.labelLarge,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(6.dp))
        AppTextField(
          value = name,
          onValueChange = { name = it.take(60) },
          placeholder = "e.g., Decline Dragon Flag, Weighted Plank",
          singleLine = true,
          modifier = Modifier.testTag("custom_ex_name_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Muscle Group",
          style = MaterialTheme.typography.labelLarge,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          MuscleGroup.entries.forEach { group ->
            AppChoiceChip(
              label = group.displayName,
              selected = selectedGroup == group,
              onClick = { selectedGroup = group },
              selectedContainerColor = ObsidianSurface,
              modifier = Modifier.testTag("custom_ex_group_${group.name}"),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Target Anatomy Muscles",
          style = MaterialTheme.typography.labelLarge,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          suggestedMuscles.forEach { muscle ->
            val checked = muscle in selectedMuscles
            AppChoiceChip(
              label = muscle,
              selected = checked,
              onClick = {
                selectedMuscles =
                  if (checked && selectedMuscles.size > 1) selectedMuscles - muscle
                  else if (checked) selectedMuscles
                  else (selectedMuscles + muscle).distinct()
              },
              containerColor = PureCardSurface,
              selectedContainerColor = CobaltContainer,
              contentColor = SlatePrimaryText,
              selectedContentColor = CobaltPrimary,
              selectedBorderColor = CobaltPrimary,
            )
          }
        }
      }

      BentoCard {
        Text(
          text = "Equipment",
          style = MaterialTheme.typography.labelLarge,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          EquipmentQuickPresets.forEach { preset ->
            AppChoiceChip(
              label = preset,
              selected = equipment.equals(preset, ignoreCase = true),
              onClick = {
                equipment = preset
                isBarbell = preset == "Barbell"
              },
            )
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        AppTextField(
          value = equipment,
          onValueChange = { equipment = it.take(40) },
          label = "Equipment Label",
          singleLine = true,
          modifier = Modifier.testTag("custom_ex_equipment_input"),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = "Olympic Barbell Lift",
              style = MaterialTheme.typography.titleSmall,
              color = SlatePrimaryText,
            )
            Text(
              text = "Enables barbell plate ramp & 2.5 kg / 5 lb progression steps.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSecondaryText,
            )
          }
          AppSwitch(
            checked = isBarbell,
            onCheckedChange = { isBarbell = it },
            checkedTrackColor = CobaltPrimary,
          )
        }
      }

      BentoCard {
        Text(
          text = "Default Sets & Rep Targets",
          style = MaterialTheme.typography.labelLarge,
          color = SlatePrimaryText,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CustomStepperField(
            label = "SETS",
            value = baseSets,
            onMinus = { baseSets = (baseSets - 1).coerceIn(1, 8) },
            onPlus = { baseSets = (baseSets + 1).coerceIn(1, 8) },
            minusTag = "custom_ex_sets_minus",
            plusTag = "custom_ex_sets_plus",
            modifier = Modifier.weight(1f),
          )
          CustomStepperField(
            label = "MIN REPS",
            value = repMin,
            onMinus = {
              repMin = (repMin - 1).coerceIn(1, 50)
              if (repMax < repMin) repMax = repMin
            },
            onPlus = {
              repMin = (repMin + 1).coerceIn(1, 50)
              if (repMax < repMin) repMax = repMin
            },
            minusTag = "custom_ex_repmin_minus",
            plusTag = "custom_ex_repmin_plus",
            modifier = Modifier.weight(1f),
          )
          CustomStepperField(
            label = "MAX REPS",
            value = repMax,
            onMinus = { repMax = (repMax - 1).coerceIn(repMin, 50) },
            onPlus = { repMax = (repMax + 1).coerceIn(repMin, 50) },
            minusTag = "custom_ex_repmax_minus",
            plusTag = "custom_ex_repmax_plus",
            modifier = Modifier.weight(1f),
          )
        }
      }

      AppPrimaryButton(
        onClick = {
          onSave(
            name.trim(),
            selectedGroup,
            equipment.trim(),
            selectedMuscles,
            baseSets,
            repMin,
            repMax,
            isBarbell,
          )
        },
        enabled = name.trim().isNotEmpty(),
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = OnAccentLight),
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("save_custom_exercise_btn"),
      ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Save Custom Exercise", style = MaterialTheme.typography.titleMedium)
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun CustomStepperField(
  label: String,
  value: Int,
  onMinus: () -> Unit,
  onPlus: () -> Unit,
  minusTag: String,
  plusTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = AppDesignTokens.SubCardShape,
    color = PureCardSurface,
    border = BorderStroke(AppTheme.borders.standard, AppTheme.colors.separator),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = SlateSecondaryText)
      Spacer(modifier = Modifier.height(2.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onMinus, modifier = Modifier.size(48.dp).testTag(minusTag)) {
          Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = SlatePrimaryText)
        }
        Text(
          text = "$value",
          style = NumericTabularLarge,
          color = SlatePrimaryText,
          maxLines = 1,
        )
        IconButton(onClick = onPlus, modifier = Modifier.size(48.dp).testTag(plusTag)) {
          Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = CobaltPrimary)
        }
      }
    }
  }
}
