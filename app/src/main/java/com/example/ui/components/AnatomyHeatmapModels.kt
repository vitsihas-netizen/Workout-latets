package com.example.ui.components

enum class BodyView(val label: String) {
  BOTH("Both"),
  FRONT("Front"),
  BACK("Back"),
}

enum class MuscleRole {
  PRIMARY,
  SECONDARY,
  INACTIVE,
}

data class MuscleRegionSpec(
  val id: String,
  val displayName: String,
  val shortTag: String,
  val primarySide: BodyView,
  val anatomicalGuide: String,
)

object AnatomyMuscleCatalog {

  val regions: List<MuscleRegionSpec> =
    listOf(
      // Shoulders & Rotator Cuff
      MuscleRegionSpec(
        id = "delt_anterior",
        displayName = "Anterior Deltoid",
        shortTag = "Front Delt",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Front shoulder cap — originates along the outer collarbone beside the upper chest (deltopectoral groove).",
      ),
      MuscleRegionSpec(
        id = "delt_lateral",
        displayName = "Lateral Deltoid",
        shortTag = "Side Delt",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Outer shoulder cap — wraps directly over the acromion ridge on the side of the shoulder for width.",
      ),
      MuscleRegionSpec(
        id = "delt_posterior",
        displayName = "Posterior Deltoid",
        shortTag = "Rear Delt",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Back shoulder cap — originates along the scapular spine and sweeps across the rear shoulder.",
      ),
      MuscleRegionSpec(
        id = "infraspinatus",
        displayName = "Infraspinatus",
        shortTag = "Infraspinatus",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Rotator cuff — broad triangle filling the lower shoulder blade directly below the scapular spine.",
      ),
      MuscleRegionSpec(
        id = "teres_minor",
        displayName = "Teres Minor",
        shortTag = "Teres Minor",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Rotator cuff — narrow diagonal cylinder tucked immediately below infraspinatus on the outer scapula.",
      ),
      MuscleRegionSpec(
        id = "teres_major",
        displayName = "Teres Major",
        shortTag = "Teres Major",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Thick oblique back-armpit muscle sitting directly below teres minor, bridging lower scapula to upper arm.",
      ),

      // Trapezius, Rhomboids, Lats
      MuscleRegionSpec(
        id = "traps_upper",
        displayName = "Upper Trapezius",
        shortTag = "Upper Trap",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Neck-to-shoulder collar — slopes from the base of the skull and neck out to the outer collarbone.",
      ),
      MuscleRegionSpec(
        id = "traps_middle",
        displayName = "Middle Trapezius",
        shortTag = "Mid Trap",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Horizontal upper-back fibers spanning from the thoracic spine to the shoulder blade spine.",
      ),
      MuscleRegionSpec(
        id = "traps_lower",
        displayName = "Lower Trapezius",
        shortTag = "Lower Trap",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Lower V-shaped triangle angling upward from the mid-lower thoracic spine to the inner shoulder blade.",
      ),
      MuscleRegionSpec(
        id = "rhomboids",
        displayName = "Rhomboideus (Major & Minor)",
        shortTag = "Rhomboids",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Deep mid-back bands tucked beneath the trapezius, linking the spine to the inner border of the scapula.",
      ),
      MuscleRegionSpec(
        id = "lats",
        displayName = "Latissimus Dorsi",
        shortTag = "Lats",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Broad V-taper fan sweeping from the mid-lower back and iliac crest upward into the posterior armpit.",
      ),

      // Chest & Serratus
      MuscleRegionSpec(
        id = "chest_clavicular",
        displayName = "Pectoralis Major — Clavicular Head",
        shortTag = "Upper Pec",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Upper chest — fan-shaped fibers angling down and outward from the inner half of the collarbone.",
      ),
      MuscleRegionSpec(
        id = "chest_sternal",
        displayName = "Pectoralis Major — Sternal Head",
        shortTag = "Mid/Lower Pec",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Main mid & lower chest — broad sternocostal fan spanning from sternum & ribs to the upper humerus.",
      ),
      MuscleRegionSpec(
        id = "serratus_anterior",
        displayName = "Serratus Anterior",
        shortTag = "Serratus",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Sawtooth slips wrapping along the side ribcage beneath the armpit and outer edge of the pectorals.",
      ),

      // Arms — Anterior & Forearm
      MuscleRegionSpec(
        id = "biceps_long_head",
        displayName = "Biceps Brachii — Long Head",
        shortTag = "Bicep Long (Outer)",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Outer (lateral) half of the front upper arm — shapes the outer sweep and bicep peak.",
      ),
      MuscleRegionSpec(
        id = "biceps_short_head",
        displayName = "Biceps Brachii — Short Head",
        shortTag = "Bicep Short (Inner)",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Inner (medial) half of the front upper arm — adds front-to-back thickness next to the torso.",
      ),
      MuscleRegionSpec(
        id = "brachialis",
        displayName = "Brachialis",
        shortTag = "Brachialis",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Deep pure elbow flexor — sits beneath the biceps and peeks out on the lower-outer upper arm above the elbow.",
      ),
      MuscleRegionSpec(
        id = "brachioradialis",
        displayName = "Brachioradialis",
        shortTag = "Brachioradialis",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Prominent thumb-side (lateral) proximal forearm muscle bridging the lower outer arm toward the wrist.",
      ),

      // Arms — Posterior Triceps & Elbow
      MuscleRegionSpec(
        id = "triceps_long_head",
        displayName = "Triceps Brachii — Long Head",
        shortTag = "Triceps Long (Inner)",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Inner-back (medial-posterior) upper arm — largest head, running vertically from scapula toward the elbow.",
      ),
      MuscleRegionSpec(
        id = "triceps_lateral_head",
        displayName = "Triceps Brachii — Lateral Head",
        shortTag = "Triceps Lat. (Outer)",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Outer-back (lateral-posterior) upper arm — forms the upper-outer curve of the triceps horseshoe.",
      ),
      MuscleRegionSpec(
        id = "triceps_medial_head",
        displayName = "Triceps Brachii — Medial Head",
        shortTag = "Triceps Med. (Lower)",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Lower & deep posterior upper arm — sits below the Long & Lateral heads right above the elbow joint.",
      ),
      MuscleRegionSpec(
        id = "anconeus",
        displayName = "Anconeus",
        shortTag = "Anconeus",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Small triangular stabilizer directly over the back-outer elbow tip (olecranon), assisting final lockout.",
      ),

      // Core / Abs
      MuscleRegionSpec(
        id = "abs_upper",
        displayName = "Rectus Abdominis (Upper)",
        shortTag = "Upper Abs",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Upper abdominal segments between the ribcage arch and navel, split vertically by the linea alba.",
      ),
      MuscleRegionSpec(
        id = "abs_lower",
        displayName = "Rectus Abdominis (Lower)",
        shortTag = "Lower Abs",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Lower tapered abdominal wall running from the navel down to the pubic crest.",
      ),
      MuscleRegionSpec(
        id = "obliques_external",
        displayName = "External Oblique",
        shortTag = "Ext. Oblique",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Superficial side-abs — fibers angle downward and inward from the lower ribs toward the pelvis.",
      ),
      MuscleRegionSpec(
        id = "obliques_internal",
        displayName = "Internal Oblique",
        shortTag = "Int. Oblique",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Deeper lower-lateral core layer running perpendicular beneath the external oblique above the hip crest.",
      ),

      // Glutes
      MuscleRegionSpec(
        id = "gluteus_maximus",
        displayName = "Gluteus Maximus",
        shortTag = "Glute Max",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Main posterior gluteal mass angling obliquely from sacrum/pelvis to the upper femur.",
      ),
      MuscleRegionSpec(
        id = "gluteus_medius",
        displayName = "Gluteus Medius",
        shortTag = "Glute Med",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Upper-outer hip shelf sitting superior and lateral to gluteus maximus, stabilizing the pelvis.",
      ),

      // Quadriceps
      MuscleRegionSpec(
        id = "quad_rectus_femoris",
        displayName = "Quadriceps — Rectus Femoris",
        shortTag = "Rectus Femoris",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Central front thigh — fusiform strap running straight down the middle from hip to kneecap.",
      ),
      MuscleRegionSpec(
        id = "quad_vastus_lateralis",
        displayName = "Quadriceps — Vastus Lateralis",
        shortTag = "Vastus Lateralis",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Outer front thigh — largest quadriceps head creating the sweeping outer curve of the thigh.",
      ),
      MuscleRegionSpec(
        id = "quad_vastus_medialis",
        displayName = "Quadriceps — Vastus Medialis (VMO)",
        shortTag = "Vastus Medialis",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Inner teardrop (VMO) sitting on the lower-medial thigh directly above the inside of the kneecap.",
      ),
      MuscleRegionSpec(
        id = "quad_vastus_intermedius",
        displayName = "Quadriceps — Vastus Intermedius",
        shortTag = "Vastus Interm.",
        primarySide = BodyView.FRONT,
        anatomicalGuide =
          "Deep central thigh muscle lying directly underneath rectus femoris along the femur shaft.",
      ),

      // Hamstrings
      MuscleRegionSpec(
        id = "ham_biceps_femoris",
        displayName = "Hamstrings — Biceps Femoris",
        shortTag = "Biceps Femoris",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Outer (lateral) posterior thigh — runs down the outside back of the thigh to the outer knee.",
      ),
      MuscleRegionSpec(
        id = "ham_semitendinosus",
        displayName = "Hamstrings — Semitendinosus",
        shortTag = "Semitendinosus",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Inner-center (superficial medial) hamstring — long belly running down the medial back thigh.",
      ),
      MuscleRegionSpec(
        id = "ham_semimembranosus",
        displayName = "Hamstrings — Semimembranosus",
        shortTag = "Semimembranosus",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Innermost (deep medial) hamstring — sits along the inner border of the back thigh beside semitendinosus.",
      ),

      // Calves
      MuscleRegionSpec(
        id = "calf_gastroc_lateral",
        displayName = "Gastrocnemius — Lateral Head",
        shortTag = "Gastroc (Outer)",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Outer upper calf head — forms the lateral half of the upper calf diamond behind the knee.",
      ),
      MuscleRegionSpec(
        id = "calf_gastroc_medial",
        displayName = "Gastrocnemius — Medial Head",
        shortTag = "Gastroc (Inner)",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Inner upper calf head — slightly larger and extends slightly lower than the outer head.",
      ),
      MuscleRegionSpec(
        id = "calf_soleus",
        displayName = "Soleus",
        shortTag = "Soleus (Lower)",
        primarySide = BodyView.BACK,
        anatomicalGuide =
          "Broad deep calf muscle emerging underneath both gastrocnemius heads down toward the Achilles tendon.",
      ),
    )

