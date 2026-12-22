package com.example.domain.model

enum class TrainingCyclePreset(
  val displayName: String,
  val shortLabel: String,
  val description: String,
) {
  BRO_SPLIT_6DAY(
    displayName = "Bro Split (2× Legs + Abs)",
    shortLabel = "Bro Split 2×L",
    description =
      "Chest (Mon), Back (Tue), Legs A (Wed), Shoulders (Thu), Arms (Fri), Legs B (Sat) & 6-move Pietro Abs (Sun).",
  ),
  PPL_ABS_4DAY(
    displayName = "Push / Pull / Legs / Abs",
    shortLabel = "PPL + Abs",
    description =
      "4-part Push, Pull, Legs & 6-move Pietro Abs cycle: Mon Push A, Tue Pull A, Wed Legs A, Thu Abs, Fri Push B, Sat Pull B, Sun Rest.",
  ),
  PPL_2X_PDF(
    displayName = "Push / Pull / Legs (2×/Wk)",
    shortLabel = "PPL 2×/Wk",
    description =
      "Science-backed PDF split hitting every muscle 2×/week: Mon Push A, Tue Pull A, Wed Legs A, Thu Push B, Fri Pull B, Sat Legs B, Sun Rest.",
  ),
  UPPER_LOWER_4DAY(
    displayName = "Upper / Lower (4-Day)",
    shortLabel = "Upper/Lower",
    description =
      "4-day high-recovery schedule: Mon Upper A, Tue Lower A, Wed Rest, Thu Upper B, Fri Lower B, Sat & Sun Rest.",
  ),
  CUSTOM(
    displayName = "Custom Weekly Cycle",
    shortLabel = "Custom",
    description =
      "Mix any exercises from any muscle group per day (e.g. Mon: Chest + Abs). Calculations follow each exercise & muscle group automatically.",
  ),
}

