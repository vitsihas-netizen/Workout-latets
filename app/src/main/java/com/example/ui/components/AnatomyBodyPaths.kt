package com.example.ui.components

import android.graphics.RectF
import android.graphics.Region
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath

data class MuscleGeometry(
  val regionId: String,
  val viewSide: BodyView,
  val paths: List<Path>,
  val fiberLines: List<Pair<Offset, Offset>>,
  val anchor: Offset,
  val labelSideLeft: Boolean,
  val labelY: Float,
)

object AnatomyBodyPaths {
  const val VIEWBOX_WIDTH = 200f
  const val VIEWBOX_HEIGHT = 440f
  private const val HIT_SCALE = 2f

  private fun mx(x: Float, sign: Float): Float = 100f + sign * (x - 100f)

  private fun mirroredPaths(builder: (sign: Float) -> Path): List<Path> =
    listOf(builder(1f), builder(-1f))

  private fun mirroredLines(lines: List<Pair<Offset, Offset>>): List<Pair<Offset, Offset>> =
    lines.flatMap { (a, b) ->
      listOf(
        a to b,
        Offset(200f - a.x, a.y) to Offset(200f - b.x, b.y),
      )
    }

  val anteriorSilhouette: Path by lazy {
    Path().apply {
      // Top of skull (center)
      moveTo(100f, 12f)
      // Left head, ear, jaw, neck, trap, shoulder, arm, hand, torso, leg, foot
      cubicTo(114f, 12f, 117f, 24f, 115f, 34f)
      lineTo(117f, 37f)
      cubicTo(117f, 41f, 115f, 44f, 113f, 44f)
      cubicTo(112f, 51f, 108f, 55f, 107f, 58f)
      cubicTo(107f, 64f, 109f, 68f, 115f, 72f)
      cubicTo(124f, 76f, 134f, 77f, 144f, 81f)
      // Right shoulder & outer deltoid
      cubicTo(154f, 84f, 160f, 92f, 159f, 105f)
      cubicTo(159f, 114f, 158f, 120f, 161f, 130f)
      cubicTo(164f, 142f, 164f, 152f, 163f, 162f)
      // Right forearm & brachioradialis
      cubicTo(168f, 174f, 172f, 186f, 169f, 202f)
      cubicTo(167f, 212f, 166f, 220f, 167f, 226f)
      // Right hand
      cubicTo(171f, 234f, 173f, 246f, 170f, 258f)
      cubicTo(169f, 263f, 166f, 264f, 164f, 260f)
      lineTo(161f, 248f)
      cubicTo(159f, 244f, 158f, 248f, 156f, 246f)
      cubicTo(155f, 241f, 157f, 232f, 159f, 225f)
      // Right inner forearm & elbow
      cubicTo(157f, 212f, 155f, 196f, 154f, 182f)
      cubicTo(153f, 172f, 152f, 164f, 152f, 160f)
      // Right inner upper arm to armpit
      cubicTo(150f, 148f, 148f, 132f, 143f, 118f)
      lineTo(139f, 112f)
      // Right lateral torso (lats -> ribs -> waist -> hip)
      cubicTo(139f, 126f, 137f, 142f, 134f, 156f)
      cubicTo(131f, 168f, 129f, 178f, 130f, 188f)
      cubicTo(133f, 198f, 136f, 206f, 137f, 218f)
      // Right outer thigh -> knee -> calf -> ankle -> foot
      cubicTo(140f, 238f, 140f, 262f, 136f, 286f)
      cubicTo(134f, 298f, 132f, 308f, 132f, 316f)
      cubicTo(132f, 324f, 134f, 334f, 135f, 346f)
      cubicTo(135f, 360f, 131f, 376f, 127f, 396f)
      lineTo(126f, 408f)
      cubicTo(128f, 414f, 130f, 422f, 129f, 427f)
      cubicTo(126f, 430f, 118f, 430f, 116f, 426f)
      cubicTo(116f, 420f, 117f, 414f, 118f, 408f)
      lineTo(117f, 396f)
      // Right inner calf -> knee -> inner thigh -> pelvis
      cubicTo(114f, 378f, 112f, 362f, 114f, 346f)
      cubicTo(115f, 334f, 115f, 324f, 115f, 316f)
      cubicTo(114f, 308f, 111f, 298f, 109f, 286f)
      cubicTo(106f, 266f, 105f, 248f, 104f, 234f)
      lineTo(100f, 232f)
      // Mirror across midline to left side
      lineTo(96f, 234f)
      cubicTo(95f, 248f, 94f, 266f, 91f, 286f)
      cubicTo(89f, 298f, 86f, 308f, 85f, 316f)
      cubicTo(85f, 324f, 85f, 334f, 86f, 346f)
      cubicTo(88f, 362f, 86f, 378f, 83f, 396f)
      lineTo(82f, 408f)
      cubicTo(83f, 414f, 84f, 420f, 84f, 426f)
      cubicTo(82f, 430f, 74f, 430f, 71f, 427f)
      cubicTo(70f, 422f, 72f, 414f, 74f, 408f)
      lineTo(73f, 396f)
      cubicTo(69f, 376f, 65f, 360f, 65f, 346f)
      cubicTo(66f, 334f, 68f, 324f, 68f, 316f)
      cubicTo(68f, 308f, 66f, 298f, 64f, 286f)
      cubicTo(60f, 262f, 60f, 238f, 63f, 218f)
      cubicTo(64f, 206f, 67f, 198f, 70f, 188f)
      cubicTo(71f, 178f, 69f, 168f, 66f, 156f)
      cubicTo(63f, 142f, 61f, 126f, 61f, 112f)
      lineTo(57f, 118f)
      cubicTo(52f, 132f, 50f, 148f, 48f, 160f)
      cubicTo(48f, 164f, 47f, 172f, 46f, 182f)
      cubicTo(45f, 196f, 43f, 212f, 41f, 225f)
      cubicTo(43f, 232f, 45f, 241f, 44f, 246f)
      cubicTo(42f, 248f, 41f, 244f, 39f, 248f)
      lineTo(36f, 260f)
      cubicTo(34f, 264f, 31f, 263f, 30f, 258f)
      cubicTo(27f, 246f, 29f, 234f, 33f, 226f)
      cubicTo(34f, 220f, 33f, 212f, 31f, 202f)
      cubicTo(28f, 186f, 32f, 174f, 37f, 162f)
      cubicTo(36f, 152f, 36f, 142f, 39f, 130f)
      cubicTo(42f, 120f, 41f, 114f, 41f, 105f)
      cubicTo(40f, 92f, 46f, 84f, 56f, 81f)
      cubicTo(66f, 77f, 76f, 76f, 85f, 72f)
      cubicTo(91f, 68f, 93f, 64f, 93f, 58f)
      cubicTo(92f, 55f, 88f, 51f, 87f, 44f)
      cubicTo(85f, 44f, 83f, 41f, 83f, 37f)
      lineTo(85f, 34f)
      cubicTo(83f, 24f, 86f, 12f, 100f, 12f)
      close()
    }
  }

