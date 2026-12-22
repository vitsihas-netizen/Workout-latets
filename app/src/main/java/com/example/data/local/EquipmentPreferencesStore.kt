package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.engine.PlateAndWarmupCalculator
import com.example.domain.model.AppThemeMode
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.IntensityDisplayMode
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.TrainingCyclePreset
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutDaySlot
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.equipmentDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "anatomy_flow_prefs")

data class EquipmentPreferences(
  val weightUnit: WeightUnit = WeightUnit.KG,
  val barWeightKg: Double = 20.0,
  val barWeightLb: Double = 45.0,
  val kgPlateInventory: Map<Double, Int> = PlateAndWarmupCalculator.defaultKgPlateInventory,
  val lbPlateInventory: Map<Double, Int> = PlateAndWarmupCalculator.defaultLbPlateInventory,
  val intensityMode: IntensityDisplayMode = IntensityDisplayMode.RIR,
  val defaultCompoundRestSec: Int = 120,
  val defaultIsolationRestSec: Int = 75,
  val liveNotificationsEnabled: Boolean = true,
  val notificationTheme: NotificationThemeStyle = NotificationThemeStyle.OBSIDIAN_PRO,
  val notificationWeightStepKg: Double = 2.5,
  val notificationWeightStepLb: Double = 5.0,
  val notificationShowNextSets: Boolean = true,
  val notificationShowMuscleIcon: Boolean = true,
  val notificationUseCompactLiveChip: Boolean = false,
  val cyclePreset: TrainingCyclePreset = TrainingCyclePreset.BRO_SPLIT_6DAY,
  val weeklySchedule: Map<Int, WorkoutDaySlot> =
    WorkoutDaySlot.defaultScheduleFor(cyclePreset),
  val slotExerciseOverrides: Map<WorkoutDaySlot, List<String>> = emptyMap(),
  val dailyExerciseOverrides: Map<Int, List<String>> = emptyMap(),
  val dailySlotMixes: Map<Int, List<WorkoutDaySlot>> = emptyMap(),
  val customExercises: List<ExerciseDefinition> = emptyList(),
  val lastFeelingScore: Int = 3,
  val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
) {
  fun slotForDayOfWeek(dayOfWeek: Int): WorkoutDaySlot =
    weeklySchedule[dayOfWeek.coerceIn(1, 7)]
      ?: WorkoutDaySlot.defaultScheduleFor(cyclePreset)[dayOfWeek.coerceIn(1, 7)]
      ?: WorkoutDaySlot.REST

  fun mixSlotsForDay(dayOfWeek: Int): List<WorkoutDaySlot> {
    val clamped = dayOfWeek.coerceIn(1, 7)
    val slot = slotForDayOfWeek(clamped)
    return when {
      slot == WorkoutDaySlot.CUSTOM_MIX -> dailySlotMixes[clamped].orEmpty()
      slot.isRestDay -> emptyList()
      else -> listOf(slot)
    }
  }

  fun dayShortTag(dayOfWeek: Int): String {
    val clamped = dayOfWeek.coerceIn(1, 7)
    val slot = slotForDayOfWeek(clamped)
    val mix = dailySlotMixes[clamped].orEmpty()
    return if (slot == WorkoutDaySlot.CUSTOM_MIX && mix.isNotEmpty()) {
      mix.joinToString("+") { it.shortTag }
    } else {
      slot.shortTag
    }
  }

  fun dayDisplayTitle(dayOfWeek: Int): String {
    val clamped = dayOfWeek.coerceIn(1, 7)
    val slot = slotForDayOfWeek(clamped)
    val mix = dailySlotMixes[clamped].orEmpty()
    return if (slot == WorkoutDaySlot.CUSTOM_MIX && mix.isNotEmpty()) {
      "Custom: ${mix.joinToString(" + ") { it.shortTag }}"
    } else {
      slot.displayName
    }
  }

  fun exerciseIdsForSlot(slot: WorkoutDaySlot): List<String> =
    slotExerciseOverrides[slot]?.takeIf { it.isNotEmpty() } ?: slot.defaultExerciseIds

  fun combineExercisesForSlots(slots: List<WorkoutDaySlot>): List<String> =
    slots
      .filter { !it.isRestDay && it != WorkoutDaySlot.CUSTOM_MIX }
      .flatMap { exerciseIdsForSlot(it) }
      .distinct()

  fun exerciseIdsForDay(dayOfWeek: Int): List<String> {
    val clamped = dayOfWeek.coerceIn(1, 7)
    val slot = slotForDayOfWeek(clamped)
    if (slot.isRestDay && dailyExerciseOverrides[clamped].isNullOrEmpty()) return emptyList()
    val explicit = dailyExerciseOverrides[clamped]?.takeIf { it.isNotEmpty() }
    if (explicit != null) return explicit
    val mix = dailySlotMixes[clamped].orEmpty()
    if (slot == WorkoutDaySlot.CUSTOM_MIX && mix.isNotEmpty()) {
      return combineExercisesForSlots(mix)
    }
    return exerciseIdsForSlot(slot)
  }
}