enum class WorkoutDaySlot(
  val displayName: String,
  val shortTag: String,
  val subtitle: String,
  val primaryMuscleGroup: MuscleGroup,
  val isRestDay: Boolean = false,
  val defaultExerciseIds: List<String> = emptyList(),
) {
  PUSH_A(
    displayName = "Push A",
    shortTag = "Push A",
    subtitle = "Heavy Incline Press, Seated OHP, Pec-Deck, Cable Laterals & Overhead Triceps",
    primaryMuscleGroup = MuscleGroup.CHEST,
    defaultExerciseIds =
      listOf(
        "ch_incline_db_press",
        "sh_seated_db_press",
        "ch_pec_deck_fly",
        "sh_behind_back_cable_lat",
        "ar_overhead_cable_triceps",
      ),
  ),
  PULL_A(
    displayName = "Pull A",
    shortTag = "Pull A",
    subtitle = "Wide Lat Pulldown, Chest-Supported Row, Straight-Arm Pull, Rear Delts & Incline Curl",
    primaryMuscleGroup = MuscleGroup.BACK,
    defaultExerciseIds =
      listOf(
        "bk_wide_lat_pulldown",
        "bk_chest_supported_tbar",
        "bk_straight_arm_pulldown",
        "sh_reverse_pec_deck",
        "ar_incline_db_curl",
      ),
  ),
  LEGS_A(
    displayName = "Legs A (Quad & Curl)",
    shortTag = "Legs A",
    subtitle = "Back Squat, Seated Leg Curl, Leg Extension, Standing & Seated Calves",
    primaryMuscleGroup = MuscleGroup.LEGS,
    defaultExerciseIds =
      listOf(
        "lg_squats",
        "lg_seated_leg_curl",
        "lg_leg_extensions",
        "lg_standing_calf_raises",
        "lg_seated_calf_raises",
      ),
  ),
  PUSH_B(
    displayName = "Push B",
    shortTag = "Push B",
    subtitle = "Flat Chest Press, Weighted Dips, Cable Lateral Raise & Behind-Head Skull Crusher",
    primaryMuscleGroup = MuscleGroup.CHEST,
    defaultExerciseIds =
      listOf(
        "ch_flat_db_press",
        "ch_dips",
        "sh_behind_back_cable_lat",
        "ar_ez_skull_crusher_behind",
      ),
  ),
  PULL_B(
    displayName = "Pull B",
    shortTag = "Pull B",
    subtitle = "Seated Cable Row, Single-Arm Pulldown, Face Pulls, EZ-Bar Curl & Hammer Curl",
    primaryMuscleGroup = MuscleGroup.BACK,
    defaultExerciseIds =
      listOf(
        "bk_seated_neutral_cable_row",
        "bk_single_arm_lat_pulldown",
        "sh_cable_face_pulls",
        "ar_barbell_curls",
        "ar_db_hammer_curl",
      ),
  ),
  LEGS_B(
    displayName = "Legs B (Hinge & Split)",
    shortTag = "Legs B",
    subtitle = "Romanian Deadlift, Bulgarian Split Squat, Leg Press, Lying Curl & Calves",
    primaryMuscleGroup = MuscleGroup.LEGS,
    defaultExerciseIds =
      listOf(
        "lg_rdl",
        "lg_bulgarian_split_squat",
        "lg_leg_press",
        "lg_leg_curls",
        "lg_standing_calf_raises",
      ),
  ),
  UPPER_A(
    displayName = "Upper A",
    shortTag = "Upper A",
    subtitle = "Incline Press, Chest-Supported Row, Seated OHP, Pulldown & Arm Supersets",
    primaryMuscleGroup = MuscleGroup.CHEST,
    defaultExerciseIds =
      listOf(
        "ch_incline_db_press",
        "bk_chest_supported_tbar",
        "sh_seated_db_press",
        "bk_wide_lat_pulldown",
        "ar_overhead_cable_triceps",
        "ar_incline_db_curl",
      ),
  ),
  LOWER_A(
    displayName = "Lower A",
    shortTag = "Lower A",
    subtitle = "Squats, Seated Leg Curl, Leg Extension, Standing Calves & Cable Crunch",
    primaryMuscleGroup = MuscleGroup.LEGS,
    defaultExerciseIds =
      listOf(
        "lg_squats",
        "lg_seated_leg_curl",
        "lg_leg_extensions",
        "lg_standing_calf_raises",
        "ab_heavy_kneeling_cable_crunch",
      ),
  ),
  UPPER_B(
    displayName = "Upper B",
    shortTag = "Upper B",
    subtitle = "Flat Press, Seated Cable Row, Behind-Back Laterals, Face Pulls & Arms",
    primaryMuscleGroup = MuscleGroup.BACK,
    defaultExerciseIds =
      listOf(
        "ch_flat_db_press",
        "bk_seated_neutral_cable_row",
        "sh_behind_back_cable_lat",
        "sh_cable_face_pulls",
        "ar_ez_skull_crusher_behind",
        "ar_db_hammer_curl",
      ),
  ),
  LOWER_B(
    displayName = "Lower B",
    shortTag = "Lower B",
    subtitle = "Romanian Deadlift, Bulgarian Split Squat, Seated Curl, Calves & Hanging Leg Raises",
    primaryMuscleGroup = MuscleGroup.LEGS,
    defaultExerciseIds =
      listOf(
        "lg_rdl",
        "lg_bulgarian_split_squat",
        "lg_seated_leg_curl",
        "lg_standing_calf_raises",
        "ab_hanging_leg_raises",
      ),
  ),
  CHEST_DAY(
    displayName = "Chest Focus",
    shortTag = "Chest",
    subtitle = "Upper, Mid & Lower Pectoralis Major",
    primaryMuscleGroup = MuscleGroup.CHEST,
    defaultExerciseIds =
      listOf(
        "ch_incline_db_press",
        "ch_flat_db_press",
        "ch_pec_deck_fly",
        "ch_cable_flies",
        "ch_dips",
      ),
  ),
  BACK_DAY(
    displayName = "Back Focus",
    shortTag = "Back",
    subtitle = "Lats, Mid-Back Thickness & Rear Chain",
    primaryMuscleGroup = MuscleGroup.BACK,
    defaultExerciseIds =
      listOf(
        "bk_wide_lat_pulldown",
        "bk_chest_supported_tbar",
        "bk_low_pulley_rows",
        "bk_straight_arm_pulldown",
        "lg_rdl",
      ),
  ),
  SHOULDERS_DAY(
    displayName = "Shoulders Focus",
    shortTag = "Shoulders",
    subtitle = "Anterior, Lateral & Posterior Delts",
    primaryMuscleGroup = MuscleGroup.SHOULDERS,
    defaultExerciseIds =
      listOf(
        "sh_seated_db_press",
        "sh_behind_back_cable_lat",
        "sh_lateral_raises",
        "sh_reverse_pec_deck",
        "sh_cable_face_pulls",
      ),
  ),
  ARMS_DAY(
    displayName = "Arms Focus",
    shortTag = "Arms",
    subtitle = "Long-Length Biceps & Overhead Triceps",
    primaryMuscleGroup = MuscleGroup.ARMS,
    defaultExerciseIds =
      listOf(
        "ar_incline_db_curl",
        "ar_barbell_curls",
        "ar_db_hammer_curl",
        "ar_overhead_cable_triceps",
        "ar_ez_skull_crusher_behind",
      ),
  ),
  LEGS_DAY(
    displayName = "Legs Focus",
    shortTag = "Legs",
    subtitle = "Quads, Hamstrings, Glutes & Calves",
    primaryMuscleGroup = MuscleGroup.LEGS,
    defaultExerciseIds =
      listOf(
        "lg_squats",
        "lg_rdl",
        "lg_seated_leg_curl",
        "lg_leg_extensions",
        "lg_standing_calf_raises",
      ),
  ),
  ABS_DAY(
    displayName = "Abs Focus (Pietro 6)",
    shortTag = "Abs",
    subtitle =
      "6 Pietro Boselli Abs: Sit-Ups, Lying Leg Raises, Crunches, Cable Twists, Hanging Leg Raises & Cable Crunches",
    primaryMuscleGroup = MuscleGroup.ABS,
    defaultExerciseIds =
      listOf(
        "ab_situps",
        "ab_lying_leg_raises",
        "ab_crunches",
        "ab_cable_twists",
        "ab_hanging_leg_raises",
        "ab_cable_crunches",
      ),
  ),
  CUSTOM_MIX(
    displayName = "Custom Mix",
    shortTag = "Custom",
    subtitle = "Flexible mix of exercises across any muscle group",
    primaryMuscleGroup = MuscleGroup.CHEST,
    defaultExerciseIds =
      listOf(
        "ch_incline_db_press",
        "bk_wide_lat_pulldown",
        "ab_hanging_leg_raises",
      ),
  ),
  REST(
    displayName = "Rest & Recovery",
    shortTag = "Rest",
    subtitle = "Neural & connective-tissue recovery before the next training window",
    primaryMuscleGroup = MuscleGroup.ABS,
    isRestDay = true,
    defaultExerciseIds = emptyList(),
  ),
  ;

  companion object {
    fun defaultScheduleFor(preset: TrainingCyclePreset): Map<Int, WorkoutDaySlot> =
      when (preset) {
        TrainingCyclePreset.BRO_SPLIT_6DAY ->
          mapOf(
            1 to CHEST_DAY,
            2 to BACK_DAY,
            3 to LEGS_A,
            4 to SHOULDERS_DAY,
            5 to ARMS_DAY,
            6 to LEGS_B,
            7 to ABS_DAY,
          )
        TrainingCyclePreset.PPL_ABS_4DAY ->
          mapOf(
            1 to PUSH_A,
            2 to PULL_A,
            3 to LEGS_A,
            4 to ABS_DAY,
            5 to PUSH_B,
            6 to PULL_B,
            7 to REST,
          )
        TrainingCyclePreset.PPL_2X_PDF ->
          mapOf(
            1 to PUSH_A,
            2 to PULL_A,
            3 to LEGS_A,
            4 to PUSH_B,
            5 to PULL_B,
            6 to LEGS_B,
            7 to REST,
          )
        TrainingCyclePreset.UPPER_LOWER_4DAY ->
          mapOf(
            1 to UPPER_A,
            2 to LOWER_A,
            3 to REST,
            4 to UPPER_B,
            5 to LOWER_B,
            6 to REST,
            7 to REST,
          )
        TrainingCyclePreset.CUSTOM ->
          mapOf(
            1 to CHEST_DAY,
            2 to BACK_DAY,
            3 to LEGS_A,
            4 to SHOULDERS_DAY,
            5 to ARMS_DAY,
            6 to LEGS_B,
            7 to ABS_DAY,
          )
      }

    fun dayNameShort(dayOfWeek: Int): String =
      when (dayOfWeek) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "Day"
      }

    fun dayNameFull(dayOfWeek: Int): String =
      when (dayOfWeek) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Today"
      }
  }
}

