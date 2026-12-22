package com.example.domain.model

enum class MuscleGroup(
  val displayName: String,
  val subtitle: String,
  val mvSets: Int,
  val mevSets: Int,
  val mavMinSets: Int,
  val mavMaxSets: Int,
  val mrvSets: Int,
) {
  SHOULDERS(
    displayName = "Shoulders",
    subtitle = "Anterior, Lateral & Posterior Delts + Traps",
    mvSets = 6,
    mevSets = 8,
    mavMinSets = 14,
    mavMaxSets = 20,
    mrvSets = 24,
  ),
  ARMS(
    displayName = "Arms",
    subtitle = "Biceps Peak, Brachialis & All 3 Triceps Heads",
    mvSets = 6,
    mevSets = 8,
    mavMinSets = 12,
    mavMaxSets = 18,
    mrvSets = 22,
  ),
  BACK(
    displayName = "Back",
    subtitle = "Lats Width, Rhomboids, Traps & Lower Erectors",
    mvSets = 8,
    mevSets = 10,
    mavMinSets = 14,
    mavMaxSets = 22,
    mrvSets = 26,
  ),
  CHEST(
    displayName = "Chest",
    subtitle = "Clavicular Upper, Mid & Lower Pectoralis Major",
    mvSets = 6,
    mevSets = 8,
    mavMinSets = 12,
    mavMaxSets = 18,
    mrvSets = 22,
  ),
  ABS(
    displayName = "Abs",
    subtitle = "Rectus Abdominis & Internal/External Obliques",
    mvSets = 4,
    mevSets = 6,
    mavMinSets = 10,
    mavMaxSets = 16,
    mrvSets = 20,
  ),
  LEGS(
    displayName = "Legs",
    subtitle = "Quadriceps, Hamstrings, Glutes & Calves",
    mvSets = 8,
    mevSets = 10,
    mavMinSets = 14,
    mavMaxSets = 22,
    mrvSets = 26,
  ),
}

enum class PeriodizationModel(
  val displayName: String,
  val shortTag: String,
  val description: String,
) {
  ACCUMULATING_WAVE(
    displayName = "Accumulating Wave + Auto-Deload",
    shortTag = "Wave MEV→MRV",
    description =
      "6-week mesocycle ramping sets from MEV (3 RIR) to functional overreach MRV (0–1 RIR), followed by an automatic 50% volume Deload in Week 6.",
  ),
  DOUBLE_PROGRESSION(
    displayName = "Double Progression (RIR-Guided)",
    shortTag = "Double Prog",
    description =
      "Build reps across the target range first; once top reps are hit at or below target RIR, automatically progress load by 1.25–2.5 kg.",
  ),
  LINEAR_PROGRESSION(
    displayName = "Linear Progression + Manual Deload",
    shortTag = "Linear",
    description =
      "Add fixed micro-loads each week on primary compounds (+2.5 kg) and isolations (+1.25 kg) until triggering a manual deload.",
  ),
}

enum class ExecutionPattern(val badgeLabel: String) {
  STANDARD("Standard Sets"),
  CLUSTER_50("50-Rep Cluster"),
  SPLIT_TEMPO_5_5("5 Slow + 5 Fast"),
  SPLIT_TEMPO_HALF("1/2 Fast + 1/2 Slow"),
  RAMP_TO_HEAVY("Ramp + Heavy Working"),
  FAILURE_TIMED("To Failure"),
}

enum class SetType(val shortCode: String, val label: String) {
  WARMUP("W", "Warm-up"),
  WORKING("S", "Working"),
  DROP("D", "Drop"),
  FAILURE("F", "Failure"),
}

enum class WeightUnit(val symbol: String) {
  KG("kg"),
  LB("lb"),
}

enum class IntensityDisplayMode(val label: String) {
  RIR("RIR (Reps in Reserve)"),
  RPE("RPE (6–10 Scale)"),
}