  val posteriorSilhouette: Path by lazy { anteriorSilhouette }

  val anteriorLandmarkLines: List<Pair<Offset, Offset>> by lazy {
    mirroredLines(
      listOf(
        // Clavicle
        Offset(95f, 76f) to Offset(65f, 79f),
        // Ribcage costal arch
        Offset(99f, 130f) to Offset(79f, 146f),
        // Inguinal V-line
        Offset(70f, 196f) to Offset(94f, 224f),
        // Patella knee contour
        Offset(75f, 311f) to Offset(81f, 311f),
        Offset(74f, 318f) to Offset(82f, 318f),
      )
    ) +
      listOf(
        // Linea alba centerline
        Offset(100f, 82f) to Offset(100f, 224f),
      )
  }

  val posteriorLandmarkLines: List<Pair<Offset, Offset>> by lazy {
    mirroredLines(
      listOf(
        // Scapular spine
        Offset(84f, 94f) to Offset(64f, 86f),
        // Gluteal fold
        Offset(96f, 232f) to Offset(72f, 236f),
        // Popliteal knee crease
        Offset(71f, 316f) to Offset(82f, 316f),
        // Achilles tendon line
        Offset(77f, 374f) to Offset(78f, 408f),
      )
    ) +
      listOf(
        // Vertebral furrow
        Offset(100f, 56f) to Offset(100f, 212f),
      )
  }

