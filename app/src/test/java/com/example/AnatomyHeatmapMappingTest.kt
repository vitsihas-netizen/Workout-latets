package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.seed.AnatomyCatalogSeed
import com.example.ui.components.AnatomyBodyPaths
import com.example.ui.components.AnatomyDiagramCanvas
import com.example.ui.components.AnatomyMuscleCatalog
import com.example.ui.components.MuscleRole
import com.example.ui.theme.AnatomyFlowTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AnatomyHeatmapMappingTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `every muscle label in all 40 seeded exercises maps to valid body geometry`() {
    val geometryIds =
      (AnatomyBodyPaths.anteriorMuscles.map { it.regionId } +
          AnatomyBodyPaths.posteriorMuscles.map { it.regionId })
        .toSet()

    for (exercise in AnatomyCatalogSeed.exercises) {
      val allLabels = exercise.primaryMuscles + exercise.secondaryMuscles
      assertTrue("Exercise ${exercise.id} has no primary muscles", exercise.primaryMuscles.isNotEmpty())
      for (label in allLabels) {
        val mapped = AnatomyMuscleCatalog.mapLabelToRegionIds(label)
        assertTrue(
          "Label '$label' on ${exercise.id} (${exercise.name}) mapped to empty region set",
          mapped.isNotEmpty(),
        )
        for (regionId in mapped) {
          assertTrue(
            "Region '$regionId' from '$label' has no spec in AnatomyMuscleCatalog",
            AnatomyMuscleCatalog.spec(regionId) != null,
          )
          assertTrue(
            "Region '$regionId' from '$label' has no path in AnatomyBodyPaths",
            regionId in geometryIds,
          )
        }
      }
    }
  }

  @Test
  fun `shoulder press isolates clavicular pec, anterior-lateral delts, and long-medial triceps heads`() {
    val sp = AnatomyCatalogSeed.byId("sh_shoulder_press")!!
    val roles = AnatomyMuscleCatalog.resolveRoleMap(sp.primaryMuscles, sp.secondaryMuscles)

    assertEquals(MuscleRole.PRIMARY, roles["delt_anterior"])
    assertEquals(MuscleRole.PRIMARY, roles["delt_lateral"])
    assertEquals(MuscleRole.INACTIVE, roles["delt_posterior"])

    // Clavicular (upper) pec ONLY — sternal (mid/lower) stays inactive
    assertEquals(MuscleRole.SECONDARY, roles["chest_clavicular"])
    assertEquals(MuscleRole.INACTIVE, roles["chest_sternal"])

    // Long + Medial triceps heads ONLY — Lateral head stays inactive
    assertEquals(MuscleRole.SECONDARY, roles["triceps_long_head"])
    assertEquals(MuscleRole.SECONDARY, roles["triceps_medial_head"])
    assertEquals(MuscleRole.INACTIVE, roles["triceps_lateral_head"])
  }

  @Test
  fun `anatomy diagram canvas toggles front and back views and displays selected head inspector`() {
    val sp = AnatomyCatalogSeed.byId("sh_shoulder_press")!!
    var selectedRegion: String? = "triceps_medial_head"

    composeTestRule.setContent {
      AnatomyFlowTheme {
        AnatomyDiagramCanvas(
          primaryMuscles = sp.primaryMuscles,
          secondaryMuscles = sp.secondaryMuscles,
          selectedRegionId = selectedRegion,
          onSelectRegion = { selectedRegion = it },
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("anatomy_heatmap_card").assertExists()
    composeTestRule.onNodeWithTag("selected_muscle_inspector").assertExists()
    composeTestRule.onNodeWithText("Triceps Brachii — Medial Head").assertExists()

    composeTestRule.onNodeWithTag("anatomy_view_back").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("POSTERIOR • BACK (LABELED)").assertExists()

    composeTestRule.onNodeWithTag("anatomy_view_front").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("ANTERIOR • FRONT (LABELED)").assertExists()
  }
}
