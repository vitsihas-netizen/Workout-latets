package com.example.data.seed

import com.example.domain.model.ExecutionPattern
import com.example.domain.model.ExerciseDefinition
import com.example.domain.model.MuscleGroup

/**
 * Complete 140-exercise catalog:
 * - 70 Main Exercises (original 40 Exercise Anatomy movements + 30 science-backed PDF & gym staples)
 * - 70 Targeted Variations (standing, seated, unilateral, cable, Smith, pause & lengthened variants)
 */
object AnatomyCatalogSeed {

  val baseMainExercises: List<ExerciseDefinition> =
    listOf(
      // ==================== 1. SHOULDERS (6) ====================
      ExerciseDefinition(
        id = "sh_shoulder_press",
        muscleGroup = MuscleGroup.SHOULDERS,
        name = "Shoulder Press",
        equipment = "Straight Barbell",
        targetArea = "Deltoids and upper chest",
        goal = "Thickness and strength",
        primaryMuscles = listOf("Anterior Deltoids", "Lateral Deltoids"),
        secondaryMuscles =
          listOf(
            "Pectoralis Major (Clavicular Head)",
            "Triceps Long Head",
            "Triceps Medial Head",
          ),
        formCues =
          listOf(
            "Seated or standing with locked knees",
            "Hold abs in (brace core to prevent lower-back arching)",
            "Strict move (no leg drive or push-press momentum)",
            "Elbows slightly in — angle elbows slightly forward as you press to lockout",
          ),
        prescriptionSummary = "Heavy weight, 6–10 reps, 3–4 sets",
        baseSets = 4,
        repMin = 6,
        repMax = 10,
        defaultRestSeconds = 120,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "2-0-1-0",
      ),
      ExerciseDefinition(
        id = "sh_behind_neck_press",
        muscleGroup = MuscleGroup.SHOULDERS,
        name = "Behind the Neck Shoulder Press",
        equipment = "Straight Barbell",
        targetArea = "Isolates deltoids",
        goal = "Thickness and definition",
        primaryMuscles = listOf("Anterior Deltoid", "Lateral Deltoid", "Posterior Deltoid"),
        secondaryMuscles = listOf("Triceps Brachii Long Head", "Triceps Brachii Lateral Head"),
        formCues =
          listOf(
            "Seated or standing with locked knees",
            "Hold abs in",
            "Strict move — lower smoothly behind head to ear/base-of-skull level",
            "Keep forearms vertical and press straight up without jerking torso",
          ),
        prescriptionSummary = "Mid-heavy weight, 8–10 reps, 3–4 sets",
        baseSets = 4,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 110,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "2-1-1-0",
      ),
      ExerciseDefinition(
        id = "sh_upright_rows",
        muscleGroup = MuscleGroup.SHOULDERS,
        name = "Upright Rows",
        equipment = "Straight Barbell",
        targetArea = "Deltoids and trapezius",
        goal = "Mass and strength",
        primaryMuscles =
          listOf(
            "Trapezius (Upper, Middle, Lower)",
            "Anterior Deltoid",
            "Lateral Deltoid",
            "Posterior Deltoid",
          ),
        secondaryMuscles = listOf("Biceps", "Brachialis"),
        formCues =
          listOf(
            "Narrow grip near the center of the bar",
            "Keep elbows high and slightly back",
            "Lead the pull with elbows to shoulder/upper-chest height, bar close to torso",
            "First 5 reps controlled and slow, then 5 fast explosive reps",
          ),
        prescriptionSummary = "Mid-heavy; 5 slow + 5 fast reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 10,
        defaultRestSeconds = 90,
        executionPattern = ExecutionPattern.SPLIT_TEMPO_5_5,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "3-1-1-0 / 1-0-X-0",
      ),
      ExerciseDefinition(
        id = "sh_lateral_raises",
        muscleGroup = MuscleGroup.SHOULDERS,
        name = "Lateral Raises",
        equipment = "Dumbbells",
        targetArea = "Deltoids",
        goal = "Definition and shoulder striations",
        primaryMuscles = listOf("Lateral Deltoid"),
        secondaryMuscles = listOf("Anterior Deltoid", "Trapezius (Upper)"),
        formCues =
          listOf(
            "Thumbs pointing slightly down (subtly internal rotation at top)",
            "Elbow not too bent (maintain a slight soft bend)",
            "Controlled move — raise to shoulder level forming a 'T', lower slowly",
          ),
        prescriptionSummary = "Mid-heavy weight, 10 reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 75,
        defaultTempo = "2-1-1-1",
      ),
      ExerciseDefinition(
        id = "sh_front_raises",
        muscleGroup = MuscleGroup.SHOULDERS,
        name = "Front Raises",
        equipment = "Dumbbells (Alternating)",
        targetArea = "Front deltoids",
        goal = "Definition and separation",
        primaryMuscles = listOf("Anterior Deltoid"),
        secondaryMuscles = listOf("Lateral Deltoid"),
        formCues =
          listOf(
            "Arms as straight as possible",
            "Palms facing down (pronated grip throughout)",
            "Alternate raising to eye/shoulder height without leaning back",
          ),
        prescriptionSummary = "Heavy weight, 6–10 reps per arm, 4 sets",
        baseSets = 4,
        repMin = 6,
        repMax = 10,
        defaultRestSeconds = 75,
        defaultTempo = "2-0-1-1",
        isPerSideOrPerArm = true,
      ),
      ExerciseDefinition(
        id = "sh_bent_over_raises",
        muscleGroup = MuscleGroup.SHOULDERS,
        name = "Bent Over Raises",
        equipment = "Dumbbells",
        targetArea = "Rear deltoids",
        goal = "Definition and separation",
        primaryMuscles = listOf("Posterior Deltoid"),
        secondaryMuscles =
          listOf(
            "Lateral Deltoid",
            "Anterior Deltoid",
            "Trapezius (Middle & Lower)",
            "Infraspinatus",
            "Teres Minor",
          ),
        formCues =
          listOf(
            "Focus on rear delts rather than mid-back",
            "Don't bring shoulder blades together — sweep arms wide out to sides",
            "Strict move — maintain fixed torso angle near parallel to floor",
          ),
        prescriptionSummary = "Light weight, 10–12 reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 60,
        defaultTempo = "2-1-1-1",
      ),

      // ==================== 2. ARMS (7) ====================
      ExerciseDefinition(
        id = "ar_dumbbell_curls",
        muscleGroup = MuscleGroup.ARMS,
        name = "Dumbbell Curls",
        equipment = "Dumbbells (Seated Alternating)",
        targetArea = "Biceps – lower range",
        goal = "Mass and thickness",
        primaryMuscles = listOf("Biceps Long Head", "Biceps Short Head"),
        secondaryMuscles = listOf("Brachialis", "Brachioradialis", "Anterior Deltoid"),
        formCues =
          listOf(
            "No swinging of the arms — pin upper arms beside torso",
            "Palms facing up (supinated grip; supinate fully upward)",
            "Squeeze at the end — pause briefly at peak contraction",
          ),
        prescriptionSummary = "Heavy weight, 6–10 reps per arm, 4 sets",
        baseSets = 4,
        repMin = 6,
        repMax = 10,
        defaultRestSeconds = 90,
        defaultTempo = "2-1-1-1",
        isPerSideOrPerArm = true,
      ),
      ExerciseDefinition(
        id = "ar_concentration_curls",
        muscleGroup = MuscleGroup.ARMS,
        name = "Concentration Curls",
        equipment = "Dumbbell (Seated)",
        targetArea = "Biceps – whole range",
        goal = "Definition and density",
        primaryMuscles = listOf("Biceps Short Head", "Biceps Long Head"),
        secondaryMuscles = listOf("Brachialis"),
        formCues =
          listOf(
            "Brace working elbow/tricep firmly against inner thigh",
            "Full range of motion — extend near floor, curl fully toward shoulder",
            "Controlled move with palm facing the biceps at peak",
          ),
        prescriptionSummary = "Mid-heavy weight, 10 reps per arm, 3 sets",
        baseSets = 3,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 75,
        defaultTempo = "3-1-1-1",
        isPerSideOrPerArm = true,
      ),
      ExerciseDefinition(
        id = "ar_barbell_curls",
        muscleGroup = MuscleGroup.ARMS,
        name = "Barbell Curls",
        equipment = "Straight Barbell",
        targetArea = "Biceps – inner and outer",
        goal = "Strength and mass",
        primaryMuscles = listOf("Biceps Long Head", "Biceps Short Head"),
        secondaryMuscles = listOf("Brachialis", "Brachioradialis"),
        formCues =
          listOf(
            "No swinging — keep torso upright and still",
            "Narrow grip emphasizes the outer sweep (long head)",
            "Wide grip emphasizes the inner head (short head)",
          ),
        prescriptionSummary = "Heavy weight, 8–10 reps, 3 sets",
        baseSets = 3,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 90,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "2-0-1-1",
      ),
      ExerciseDefinition(
        id = "ar_skull_crushers",
        muscleGroup = MuscleGroup.ARMS,
        name = "Skull Crushers",
        equipment = "Straight Barbell + Flat Bench",
        targetArea = "Triceps",
        goal = "Strength and mass",
        primaryMuscles = listOf("Triceps Long Head", "Triceps Medial Head"),
        secondaryMuscles = listOf("Triceps Lateral Head", "Anconeus"),
        formCues =
          listOf(
            "Keep shoulders locked — upper arms stay fixed, only elbows hinge",
            "Maintain constant tension in the triceps throughout the move",
            "Lower smoothly toward forehead/just behind head, press up without relaxing",
          ),
        prescriptionSummary = "Heavy weight, 10–12 reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 90,
        isBarbellExercise = true,
        defaultBarWeightKg = 10.0,
        defaultTempo = "3-0-1-0",
      ),
      ExerciseDefinition(
        id = "ar_cable_triceps_ext",
        muscleGroup = MuscleGroup.ARMS,
        name = "Cable Triceps Extensions",
        equipment = "High-Pulley Cable",
        targetArea = "Triceps – outer",
        goal = "Separation and density",
        primaryMuscles =
          listOf("Triceps Lateral Head", "Triceps Long Head", "Triceps Medial Head"),
        secondaryMuscles = listOf("Anconeus"),
        formCues =
          listOf(
            "Fast move (brisk tempo) while keeping control on the triceps",
            "Pin elbows tight to ribs — don't let shoulders roll forward",
            "Lean forward slightly to increase range and deep stretch upward",
          ),
        prescriptionSummary = "Mid-heavy weight, 15 reps, 3 sets",
        baseSets = 3,
        repMin = 15,
        repMax = 15,
        defaultRestSeconds = 60,
        defaultTempo = "1-0-X-1",
      ),
      ExerciseDefinition(
        id = "ar_single_arm_underhand_ext",
        muscleGroup = MuscleGroup.ARMS,
        name = "Single Arm Under-Hand Extensions",
        equipment = "High-Pulley Cable (D-Handle)",
        targetArea = "Triceps – inner",
        goal = "Definition",
        primaryMuscles =
          listOf("Triceps Medial Head", "Triceps Long Head", "Triceps Lateral Head"),
        secondaryMuscles = listOf("Anconeus"),
        formCues =
          listOf(
            "Under-hand (supinated) grip isolates the inner triceps",
            "Keep upper arm stationary beside torso",
            "Pull straight down to full elbow extension beside the hip",
          ),
        prescriptionSummary = "Mid-light weight, 15–20 reps per arm, 3 sets",
        baseSets = 3,
        repMin = 15,
        repMax = 20,
        defaultRestSeconds = 60,
        defaultTempo = "2-0-1-1",
        isPerSideOrPerArm = true,
      ),
      ExerciseDefinition(
        id = "ar_peak_curls",
        muscleGroup = MuscleGroup.ARMS,
        name = "Peak Curls",
        equipment = "High-Pulley Cable Crossover",
        targetArea = "Biceps – middle",
        goal = "Increase peak of contracted biceps",
        primaryMuscles = listOf("Biceps Long Head", "Biceps Short Head"),
        secondaryMuscles = listOf("Brachialis"),
        formCues =
          listOf(
            "Upper arm raised parallel to floor out to the side",
            "Concentrate on the biceps contraction — curl toward ear & hold peak",
            "Don't bring your elbows in (avoids involving the chest)",
          ),
        prescriptionSummary = "Mid weight, 10 reps, 4–5 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 60,
        defaultTempo = "2-2-1-0",
      ),

      // ==================== 3. BACK (7) ====================
      ExerciseDefinition(
        id = "bk_bent_over_rows",
        muscleGroup = MuscleGroup.BACK,
        name = "Bent Over Rows",
        equipment = "Straight Barbell",
        targetArea = "Mid back, rear delts, lats",
        goal = "Mass, strength and thickness",
        primaryMuscles =
          listOf(
            "Latissimus Dorsi",
            "Rhomboideus",
            "Trapezius (Middle & Lower)",
            "Teres Major",
            "Teres Minor",
          ),
        secondaryMuscles =
          listOf("Posterior Deltoid", "Infraspinatus", "Biceps", "Brachialis"),
        formCues =
          listOf(
            "Knees slightly bent and fixed — do not bounce with legs",
            "Straight neutral spine hinged at 45 degrees",
            "Keep elbows back — drive elbows toward hips/abdomen",
          ),
        prescriptionSummary = "Heavy weight, 8–10 reps, 4 sets",
        baseSets = 4,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 120,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "2-1-1-0",
      ),
      ExerciseDefinition(
        id = "bk_wide_pullups",
        muscleGroup = MuscleGroup.BACK,
        name = "Wide Grip Pull-Ups",
        equipment = "Overhead Pull-Up Bar",
        targetArea = "Lats, outer sweep and lower lats",
        goal = "Thickness and width",
        primaryMuscles = listOf("Latissimus Dorsi", "Teres Minor", "Trapezius Lower Part"),
        secondaryMuscles = listOf("Rhomboideus", "Biceps", "Brachioradialis"),
        formCues =
          listOf(
            "Controlled move — zero kipping or swinging",
            "Keep tension throughout — avoid dropping loosely into dead-hang",
            "Legs hanging straight beneath you rather than crossing knees",
          ),
        prescriptionSummary = "Body weight, 50 reps in as few sets as possible",
        baseSets = 5,
        repMin = 8,
        repMax = 15,
        defaultRestSeconds = 90,
        executionPattern = ExecutionPattern.CLUSTER_50,
        defaultTempo = "2-1-1-0",
      ),
      ExerciseDefinition(
        id = "bk_narrow_pullups",
        muscleGroup = MuscleGroup.BACK,
        name = "Narrow Grip Pull-Ups",
        equipment = "Parallel / Close Pull-Up Handles",
        targetArea = "Upper and outer lats, biceps",
        goal = "Thickness for the side lats",
        primaryMuscles = listOf("Latissimus Dorsi", "Teres Major"),
        secondaryMuscles = listOf("Biceps", "Brachialis"),
        formCues =
          listOf(
            "Controlled move — pull chest/chin smoothly toward handles",
            "Keep tension throughout without bouncing at the bottom",
            "Legs hanging straight",
          ),
        prescriptionSummary = "Body weight, 50 reps in as few sets as possible",
        baseSets = 5,
        repMin = 8,
        repMax = 15,
        defaultRestSeconds = 90,
        executionPattern = ExecutionPattern.CLUSTER_50,
        defaultTempo = "2-1-1-0",
      ),
      ExerciseDefinition(
        id = "bk_wide_lat_pulldown",
        muscleGroup = MuscleGroup.BACK,
        name = "Wide Grip Lat Pull-Downs",
        equipment = "Lat Pulldown Cable",
        targetArea = "Lower lats",
        goal = "Increase separation of lats and lower back",
        primaryMuscles = listOf("Latissimus Dorsi", "Trapezius Lower Part"),
        secondaryMuscles = listOf("Rhomboideus", "Biceps", "Brachialis"),
        formCues =
          listOf(
            "Maintain core engagement — upright braced torso",
            "Elbows slightly in — pull elbows down and forward of torso",
            "Keep muscles in tension to avoid stress on shoulder at top",
          ),
        prescriptionSummary = "Mid-heavy weight, 10 reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 90,
        defaultTempo = "2-1-1-1",
      ),
      ExerciseDefinition(
        id = "bk_low_pulley_rows",
        muscleGroup = MuscleGroup.BACK,
        name = "Low Pulley Rows",
        equipment = "Seated Cable Row (V-Bar)",
        targetArea = "Mid back and lats",
        goal = "Definition and thickness",
        primaryMuscles =
          listOf("Latissimus Dorsi", "Rhomboideus", "Trapezius (Middle & Lower)", "Teres Major"),
        secondaryMuscles = listOf("Posterior Deltoid", "Biceps"),
        formCues =
          listOf(
            "Straight back — proud chest, neutral spine",
            "Pull to your abdomen (navel area)",
            "Move begins from your back, not your biceps — retract scapulae first",
          ),
        prescriptionSummary = "Mid-heavy weight, 10 reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 90,
        defaultTempo = "2-1-1-1",
      ),
      ExerciseDefinition(
        id = "bk_straight_arm_pulldown",
        muscleGroup = MuscleGroup.BACK,
        name = "Straight Arm Pull-Downs",
        equipment = "High-Pulley Cable (Straight Bar)",
        targetArea = "Lats and serratus",
        goal = "Isolates lats without involving biceps",
        primaryMuscles = listOf("Latissimus Dorsi", "Teres Major"),
        secondaryMuscles = listOf("Triceps Long Head", "Serratus Anterior"),
        formCues =
          listOf(
            "Elbows and shoulders engaged",
            "Straight arms throughout the entire downward arc",
            "Slightly bent over at hips to sweep bar from above eye level to thighs",
          ),
        prescriptionSummary = "Mid weight, 10–15 reps, 3 sets",
        baseSets = 3,
        repMin = 10,
        repMax = 15,
        defaultRestSeconds = 75,
        defaultTempo = "2-1-1-1",
      ),
      ExerciseDefinition(
        id = "bk_deadlifts",
        muscleGroup = MuscleGroup.BACK,
        name = "Deadlifts",
        equipment = "Olympic Barbell",
        targetArea = "Whole back",
        goal = "Strength, whole-body mass & lower-back thickness",
        primaryMuscles =
          listOf("Latissimus Dorsi", "Trapezius (Upper, Middle, Lower)", "Rhomboideus", "Gluteus Maximus"),
        secondaryMuscles =
          listOf(
            "Teres Major",
            "Biceps Femoris",
            "Semitendinosus",
            "Semimembranosus",
            "Quadriceps Vastus Lateralis",
          ),
        formCues =
          listOf(
            "Keep straight neutral spine before initiating pull",
            "Movement inception from the hip",
            "Drive through legs off the floor first, then lock hips/lower back",
            "Squeeze glutes and back cleanly at lockout without hyperextending",
          ),
        prescriptionSummary = "Build up to very heavy, 3–4 reps, 6 sets",
        baseSets = 6,
        repMin = 3,
        repMax = 4,
        defaultRestSeconds = 180,
        executionPattern = ExecutionPattern.RAMP_TO_HEAVY,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "1-0-X-1",
      ),

      // ==================== 4. CHEST (7) ====================
      ExerciseDefinition(
        id = "ch_incline_db_press",
        muscleGroup = MuscleGroup.CHEST,
        name = "Incline Dumbbell Press",
        equipment = "Dumbbells + 30–45° Bench",
        targetArea = "Whole chest – upper chest",
        goal = "Thickness and separation of upper chest",
        primaryMuscles =
          listOf("Pectoralis Major (Clavicular Head)", "Pectoralis Major (Sternal Head)"),
        secondaryMuscles =
          listOf("Anterior Deltoid", "Serratus Anterior", "Triceps Long Head", "Triceps Medial Head"),
        formCues =
          listOf(
            "Set bench incline strictly at 30–45 degrees (avoid too steep)",
            "Don't lift your butt while pressing — keep glutes planted",
            "Lower dumbbells under control to collarbone/clavicle height",
          ),
        prescriptionSummary = "Heavy weight, 6–10 reps, 3–4 sets",
        baseSets = 4,
        repMin = 6,
        repMax = 10,
        defaultRestSeconds = 120,
        defaultTempo = "3-1-1-0",
      ),
      ExerciseDefinition(
        id = "ch_flat_db_press",
        muscleGroup = MuscleGroup.CHEST,
        name = "Flat Dumbbell Press",
        equipment = "Dumbbells + Flat Bench",
        targetArea = "Whole chest",
        goal = "Strength and mass",
        primaryMuscles =
          listOf("Pectoralis Major (Sternal Head)", "Pectoralis Major (Clavicular Head)"),
        secondaryMuscles = listOf("Anterior Deltoid", "Triceps"),
        formCues =
          listOf(
            "Feet planted firmly on the floor for stability",
            "Lower dumbbells to side-lower chest for a deep stretch",
            "Elbows slightly in (~45–60° from torso) to protect shoulders",
          ),
        prescriptionSummary = "Heavy weight, 6–10 reps, 4 sets",
        baseSets = 4,
        repMin = 6,
        repMax = 10,
        defaultRestSeconds = 120,
        defaultTempo = "3-1-1-0",
      ),
      ExerciseDefinition(
        id = "ch_incline_flyies",
        muscleGroup = MuscleGroup.CHEST,
        name = "Incline Flyies",
        equipment = "Dumbbells + 30–45° Bench",
        targetArea = "Upper chest",
        goal = "Mass and striations",
        primaryMuscles = listOf("Pectoralis Major (Clavicular Head)"),
        secondaryMuscles = listOf("Pectoralis Major (Sternal Head)", "Anterior Deltoid"),
        formCues =
          listOf(
            "Incline at 30–45 degrees",
            "Elbows only slightly bent (fixed arc, do not turn into a press)",
            "Controlled wide move — deep upper-pec stretch, hugging arc back up",
          ),
        prescriptionSummary = "Mid-heavy weight, 8–10 reps, 3–4 sets",
        baseSets = 4,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 90,
        defaultTempo = "3-1-1-1",
      ),
      ExerciseDefinition(
        id = "ch_flat_flyies",
        muscleGroup = MuscleGroup.CHEST,
        name = "Flat Flyies",
        equipment = "Dumbbells + Flat Bench",
        targetArea = "Mid chest",
        goal = "Mass and striations",
        primaryMuscles = listOf("Pectoralis Major (Sternal Head)"),
        secondaryMuscles = listOf("Anterior Deltoid"),
        formCues =
          listOf(
            "Elbows only slightly bent",
            "Controlled wide move until hands reach chest level or slightly below",
            "Squeeze in the middle at peak pec contraction",
          ),
        prescriptionSummary = "Mid-heavy weight, 8–10 reps, 3–4 sets",
        baseSets = 4,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 90,
        defaultTempo = "3-1-1-1",
      ),
      ExerciseDefinition(
        id = "ch_pullovers",
        muscleGroup = MuscleGroup.CHEST,
        name = "Pullovers",
        equipment = "Single Dumbbell + Flat Bench",
        targetArea = "Lats and chest",
        goal = "Widen ribcage",
        primaryMuscles =
          listOf("Pectoralis Major (Sternal Head)", "Latissimus Dorsi", "Serratus Anterior"),
        secondaryMuscles = listOf("Teres Major", "Triceps Long Head"),
        formCues =
          listOf(
            "Keep tension in delts to protect shoulder joint",
            "Build up weight gradually",
            "Safety: drop the weight onto the floor behind you if failing",
          ),
        prescriptionSummary = "Heavy weight, 8 reps, 3 sets",
        baseSets = 3,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 90,
        defaultTempo = "3-1-1-0",
      ),
      ExerciseDefinition(
        id = "ch_cable_flies",
        muscleGroup = MuscleGroup.CHEST,
        name = "Cable Flies",
        equipment = "Dual Cable Crossover",
        targetArea = "Whole chest",
        goal = "Definition and striations",
        primaryMuscles =
          listOf("Pectoralis Major (Sternal Head)", "Pectoralis Major (Clavicular Head)"),
        secondaryMuscles = listOf("Anterior Deltoid"),
        formCues =
          listOf(
            "Wide move — let arms open back to fully stretch pecs",
            "Elbows slightly bent but locked throughout the sweep",
            "Sweep handles down and together in front of lower chest/waist",
          ),
        prescriptionSummary = "Mid-heavy weight, 10 reps, 4 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 75,
        defaultTempo = "2-1-1-1",
      ),
      ExerciseDefinition(
        id = "ch_dips",
        muscleGroup = MuscleGroup.CHEST,
        name = "Dips",
        equipment = "Parallel Bars (+ Weight Belt)",
        targetArea = "Lower chest and triceps",
        goal = "Strength and mass",
        primaryMuscles = listOf("Pectoralis Major (Sternal / Lower Head)"),
        secondaryMuscles =
          listOf(
            "Anterior Deltoid",
            "Triceps Long Head",
            "Triceps Lateral Head",
            "Triceps Medial Head",
            "Anconeus",
          ),
        formCues =
          listOf(
            "Maintain tension in core and shoulders",
            "Wider grip & slight forward torso lean biases lower chest",
            "Descend until upper arms are at least parallel to floor",
          ),
        prescriptionSummary = "Body weight or belt, 10–15 reps, 4–5 sets",
        baseSets = 4,
        repMin = 10,
        repMax = 15,
        defaultRestSeconds = 90,
        defaultTempo = "2-1-1-0",
      ),

      // ==================== 5. ABS (6) ====================
      ExerciseDefinition(
        id = "ab_situps",
        muscleGroup = MuscleGroup.ABS,
        name = "Sit-Ups",
        equipment = "Exercise Mat",
        targetArea = "Whole abs",
        goal = "Core strength and mass",
        primaryMuscles = listOf("Rectus Abdominis"),
        secondaryMuscles = listOf("External Oblique"),
        formCues =
          listOf(
            "Feet never touch the floor — hover legs extended at bottom & tuck in",
            "Keep knees together",
            "Hands lightly behind head without pulling on the neck",
          ),
        prescriptionSummary = "4 sets to failure, 1-min break",
        baseSets = 4,
        repMin = 15,
        repMax = 30,
        defaultRestSeconds = 60,
        executionPattern = ExecutionPattern.FAILURE_TIMED,
        defaultTempo = "2-0-1-0",
      ),
      ExerciseDefinition(
        id = "ab_lying_leg_raises",
        muscleGroup = MuscleGroup.ABS,
        name = "Lying Leg Raises",
        equipment = "Swiss Ball + Fixed Bar",
        targetArea = "Lower abs",
        goal = "Definition and strength",
        primaryMuscles = listOf("Rectus Abdominis (Lower)"),
        secondaryMuscles = listOf("Rectus Abdominis (Upper)", "External Oblique"),
        formCues =
          listOf(
            "On the Swiss ball under lower/mid back for extra stretch",
            "Keep tension and don't roll back while gripping overhead bar",
            "Straight legs — raise to vertical and lower slowly under control",
          ),
        prescriptionSummary = "4 sets to failure (optional forced eccentrics)",
        baseSets = 4,
        repMin = 12,
        repMax = 25,
        defaultRestSeconds = 60,
        executionPattern = ExecutionPattern.FAILURE_TIMED,
        defaultTempo = "3-0-1-0",
      ),
      ExerciseDefinition(
        id = "ab_crunches",
        muscleGroup = MuscleGroup.ABS,
        name = "Crunches",
        equipment = "Mat + Flat Bench",
        targetArea = "Upper abs",
        goal = "Definition and density",
        primaryMuscles = listOf("Rectus Abdominis (Upper)"),
        secondaryMuscles = listOf("Rectus Abdominis (Lower)", "External Oblique"),
        formCues =
          listOf(
            "Rest calves on bench with hips and knees at ~90 degrees",
            "Curl shoulder blades off mat while pressing lower back down",
            "Half set fast, half set slow while concentrating on the squeeze",
          ),
        prescriptionSummary = "3 sets: 1/2 fast + 1/2 slow squeeze",
        baseSets = 3,
        repMin = 16,
        repMax = 30,
        defaultRestSeconds = 60,
        executionPattern = ExecutionPattern.SPLIT_TEMPO_HALF,
        defaultTempo = "1-0-1-0 / 3-2-1-0",
      ),
      ExerciseDefinition(
        id = "ab_cable_twists",
        muscleGroup = MuscleGroup.ABS,
        name = "Cable Twists",
        equipment = "Mid-Pulley Cable",
        targetArea = "Side abs / obliques",
        goal = "Core strength and mass",
        primaryMuscles = listOf("External Oblique", "Internal Oblique"),
        secondaryMuscles = listOf("Rectus Abdominis"),
        formCues =
          listOf(
            "Don't move knees and hips — lock lower body facing forward",
            "Lock arms and shoulders straight out in front of sternum",
            "Look at your hands so head and torso rotate together",
          ),
        prescriptionSummary = "Medium heavy, 3 sets, 20 reps per side",
        baseSets = 3,
        repMin = 20,
        repMax = 20,
        defaultRestSeconds = 60,
        defaultTempo = "2-1-1-0",
        isPerSideOrPerArm = true,
      ),
      ExerciseDefinition(
        id = "ab_hanging_leg_raises",
        muscleGroup = MuscleGroup.ABS,
        name = "Hanging Leg Raises",
        equipment = "Pull-Up Bar",
        targetArea = "Whole abs",
        goal = "Core strength and definition",
        primaryMuscles = listOf("Rectus Abdominis"),
        secondaryMuscles = listOf("External Oblique"),
        formCues =
          listOf(
            "Controlled move throughout with zero torso swinging",
            "Keep legs straight and lift toes smoothly above parallel toward bar",
            "Lower slowly without losing abdominal tension",
          ),
        prescriptionSummary = "3 sets to failure",
        baseSets = 3,
        repMin = 10,
        repMax = 20,
        defaultRestSeconds = 75,
        executionPattern = ExecutionPattern.FAILURE_TIMED,
        defaultTempo = "2-1-1-0",
      ),
      ExerciseDefinition(
        id = "ab_cable_crunches",
        muscleGroup = MuscleGroup.ABS,
        name = "Cable Crunches",
        equipment = "High-Pulley Cable (Rope)",
        targetArea = "Whole abs",
        goal = "Thickness",
        primaryMuscles = listOf("Rectus Abdominis"),
        secondaryMuscles = listOf("External Oblique"),
        formCues =
          listOf(
            "Knees locked at 90 deg angle — hips stay vertically over knees",
            "Really curl in — flex spine downward crunching elbows to thighs",
            "Don't pull back with legs or sit onto heels",
          ),
        prescriptionSummary = "Very heavy, ~15 reps, 5 sets",
        baseSets = 5,
        repMin = 15,
        repMax = 15,
        defaultRestSeconds = 75,
        defaultTempo = "2-1-1-1",
      ),

      // ==================== 6. LEGS (7) ====================
      ExerciseDefinition(
        id = "lg_squats",
        muscleGroup = MuscleGroup.LEGS,
        name = "Squats",
        equipment = "Olympic Barbell (High-Bar)",
        targetArea = "Whole leg, quads and buttocks",
        goal = "Mass and strength builder, legs & whole body",
        primaryMuscles =
          listOf(
            "Quadriceps Rectus Femoris",
            "Quadriceps Vastus Lateralis",
            "Quadriceps Vastus Medialis",
            "Quadriceps Vastus Intermedius",
            "Gluteus Maximus",
          ),
        secondaryMuscles = listOf("Gluteus Medius", "Biceps Femoris"),
        formCues =
          listOf(
            "Work on ankle and hip mobility — descend deep below parallel",
            "Keep chest upright and back straight",
            "Push from the heel/midfoot rather than shifting onto toes",
          ),
        prescriptionSummary = "Build up to heavy, then 10 reps, 4–5 sets",
        baseSets = 5,
        repMin = 10,
        repMax = 10,
        defaultRestSeconds = 180,
        executionPattern = ExecutionPattern.RAMP_TO_HEAVY,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "3-0-1-0",
      ),
      ExerciseDefinition(
        id = "lg_front_squats",
        muscleGroup = MuscleGroup.LEGS,
        name = "Front Squats",
        equipment = "Olympic Barbell (Front Rack)",
        targetArea = "Quads",
        goal = "Strength and thickness",
        primaryMuscles =
          listOf(
            "Quadriceps Rectus Femoris",
            "Quadriceps Vastus Lateralis",
            "Quadriceps Vastus Medialis",
            "Quadriceps Vastus Intermedius",
          ),
        secondaryMuscles = listOf("Gluteus Maximus", "Gluteus Medius"),
        formCues =
          listOf(
            "Keep elbows high so barbell stays locked across front delts",
            "Keep torso upright and tall",
            "Go low — sink deep below parallel",
          ),
        prescriptionSummary = "Mid-heavy weight, 10 reps, 4 sets",
        baseSets = 4,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 150,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "3-0-1-0",
      ),
      ExerciseDefinition(
        id = "lg_lunges",
        muscleGroup = MuscleGroup.LEGS,
        name = "Lunges",
        equipment = "Straight Barbell",
        targetArea = "Quads, hams, and buttocks",
        goal = "Balances leg strength",
        primaryMuscles =
          listOf(
            "Quadriceps Vastus Medialis",
            "Quadriceps Rectus Femoris",
            "Quadriceps Vastus Lateralis",
            "Gluteus Maximus",
          ),
        secondaryMuscles = listOf("Biceps Femoris"),
        formCues =
          listOf(
            "End position with both front and back knees at 90 deg",
            "Keep torso upright and back knee hovering just above floor",
            "Work on stability and a smooth dynamic drive back to start",
          ),
        prescriptionSummary = "Mid-weight, 8–10 reps per leg, 4 sets",
        baseSets = 4,
        repMin = 8,
        repMax = 10,
        defaultRestSeconds = 120,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "2-0-1-0",
        isPerSideOrPerArm = true,
      ),
      ExerciseDefinition(
        id = "lg_leg_curls",
        muscleGroup = MuscleGroup.LEGS,
        name = "Leg Curls",
        equipment = "Lying Leg Curl Machine",
        targetArea = "Hamstrings",
        goal = "Isolates the hamstrings",
        primaryMuscles = listOf("Semitendinosus", "Biceps Femoris", "Semimembranosus"),
        secondaryMuscles = listOf("Gastrocnemius"),
        formCues =
          listOf(
            "Controlled contraction without lifting hips off bench",
            "Squeeze hard at peak contraction",
            "Slow eccentric move back to full extension",
          ),
        prescriptionSummary = "Progressively increase weight, 5–6 sets",
        baseSets = 5,
        repMin = 10,
        repMax = 12,
        defaultRestSeconds = 75,
        executionPattern = ExecutionPattern.RAMP_TO_HEAVY,
        defaultTempo = "3-1-1-1",
      ),
      ExerciseDefinition(
        id = "lg_leg_extensions",
        muscleGroup = MuscleGroup.LEGS,
        name = "Leg Extensions",
        equipment = "Seated Leg Extension Machine",
        targetArea = "Quads",
        goal = "Adds separation to the quads",
        primaryMuscles =
          listOf(
            "Quadriceps Rectus Femoris",
            "Quadriceps Vastus Lateralis",
            "Quadriceps Vastus Medialis",
            "Quadriceps Vastus Intermedius",
          ),
        secondaryMuscles = emptyList(),
        formCues =
          listOf(
            "Controlled contraction gripping side handles",
            "Squeeze quads hard at full knee extension",
            "Slow eccentric move lowering smoothly down",
          ),
        prescriptionSummary = "Progressively increase weight, 5–6 sets",
        baseSets = 5,
        repMin = 10,
        repMax = 15,
        defaultRestSeconds = 75,
        executionPattern = ExecutionPattern.RAMP_TO_HEAVY,
        defaultTempo = "3-1-1-1",
      ),
      ExerciseDefinition(
        id = "lg_standing_calf_raises",
        muscleGroup = MuscleGroup.LEGS,
        name = "Standing Calf Raises",
        equipment = "Smith Machine + Raised Block",
        targetArea = "Outer calves (gastrocnemius)",
        goal = "Adds thickness and separation to calves",
        primaryMuscles = listOf("Gastrocnemius Lateral Head", "Gastrocnemius Medial Head"),
        secondaryMuscles = listOf("Soleus"),
        formCues =
          listOf(
            "Rest securely on the ball of the foot",
            "Work full range — drop heels deeply below block",
            "Feel the stretch at bottom and push all the way to tiptoe",
          ),
        prescriptionSummary = "Mid-heavy weight, 10–15 reps, 6 sets",
        baseSets = 6,
        repMin = 10,
        repMax = 15,
        defaultRestSeconds = 60,
        defaultTempo = "2-2-1-1",
      ),
      ExerciseDefinition(
        id = "lg_seated_calf_raises",
        muscleGroup = MuscleGroup.LEGS,
        name = "Seated Calf Raises",
        equipment = "Barbell on Thighs + Step Block",
        targetArea = "Inner calves (soleus)",
        goal = "Adds thickness and sweep",
        primaryMuscles = listOf("Soleus"),
        secondaryMuscles = listOf("Gastrocnemius"),
        formCues =
          listOf(
            "Rest on the ball of the foot with barbell over lower thighs",
            "Work full range — lower heels completely at the bottom",
            "Feel the stretch and drive barbell high onto tiptoes",
          ),
        prescriptionSummary = "Mid-heavy weight, 10–15 reps, 6 sets",
        baseSets = 6,
        repMin = 10,
        repMax = 15,
        defaultRestSeconds = 60,
        isBarbellExercise = true,
        defaultBarWeightKg = 20.0,
        defaultTempo = "2-2-1-1",
      ),
    )