class EquipmentPreferencesStore(private val context: Context) {

  private object Keys {
    val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
    val BAR_WEIGHT_KG = doublePreferencesKey("bar_weight_kg")
    val BAR_WEIGHT_LB = doublePreferencesKey("bar_weight_lb")
    val KG_PLATES = stringPreferencesKey("kg_plate_inventory")
    val LB_PLATES = stringPreferencesKey("lb_plate_inventory")
    val INTENSITY_MODE = stringPreferencesKey("intensity_mode")
    val COMPOUND_REST = intPreferencesKey("compound_rest_sec")
    val ISOLATION_REST = intPreferencesKey("isolation_rest_sec")
    val LIVE_NOTIFICATIONS_ENABLED = booleanPreferencesKey("live_notifications_enabled")
    val NOTIF_THEME = stringPreferencesKey("notif_theme")
    val NOTIF_WEIGHT_STEP_KG = doublePreferencesKey("notif_weight_step_kg")
    val NOTIF_WEIGHT_STEP_LB = doublePreferencesKey("notif_weight_step_lb")
    val NOTIF_SHOW_NEXT_SETS = booleanPreferencesKey("notif_show_next_sets")
    val NOTIF_SHOW_MUSCLE_ICON = booleanPreferencesKey("notif_show_muscle_icon")
    val NOTIF_COMPACT_CHIP = booleanPreferencesKey("notif_compact_chip")
    val CYCLE_PRESET = stringPreferencesKey("cycle_preset")
    val WEEKLY_SCHEDULE = stringPreferencesKey("weekly_schedule")
    val SLOT_EXERCISE_OVERRIDES = stringPreferencesKey("slot_exercise_overrides")
    val DAILY_EXERCISE_OVERRIDES = stringPreferencesKey("daily_exercise_overrides")
    val DAILY_SLOT_MIXES = stringPreferencesKey("daily_slot_mixes")
    val CUSTOM_EXERCISES = stringPreferencesKey("custom_exercises")
    val LAST_FEELING_SCORE = intPreferencesKey("last_feeling_score")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val preferencesFlow: Flow<EquipmentPreferences> =
    context.equipmentDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
      val unit =
        runCatching { WeightUnit.valueOf(prefs[Keys.WEIGHT_UNIT] ?: WeightUnit.KG.name) }
          .getOrDefault(WeightUnit.KG)
      val intensityMode =
        runCatching {
            IntensityDisplayMode.valueOf(
              prefs[Keys.INTENSITY_MODE] ?: IntensityDisplayMode.RIR.name
            )
          }
          .getOrDefault(IntensityDisplayMode.RIR)
      val notifTheme =
        runCatching {
            NotificationThemeStyle.valueOf(
              prefs[Keys.NOTIF_THEME] ?: NotificationThemeStyle.OBSIDIAN_PRO.name
            )
          }
          .getOrDefault(NotificationThemeStyle.OBSIDIAN_PRO)
      val cyclePreset =
        runCatching {
            TrainingCyclePreset.valueOf(
              prefs[Keys.CYCLE_PRESET] ?: TrainingCyclePreset.BRO_SPLIT_6DAY.name
            )
          }
          .getOrDefault(TrainingCyclePreset.BRO_SPLIT_6DAY)
      val schedule =
        parseWeeklySchedule(prefs[Keys.WEEKLY_SCHEDULE])
          ?: WorkoutDaySlot.defaultScheduleFor(cyclePreset)
      val overrides = parseSlotExerciseOverrides(prefs[Keys.SLOT_EXERCISE_OVERRIDES])
      val dailyOverrides = parseDailyExerciseOverrides(prefs[Keys.DAILY_EXERCISE_OVERRIDES])
      val dailyMixes = parseDailySlotMixes(prefs[Keys.DAILY_SLOT_MIXES])
      val customExercises = parseCustomExercises(prefs[Keys.CUSTOM_EXERCISES])
      val themeMode =
        runCatching {
            AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name)
          }
          .getOrDefault(AppThemeMode.SYSTEM)
      AnatomyCatalogSeed.setCustomExercises(customExercises)