enum class NotificationThemeStyle(
  val displayName: String,
  val subtitle: String,
) {
  OBSIDIAN_PRO("Obsidian", "High-contrast dark gym card"),
  AUTO_MUSCLE("Muscle", "Adapts accent to active muscle"),
  COBALT_STUDIO("Light", "Crisp white & cobalt studio"),
  CRIMSON_IRON("Crimson", "Charcoal & crimson highlights"),
  EMERALD_PULSE("Emerald", "Deep forest & emerald accents"),
}

enum class AppThemeMode(val displayName: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class MovementPattern(val label: String) {
  PUSH_HORIZONTAL("Horizontal Press"),
  PUSH_VERTICAL("Vertical Press"),
  PUSH_ISOLATION("Chest / Delt Fly & Raise"),
  PULL_VERTICAL("Vertical Pull"),
  PULL_HORIZONTAL("Horizontal Row"),
  HINGE("Hip Hinge"),
  SQUAT("Knee-Dominant Squat"),
  LEG_ISOLATION("Leg Isolation"),
  ARM_BICEPS("Elbow Flexion"),
  ARM_TRICEPS("Elbow Extension"),
  CALF("Ankle Plantarflexion"),
  CORE("Core & Spine"),
}

data class ExerciseDefinition(
  val id: String,
  val muscleGroup: MuscleGroup,
  val name: String,
  val equipment: String,
  val targetArea: String,
  val goal: String,
  val primaryMuscles: List<String>,
  val secondaryMuscles: List<String>,
  val formCues: List<String>,
  val prescriptionSummary: String,
  val baseSets: Int,
  val repMin: Int,
  val repMax: Int,
  val defaultRestSeconds: Int,
  val executionPattern: ExecutionPattern = ExecutionPattern.STANDARD,
  val isBarbellExercise: Boolean = false,
  val defaultBarWeightKg: Double = 20.0,
  val defaultTempo: String = "2-0-1-0",
  val isPerSideOrPerArm: Boolean = false,
  val isVariation: Boolean = false,
  val parentExerciseId: String? = null,
  val variationTag: String? = null,
  val movementPattern: MovementPattern? = null,
  val progressionRule: String = "",
  val scienceNote: String = "",
)

data class PeriodizationPrescription(
  val targetSets: Int,
  val targetRir: Int,
  val targetRpe: Double,
  val rirLabel: String,
  val isDeload: Boolean,
  val loadGuidance: String,
  val suggestedWeightKg: Double? = null,
  val suggestedReps: Int? = null,
  val progressionSummary: String = "",
)

data class PlateLoadResult(
  val targetTotalWeight: Double,
  val barWeight: Double,
  val achievedTotalWeight: Double,
  val perSidePlates: List<PlateCount>,
  val remainderPerSide: Double,
  val unit: WeightUnit,
)

data class PlateCount(val weight: Double, val count: Int)

data class WarmupStep(
  val label: String,
  val percentage: Int,
  val targetWeight: Double,
  val reps: Int,
  val perSideSummary: String,
)

data class WarmupRecommendation(
  val isNeeded: Boolean,
  val recommendedCount: Int,
  val steps: List<WarmupStep>,
  val reason: String,
  val progressionContext: String,
)

data class MuscleVolumeStatus(
  val muscleGroup: MuscleGroup,
  val directSets: Double,
  val indirectSets: Double,
  val totalEffectiveSets: Double,
  val zoneLabel: String,
)

data class BiofeedbackSummary(
  val sleepQuality: Int, // 1..5
  val muscleSoreness: Int, // 1..5 (5 = extreme soreness)
  val jointFatigue: Int, // 1..5 (5 = high joint stress)
  val readinessScore: Int, // 0..100
  val recommendDeload: Boolean,
  val advice: String,
)

data class ActiveSetDraft(
  val localId: String,
  val exerciseId: String,
  val setNumber: Int,
  val setType: SetType,
  val weightKg: Double,
  val reps: Int,
  val rir: Int,
  val tempo: String,
  val completed: Boolean,
  val isPr: Boolean = false,
  val isWeightBlank: Boolean = false,
  val isRepsBlank: Boolean = false,
)