  val builtInExercises: List<ExerciseDefinition> by lazy {
    baseMainExercises +
      AnatomyCatalogMainExtras.exercises +
      AnatomyCatalogVariationsPart1.exercises +
      AnatomyCatalogVariationsPart2.exercises
  }

  private val builtInByIdMap: Map<String, ExerciseDefinition> by lazy {
    builtInExercises.associateBy { it.id }
  }

  @Volatile private var customExercisesList: List<ExerciseDefinition> = emptyList()
  @Volatile private var customByIdMap: Map<String, ExerciseDefinition> = emptyMap()

  val exercises: List<ExerciseDefinition>
    get() =
      if (customExercisesList.isEmpty()) builtInExercises
      else builtInExercises + customExercisesList

  fun setCustomExercises(custom: List<ExerciseDefinition>) {
    val cleaned = custom.distinctBy { it.id }
    customExercisesList = cleaned
    customByIdMap = cleaned.associateBy { it.id }
  }

  fun customExercises(): List<ExerciseDefinition> = customExercisesList

  fun builtInCount(): Int = builtInExercises.size

  fun mainExercises(): List<ExerciseDefinition> = exercises.filter { !it.isVariation }

  fun variations(): List<ExerciseDefinition> = exercises.filter { it.isVariation }

  fun byGroup(group: MuscleGroup): List<ExerciseDefinition> =
    exercises.filter { it.muscleGroup == group }

