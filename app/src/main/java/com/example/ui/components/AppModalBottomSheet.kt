package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.theme.AppTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SuperFastEnterEasing = CubicBezierEasing(0.0f, 0.0f, 0.1f, 1.0f)
private val SuperFastExitEasing = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)

@Immutable
internal data class ModalSheetEntry(
  val key: Any,
  val content: @Composable () -> Unit,
)

internal class ModalSheetHostState {
  val entries = mutableStateListOf<ModalSheetEntry>()

  fun upsert(key: Any, content: @Composable () -> Unit) {
    val idx = entries.indexOfFirst { it.key == key }
    if (idx >= 0) {
      entries[idx] = ModalSheetEntry(key, content)
    } else {
      entries.add(ModalSheetEntry(key, content))
    }
  }

  fun remove(key: Any) {
    entries.removeAll { it.key == key }
  }
}

internal val LocalModalSheetHost = compositionLocalOf<ModalSheetHostState?> { null }

/**
 * Provides an in-window overlay host so modal bottom sheets render directly inside the Activity
 * window with zero Android Dialog WindowManager lag or OS fade transitions.
 */
@Composable
fun ProvideAppModalSheetHost(content: @Composable () -> Unit) {
  val hostState = remember { ModalSheetHostState() }
  CompositionLocalProvider(LocalModalSheetHost provides hostState) {
    Box(modifier = Modifier.fillMaxSize()) {
      content()
      hostState.entries.forEach { entry ->
        key(entry.key) {
          entry.content()
        }
      }
    }
  }
}

/**
 * Super-fast in-window Modal Bottom Sheet (`60ms` exponential-snap enter / `45ms` exit) with zero
 * Android Dialog OS transition lag, preserving scrim tap, back press, drag-handle swipe dismissal,
 * and edge-to-edge status-bar clearance. Falls back cleanly to a zero-window-animation `Dialog`
 * when rendered outside `ProvideAppModalSheetHost` (e.g., standalone Compose tests).
 */
@Composable
fun AppModalBottomSheet(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  fillMaxHeight: Boolean = false,
  containerColor: Color = AppTheme.colors.groupedBackground,
  content: @Composable ColumnScope.() -> Unit,
) {
  val hostState = LocalModalSheetHost.current
  val sheetKey = remember { Any() }

  val latestOnDismiss by rememberUpdatedState(onDismissRequest)
  val latestModifier by rememberUpdatedState(modifier)
  val latestFillMaxHeight by rememberUpdatedState(fillMaxHeight)
  val latestContainerColor by rememberUpdatedState(containerColor)
  val latestContent by rememberUpdatedState(content)

  if (hostState != null) {
    DisposableEffect(hostState, sheetKey) {
      hostState.upsert(sheetKey) {
        AppModalSheetOverlayFrame(
          onDismissRequest = { latestOnDismiss() },
          modifier = latestModifier,
          fillMaxHeight = latestFillMaxHeight,
          containerColor = latestContainerColor,
          content = { latestContent(this) },
        )
      }
      onDispose { hostState.remove(sheetKey) }
    }
  } else {
    var triggerDismiss by remember { mutableStateOf<(() -> Unit)?>(null) }
    Dialog(
      onDismissRequest = { triggerDismiss?.invoke() ?: latestOnDismiss() },
      properties =
        DialogProperties(
          usePlatformDefaultWidth = false,
          decorFitsSystemWindows = false,
          dismissOnBackPress = true,
          dismissOnClickOutside = true,
        ),
    ) {
      val view = LocalView.current
      SideEffect {
        (view.parent as? DialogWindowProvider)?.window?.let { win ->
          win.setWindowAnimations(0)
          win.setDimAmount(0f)
        }
      }
      AppModalSheetOverlayFrame(
        onDismissRequest = { latestOnDismiss() },
        modifier = latestModifier,
        fillMaxHeight = latestFillMaxHeight,
        containerColor = latestContainerColor,
        onBindDismiss = { triggerDismiss = it },
        content = { latestContent(this) },
      )
    }
  }
}