  private val specById: Map<String, MuscleRegionSpec> = regions.associateBy { it.id }

  fun spec(id: String): MuscleRegionSpec? = specById[id]

  fun mapLabelToRegionIds(rawLabel: String): Set<String> {
    val l = rawLabel.lowercase().trim()
    val keys = mutableSetOf<String>()

    // Deltoids
    if ("anterior deltoid" in l) keys.add("delt_anterior")
    if ("lateral deltoid" in l) keys.add("delt_lateral")
    if ("posterior deltoid" in l) keys.add("delt_posterior")

    // Rotator cuff & scapular
    if ("infraspinatus" in l) keys.add("infraspinatus")
    if ("teres minor" in l) keys.add("teres_minor")
    if ("teres major" in l) keys.add("teres_major")

    // Trapezius
    if ("trapezius" in l) {
      val hasUpper = "upper" in l
      val hasMiddle = "middle" in l
      val hasLower = "lower" in l
      if (!hasUpper && !hasMiddle && !hasLower) {
        keys.add("traps_upper")
        keys.add("traps_middle")
        keys.add("traps_lower")
      } else {
        if (hasUpper) keys.add("traps_upper")
        if (hasMiddle) keys.add("traps_middle")
        if (hasLower) keys.add("traps_lower")
      }
    }

    // Rhomboids & Lats
    if ("rhomboid" in l) keys.add("rhomboids")
    if ("latissimus" in l) keys.add("lats")

    // Chest & Serratus
    if ("pectoralis" in l) {
      val hasClavicular = "clavicular" in l || "upper" in l
      val hasSternal = "sternal" in l || "lower" in l || "mid" in l
      if (!hasClavicular && !hasSternal) {
        keys.add("chest_clavicular")
        keys.add("chest_sternal")
      } else {
        if (hasClavicular) keys.add("chest_clavicular")
        if (hasSternal) keys.add("chest_sternal")
      }
    }
    if ("serratus" in l) keys.add("serratus_anterior")

    // Biceps & Forearm (excluding Biceps Femoris)
    if ("biceps" in l && "femoris" !in l) {
      val hasLong = "long" in l
      val hasShort = "short" in l
      if (!hasLong && !hasShort) {
        keys.add("biceps_long_head")
        keys.add("biceps_short_head")
      } else {
        if (hasLong) keys.add("biceps_long_head")
        if (hasShort) keys.add("biceps_short_head")
      }
    }
    if ("brachialis" in l) keys.add("brachialis")
    if ("brachioradialis" in l) keys.add("brachioradialis")

    // Triceps & Anconeus
    if ("triceps" in l) {
      val hasLong = "long" in l
      val hasLateral = "lateral" in l
      val hasMedial = "medial" in l
      if (!hasLong && !hasLateral && !hasMedial) {
        keys.add("triceps_long_head")
        keys.add("triceps_lateral_head")
        keys.add("triceps_medial_head")
      } else {
        if (hasLong) keys.add("triceps_long_head")
        if (hasLateral) keys.add("triceps_lateral_head")
        if (hasMedial) keys.add("triceps_medial_head")
      }
    }
    if ("anconeus" in l) keys.add("anconeus")

    // Core / Abs
    if ("rectus abdominis" in l) {
      val hasUpper = "upper" in l
      val hasLower = "lower" in l
      if (!hasUpper && !hasLower) {
        keys.add("abs_upper")
        keys.add("abs_lower")
      } else {
        if (hasUpper) keys.add("abs_upper")
        if (hasLower) keys.add("abs_lower")
      }
    }
    if ("oblique" in l) {
      val hasExt = "external" in l
      val hasInt = "internal" in l
      if (!hasExt && !hasInt) {
        keys.add("obliques_external")
        keys.add("obliques_internal")
      } else {
        if (hasExt) keys.add("obliques_external")
        if (hasInt) keys.add("obliques_internal")
      }
    }

    // Glutes
    if ("gluteus maximus" in l) keys.add("gluteus_maximus")
    if ("gluteus medius" in l) keys.add("gluteus_medius")

    // Quadriceps
    if ("rectus femoris" in l) keys.add("quad_rectus_femoris")
    if ("vastus lateralis" in l) keys.add("quad_vastus_lateralis")
    if ("vastus medialis" in l) keys.add("quad_vastus_medialis")
    if ("vastus intermedius" in l) keys.add("quad_vastus_intermedius")
    if (
      "quadriceps" in l &&
        "rectus femoris" !in l &&
        "vastus" !in l
    ) {
      keys.add("quad_rectus_femoris")
      keys.add("quad_vastus_lateralis")
      keys.add("quad_vastus_medialis")
      keys.add("quad_vastus_intermedius")
    }

    // Hamstrings
    if ("biceps femoris" in l) keys.add("ham_biceps_femoris")
    if ("semitendinosus" in l) keys.add("ham_semitendinosus")
    if ("semimembranosus" in l) keys.add("ham_semimembranosus")

    // Calves
    if ("gastrocnemius" in l) {
      val hasLat = "lateral" in l
      val hasMed = "medial" in l
      if (!hasLat && !hasMed) {
        keys.add("calf_gastroc_lateral")
        keys.add("calf_gastroc_medial")
      } else {
        if (hasLat) keys.add("calf_gastroc_lateral")
        if (hasMed) keys.add("calf_gastroc_medial")
      }
    }
    if ("soleus" in l) keys.add("calf_soleus")

    return keys
  }

  fun resolveRoleMap(
    primaryMuscles: List<String>,
    secondaryMuscles: List<String>,
  ): Map<String, MuscleRole> {
    val primaryIds = primaryMuscles.flatMap { mapLabelToRegionIds(it) }.toSet()
    val secondaryIds = secondaryMuscles.flatMap { mapLabelToRegionIds(it) }.toSet() - primaryIds
    return buildMap {
      for (spec in regions) {
        put(
          spec.id,
          when (spec.id) {
            in primaryIds -> MuscleRole.PRIMARY
            in secondaryIds -> MuscleRole.SECONDARY
            else -> MuscleRole.INACTIVE
          },
        )
      }
    }
  }
}