  val anteriorMuscles: List<MuscleGeometry> by lazy {
    listOf(
      // Deep lateral lat wing visible from front
      MuscleGeometry(
        regionId = "lats",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(61f, s), 112f)
              cubicTo(mx(59f, s), 124f, mx(60f, s), 140f, mx(66f, s), 156f)
              lineTo(mx(68f, s), 144f)
              cubicTo(mx(66f, s), 130f, mx(65f, s), 120f, mx(64f, s), 114f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(62f, 122f) to Offset(65f, 146f))),
        anchor = Offset(63f, 134f),
        labelSideLeft = true,
        labelY = 136f,
      ),
      // Deep central vastus intermedius (sits beneath rectus femoris, flanking it slightly)
      MuscleGeometry(
        regionId = "quad_vastus_intermedius",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(73f, s), 232f)
              lineTo(mx(86f, s), 234f)
              cubicTo(mx(87f, s), 260f, mx(85f, s), 282f, mx(82f, s), 300f)
              lineTo(mx(74f, s), 300f)
              cubicTo(mx(72f, s), 278f, mx(71f, s), 256f, mx(73f, s), 232f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(74f, 250f) to Offset(75f, 286f),
              Offset(84f, 250f) to Offset(83f, 286f),
            )
          ),
        anchor = Offset(84f, 252f),
        labelSideLeft = false,
        labelY = 248f,
      ),
      // Pectoralis Major (Sternal / Mid & Lower Head)
      MuscleGeometry(
        regionId = "chest_sternal",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(97f, s), 92f)
              lineTo(mx(64f, s), 95f)
              cubicTo(mx(60f, s), 104f, mx(61f, s), 114f, mx(65f, s), 122f)
              cubicTo(mx(74f, s), 129f, mx(88f, s), 128f, mx(97f, s), 122f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(93f, 102f) to Offset(67f, 104f),
              Offset(93f, 114f) to Offset(69f, 114f),
            )
          ),
        anchor = Offset(82f, 110f),
        labelSideLeft = true,
        labelY = 112f,
      ),
      // Pectoralis Major (Clavicular / Upper Head)
      MuscleGeometry(
        regionId = "chest_clavicular",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(97f, s), 79f)
              cubicTo(mx(84f, s), 79f, mx(72f, s), 80f, mx(64f, s), 84f)
              lineTo(mx(63f, s), 93f)
              lineTo(mx(97f, s), 91f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(92f, 84f) to Offset(68f, 88f))),
        anchor = Offset(82f, 85f),
        labelSideLeft = true,
        labelY = 82f,
      ),
      // Serratus Anterior (sawtooth slips along lateral ribs)
      MuscleGeometry(
        regionId = "serratus_anterior",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(63f, s), 124f)
              lineTo(mx(72f, s), 130f)
              lineTo(mx(65f, s), 134f)
              lineTo(mx(74f, s), 140f)
              lineTo(mx(66f, s), 144f)
              lineTo(mx(75f, s), 150f)
              lineTo(mx(67f, s), 155f)
              cubicTo(mx(64f, s), 144f, mx(62f, s), 134f, mx(63f, s), 124f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(64f, 129f) to Offset(70f, 132f),
              Offset(65f, 139f) to Offset(72f, 142f),
              Offset(67f, 149f) to Offset(73f, 152f),
            )
          ),
        anchor = Offset(68f, 142f),
        labelSideLeft = true,
        labelY = 148f,
      ),
      // Internal Oblique (deeper lower iliac band)
      MuscleGeometry(
        regionId = "obliques_internal",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(71f, s), 186f)
              lineTo(mx(83f, s), 192f)
              lineTo(mx(88f, s), 214f)
              cubicTo(mx(78f, s), 212f, mx(71f, s), 204f, mx(71f, s), 186f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(74f, 198f) to Offset(84f, 206f))),
        anchor = Offset(78f, 203f),
        labelSideLeft = true,
        labelY = 208f,
      ),
      // External Oblique (lateral abdominal wall)
      MuscleGeometry(
        regionId = "obliques_external",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(67f, s), 144f)
              lineTo(mx(80f, s), 146f)
              cubicTo(mx(82f, s), 164f, mx(83f, s), 178f, mx(83f, s), 192f)
              lineTo(mx(70f, s), 188f)
              cubicTo(mx(69f, s), 172f, mx(68f, s), 158f, mx(67f, s), 144f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(69f, 156f) to Offset(79f, 164f),
              Offset(70f, 170f) to Offset(80f, 178f),
            )
          ),
        anchor = Offset(74f, 168f),
        labelSideLeft = true,
        labelY = 172f,
      ),
      // Rectus Abdominis (Lower)
      MuscleGeometry(
        regionId = "abs_lower",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              // 3rd segment + tapered lower pelvic sheath
              moveTo(mx(84f, s), 169f)
              lineTo(mx(98f, s), 169f)
              lineTo(mx(98f, s), 219f)
              cubicTo(mx(92f, s), 214f, mx(85f, s), 196f, mx(84f, s), 169f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(86f, 185f) to Offset(97f, 186f))),
        anchor = Offset(92f, 192f),
        labelSideLeft = false,
        labelY = 194f,
      ),
      // Rectus Abdominis (Upper)
      MuscleGeometry(
        regionId = "abs_upper",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              // Upper tapered pair
              moveTo(mx(82f, s), 130f)
              lineTo(mx(98f, s), 129f)
              lineTo(mx(98f, s), 146f)
              lineTo(mx(83f, s), 146f)
              close()
              // Middle pair
              moveTo(mx(83f, s), 149f)
              lineTo(mx(98f, s), 149f)
              lineTo(mx(98f, s), 166f)
              lineTo(mx(84f, s), 166f)
              close()
            }
          },
        fiberLines = emptyList(),
        anchor = Offset(91f, 148f),
        labelSideLeft = false,
        labelY = 152f,
      ),
      // Upper Trapezius (front collar slope)
      MuscleGeometry(
        regionId = "traps_upper",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(91f, s), 62f)
              cubicTo(mx(86f, s), 70f, mx(74f, s), 75f, mx(62f, s), 78f)
              lineTo(mx(82f, s), 77f)
              cubicTo(mx(89f, s), 74f, mx(92f, s), 69f, mx(91f, s), 62f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(88f, 68f) to Offset(72f, 75f))),
        anchor = Offset(82f, 72f),
        labelSideLeft = true,
        labelY = 58f,
      ),
      // Anterior Deltoid (front-medial shoulder wedge)
      MuscleGeometry(
        regionId = "delt_anterior",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(63f, s), 79f)
              cubicTo(mx(56f, s), 80f, mx(52f, s), 86f, mx(49f, s), 96f)
              lineTo(mx(49f, s), 114f)
              cubicTo(mx(56f, s), 108f, mx(62f, s), 96f, mx(63f, s), 79f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(58f, 84f) to Offset(52f, 104f),
              Offset(61f, 88f) to Offset(55f, 102f),
            )
          ),
        anchor = Offset(56f, 95f),
        labelSideLeft = false,
        labelY = 92f,
      ),
      // Lateral Deltoid (outer acromial cap)
      MuscleGeometry(
        regionId = "delt_lateral",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(57f, s), 80f)
              cubicTo(mx(46f, s), 83f, mx(41f, s), 92f, mx(42f, s), 105f)
              lineTo(mx(48f, s), 114f)
              cubicTo(mx(49f, s), 102f, mx(50f, s), 88f, mx(57f, s), 80f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(48f, 86f) to Offset(45f, 106f))),
        anchor = Offset(45f, 94f),
        labelSideLeft = true,
        labelY = 94f,
      ),
      // Brachialis (deep lower-lateral upper arm above elbow)
      MuscleGeometry(
        regionId = "brachialis",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(40f, s), 138f)
              cubicTo(mx(37f, s), 146f, mx(37f, s), 156f, mx(39f, s), 163f)
              lineTo(mx(44f, s), 160f)
              lineTo(mx(43f, s), 144f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(39f, 146f) to Offset(39f, 158f))),
        anchor = Offset(39f, 152f),
        labelSideLeft = true,
        labelY = 154f,
      ),
      // Biceps Long Head (outer/lateral anterior arm)
      MuscleGeometry(
        regionId = "biceps_long_head",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(47f, s), 115f)
              cubicTo(mx(41f, s), 122f, mx(39f, s), 134f, mx(40f, s), 146f)
              lineTo(mx(44f, s), 158f)
              lineTo(mx(47f, s), 158f)
              cubicTo(mx(46f, s), 142f, mx(46f, s), 128f, mx(47f, s), 115f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(43f, 124f) to Offset(43f, 150f))),
        anchor = Offset(43f, 134f),
        labelSideLeft = true,
        labelY = 128f,
      ),
      // Biceps Short Head (inner/medial anterior arm)
      MuscleGeometry(
        regionId = "biceps_short_head",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(49f, s), 115f)
              lineTo(mx(55f, s), 116f)
              cubicTo(mx(54f, s), 130f, mx(51f, s), 146f, mx(49f, s), 158f)
              lineTo(mx(47f, s), 158f)
              cubicTo(mx(47f, s), 142f, mx(47f, s), 128f, mx(49f, s), 115f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(51f, 124f) to Offset(49f, 150f))),
        anchor = Offset(50f, 136f),
        labelSideLeft = false,
        labelY = 132f,
      ),
      // Brachioradialis (lateral/thumb-side proximal forearm)
      MuscleGeometry(
        regionId = "brachioradialis",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(38f, s), 160f)
              cubicTo(mx(32f, s), 174f, mx(29f, s), 186f, mx(32f, s), 204f)
              lineTo(mx(35f, s), 222f)
              lineTo(mx(39f, s), 220f)
              cubicTo(mx(39f, s), 200f, mx(41f, s), 180f, mx(42f, s), 164f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(35f, 174f) to Offset(35f, 206f))),
        anchor = Offset(34f, 188f),
        labelSideLeft = true,
        labelY = 188f,
      ),
      // Quadriceps — Vastus Lateralis (outer thigh sweep)
      MuscleGeometry(
        regionId = "quad_vastus_lateralis",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(64f, s), 222f)
              lineTo(mx(73f, s), 226f)
              cubicTo(mx(72f, s), 252f, mx(73f, s), 278f, mx(75f, s), 302f)
              lineTo(mx(69f, s), 305f)
              cubicTo(mx(63f, s), 280f, mx(60f, s), 250f, mx(64f, s), 222f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(66f, 238f) to Offset(69f, 288f),
              Offset(69f, 234f) to Offset(71f, 286f),
            )
          ),
        anchor = Offset(67f, 264f),
        labelSideLeft = true,
        labelY = 264f,
      ),
      // Quadriceps — Vastus Medialis (VMO teardrop above inner knee)
      MuscleGeometry(
        regionId = "quad_vastus_medialis",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(85f, s), 262f)
              cubicTo(mx(90f, s), 272f, mx(91f, s), 288f, mx(86f, s), 306f)
              lineTo(mx(80f, s), 303f)
              cubicTo(mx(81f, s), 288f, mx(82f, s), 274f, mx(85f, s), 262f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(86f, 274f) to Offset(84f, 298f))),
        anchor = Offset(86f, 286f),
        labelSideLeft = false,
        labelY = 290f,
      ),
      // Quadriceps — Rectus Femoris (central anterior thigh strap)
      MuscleGeometry(
        regionId = "quad_rectus_femoris",
        viewSide = BodyView.FRONT,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(75f, s), 224f)
              lineTo(mx(83f, s), 226f)
              cubicTo(mx(84f, s), 252f, mx(82f, s), 280f, mx(79f, s), 305f)
              lineTo(mx(76f, s), 305f)
              cubicTo(mx(74f, s), 280f, mx(73f, s), 252f, mx(75f, s), 224f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(79f, 234f) to Offset(78f, 294f))),
        anchor = Offset(79f, 262f),
        labelSideLeft = false,
        labelY = 266f,
      ),
    )
  }

  val posteriorMuscles: List<MuscleGeometry> by lazy {
    listOf(
      // Deep Rhomboids (mid-back oblique bands between spine & inner scapula)
      MuscleGeometry(
        regionId = "rhomboids",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(98f, s), 86f)
              lineTo(mx(78f, s), 96f)
              lineTo(mx(78f, s), 120f)
              lineTo(mx(98f, s), 112f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(96f, 92f) to Offset(80f, 100f),
              Offset(96f, 102f) to Offset(80f, 110f),
            )
          ),
        anchor = Offset(88f, 103f),
        labelSideLeft = true,
        labelY = 104f,
      ),
      // Latissimus Dorsi (broad posterior V-taper fan)
      MuscleGeometry(
        regionId = "lats",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(98f, s), 138f)
              cubicTo(mx(84f, s), 130f, mx(74f, s), 124f, mx(62f, s), 126f)
              cubicTo(mx(61f, s), 144f, mx(65f, s), 162f, mx(71f, s), 182f)
              lineTo(mx(98f, s), 180f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(92f, 152f) to Offset(65f, 134f),
              Offset(92f, 166f) to Offset(68f, 150f),
            )
          ),
        anchor = Offset(77f, 154f),
        labelSideLeft = true,
        labelY = 156f,
      ),
      // Lower Trapezius (lower V-triangle)
      MuscleGeometry(
        regionId = "traps_lower",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(99f, s), 103f)
              lineTo(mx(76f, s), 103f)
              cubicTo(mx(82f, s), 118f, mx(90f, s), 132f, mx(99f, s), 144f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(96f, 130f) to Offset(82f, 108f))),
        anchor = Offset(91f, 118f),
        labelSideLeft = false,
        labelY = 122f,
      ),
      // Middle Trapezius (horizontal upper-back band)
      MuscleGeometry(
        regionId = "traps_middle",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(99f, s), 80f)
              lineTo(mx(75f, s), 83f)
              lineTo(mx(75f, s), 101f)
              lineTo(mx(99f, s), 101f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(95f, 91f) to Offset(78f, 91f))),
        anchor = Offset(87f, 91f),
        labelSideLeft = false,
        labelY = 88f,
      ),
      // Upper Trapezius (posterior neck-to-shoulder diamond cap)
      MuscleGeometry(
        regionId = "traps_upper",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(99f, s), 48f)
              lineTo(mx(92f, s), 52f)
              cubicTo(mx(89f, s), 66f, mx(76f, s), 75f, mx(62f, s), 79f)
              lineTo(mx(75f, s), 82f)
              lineTo(mx(99f, s), 79f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(94f, 62f) to Offset(72f, 77f))),
        anchor = Offset(86f, 70f),
        labelSideLeft = false,
        labelY = 62f,
      ),
      // Infraspinatus (triangular rotator cuff filling lower scapular fossa)
      MuscleGeometry(
        regionId = "infraspinatus",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(74f, s), 89f)
              lineTo(mx(60f, s), 103f)
              lineTo(mx(69f, s), 114f)
              lineTo(mx(75f, s), 103f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(72f, 98f) to Offset(63f, 104f))),
        anchor = Offset(69f, 102f),
        labelSideLeft = true,
        labelY = 98f,
      ),
      // Teres Minor (narrow rotator cuff cylinder below infraspinatus)
      MuscleGeometry(
        regionId = "teres_minor",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(59f, s), 105f)
              lineTo(mx(55f, s), 113f)
              lineTo(mx(68f, s), 119f)
              lineTo(mx(70f, s), 114f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(58f, 109f) to Offset(67f, 115f))),
        anchor = Offset(63f, 112f),
        labelSideLeft = true,
        labelY = 114f,
      ),
      // Teres Major (oblique lower scapular muscle directly below teres minor)
      MuscleGeometry(
        regionId = "teres_major",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(55f, s), 114f)
              lineTo(mx(53f, s), 123f)
              lineTo(mx(68f, s), 128f)
              lineTo(mx(69f, s), 120f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(56f, 119f) to Offset(66f, 124f))),
        anchor = Offset(61f, 121f),
        labelSideLeft = true,
        labelY = 128f,
      ),
      // Posterior Deltoid (rear shoulder cap)
      MuscleGeometry(
        regionId = "delt_posterior",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(73f, s), 83f)
              lineTo(mx(58f, s), 80f)
              cubicTo(mx(52f, s), 88f, mx(49f, s), 100f, mx(49f, s), 113f)
              cubicTo(mx(58f, s), 106f, mx(66f, s), 94f, mx(73f, s), 83f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(68f, 86f) to Offset(53f, 104f))),
        anchor = Offset(58f, 94f),
        labelSideLeft = false,
        labelY = 92f,
      ),
      // Lateral Deltoid (outer acromial shoulder silhouette visible from back)
      MuscleGeometry(
        regionId = "delt_lateral",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(57f, s), 80f)
              cubicTo(mx(46f, s), 83f, mx(41f, s), 92f, mx(42f, s), 105f)
              lineTo(mx(48f, s), 114f)
              cubicTo(mx(49f, s), 102f, mx(50f, s), 88f, mx(57f, s), 80f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(48f, 86f) to Offset(45f, 106f))),
        anchor = Offset(45f, 94f),
        labelSideLeft = true,
        labelY = 84f,
      ),
      // Triceps Long Head (INNER / MEDIAL posterior upper arm)
      MuscleGeometry(
        regionId = "triceps_long_head",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(54f, s), 114f)
              cubicTo(mx(52f, s), 128f, mx(50f, s), 140f, mx(48f, s), 150f)
              lineTo(mx(44f, s), 148f)
              cubicTo(mx(45f, s), 134f, mx(46f, s), 122f, mx(49f, s), 114f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(50f, 120f) to Offset(47f, 144f))),
        anchor = Offset(49f, 132f),
        labelSideLeft = false,
        labelY = 132f,
      ),
      // Triceps Lateral Head (OUTER / LATERAL upper horseshoe curve)
      MuscleGeometry(
        regionId = "triceps_lateral_head",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(43f, s), 111f)
              cubicTo(mx(38f, s), 120f, mx(37f, s), 134f, mx(38f, s), 146f)
              lineTo(mx(43f, s), 147f)
              cubicTo(mx(44f, s), 134f, mx(45f, s), 122f, mx(47f, s), 113f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(41f, 118f) to Offset(40f, 142f))),
        anchor = Offset(40f, 128f),
        labelSideLeft = true,
        labelY = 128f,
      ),
      // Triceps Medial Head (LOWER / DEEP distal belly above elbow)
      MuscleGeometry(
        regionId = "triceps_medial_head",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(48f, s), 151f)
              lineTo(mx(39f, s), 148f)
              cubicTo(mx(38f, s), 155f, mx(39f, s), 161f, mx(42f, s), 165f)
              lineTo(mx(47f, s), 162f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(44f, 151f) to Offset(43f, 161f))),
        anchor = Offset(43f, 156f),
        labelSideLeft = true,
        labelY = 158f,
      ),
      // Anconeus (small posterior-lateral elbow triangle)
      MuscleGeometry(
        regionId = "anconeus",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(39f, s), 163f)
              lineTo(mx(35f, s), 170f)
              lineTo(mx(41f, s), 175f)
              lineTo(mx(43f, s), 166f)
              close()
            }
          },
        fiberLines = emptyList(),
        anchor = Offset(39f, 169f),
        labelSideLeft = true,
        labelY = 172f,
      ),
      // Brachioradialis (outer posterior forearm)
      MuscleGeometry(
        regionId = "brachioradialis",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(35f, s), 171f)
              cubicTo(mx(31f, s), 182f, mx(29f, s), 194f, mx(32f, s), 208f)
              lineTo(mx(36f, s), 218f)
              lineTo(mx(39f, s), 200f)
              lineTo(mx(40f, s), 176f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(34f, 180f) to Offset(35f, 206f))),
        anchor = Offset(34f, 192f),
        labelSideLeft = true,
        labelY = 194f,
      ),
      // Gluteus Medius (upper-outer hip shelf)
      MuscleGeometry(
        regionId = "gluteus_medius",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(70f, s), 184f)
              lineTo(mx(90f, s), 186f)
              cubicTo(mx(82f, s), 192f, mx(72f, s), 198f, mx(65f, s), 206f)
              cubicTo(mx(66f, s), 198f, mx(68f, s), 190f, mx(70f, s), 184f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(74f, 190f) to Offset(68f, 198f))),
        anchor = Offset(74f, 193f),
        labelSideLeft = true,
        labelY = 190f,
      ),
      // Gluteus Maximus (main posterior glute mass)
      MuscleGeometry(
        regionId = "gluteus_maximus",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(98f, s), 190f)
              cubicTo(mx(86f, s), 192f, mx(72f, s), 198f, mx(64f, s), 210f)
              cubicTo(mx(62f, s), 222f, mx(65f, s), 234f, mx(74f, s), 237f)
              cubicTo(mx(84f, s), 239f, mx(93f, s), 235f, mx(98f, s), 226f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(92f, 202f) to Offset(68f, 214f),
              Offset(93f, 216f) to Offset(72f, 226f),
            )
          ),
        anchor = Offset(82f, 216f),
        labelSideLeft = false,
        labelY = 216f,
      ),
      // Semimembranosus (innermost / deep medial hamstring)
      MuscleGeometry(
        regionId = "ham_semimembranosus",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(93f, s), 239f)
              lineTo(mx(87f, s), 240f)
              cubicTo(mx(87f, s), 264f, mx(87f, s), 288f, mx(88f, s), 306f)
              lineTo(mx(92f, s), 302f)
              cubicTo(mx(94f, s), 280f, mx(94f, s), 258f, mx(93f, s), 239f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(90f, 250f) to Offset(90f, 294f))),
        anchor = Offset(90f, 274f),
        labelSideLeft = false,
        labelY = 278f,
      ),
      // Biceps Femoris (outer / lateral hamstring)
      MuscleGeometry(
        regionId = "ham_biceps_femoris",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(73f, s), 240f)
              lineTo(mx(64f, s), 240f)
              cubicTo(mx(62f, s), 264f, mx(64f, s), 288f, mx(69f, s), 310f)
              lineTo(mx(75f, s), 304f)
              cubicTo(mx(75f, s), 280f, mx(75f, s), 260f, mx(73f, s), 240f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(69f, 248f) to Offset(71f, 296f))),
        anchor = Offset(69f, 272f),
        labelSideLeft = true,
        labelY = 272f,
      ),
      // Semitendinosus (inner-center / superficial medial hamstring)
      MuscleGeometry(
        regionId = "ham_semitendinosus",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(85f, s), 240f)
              lineTo(mx(75f, s), 240f)
              cubicTo(mx(76f, s), 264f, mx(77f, s), 286f, mx(80f, s), 308f)
              lineTo(mx(86f, s), 306f)
              cubicTo(mx(86f, s), 282f, mx(86f, s), 260f, mx(85f, s), 240f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(80f, 248f) to Offset(82f, 296f))),
        anchor = Offset(81f, 268f),
        labelSideLeft = false,
        labelY = 258f,
      ),
      // Soleus (deep & lower broad calf below gastrocnemius)
      MuscleGeometry(
        regionId = "calf_soleus",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(68f, s), 362f)
              lineTo(mx(76f, s), 372f)
              lineTo(mx(85f, s), 366f)
              cubicTo(mx(85f, s), 380f, mx(83f, s), 392f, mx(81f, s), 400f)
              lineTo(mx(74f, s), 400f)
              cubicTo(mx(71f, s), 388f, mx(69f, s), 374f, mx(68f, s), 362f)
              close()
            }
          },
        fiberLines =
          mirroredLines(
            listOf(
              Offset(72f, 376f) to Offset(75f, 394f),
              Offset(83f, 376f) to Offset(80f, 394f),
            )
          ),
        anchor = Offset(77f, 384f),
        labelSideLeft = true,
        labelY = 390f,
      ),
      // Gastrocnemius — Lateral Head (outer upper calf diamond)
      MuscleGeometry(
        regionId = "calf_gastroc_lateral",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(76f, s), 328f)
              cubicTo(mx(69f, s), 332f, mx(66f, s), 342f, mx(68f, s), 358f)
              lineTo(mx(76f, s), 366f)
              lineTo(mx(77f, s), 342f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(72f, 336f) to Offset(72f, 358f))),
        anchor = Offset(72f, 348f),
        labelSideLeft = true,
        labelY = 348f,
      ),
      // Gastrocnemius — Medial Head (inner upper calf diamond, slightly lower/larger)
      MuscleGeometry(
        regionId = "calf_gastroc_medial",
        viewSide = BodyView.BACK,
        paths =
          mirroredPaths { s ->
            Path().apply {
              moveTo(mx(78f, s), 328f)
              cubicTo(mx(84f, s), 333f, mx(87f, s), 344f, mx(85f, s), 363f)
              lineTo(mx(78f, s), 369f)
              lineTo(mx(77f, s), 342f)
              close()
            }
          },
        fiberLines =
          mirroredLines(listOf(Offset(81f, 336f) to Offset(81f, 360f))),
        anchor = Offset(82f, 350f),
        labelSideLeft = false,
        labelY = 352f,
      ),
    )
  }

  private val hitRegionsFront: List<Pair<String, List<Region>>> by lazy {
    buildHitRegions(anteriorMuscles.reversed())
  }

  private val hitRegionsBack: List<Pair<String, List<Region>>> by lazy {
    buildHitRegions(posteriorMuscles.reversed())
  }

  private fun buildHitRegions(geometries: List<MuscleGeometry>): List<Pair<String, List<Region>>> {
    val clip = Region(0, 0, (VIEWBOX_WIDTH * HIT_SCALE).toInt(), (VIEWBOX_HEIGHT * HIT_SCALE).toInt())
    val matrix = android.graphics.Matrix().apply { setScale(HIT_SCALE, HIT_SCALE) }
    return geometries.map { geom ->
      val regions =
        geom.paths.map { composePath ->
          val androidPath = android.graphics.Path(composePath.asAndroidPath())
          androidPath.transform(matrix)
          val bounds = RectF()
          androidPath.computeBounds(bounds, true)
          Region().apply {
            setPath(androidPath, clip)
            // Slightly pad thin muscles (>= 6px in hit space) so finger taps feel responsive
            if (isEmpty && !bounds.isEmpty) {
              set(
                bounds.left.toInt() - 4,
                bounds.top.toInt() - 4,
                bounds.right.toInt() + 4,
                bounds.bottom.toInt() + 4,
              )
            }
          }
        }
      geom.regionId to regions
    }
  }

  fun hitTest(
    viewSide: BodyView,
    viewBoxPoint: Offset,
    preferredRegionIds: Set<String>,
  ): String? {
    val list = if (viewSide == BodyView.FRONT) hitRegionsFront else hitRegionsBack
    val x = (viewBoxPoint.x * HIT_SCALE).toInt()
    val y = (viewBoxPoint.y * HIT_SCALE).toInt()

    // First check exact hit on active (primary/secondary) muscles
    for ((regionId, regions) in list) {
      if (regionId in preferredRegionIds && regions.any { it.contains(x, y) }) {
        return regionId
      }
    }
    // Fall back to any muscle hit
    for ((regionId, regions) in list) {
      if (regions.any { it.contains(x, y) }) {
        return regionId
      }
    }
    // Small tap tolerance search (±5 viewBox units) on active muscles for thin strips like Teres Minor
    val toleranceOffsets = listOf(-8 to 0, 8 to 0, 0 to -8, 0 to 8)
    for ((dx, dy) in toleranceOffsets) {
      for ((regionId, regions) in list) {
        if (regionId in preferredRegionIds && regions.any { it.contains(x + dx, y + dy) }) {
          return regionId
        }
      }
    }
    return null
  }
}