      EquipmentPreferences(
        weightUnit = unit,
        barWeightKg = prefs[Keys.BAR_WEIGHT_KG]?.takeIf { it.isFinite() && it > 0.0 } ?: 20.0,
        barWeightLb = prefs[Keys.BAR_WEIGHT_LB]?.takeIf { it.isFinite() && it > 0.0 } ?: 45.0,
        kgPlateInventory =
          parseInventory(prefs[Keys.KG_PLATES])
            ?: PlateAndWarmupCalculator.defaultKgPlateInventory,
        lbPlateInventory =
          parseInventory(prefs[Keys.LB_PLATES])
            ?: PlateAndWarmupCalculator.defaultLbPlateInventory,
        intensityMode = intensityMode,
        defaultCompoundRestSec = (prefs[Keys.COMPOUND_REST] ?: 120).coerceIn(30, 300),
        defaultIsolationRestSec = (prefs[Keys.ISOLATION_REST] ?: 75).coerceIn(30, 240),
        liveNotificationsEnabled = prefs[Keys.LIVE_NOTIFICATIONS_ENABLED] ?: true,
        notificationTheme = notifTheme,
        notificationWeightStepKg =
          prefs[Keys.NOTIF_WEIGHT_STEP_KG]?.takeIf { it.isFinite() && it > 0.0 } ?: 2.5,
        notificationWeightStepLb =
          prefs[Keys.NOTIF_WEIGHT_STEP_LB]?.takeIf { it.isFinite() && it > 0.0 } ?: 5.0,
        notificationShowNextSets = prefs[Keys.NOTIF_SHOW_NEXT_SETS] ?: true,
        notificationShowMuscleIcon = prefs[Keys.NOTIF_SHOW_MUSCLE_ICON] ?: true,
        notificationUseCompactLiveChip = prefs[Keys.NOTIF_COMPACT_CHIP] ?: false,
        cyclePreset = cyclePreset,
        weeklySchedule = schedule,
        slotExerciseOverrides = overrides,
        dailyExerciseOverrides = dailyOverrides,
        dailySlotMixes = dailyMixes,
        customExercises = customExercises,
        lastFeelingScore = (prefs[Keys.LAST_FEELING_SCORE] ?: 3).coerceIn(1, 5),
        themeMode = themeMode,
      )
    }

  suspend fun setWeightUnit(unit: WeightUnit) {
    context.equipmentDataStore.edit { it[Keys.WEIGHT_UNIT] = unit.name }
  }

  suspend fun setBarWeight(weight: Double, unit: WeightUnit) {
    if (!weight.isFinite() || weight <= 0.0) return
    context.equipmentDataStore.edit { prefs ->
      if (unit == WeightUnit.KG) {
        prefs[Keys.BAR_WEIGHT_KG] = weight.coerceIn(5.0, 50.0)
      } else {
        prefs[Keys.BAR_WEIGHT_LB] = weight.coerceIn(10.0, 110.0)
      }
    }
  }

  suspend fun setPlatePairCount(plateWeight: Double, pairs: Int, unit: WeightUnit) {
    if (!plateWeight.isFinite() || plateWeight <= 0.0) return
    context.equipmentDataStore.edit { prefs ->
      val key = if (unit == WeightUnit.KG) Keys.KG_PLATES else Keys.LB_PLATES
      val fallback =
        if (unit == WeightUnit.KG) PlateAndWarmupCalculator.defaultKgPlateInventory
        else PlateAndWarmupCalculator.defaultLbPlateInventory
      val current = (parseInventory(prefs[key]) ?: fallback).toMutableMap()
      current[plateWeight] = pairs.coerceIn(0, 12)
      prefs[key] = serializeInventory(current)
    }
  }

  suspend fun resetPlateInventory(unit: WeightUnit) {
    context.equipmentDataStore.edit { prefs ->
      val key = if (unit == WeightUnit.KG) Keys.KG_PLATES else Keys.LB_PLATES
      prefs.remove(key)
    }
  }

  suspend fun setIntensityMode(mode: IntensityDisplayMode) {
    context.equipmentDataStore.edit { it[Keys.INTENSITY_MODE] = mode.name }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.equipmentDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setRestPresets(compoundSec: Int, isolationSec: Int) {
    context.equipmentDataStore.edit {
      it[Keys.COMPOUND_REST] = compoundSec.coerceIn(30, 300)
      it[Keys.ISOLATION_REST] = isolationSec.coerceIn(30, 240)
    }
  }

  suspend fun setLiveNotificationsEnabled(enabled: Boolean) {
    context.equipmentDataStore.edit { it[Keys.LIVE_NOTIFICATIONS_ENABLED] = enabled }
  }

  suspend fun setNotificationTheme(theme: NotificationThemeStyle) {
    context.equipmentDataStore.edit { it[Keys.NOTIF_THEME] = theme.name }
  }

  suspend fun setNotificationWeightStep(step: Double, unit: WeightUnit) {
    if (!step.isFinite() || step <= 0.0) return
    context.equipmentDataStore.edit { prefs ->
      if (unit == WeightUnit.KG) {
        prefs[Keys.NOTIF_WEIGHT_STEP_KG] = step.coerceIn(0.5, 10.0)
      } else {
        prefs[Keys.NOTIF_WEIGHT_STEP_LB] = step.coerceIn(1.0, 25.0)
      }
    }
  }

  suspend fun setNotificationShowNextSets(show: Boolean) {
    context.equipmentDataStore.edit { it[Keys.NOTIF_SHOW_NEXT_SETS] = show }
  }

  suspend fun setNotificationShowMuscleIcon(show: Boolean) {
    context.equipmentDataStore.edit { it[Keys.NOTIF_SHOW_MUSCLE_ICON] = show }
  }

  suspend fun setNotificationUseCompactLiveChip(compact: Boolean) {
    context.equipmentDataStore.edit { it[Keys.NOTIF_COMPACT_CHIP] = compact }
  }

  suspend fun setCyclePreset(preset: TrainingCyclePreset) {
    context.equipmentDataStore.edit { prefs ->
      prefs[Keys.CYCLE_PRESET] = preset.name
      if (preset != TrainingCyclePreset.CUSTOM) {
        prefs[Keys.WEEKLY_SCHEDULE] = serializeWeeklySchedule(WorkoutDaySlot.defaultScheduleFor(preset))
        prefs.remove(Keys.DAILY_EXERCISE_OVERRIDES)
        prefs.remove(Keys.DAILY_SLOT_MIXES)
      } else if (prefs[Keys.WEEKLY_SCHEDULE].isNullOrBlank()) {
        prefs[Keys.WEEKLY_SCHEDULE] =
          serializeWeeklySchedule(WorkoutDaySlot.defaultScheduleFor(TrainingCyclePreset.BRO_SPLIT_6DAY))
      }
    }
  }

  suspend fun setDaySlot(dayOfWeek: Int, slot: WorkoutDaySlot) {
    val clampedDay = dayOfWeek.coerceIn(1, 7)
    context.equipmentDataStore.edit { prefs ->
      val existingPreset =
        runCatching {
            TrainingCyclePreset.valueOf(
              prefs[Keys.CYCLE_PRESET] ?: TrainingCyclePreset.BRO_SPLIT_6DAY.name
            )
          }
          .getOrDefault(TrainingCyclePreset.BRO_SPLIT_6DAY)
      val current =
        (parseWeeklySchedule(prefs[Keys.WEEKLY_SCHEDULE])
          ?: WorkoutDaySlot.defaultScheduleFor(existingPreset))
          .toMutableMap()
      current[clampedDay] = slot
      prefs[Keys.CYCLE_PRESET] = TrainingCyclePreset.CUSTOM.name
      prefs[Keys.WEEKLY_SCHEDULE] = serializeWeeklySchedule(current)

      val daily = parseDailyExerciseOverrides(prefs[Keys.DAILY_EXERCISE_OVERRIDES]).toMutableMap()
      val mixes = parseDailySlotMixes(prefs[Keys.DAILY_SLOT_MIXES]).toMutableMap()
      if (slot != WorkoutDaySlot.CUSTOM_MIX) {
        daily.remove(clampedDay)
        mixes.remove(clampedDay)
      }
      prefs[Keys.DAILY_EXERCISE_OVERRIDES] = serializeDailyExerciseOverrides(daily)
      prefs[Keys.DAILY_SLOT_MIXES] = serializeDailySlotMixes(mixes)
    }
  }

  /**
   * Toggles [slot] in the ordered multi-select mix for [dayOfWeek] (1 = Mon .. 7 = Sun),
   * combining all selected focuses' exercises strictly in selection order.
   */
  suspend fun toggleDaySlotInMix(dayOfWeek: Int, slot: WorkoutDaySlot) {
    if (slot == WorkoutDaySlot.REST || slot == WorkoutDaySlot.CUSTOM_MIX) {
      setDaySlot(dayOfWeek, slot)
      return
    }
    val clampedDay = dayOfWeek.coerceIn(1, 7)
    context.equipmentDataStore.edit { prefs ->
      val existingPreset =
        runCatching {
            TrainingCyclePreset.valueOf(
              prefs[Keys.CYCLE_PRESET] ?: TrainingCyclePreset.BRO_SPLIT_6DAY.name
            )
          }
          .getOrDefault(TrainingCyclePreset.BRO_SPLIT_6DAY)
      val schedule =
        (parseWeeklySchedule(prefs[Keys.WEEKLY_SCHEDULE])
          ?: WorkoutDaySlot.defaultScheduleFor(existingPreset))
          .toMutableMap()
      schedule[clampedDay] = WorkoutDaySlot.CUSTOM_MIX
      prefs[Keys.CYCLE_PRESET] = TrainingCyclePreset.CUSTOM.name
      prefs[Keys.WEEKLY_SCHEDULE] = serializeWeeklySchedule(schedule)

      val mixes = parseDailySlotMixes(prefs[Keys.DAILY_SLOT_MIXES]).toMutableMap()
      val currentMix = mixes[clampedDay].orEmpty()
      val nextMix =
        if (slot in currentMix) currentMix.filterNot { it == slot }
        else currentMix + slot
      if (nextMix.isEmpty()) {
        mixes.remove(clampedDay)
      } else {
        mixes[clampedDay] = nextMix
      }
      prefs[Keys.DAILY_SLOT_MIXES] = serializeDailySlotMixes(mixes)

      val slotOvr = parseSlotExerciseOverrides(prefs[Keys.SLOT_EXERCISE_OVERRIDES])
      val combinedIds =
        nextMix.flatMap { s -> slotOvr[s]?.takeIf { it.isNotEmpty() } ?: s.defaultExerciseIds }.distinct()
      val daily = parseDailyExerciseOverrides(prefs[Keys.DAILY_EXERCISE_OVERRIDES]).toMutableMap()
      if (combinedIds.isEmpty()) {
        daily.remove(clampedDay)
      } else {
        daily[clampedDay] = combinedIds
      }
      prefs[Keys.DAILY_EXERCISE_OVERRIDES] = serializeDailyExerciseOverrides(daily)
    }
  }

  suspend fun setDayExercises(dayOfWeek: Int, exerciseIds: List<String>) {
    val clampedDay = dayOfWeek.coerceIn(1, 7)
    val cleaned = exerciseIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    context.equipmentDataStore.edit { prefs ->
      val current = parseDailyExerciseOverrides(prefs[Keys.DAILY_EXERCISE_OVERRIDES]).toMutableMap()
      if (cleaned.isEmpty()) {
        current.remove(clampedDay)
      } else {
        current[clampedDay] = cleaned
      }
      prefs[Keys.DAILY_EXERCISE_OVERRIDES] = serializeDailyExerciseOverrides(current)
    }
  }

  suspend fun resetDayExercises(dayOfWeek: Int) {
    val clampedDay = dayOfWeek.coerceIn(1, 7)
    context.equipmentDataStore.edit { prefs ->
      val current = parseDailyExerciseOverrides(prefs[Keys.DAILY_EXERCISE_OVERRIDES]).toMutableMap()
      val mixes = parseDailySlotMixes(prefs[Keys.DAILY_SLOT_MIXES])
      val slotMix = mixes[clampedDay].orEmpty()
      if (slotMix.isNotEmpty()) {
        val slotOvr = parseSlotExerciseOverrides(prefs[Keys.SLOT_EXERCISE_OVERRIDES])
        val recomposed =
          slotMix.flatMap { s -> slotOvr[s]?.takeIf { it.isNotEmpty() } ?: s.defaultExerciseIds }.distinct()
        if (recomposed.isEmpty()) current.remove(clampedDay) else current[clampedDay] = recomposed
      } else {
        current.remove(clampedDay)
      }
      prefs[Keys.DAILY_EXERCISE_OVERRIDES] = serializeDailyExerciseOverrides(current)
    }
  }

  suspend fun setSlotExercises(slot: WorkoutDaySlot, exerciseIds: List<String>) {
    val cleaned = exerciseIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    context.equipmentDataStore.edit { prefs ->
      val current = parseSlotExerciseOverrides(prefs[Keys.SLOT_EXERCISE_OVERRIDES]).toMutableMap()
      if (cleaned.isEmpty() || cleaned == slot.defaultExerciseIds) {
        current.remove(slot)
      } else {
        current[slot] = cleaned
      }
      prefs[Keys.SLOT_EXERCISE_OVERRIDES] = serializeSlotExerciseOverrides(current)
    }
  }

  suspend fun resetSlotExercises(slot: WorkoutDaySlot) {
    context.equipmentDataStore.edit { prefs ->
      val current = parseSlotExerciseOverrides(prefs[Keys.SLOT_EXERCISE_OVERRIDES]).toMutableMap()
      current.remove(slot)
      prefs[Keys.SLOT_EXERCISE_OVERRIDES] = serializeSlotExerciseOverrides(current)
    }
  }

  suspend fun setLastFeelingScore(score: Int) {
    context.equipmentDataStore.edit { it[Keys.LAST_FEELING_SCORE] = score.coerceIn(1, 5) }
  }

  suspend fun addCustomExercise(exercise: ExerciseDefinition) {
    context.equipmentDataStore.edit { prefs ->
      val current = parseCustomExercises(prefs[Keys.CUSTOM_EXERCISES]).toMutableList()
      current.removeAll { it.id == exercise.id }
      current.add(exercise)
      prefs[Keys.CUSTOM_EXERCISES] = serializeCustomExercises(current)
    }
  }

  suspend fun deleteCustomExercise(exerciseId: String) {
    context.equipmentDataStore.edit { prefs ->
      val current = parseCustomExercises(prefs[Keys.CUSTOM_EXERCISES]).filterNot { it.id == exerciseId }
      prefs[Keys.CUSTOM_EXERCISES] = serializeCustomExercises(current)

      val overrides = parseSlotExerciseOverrides(prefs[Keys.SLOT_EXERCISE_OVERRIDES]).toMutableMap()
      val updatedOverrides =
        overrides.mapValues { (_, ids) -> ids.filterNot { it == exerciseId } }.filterValues { it.isNotEmpty() }
      prefs[Keys.SLOT_EXERCISE_OVERRIDES] = serializeSlotExerciseOverrides(updatedOverrides)

      val daily = parseDailyExerciseOverrides(prefs[Keys.DAILY_EXERCISE_OVERRIDES]).toMutableMap()
      val updatedDaily =
        daily.mapValues { (_, ids) -> ids.filterNot { it == exerciseId } }.filterValues { it.isNotEmpty() }
      prefs[Keys.DAILY_EXERCISE_OVERRIDES] = serializeDailyExerciseOverrides(updatedDaily)
    }
  }

  private fun serializeInventory(map: Map<Double, Int>): String =
    map.entries
      .filter { it.key.isFinite() && it.key > 0.0 && it.value >= 0 }
      .sortedByDescending { it.key }
      .joinToString(",") { "${it.key}:${it.value}" }

  private fun parseInventory(raw: String?): Map<Double, Int>? {
    if (raw.isNullOrBlank()) return null
    val result = linkedMapOf<Double, Int>()
    raw.split(",").forEach { entry ->
      val parts = entry.split(":")
      if (parts.size == 2) {
        val w = parts[0].toDoubleOrNull()
        val c = parts[1].toIntOrNull()
        if (w != null && w.isFinite() && w > 0.0 && c != null && c >= 0) {
          result[w] = c.coerceAtMost(12)
        }
      }
    }
    return result.takeIf { it.isNotEmpty() }
  }

  private fun serializeWeeklySchedule(map: Map<Int, WorkoutDaySlot>): String =
    (1..7).joinToString(",") { day ->
      val slot = map[day] ?: WorkoutDaySlot.REST
      "$day:${slot.name}"
    }

  private fun parseWeeklySchedule(raw: String?): Map<Int, WorkoutDaySlot>? {
    if (raw.isNullOrBlank()) return null
    val parsed = linkedMapOf<Int, WorkoutDaySlot>()
    raw.split(",").forEach { entry ->
      val parts = entry.split(":")
      if (parts.size == 2) {
        val day = parts[0].toIntOrNull()
        val slot = runCatching { WorkoutDaySlot.valueOf(parts[1]) }.getOrNull()
        if (day != null && day in 1..7 && slot != null) {
          parsed[day] = slot
        }
      }
    }
    return if (parsed.size == 7) parsed else null
  }

  private fun serializeSlotExerciseOverrides(map: Map<WorkoutDaySlot, List<String>>): String =
    map.entries
      .filter { it.value.isNotEmpty() }
      .joinToString(";") { (slot, ids) -> "${slot.name}=${ids.joinToString(",")}" }

  private fun parseSlotExerciseOverrides(raw: String?): Map<WorkoutDaySlot, List<String>> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = linkedMapOf<WorkoutDaySlot, List<String>>()
    raw.split(";").forEach { entry ->
      val eq = entry.indexOf('=')
      if (eq > 0 && eq < entry.lastIndex) {
        val slotName = entry.substring(0, eq)
        val slot = runCatching { WorkoutDaySlot.valueOf(slotName) }.getOrNull()
        val ids = entry.substring(eq + 1).split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (slot != null && ids.isNotEmpty()) {
          result[slot] = ids.distinct()
        }
      }
    }
    return result
  }

  private fun serializeDailyExerciseOverrides(map: Map<Int, List<String>>): String =
    map.entries
      .filter { it.key in 1..7 && it.value.isNotEmpty() }
      .joinToString(";") { (day, ids) -> "$day=${ids.joinToString(",")}" }

  private fun parseDailyExerciseOverrides(raw: String?): Map<Int, List<String>> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = linkedMapOf<Int, List<String>>()
    raw.split(";").forEach { entry ->
      val eq = entry.indexOf('=')
      if (eq > 0 && eq < entry.lastIndex) {
        val day = entry.substring(0, eq).toIntOrNull()
        val ids = entry.substring(eq + 1).split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (day != null && day in 1..7 && ids.isNotEmpty()) {
          result[day] = ids.distinct()
        }
      }
    }
    return result
  }

  private fun serializeDailySlotMixes(map: Map<Int, List<WorkoutDaySlot>>): String =
    map.entries
      .filter { it.key in 1..7 && it.value.isNotEmpty() }
      .joinToString(";") { (day, slots) -> "$day=${slots.joinToString(",") { it.name }}" }

  private fun parseDailySlotMixes(raw: String?): Map<Int, List<WorkoutDaySlot>> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = linkedMapOf<Int, List<WorkoutDaySlot>>()
    raw.split(";").forEach { entry ->
      val eq = entry.indexOf('=')
      if (eq > 0 && eq < entry.lastIndex) {
        val day = entry.substring(0, eq).toIntOrNull()
        val slots =
          entry.substring(eq + 1)
            .split(",")
            .mapNotNull { token ->
              runCatching { WorkoutDaySlot.valueOf(token.trim()) }.getOrNull()
            }
            .filter { !it.isRestDay && it != WorkoutDaySlot.CUSTOM_MIX }
            .distinct()
        if (day != null && day in 1..7 && slots.isNotEmpty()) {
          result[day] = slots
        }
      }
    }
    return result
  }

  private fun serializeCustomExercises(list: List<ExerciseDefinition>): String {
    val array = JSONArray()
    list.forEach { ex ->
      val obj = JSONObject()
      obj.put("id", ex.id)
      obj.put("name", ex.name)
      obj.put("group", ex.muscleGroup.name)
      obj.put("equipment", ex.equipment)
      obj.put("primaryMuscles", JSONArray(ex.primaryMuscles))
      obj.put("baseSets", ex.baseSets)
      obj.put("repMin", ex.repMin)
      obj.put("repMax", ex.repMax)
      obj.put("isBarbell", ex.isBarbellExercise)
      array.put(obj)
    }
    return array.toString()
  }

  private fun parseCustomExercises(raw: String?): List<ExerciseDefinition> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id").trim()
          val name = obj.optString("name").trim()
          val group =
            runCatching { MuscleGroup.valueOf(obj.optString("group")) }.getOrNull()
              ?: MuscleGroup.ABS
          if (id.isNotEmpty() && name.isNotEmpty()) {
            val primaryJson = obj.optJSONArray("primaryMuscles")
            val primaryList =
              buildList {
                if (primaryJson != null) {
                  for (j in 0 until primaryJson.length()) {
                    val m = primaryJson.optString(j).trim()
                    if (m.isNotEmpty()) add(m)
                  }
                }
              }
            add(
              AnatomyCatalogSeed.createCustomExerciseDefinition(
                id = id,
                name = name,
                muscleGroup = group,
                equipment = obj.optString("equipment", "Bodyweight / Gym"),
                primaryMuscles = primaryList,
                baseSets = obj.optInt("baseSets", 3),
                repMin = obj.optInt("repMin", 8),
                repMax = obj.optInt("repMax", 15),
                isBarbell = obj.optBoolean("isBarbell", false),
              )
            )
          }
        }
      }
    }.getOrDefault(emptyList())
  }
}