  fun mainByGroup(group: MuscleGroup): List<ExerciseDefinition> =
    exercises.filter { it.muscleGroup == group && !it.isVariation }

  fun byId(id: String): ExerciseDefinition? = builtInByIdMap[id] ?: customByIdMap[id]

  fun variationsFor(exerciseId: String): List<ExerciseDefinition> {
    val target = byId(exerciseId) ?: return emptyList()
    val rootId = target.parentExerciseId ?: target.id
    return exercises.filter {
      it.id != exerciseId && (it.parentExerciseId == rootId || it.id == rootId)
    }
  }

  fun swapCandidatesFor(exercise: ExerciseDefinition): List<ExerciseDefinition> {
    val directVariants = variationsFor(exercise.id)
    val samePattern =
      exercises.filter {
        it.id != exercise.id &&
          it !in directVariants &&
          ((exercise.movementPattern != null && it.movementPattern == exercise.movementPattern) ||
            it.muscleGroup == exercise.muscleGroup)
      }
    val remaining =
      exercises.filter { it.id != exercise.id && it !in directVariants && it !in samePattern }
    return directVariants + samePattern + remaining
  }

  fun suggestedMuscleLabelsFor(group: MuscleGroup): List<String> =
    when (group) {
      MuscleGroup.CHEST ->
        listOf(
          "Pectoralis Major (Sternal Head)",
          "Pectoralis Major (Clavicular Head)",
          "Serratus Anterior",
          "Anterior Deltoid",
        )
      MuscleGroup.BACK ->
        listOf(
          "Latissimus Dorsi",
          "Rhomboideus",
          "Trapezius (Middle & Lower)",
          "Teres Major",
          "Posterior Deltoid",
        )
      MuscleGroup.SHOULDERS ->
        listOf(
          "Anterior Deltoid",
          "Lateral Deltoid",
          "Posterior Deltoid",
          "Trapezius (Upper)",
        )
      MuscleGroup.ARMS ->
        listOf(
          "Biceps Long Head",
          "Biceps Short Head",
          "Brachialis",
          "Triceps Long Head",
          "Triceps Lateral Head",
          "Triceps Medial Head",
        )
      MuscleGroup.LEGS ->
        listOf(
          "Quadriceps Rectus Femoris",
          "Quadriceps Vastus Lateralis",
          "Biceps Femoris",
          "Gluteus Maximus",
          "Gastrocnemius",
          "Soleus",
        )
      MuscleGroup.ABS ->
        listOf(
          "Rectus Abdominis",
          "Rectus Abdominis (Upper)",
          "Rectus Abdominis (Lower)",
          "External Oblique",
          "Internal Oblique",
        )
    }

