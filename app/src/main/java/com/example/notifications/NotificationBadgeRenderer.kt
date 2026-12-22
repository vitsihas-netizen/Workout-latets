package com.example.notifications

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.domain.model.MuscleGroup
import com.example.domain.model.NotificationThemeStyle
import com.example.domain.model.SetType

internal data class NotificationPalette(
  val cardBg: Int,
  val editorBg: Int,
  val stepperBg: Int,
  val stepperBtnBg: Int,
  val primaryText: Int,
  val secondaryText: Int,
  val accentColor: Int,
  val ctaBg: Int,
  val ctaText: Int,
  val restBannerBg: Int,
  val restBannerText: Int,
  val warmupPillBg: Int,
  val warmupPillText: Int,
  val rirPillBg: Int,
  val rirPillText: Int,
  val useColorized: Boolean,
  val systemColor: Int,
)

internal object NotificationThemeResolver {

  fun muscleAccentInt(muscleGroup: MuscleGroup?): Int =
    when (muscleGroup) {
      MuscleGroup.SHOULDERS -> Color.parseColor("#2563EB")
      MuscleGroup.ARMS -> Color.parseColor("#6366F1")
      MuscleGroup.BACK -> Color.parseColor("#0D9488")
      MuscleGroup.CHEST -> Color.parseColor("#E11D48")
      MuscleGroup.ABS -> Color.parseColor("#D97706")
      MuscleGroup.LEGS -> Color.parseColor("#059669")
      null -> Color.parseColor("#2563EB")
    }

  fun setTypeBadgeColor(setType: SetType, accentFallback: Int): Int =
    when (setType) {
      SetType.WARMUP -> Color.parseColor("#D97706")
      SetType.WORKING -> accentFallback
      SetType.DROP -> Color.parseColor("#6366F1")
      SetType.FAILURE -> Color.parseColor("#E11D48")
    }

