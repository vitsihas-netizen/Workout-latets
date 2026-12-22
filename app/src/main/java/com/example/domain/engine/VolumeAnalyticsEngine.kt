package com.example.domain.engine

import com.example.data.local.LoggedSetEntity
import com.example.data.seed.AnatomyCatalogSeed
import com.example.domain.model.MuscleGroup
import com.example.domain.model.MuscleVolumeStatus
import com.example.domain.model.SetType

object VolumeAnalyticsEngine {

  fun computeWeeklyVolume(
    recentSets: List<LoggedSetEntity>,
  ): List<MuscleVolumeStatus> {
    val directCounts = mutableMapOf<MuscleGroup, Double>()
    val indirectCounts = mutableMapOf<MuscleGroup, Double>()

    for (set in recentSets) {
      if (!set.completed || set.setType == SetType.WARMUP) continue
      val exercise = AnatomyCatalogSeed.byId(set.exerciseId) ?: continue
      val primaryGroup = exercise.muscleGroup
      directCounts[primaryGroup] = (directCounts[primaryGroup] ?: 0.0) + 1.0

      // Credit 0.5 fractional sets to secondary muscle groups stimulated by compounds.
      val secondaryGroups = inferSecondaryGroups(exercise.secondaryMuscles, primaryGroup)
      for (sec in secondaryGroups) {
        indirectCounts[sec] = (indirectCounts[sec] ?: 0.0) + 0.5
      }
    }

    return MuscleGroup.entries.map { group ->
      val direct = directCounts[group] ?: 0.0
      val indirect = indirectCounts[group] ?: 0.0
      val total = direct + indirect
      val zone =
        when {
          total == 0.0 -> "No Sets Logged"
          total < group.mvSets -> "Below MV (<${group.mvSets})"
          total < group.mevSets -> "Maintenance (MV)"
          total < group.mavMinSets -> "Growing (MEV)"
          total <= group.mavMaxSets -> "Optimal MAV"
          total <= group.mrvSets -> "Near MRV"
          else -> "Over MRV — Deload"
        }
      MuscleVolumeStatus(
        muscleGroup = group,
        directSets = direct,
        indirectSets = indirect,
        totalEffectiveSets = total,
        zoneLabel = zone,
      )
    }
  }

  /**
   * Maps an anatomical muscle label to its parent [MuscleGroup].
   * Note: "Biceps Femoris" MUST match Legs before "biceps" matches Arms.
   */
  internal fun mapAnatomicalLabelToGroup(label: String): MuscleGroup? {
    val lower = label.lowercase()
    return when {
      // Legs first so "Biceps Femoris" is never misclassified as Arms.
      "femoris" in lower ||
        "quadriceps" in lower ||
        "vastus" in lower ||
        "gluteus" in lower ||
        "semitendinosus" in lower ||
        "semimembranosus" in lower ||
        "gastrocnemius" in lower ||
        "soleus" in lower ||
        "adductor" in lower ||
        "hamstring" in lower -> MuscleGroup.LEGS
      "deltoid" in lower || "trapezius" in lower || "levator scapulae" in lower ->
        MuscleGroup.SHOULDERS
      "biceps" in lower ||
        "triceps" in lower ||
        "brachialis" in lower ||
        "brachioradialis" in lower ||
        "anconeus" in lower -> MuscleGroup.ARMS
      "latissimus" in lower ||
        "rhomboid" in lower ||
        "teres" in lower ||
        "infraspinatus" in lower ||
        "erector spinae" in lower -> MuscleGroup.BACK
      "pectoralis" in lower || "serratus" in lower -> MuscleGroup.CHEST
      "abdominis" in lower || "oblique" in lower || "transversus" in lower -> MuscleGroup.ABS
      else -> null
    }
  }

  private fun inferSecondaryGroups(
    secondaryLabels: List<String>,
    primaryGroup: MuscleGroup,
  ): Set<MuscleGroup> {
    val result = mutableSetOf<MuscleGroup>()
    for (label in secondaryLabels) {
      val mapped = mapAnatomicalLabelToGroup(label)
      if (mapped != null && mapped != primaryGroup) {
        result.add(mapped)
      }
    }
    return result
  }
}