  fun createCustomExerciseDefinition(
    id: String,
    name: String,
    muscleGroup: MuscleGroup,
    equipment: String,
    primaryMuscles: List<String>,
    baseSets: Int,
    repMin: Int,
    repMax: Int,
    isBarbell: Boolean = false,
  ): ExerciseDefinition {
    val cleanName = name.trim().ifBlank { "Custom Exercise" }.take(60)
    val cleanEquip = equipment.trim().ifBlank { "Bodyweight / Gym" }.take(40)
    val safeSets = baseSets.coerceIn(1, 10)
    val safeMin = repMin.coerceIn(1, 50)
    val safeMax = repMax.coerceIn(safeMin, 50)
    val resolvedPrimary =
      primaryMuscles.ifEmpty { listOf(suggestedMuscleLabelsFor(muscleGroup).first()) }
    return ExerciseDefinition(
      id = id,
      muscleGroup = muscleGroup,
      name = cleanName,
      equipment = cleanEquip,
      targetArea = "${muscleGroup.displayName} (Custom)",
      goal = "Custom user progression & hypertrophy",
      primaryMuscles = resolvedPrimary,
      secondaryMuscles = emptyList(),
      formCues =
        listOf(
          "Control the eccentric 2–3s and pause briefly at peak tension.",
          "Keep working sets within 1–3 RIR until hitting $safeMax reps cleanly.",
        ),
      prescriptionSummary = "$safeSets sets, $safeMin–$safeMax reps",
      baseSets = safeSets,
      repMin = safeMin,
      repMax = safeMax,
      defaultRestSeconds = if (isBarbell || muscleGroup in listOf(MuscleGroup.LEGS, MuscleGroup.BACK, MuscleGroup.CHEST)) 120 else 75,
      isBarbellExercise = isBarbell,
      defaultBarWeightKg = 20.0,
      defaultTempo = "2-0-1-0",
      progressionRule = "Custom lift · Double Prog $safeMin–$safeMax reps @ 1–2 RIR",
    )
  }
}