enum class FeelingRating(
  val score: Int,
  val label: String,
  val shortTag: String,
  val summary: String,
) {
  EXHAUSTED(
    score = 1,
    label = "Exhausted",
    shortTag = "1 · Low",
    summary = "Cut sets ~35%, hold 3–4 RIR, stay at rep floor to protect recovery.",
  ),
  SLUGGISH(
    score = 2,
    label = "Sluggish",
    shortTag = "2 · Tired",
    summary = "Keep weight steady, trim 1 rep off ceiling, target 2–3 RIR.",
  ),
  STEADY(
    score = 3,
    label = "Steady",
    shortTag = "3 · Okay",
    summary = "On-plan execution: match or climb +1 rep inside target RIR.",
  ),
  STRONG(
    score = 4,
    label = "Strong",
    shortTag = "4 · Good",
    summary = "Primed to push +1–2 reps toward ceiling or micro-load if capped.",
  ),
  UNSTOPPABLE(
    score = 5,
    label = "Unstoppable",
    shortTag = "5 · Peak",
    summary = "Top readiness: push toward rep ceiling / +step load & 0–1 RIR on final set.",
  ),
  ;

  companion object {
    fun fromScore(score: Int): FeelingRating =
      entries.find { it.score == score.coerceIn(1, 5) } ?: STEADY
  }
}

data class ExerciseRepPlan(
  val exercise: ExerciseDefinition,
  val targetSets: Int,
  val setReps: List<Int>,
  val suggestedWeightKg: Double,
  val targetRir: Int,
  val lastWeightKg: Double?,
  val lastAvgReps: Double?,
  val lastBestE1RmKg: Double?,
  val goalNote: String,
  val setWeightsKg: List<Double> = List(targetSets) { suggestedWeightKg },
  val lastAvgRir: Double? = null,
  val muscleGroupNote: String? = null,
)

data class AutoDeloadAlert(
  val triggered: Boolean,
  val affectedExercises: List<String>,
  val message: String,
)