@Composable
private fun AppModalSheetOverlayFrame(
  onDismissRequest: () -> Unit,
  modifier: Modifier,
  fillMaxHeight: Boolean,
  containerColor: Color,
  onBindDismiss: ((() -> Unit) -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val visibleState =
    remember {
      MutableTransitionState(false).apply {
        targetState = true
      }
    }
  var isDismissing by remember { mutableStateOf(false) }
  var rawDragOffsetPx by remember { mutableFloatStateOf(0f) }
  val coroutineScope = rememberCoroutineScope()

  val requestDismiss: () -> Unit = {
    if (!isDismissing) {
      isDismissing = true
      visibleState.targetState = false
      coroutineScope.launch {
        delay(50L)
        onDismissRequest()
      }
    }
  }

  SideEffect {
    onBindDismiss?.invoke(requestDismiss)
  }

  val dismissThresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
  val animatedDragOffsetPx by
    animateFloatAsState(
      targetValue = rawDragOffsetPx,
      animationSpec = tween(durationMillis = 55, easing = SuperFastEnterEasing),
      label = "sheetDragSnapBack",
    )

  BackHandler(enabled = !isDismissing) { requestDismiss() }

  Box(modifier = Modifier.fillMaxSize()) {
    // Super-fast scrim backdrop covering status & nav bar regions
    AnimatedVisibility(
      visibleState = visibleState,
      enter = fadeIn(animationSpec = tween(durationMillis = 45)),
      exit = fadeOut(animationSpec = tween(durationMillis = 45)),
      modifier = Modifier.fillMaxSize(),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.32f))
            .testTag("modal_sheet_scrim")
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClickLabel = "Dismiss sheet",
              onClick = requestDismiss,
            ),
      )
    }

    // Sheet container aligned cleanly below status bar
    Box(
      modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding(),
      contentAlignment = Alignment.BottomCenter,
    ) {
      val initialPopOffsetPx = with(LocalDensity.current) { 28.dp.roundToPx() }
      AnimatedVisibility(
        visibleState = visibleState,
        enter =
          slideInVertically(
            animationSpec = tween(durationMillis = 60, easing = SuperFastEnterEasing),
          ) { initialPopOffsetPx } + fadeIn(animationSpec = tween(durationMillis = 45)),
        exit =
          slideOutVertically(
            animationSpec = tween(durationMillis = 45, easing = SuperFastExitEasing),
          ) { initialPopOffsetPx } + fadeOut(animationSpec = tween(durationMillis = 45)),
      ) {
        val sheetModifier =
          modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier)
            .offset { IntOffset(x = 0, y = animatedDragOffsetPx.roundToInt()) }
            .pointerInput(Unit) {
              detectTapGestures { /* absorb background sheet taps without merging child semantics */ }
            }

        Surface(
          modifier = sheetModifier,
          shape = AppTheme.shapes.sheetTop,
          color = containerColor,
          shadowElevation = 10.dp,
        ) {
          Column(
            modifier =
              Modifier.fillMaxWidth().then(if (fillMaxHeight) Modifier.fillMaxHeight() else Modifier),
          ) {
            val dragState =
              rememberDraggableState { delta ->
                rawDragOffsetPx = (rawDragOffsetPx + delta).coerceAtLeast(0f)
              }
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .testTag("modal_sheet_drag_handle")
                  .draggable(
                    state = dragState,
                    orientation = Orientation.Vertical,
                    onDragStopped = { velocity ->
                      if (rawDragOffsetPx > dismissThresholdPx || velocity > 900f) {
                        requestDismiss()
                      } else {
                        rawDragOffsetPx = 0f
                      }
                    },
                  )
                  .padding(top = 12.dp, bottom = 10.dp)
                  .semantics { contentDescription = "Drag handle" },
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.width(34.dp)
                    .height(4.dp)
                    .background(AppTheme.colors.labelTertiary.copy(alpha = 0.45f), CircleShape),
              )
            }

            content()
          }
        }
      }
    }
  }
}