  fun resolve(
    theme: NotificationThemeStyle,
    muscleGroup: MuscleGroup?,
    isResting: Boolean,
  ): NotificationPalette {
    val muscleAccent = muscleAccentInt(muscleGroup)
    return when (theme) {
      NotificationThemeStyle.COBALT_STUDIO -> {
        val accent = Color.parseColor("#2563EB")
        NotificationPalette(
          cardBg = Color.parseColor("#EFF6FF"),
          editorBg = Color.parseColor("#FFFFFF"),
          stepperBg = Color.parseColor("#F1F5F9"),
          stepperBtnBg = Color.parseColor("#E2E8F0"),
          primaryText = Color.parseColor("#0F172A"),
          secondaryText = Color.parseColor("#475569"),
          accentColor = accent,
          ctaBg = Color.parseColor("#059669"),
          ctaText = Color.WHITE,
          restBannerBg = Color.parseColor("#DBEAFE"),
          restBannerText = Color.parseColor("#1E3A8A"),
          warmupPillBg = Color.parseColor("#FEF3C7"),
          warmupPillText = Color.parseColor("#B45309"),
          rirPillBg = Color.parseColor("#E2E8F0"),
          rirPillText = Color.parseColor("#0F172A"),
          useColorized = true,
          systemColor = Color.parseColor("#EFF6FF"),
        )
      }
      NotificationThemeStyle.CRIMSON_IRON -> {
        val accent = Color.parseColor("#E11D48")
        NotificationPalette(
          cardBg = Color.parseColor("#18181B"),
          editorBg = Color.parseColor("#27272A"),
          stepperBg = Color.parseColor("#18181B"),
          stepperBtnBg = Color.parseColor("#3F3F46"),
          primaryText = Color.parseColor("#FAFAFA"),
          secondaryText = Color.parseColor("#A1A1AA"),
          accentColor = accent,
          ctaBg = if (isResting) Color.parseColor("#E11D48") else Color.parseColor("#10B981"),
          ctaText = Color.WHITE,
          restBannerBg = Color.parseColor("#4C0519"),
          restBannerText = Color.parseColor("#FDA4AF"),
          warmupPillBg = Color.parseColor("#451A03"),
          warmupPillText = Color.parseColor("#FBBF24"),
          rirPillBg = Color.parseColor("#3F3F46"),
          rirPillText = Color.parseColor("#F4F4F5"),
          useColorized = true,
          systemColor = Color.parseColor("#18181B"),
        )
      }
      NotificationThemeStyle.EMERALD_PULSE -> {
        val accent = Color.parseColor("#10B981")
        NotificationPalette(
          cardBg = Color.parseColor("#052E16"),
          editorBg = Color.parseColor("#064E3B"),
          stepperBg = Color.parseColor("#052E16"),
          stepperBtnBg = Color.parseColor("#047857"),
          primaryText = Color.parseColor("#ECFDF5"),
          secondaryText = Color.parseColor("#A7F3D0"),
          accentColor = accent,
          ctaBg = Color.parseColor("#10B981"),
          ctaText = Color.parseColor("#022C22"),
          restBannerBg = Color.parseColor("#0F766E"),
          restBannerText = Color.parseColor("#CCFBF1"),
          warmupPillBg = Color.parseColor("#451A03"),
          warmupPillText = Color.parseColor("#FCD34D"),
          rirPillBg = Color.parseColor("#065F46"),
          rirPillText = Color.parseColor("#ECFDF5"),
          useColorized = true,
          systemColor = Color.parseColor("#052E16"),
        )
      }
      NotificationThemeStyle.AUTO_MUSCLE -> {
        val tintedBg = blendColors(Color.parseColor("#0F172A"), muscleAccent, 0.16f)
        val tintedEditor = blendColors(Color.parseColor("#1E293B"), muscleAccent, 0.14f)
        NotificationPalette(
          cardBg = tintedBg,
          editorBg = tintedEditor,
          stepperBg = tintedBg,
          stepperBtnBg = Color.parseColor("#3B4963"),
          primaryText = Color.parseColor("#F8FAFC"),
          secondaryText = Color.parseColor("#CBD5E1"),
          accentColor = muscleAccent,
          ctaBg = Color.parseColor("#10B981"),
          ctaText = Color.WHITE,
          restBannerBg = blendColors(Color.parseColor("#0F172A"), muscleAccent, 0.35f),
          restBannerText = Color.parseColor("#FFFFFF"),
          warmupPillBg = Color.parseColor("#451A03"),
          warmupPillText = Color.parseColor("#FBBF24"),
          rirPillBg = Color.parseColor("#3B4963"),
          rirPillText = Color.parseColor("#FFFFFF"),
          useColorized = true,
          systemColor = tintedBg,
        )
      }
      NotificationThemeStyle.OBSIDIAN_PRO -> {
        val accent = Color.parseColor("#3B82F6")
        NotificationPalette(
          cardBg = Color.parseColor("#0F172A"),
          editorBg = Color.parseColor("#1E293B"),
          stepperBg = Color.parseColor("#0F172A"),
          stepperBtnBg = Color.parseColor("#3B4963"),
          primaryText = Color.parseColor("#F8FAFC"),
          secondaryText = Color.parseColor("#CBD5E1"),
          accentColor = accent,
          ctaBg = Color.parseColor("#10B981"),
          ctaText = Color.WHITE,
          restBannerBg = Color.parseColor("#1E3A8A"),
          restBannerText = Color.parseColor("#DBEAFE"),
          warmupPillBg = Color.parseColor("#451A03"),
          warmupPillText = Color.parseColor("#FBBF24"),
          rirPillBg = Color.parseColor("#3B4963"),
          rirPillText = Color.parseColor("#FFFFFF"),
          useColorized = true,
          systemColor = Color.parseColor("#0F172A"),
        )
      }
    }
  }

  private fun blendColors(base: Int, overlay: Int, ratio: Float): Int {
    val inv = 1f - ratio
    val r = (Color.red(base) * inv + Color.red(overlay) * ratio).toInt().coerceIn(0, 255)
    val g = (Color.green(base) * inv + Color.green(overlay) * ratio).toInt().coerceIn(0, 255)
    val b = (Color.blue(base) * inv + Color.blue(overlay) * ratio).toInt().coerceIn(0, 255)
    return Color.rgb(r, g, b)
  }
}

internal object NotificationBadgeRenderer {

  private data class BadgeKey(
    val muscleGroup: MuscleGroup?,
    val accentColor: Int,
    val surfaceColor: Int,
    val progressPct: Int,
    val sizePx: Int,
  )

  private val badgeCache =
    object : LinkedHashMap<BadgeKey, Bitmap>(8, 0.75f, true) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<BadgeKey, Bitmap>?): Boolean =
        size > 6
    }

  fun createMuscleProgressBadge(
    muscleGroup: MuscleGroup?,
    accentColor: Int,
    surfaceColor: Int,
    progressPct: Int,
    sizePx: Int = 96,
  ): Bitmap {
    val safeSize = sizePx.coerceIn(32, 256)
    val clampedPct = progressPct.coerceIn(0, 100)
    val key = BadgeKey(muscleGroup, accentColor, surfaceColor, clampedPct, safeSize)
    synchronized(badgeCache) {
      badgeCache[key]?.let { cached ->
        if (!cached.isRecycled) return cached
      }
    }

    val bmp = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = safeSize / 2f
    val cy = safeSize / 2f
    val radius = safeSize * 0.46f

    // Background badge
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = surfaceColor
      }
    canvas.drawCircle(cx, cy, radius, bgPaint)

    // Subtle track ring
    val strokeW = sizePx * 0.08f
    val ringRect = RectF(cx - radius + strokeW / 2f, cy - radius + strokeW / 2f, cx + radius - strokeW / 2f, cy + radius - strokeW / 2f)
    val trackPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeW
        color = Color.argb(60, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
      }
    canvas.drawOval(ringRect, trackPaint)

    // Active progress arc
    val sweep = (progressPct.coerceIn(0, 100) / 100f) * 360f
    if (sweep > 0f) {
      val arcPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = strokeW
          strokeCap = Paint.Cap.ROUND
          color = accentColor
        }
      canvas.drawArc(ringRect, -90f, sweep, false, arcPaint)
    }

    // Anatomical muscle silhouette inside center
    val glyphSize = sizePx * 0.50f
    val left = cx - glyphSize / 2f
    val top = cy - glyphSize / 2f
    val muted = Color.argb(95, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
    val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = muted }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = accentColor }

    fun px(fx: Float) = left + glyphSize * fx
    fun py(fy: Float) = top + glyphSize * fy

    when (muscleGroup) {
      MuscleGroup.CHEST -> {
        val base =
          Path().apply {
            moveTo(px(0.14f), py(0.22f))
            lineTo(px(0.86f), py(0.22f))
            lineTo(px(0.74f), py(0.88f))
            lineTo(px(0.26f), py(0.88f))
            close()
          }
        canvas.drawPath(base, mutedPaint)
        val leftPec =
          Path().apply {
            moveTo(px(0.14f), py(0.26f))
            lineTo(px(0.47f), py(0.26f))
            lineTo(px(0.47f), py(0.56f))
            cubicTo(px(0.24f), py(0.60f), px(0.12f), py(0.46f), px(0.14f), py(0.26f))
            close()
          }
        val rightPec =
          Path().apply {
            moveTo(px(0.86f), py(0.26f))
            lineTo(px(0.53f), py(0.26f))
            lineTo(px(0.53f), py(0.56f))
            cubicTo(px(0.76f), py(0.60f), px(0.88f), py(0.46f), px(0.86f), py(0.26f))
            close()
          }
        canvas.drawPath(leftPec, fillPaint)
        canvas.drawPath(rightPec, fillPaint)
      }
      MuscleGroup.BACK -> {
        val leftLat =
          Path().apply {
            moveTo(px(0.46f), py(0.28f))
            cubicTo(px(0.06f), py(0.30f), px(0.08f), py(0.54f), px(0.32f), py(0.80f))
            lineTo(px(0.46f), py(0.80f))
            close()
          }
        val rightLat =
          Path().apply {
            moveTo(px(0.54f), py(0.28f))
            cubicTo(px(0.94f), py(0.30f), px(0.92f), py(0.54f), px(0.68f), py(0.80f))
            lineTo(px(0.54f), py(0.80f))
            close()
          }
        val traps =
          Path().apply {
            moveTo(px(0.50f), py(0.12f))
            lineTo(px(0.78f), py(0.26f))
            lineTo(px(0.50f), py(0.42f))
            lineTo(px(0.22f), py(0.26f))
            close()
          }
        canvas.drawPath(leftLat, fillPaint)
        canvas.drawPath(rightLat, fillPaint)
        canvas.drawPath(traps, mutedPaint)
      }
      MuscleGroup.SHOULDERS -> {
        val torso =
          Path().apply {
            moveTo(px(0.22f), py(0.30f))
            lineTo(px(0.78f), py(0.30f))
            lineTo(px(0.70f), py(0.86f))
            lineTo(px(0.30f), py(0.86f))
            close()
          }
        canvas.drawPath(torso, mutedPaint)
        canvas.drawCircle(px(0.50f), py(0.15f), glyphSize * 0.12f, mutedPaint)
        val leftDelt =
          Path().apply {
            moveTo(px(0.28f), py(0.24f))
            cubicTo(px(0.05f), py(0.25f), px(0.02f), py(0.45f), px(0.14f), py(0.56f))
            cubicTo(px(0.24f), py(0.50f), px(0.28f), py(0.36f), px(0.28f), py(0.24f))
            close()
          }
        val rightDelt =
          Path().apply {
            moveTo(px(0.72f), py(0.24f))
            cubicTo(px(0.95f), py(0.25f), px(0.98f), py(0.45f), px(0.86f), py(0.56f))
            cubicTo(px(0.76f), py(0.50f), px(0.72f), py(0.36f), px(0.72f), py(0.24f))
            close()
          }
        canvas.drawPath(leftDelt, fillPaint)
        canvas.drawPath(rightDelt, fillPaint)
      }
      MuscleGroup.ARMS -> {
        val forearm =
          Path().apply {
            moveTo(px(0.62f), py(0.68f))
            lineTo(px(0.74f), py(0.24f))
            lineTo(px(0.88f), py(0.28f))
            lineTo(px(0.78f), py(0.78f))
            close()
          }
        canvas.drawPath(forearm, mutedPaint)
        val bicep =
          Path().apply {
            moveTo(px(0.12f), py(0.56f))
            cubicTo(px(0.14f), py(0.26f), px(0.46f), py(0.24f), px(0.58f), py(0.46f))
            lineTo(px(0.66f), py(0.74f))
            cubicTo(px(0.42f), py(0.82f), px(0.14f), py(0.76f), px(0.12f), py(0.56f))
            close()
          }
        canvas.drawPath(bicep, fillPaint)
        canvas.drawCircle(px(0.78f), py(0.20f), glyphSize * 0.11f, fillPaint)
      }
      MuscleGroup.ABS -> {
        for (row in 0..2) {
          val rTop = py(0.16f + row * 0.24f)
          val rBot = rTop + glyphSize * 0.18f
          canvas.drawRoundRect(px(0.27f), rTop, px(0.46f), rBot, 4f, 4f, fillPaint)
          canvas.drawRoundRect(px(0.54f), rTop, px(0.73f), rBot, 4f, 4f, fillPaint)
        }
      }
      MuscleGroup.LEGS -> {
        val leftLeg =
          Path().apply {
            moveTo(px(0.18f), py(0.12f))
            lineTo(px(0.44f), py(0.14f))
            cubicTo(px(0.46f), py(0.42f), px(0.42f), py(0.62f), px(0.38f), py(0.88f))
            lineTo(px(0.22f), py(0.88f))
            cubicTo(px(0.14f), py(0.56f), px(0.12f), py(0.34f), px(0.18f), py(0.12f))
            close()
          }
        val rightLeg =
          Path().apply {
            moveTo(px(0.82f), py(0.12f))
            lineTo(px(0.56f), py(0.14f))
            cubicTo(px(0.54f), py(0.42f), px(0.58f), py(0.62f), px(0.62f), py(0.88f))
            lineTo(px(0.78f), py(0.88f))
            cubicTo(px(0.86f), py(0.56f), px(0.88f), py(0.34f), px(0.82f), py(0.12f))
            close()
          }
        canvas.drawPath(leftLeg, fillPaint)
        canvas.drawPath(rightLeg, fillPaint)
      }
      null -> {
        // Dumbbell fallback
        canvas.drawRoundRect(px(0.22f), py(0.44f), px(0.78f), py(0.56f), 4f, 4f, mutedPaint)
        canvas.drawRoundRect(px(0.14f), py(0.24f), px(0.30f), py(0.76f), 5f, 5f, fillPaint)
        canvas.drawRoundRect(px(0.70f), py(0.24f), px(0.86f), py(0.76f), 5f, 5f, fillPaint)
      }
    }

    synchronized(badgeCache) {
      badgeCache[key] = bmp
    }
    return bmp
  }
}
