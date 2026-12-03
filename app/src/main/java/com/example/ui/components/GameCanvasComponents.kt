package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AssetManager
import com.example.game.BusView
import com.example.game.COLOR_SHUFFLE_FLASH_DURATION
import com.example.game.ConveyorPassenger
import com.example.game.ConveyorSegment
import com.example.game.DEPART_CLOSE_FRACTION
import com.example.game.Direction
import com.example.game.EXIT_SLOT_CARD_CENTER_Y_NORM_WINTER
import com.example.game.EXIT_SLOT_CARD_TILT_DEG_WINTER
import com.example.game.EXIT_SLOT_CENTERS_X_NORM_WINTER
import com.example.game.FloatingText
import com.example.game.GameUiState
import com.example.game.IsoProjection
import com.example.game.JumpingPassenger
import com.example.game.LaneGeometry
import android.graphics.Bitmap
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.ui.graphics.asImageBitmap
import com.example.game.LaneSample
import com.example.game.Particle
import com.example.game.SlotKind
import com.example.game.TrackLoopShape
import com.example.game.TunnelSide
import com.example.game.TunnelState
import com.example.game.VehicleColor
import com.example.game.VehicleEntity
import com.example.game.VehicleStage
import com.example.game.VipHeliPhase
import com.example.game.VipHelicopterState
import com.example.game.WaitingSlotState
import com.example.game.buildBusExitPath
import com.example.game.exitEase
import com.example.game.rememberAssetManager
import com.example.ui.theme.AlertRed
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.OutlineInk
import com.example.ui.theme.PlayGreen
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private const val OVAL_CENTER_X_NORM = 0.500f
private const val OVAL_CENTER_Y_NORM = 0.220f
private val SLOT_CENTERS_X_NORM = floatArrayOf(
  0.1280f, // Slot 0 (VIP)
  0.2370f, // Slot 1
  0.3360f, // Slot 2
  0.4350f, // Slot 3
  0.5340f, // Slot 4
  0.6340f, // Slot 5 (+ locked)
  0.7360f, // Slot 6 (+ locked)
  0.8400f, // Slot 7 (+ locked)
)
private const val SLOT_CENTER_Y_NORM = 0.3545f
private const val SLOT_CARD_CENTER_Y_NORM = 0.3633f
private const val SLOT_CARD_TILT_DEG = -16.7f
private const val SLOT_TILT_DEG = -14.5f

private fun slotCenterXNorm(index: Int, useWinterSlotLayout: Boolean = false): Float {
  val centers = if (useWinterSlotLayout) EXIT_SLOT_CENTERS_X_NORM_WINTER else SLOT_CENTERS_X_NORM
  return if (index in centers.indices) centers[index]
  else 0.1313f + index * 0.104f
}

private fun slotCardCenterYNorm(useWinterSlotLayout: Boolean = false): Float =
  if (useWinterSlotLayout) EXIT_SLOT_CARD_CENTER_Y_NORM_WINTER else SLOT_CARD_CENTER_Y_NORM

private fun slotCenterYNorm(useWinterSlotLayout: Boolean = false): Float =
  if (useWinterSlotLayout) (EXIT_SLOT_CARD_CENTER_Y_NORM_WINTER - 0.0088f) else SLOT_CENTER_Y_NORM

private fun slotCardTiltDeg(useWinterSlotLayout: Boolean = false): Float =
  if (useWinterSlotLayout) EXIT_SLOT_CARD_TILT_DEG_WINTER else SLOT_CARD_TILT_DEG

private data class ParkedSlotBusLayout(
  val centerX: Float,
  val centerY: Float,
  val drawW: Float,
  val drawH: Float,
  val tiltDeg: Float,
)

private fun computeParkedSlotBusLayout(
  canvasW: Float,
  canvasH: Float,
  densityPxPerDp: Float,
  slotIndex: Int,
  capacity: Int,
  arriveScale: Float = 1f,
  useWinterSlotLayout: Boolean = false,
): ParkedSlotBusLayout {
  val cardW = canvasW * 0.0760f
  val cardH = canvasH * 0.0725f
  val borderInset = maxOf(cardW * 0.056f, 1.8f * densityPxPerDp)
  val innerW = (cardW - borderInset * 2f).coerceAtLeast(1f)
  val innerH = (cardH - borderInset * 2f).coerceAtLeast(1f)

  val targetHeightFrac =
    when {
      capacity <= 16 -> 0.68f // Small (16): distinct, compact short bus in slot (matching slot 4)
      capacity <= 24 -> 0.84f // Medium (24): clearly distinct medium size between 16 and 40
      else -> 0.98f // Big (40): full slot height
    }
  val drawW = (innerW * 0.92f * arriveScale).coerceAtLeast(1f)
  val drawH = (innerH * targetHeightFrac * arriveScale).coerceAtLeast(1f)

  val topMargin =
    when {
      capacity <= 16 -> innerH * 0.022f
      capacity <= 24 -> innerH * 0.014f
      else -> innerH * 0.006f
    }
  val targetLocalY = -innerH * 0.5f + topMargin + drawH * 0.5f
  val tiltDeg = slotCardTiltDeg(useWinterSlotLayout)
  val tiltRad = (tiltDeg * PI / 180.0).toFloat()
  val slotCx = slotCenterXNorm(slotIndex, useWinterSlotLayout) * canvasW
  val slotCardCy = slotCardCenterYNorm(useWinterSlotLayout) * canvasH

  return ParkedSlotBusLayout(
    centerX = slotCx - targetLocalY * sin(tiltRad),
    centerY = slotCardCy + targetLocalY * cos(tiltRad),
    drawW = drawW,
    drawH = drawH,
    tiltDeg = tiltDeg,
  )
}

private data class LotMetrics(
  val cellPx: Float,
  val stride: Float,
  val gapPx: Float,
  val cellBoxPx: Float,
  val centerX: Float,
  val centerY: Float,
  val gridCols: Int,
  val gridRows: Int,
  val isOrthographic: Boolean = false,
) {
  fun isoToScreenX(gx: Float, gy: Float): Float {
    val du = gx - gridCols * 0.5f
    val dv = gy - gridRows * 0.5f
    return if (isOrthographic) {
      centerX + du * cellPx
    } else {
      centerX + (du * IsoProjection.UX + dv * IsoProjection.VX) * cellPx
    }
  }

  fun isoToScreenY(gx: Float, gy: Float): Float {
    val du = gx - gridCols * 0.5f
    val dv = gy - gridRows * 0.5f
    return if (isOrthographic) {
      centerY + dv * cellPx
    } else {
      centerY + (du * IsoProjection.UY + dv * IsoProjection.VY) * cellPx
    }
  }

  fun isoToScreen(gx: Float, gy: Float): Offset =
    Offset(isoToScreenX(gx, gy), isoToScreenY(gx, gy))

  fun screenToIso(sx: Float, sy: Float): Pair<Float, Float> {
    val rx = (sx - centerX) / cellPx.coerceAtLeast(1f)
    val ry = (sy - centerY) / cellPx.coerceAtLeast(1f)
    if (isOrthographic) {
      return (rx + gridCols * 0.5f) to (ry + gridRows * 0.5f)
    }
    val det = (IsoProjection.UX * IsoProjection.VY - IsoProjection.UY * IsoProjection.VX).takeIf { abs(it) > 1e-4f } ?: 1f
    val du = (rx * IsoProjection.VY - ry * IsoProjection.VX) / det
    val dv = (IsoProjection.UX * ry - IsoProjection.UY * rx) / det
    return (du + gridCols * 0.5f) to (dv + gridRows * 0.5f)
  }
}

private fun isoScreenDirection(dir: Direction): Pair<Float, Float> =
  when (dir) {
    Direction.RIGHT, Direction.UP_RIGHT -> IsoProjection.UX to IsoProjection.UY
    Direction.DOWN, Direction.DOWN_RIGHT -> IsoProjection.VX to IsoProjection.VY
    Direction.LEFT, Direction.DOWN_LEFT -> -IsoProjection.UX to -IsoProjection.UY
    Direction.UP, Direction.UP_LEFT -> -IsoProjection.VX to -IsoProjection.VY
  }

private fun isoViewForDirection(dir: Direction): BusView =
  when (dir) {
    Direction.RIGHT, Direction.UP_RIGHT -> BusView.ISO_1
    Direction.DOWN, Direction.DOWN_RIGHT -> BusView.ISO_2
    Direction.LEFT, Direction.DOWN_LEFT -> BusView.ISO_3
    Direction.UP, Direction.UP_LEFT -> BusView.ISO_4
  }

private fun computeLotMetrics(
  widthPx: Float,
  heightPx: Float,
  gridCols: Int,
  gridRows: Int,
  density: Float = 3f,
  isOrthographic: Boolean = false,
  useWinterSlotLayout: Boolean = false,
  isExpandedWinterLot: Boolean = false,
): LotMetrics {
  if (isOrthographic) {
    val spanX = gridCols.toFloat().coerceAtLeast(4f)
    val spanY = gridRows.toFloat().coerceAtLeast(4f)
    val fillW =
      when {
        gridCols == 14 && gridRows == 16 -> 0.91f
        gridCols == 14 && gridRows == 11 && isExpandedWinterLot -> 0.87f
        gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.77f
        gridCols == 13 && gridRows == 14 -> 0.91f
        gridCols == 12 && gridRows == 14 -> 0.88f
        gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.855f
        gridCols == 12 && gridRows == 13 -> 0.86f
        else -> 0.80f
      }
    val fillH =
      when {
        gridCols == 14 && gridRows == 16 -> 0.965f
        gridCols == 14 && gridRows == 11 && isExpandedWinterLot -> 0.85f
        gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.72f
        gridCols == 13 && gridRows == 14 -> 0.975f
        gridCols == 12 && gridRows == 14 -> 0.94f
        gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.910f
        gridCols == 12 && gridRows == 13 -> 0.88f
        else -> 0.84f
      }
    val cellByW = (widthPx * fillW) / spanX
    val cellByH = (heightPx * fillH) / spanY
    val cellPx = min(cellByW, cellByH).coerceIn(14f * density, 44f * density)
    val gapPx = (cellPx * 0.14f).coerceIn(2.5f * density, 5.5f * density)
    val centerXFrac =
      when {
        gridCols == 14 && gridRows == 16 -> 0.493f
        gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.498f
        gridCols == 13 && gridRows == 14 -> 0.495f
        gridCols == 12 && gridRows == 14 -> 0.495f
        gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.500f
        else -> 0.495f
      }
    val centerYFrac =
      when {
        gridCols == 14 && gridRows == 16 -> 0.484f
        gridCols == 14 && gridRows == 11 && isExpandedWinterLot -> 0.460f
        gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.428f
        gridCols == 13 && gridRows == 14 -> 0.478f
        gridCols == 12 && gridRows == 14 -> 0.485f
        gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.480f
        else -> 0.515f
      }
    return LotMetrics(
      cellPx = cellPx,
      stride = cellPx,
      gapPx = gapPx,
      cellBoxPx = cellPx - gapPx,
      centerX = widthPx * centerXFrac,
      centerY = heightPx * centerYFrac,
      gridCols = gridCols,
      gridRows = gridRows,
      isOrthographic = true,
    )
  }
  val spanX = (gridCols * IsoProjection.UX + gridRows * IsoProjection.VX).coerceAtLeast(3.5f)
  val spanY = (gridCols * abs(IsoProjection.UY) + gridRows * IsoProjection.VY).coerceAtLeast(3.5f)
  val cellByW = (widthPx * 0.88f) / spanX
  val cellByH = (heightPx * 0.90f) / spanY
  val cellPx = min(cellByW, cellByH).coerceIn(18f * density, 44f * density)
  val gapPx = (cellPx * 0.14f).coerceIn(3.5f * density, 6f * density)
  return LotMetrics(
    cellPx = cellPx,
    stride = cellPx,
    gapPx = gapPx,
    cellBoxPx = cellPx - gapPx,
    centerX = widthPx * 0.49f,
    centerY = heightPx * 0.49f,
    gridCols = gridCols,
    gridRows = gridRows,
    isOrthographic = false,
  )
}

private fun DrawScope.drawMissingAssetError(
  textMeasurer: TextMeasurer,
  message: String,
  center: Offset,
  fontSizeSp: Float = 8f,
) {
  val layout =
    textMeasurer.measure(
      text = message,
      style =
        TextStyle(
          color = Color.Red,
          fontSize = fontSizeSp.sp,
          fontWeight = FontWeight.Bold,
        ),
    )
  drawText(
    textLayoutResult = layout,
    topLeft = Offset(center.x - layout.size.width * 0.5f, center.y - layout.size.height * 0.5f),
  )
}

private const val SHEET_COLS = 12
private const val SHEET_ROWS = 1

private data class SheetDirectionPose(
  val row: Int,
  val frames: IntArray,
  val flipPerFrame: BooleanArray,
  val idleCol: Int = 8,
  val idleFlip: Boolean = false,
)

private val POSE_RIGHT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(9, 11, 10, 11),
    flipPerFrame = booleanArrayOf(false, false, false, false),
    idleCol = 11,
    idleFlip = false,
  )
private val POSE_FRONT_RIGHT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(9, 11, 10, 11),
    flipPerFrame = booleanArrayOf(false, false, false, false),
    idleCol = 11,
    idleFlip = false,
  )
private val POSE_FRONT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(1, 0, 1, 0),
    flipPerFrame = booleanArrayOf(false, false, true, false),
    idleCol = 0,
    idleFlip = false,
  )
private val POSE_FRONT_LEFT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(9, 11, 10, 11),
    flipPerFrame = booleanArrayOf(true, true, true, true),
    idleCol = 11,
    idleFlip = true,
  )
private val POSE_LEFT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(9, 11, 10, 11),
    flipPerFrame = booleanArrayOf(true, true, true, true),
    idleCol = 11,
    idleFlip = true,
  )
private val POSE_BACK_LEFT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(6, 5, 8, 5),
    flipPerFrame = booleanArrayOf(true, true, true, true),
    idleCol = 5,
    idleFlip = true,
  )
private val POSE_BACK =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(6, 5, 6, 5),
    flipPerFrame = booleanArrayOf(false, false, true, false),
    idleCol = 5,
    idleFlip = false,
  )
private val POSE_BACK_RIGHT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(6, 5, 8, 5),
    flipPerFrame = booleanArrayOf(false, false, false, false),
    idleCol = 5,
    idleFlip = false,
  )

private val POSE_LEVEL2_FRONT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(0, 1, 0, 1),
    flipPerFrame = booleanArrayOf(false, false, false, true),
    idleCol = 0,
    idleFlip = false,
  )

private val POSE_LEVEL2_FRONT_RIGHT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(2, 0, 2, 0),
    flipPerFrame = booleanArrayOf(false, false, false, false),
    idleCol = 2,
    idleFlip = false,
  )

private val POSE_LEVEL2_FRONT_LEFT =
  SheetDirectionPose(
    row = 0,
    frames = intArrayOf(2, 0, 2, 0),
    flipPerFrame = booleanArrayOf(true, true, true, true),
    idleCol = 2,
    idleFlip = true,
  )

private fun directionPoseForTangent(tx: Float, ty: Float): SheetDirectionPose {
  val angleDeg = (atan2(ty.toDouble(), tx.toDouble()) * 180.0 / PI).toFloat()
  return when {
    angleDeg in -24f..24f -> POSE_RIGHT
    angleDeg in 24f..68f -> POSE_FRONT_RIGHT
    angleDeg in 68f..112f -> POSE_FRONT
    angleDeg in 112f..156f -> POSE_FRONT_LEFT
    angleDeg >= 156f || angleDeg <= -156f -> POSE_LEFT
    angleDeg in -156f..-112f -> POSE_BACK_LEFT
    angleDeg in -112f..-68f -> POSE_BACK
    else -> POSE_BACK_RIGHT
  }
}

/**
 * Draws a crisp, limp-free animated frame from the 12x1 transparent chibi sprite strip (`180x216` cells).
 * - Walking passengers use symmetric 4-frame ContactA -> Pass -> ContactB -> Pass gait phase-locked to footfalls.
 * - Idle waiting passengers lock to a planted-feet standing frame (`pose.idleCol`) and only sway/bob gently in place.
 */
private const val P3D_CELL_W = 80
private const val P3D_CELL_H = 92
private const val P3D_COLS = 10
private const val P3D_ROWS = 16
private const val P3D_WALK_FRAMES = 8
private const val P3D_COL_IDLE = 8
private const val P3D_COL_HOP = 9
private const val P3D_HEAD_DIAMETER_PX = 42.016f
private const val P3D_GROUND_Y_OFFSET_PX = 17.43f

private class Passenger3DStyle(
  val shadowBaseAlpha: Float = 0.26f,
  val shoulderColor: Color,
  val seatWellFill: Color,
  val seatWellBorder: Color,
  val sunTopColor: Color,
  val sunMidColor: Color,
  val sunBotColor: Color,
)

private object Passenger3DStyleCache {
  private val cache = java.util.EnumMap<VehicleColor, Passenger3DStyle>(VehicleColor::class.java)

  @Synchronized
  fun get(color: VehicleColor): Passenger3DStyle {
    cache[color]?.let { return it }
    val style = buildStyle(color)
    cache[color] = style
    return style
  }

  private fun buildStyle(color: VehicleColor): Passenger3DStyle {
    val baseColor =
      when (color) {
        VehicleColor.GREEN -> Color(0xFF86EA22)
        VehicleColor.CYAN -> Color(0xFF18DDFB)
        VehicleColor.WHITE -> Color(0xFFFFFFFF)
        VehicleColor.ORANGE -> Color(0xFFFF8626)
        VehicleColor.YELLOW -> Color(0xFFFFE01B)
        else -> color.passengerFill
      }
    val baseShade =
      when (color) {
        VehicleColor.GREEN -> Color(0xFF5BB00C)
        VehicleColor.CYAN -> Color(0xFF03A6C7)
        VehicleColor.WHITE -> Color(0xFFCBD5E1)
        VehicleColor.ORANGE -> Color(0xFFD15B08)
        VehicleColor.YELLOW -> Color(0xFFD19E00)
        else -> color.shade
      }
    return Passenger3DStyle(
      shadowBaseAlpha = 0.26f,
      shoulderColor = lerp(baseColor, baseShade, 0.22f),
      seatWellFill = lerp(color.roofMain, color.roofDark, 0.38f),
      seatWellBorder = lerp(color.roofMain, color.roofDark, 0.52f),
      sunTopColor = lerp(color.roofMain, color.roofDark, 0.36f),
      sunMidColor = lerp(color.roofMain, color.roofDark, 0.24f),
      sunBotColor = lerp(color.roofMain, color.roofDark, 0.12f),
    )
  }
}

/**
 * Exact 3D PassengerCrowd3D sprite renderer imported from megadigital000001-web/busjam:
 * Renders the 16-yaw x 10-pose ACES-tonemapped MeshStandardMaterial 3D sprite sheet
 * (`passenger_3d_<color>.png`) with grounded CircleGeometry(0.22) contact shadows.
 */
private fun DrawScope.drawPassengerAsset(
  sprite: ImageBitmap? = null,
  center: Offset,
  laneColumnWidthPx: Float,
  color: VehicleColor,
  @Suppress("UNUSED_PARAMETER") textMeasurer: TextMeasurer? = null,
  alpha: Float = 1f,
  bounceScaleY: Float = 1f,
  uniformScale: Float = 1f,
  leanDeg: Float = 0f,
  @Suppress("UNUSED_PARAMETER") pose: SheetDirectionPose = POSE_FRONT,
  facingAngleRad: Float = (PI / 2.0).toFloat(),
  beatPhase: Float = 0f,
  @Suppress("UNUSED_PARAMETER") sheetCols: Int = P3D_COLS,
  @Suppress("UNUSED_PARAMETER") sheetRows: Int = P3D_ROWS,
  isWalking: Boolean = true,
  isHopping: Boolean = false,
  hopProgress: Float = 0f,
  headScale: Float = 1f,
  widthScale: Float = 1f,
  heightScale: Float = 1f,
  @Suppress("UNUSED_PARAMETER") compactSphericalChibi: Boolean = false,
  @Suppress("UNUSED_PARAMETER") tallUprightChibi: Boolean = false,
) {
  val style = Passenger3DStyleCache.get(color)
  val baseW = laneColumnWidthPx * uniformScale * widthScale
  val charScale = baseW * 1.06f
  val effectiveHeadScale = headScale.coerceIn(0.75f, 1.55f)
  val headR = (charScale * 0.405f * effectiveHeadScale).coerceAtLeast(3f)

  val hopArc = if (isHopping) sin(hopProgress.coerceIn(0f, 1f) * PI).toFloat() else 0f
  val hopZoom = if (isHopping) 1f + hopArc * 0.16f else 1f
  val drawScale = (headR * 2f * hopZoom) / P3D_HEAD_DIAMETER_PX
  val heightAspect = (heightScale / widthScale.coerceAtLeast(0.5f)).coerceIn(0.75f, 1.35f)
  val drawW = P3D_CELL_W * drawScale
  val drawH = P3D_CELL_H * drawScale * heightAspect
  val groundY = center.y + P3D_GROUND_Y_OFFSET_PX * drawScale * heightAspect

  // 1. Contact shadow (CircleGeometry(0.22) projected at 59° pitch: 2.18*R x 1.12*R, 0x0f172a @ 0.26)
  val shadowW = headR * 2.18f
  val shadowH = headR * 1.12f
  val shadowScale = (1f - hopArc * 0.44f).coerceIn(0.45f, 1f)
  val shadowAlpha = (1f - hopArc * 0.42f).coerceIn(0.2f, 1f)
  drawOval(
    color = Color(0xFF0F172A).copy(alpha = style.shadowBaseAlpha * alpha * shadowAlpha),
    topLeft = Offset(center.x - shadowW * 0.5f * shadowScale, groundY - shadowH * 0.5f * shadowScale),
    size = Size(shadowW * shadowScale, shadowH * shadowScale),
  )

  val sheet = sprite ?: return

  // Map screen tangent (tx, ty) -> Three.js facingAngle = (PI/2 - facingAngleRad) in [0, 2*PI)
  val twoPi = 2.0 * PI
  val threeFacing = (((PI / 2.0 - facingAngleRad) % twoPi) + twoPi) % twoPi
  val row = ((threeFacing / twoPi) * P3D_ROWS).roundToInt() and (P3D_ROWS - 1)

  val col =
    when {
      isHopping -> P3D_COL_HOP
      isWalking -> {
        val phase = ((beatPhase % 1f) + 1f) % 1f
        (phase * P3D_WALK_FRAMES).toInt().coerceIn(0, P3D_WALK_FRAMES - 1)
      }
      else -> P3D_COL_IDLE
    }

  val idleBobY = if (!isWalking && !isHopping) -sin(beatPhase * 1.4f) * (headR * 0.045f) else 0f

  val cellW = sheet.width / P3D_COLS
  val cellH = sheet.height / P3D_ROWS
  if (cellW <= 0 || cellH <= 0) return

  val drawSprite: DrawScope.() -> Unit = {
    drawImage(
      image = sheet,
      srcOffset = IntOffset(col * cellW, row * cellH),
      srcSize = IntSize(cellW, cellH),
      dstOffset =
        IntOffset(
          (center.x - drawW * 0.5f).roundToInt(),
          (center.y - drawH * 0.5f + idleBobY).roundToInt(),
        ),
      dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
      alpha = alpha,
      filterQuality = FilterQuality.High,
    )
  }

  if (leanDeg != 0f || bounceScaleY != 1f) {
    val pivot = Offset(center.x, groundY)
    withTransform({
      if (leanDeg != 0f) rotate(degrees = leanDeg, pivot = pivot)
      if (bounceScaleY != 1f) scale(scaleX = 1f, scaleY = bounceScaleY, pivot = pivot)
    }) {
      drawSprite()
    }
  } else {
    drawSprite()
  }
}

private class ConveyorRenderItem(
  var passenger: ConveyorPassenger,
  var xDp: Float,
  var yDp: Float,
  var scale: Float,
  var tx: Float,
  var ty: Float,
)

private val ConveyorItemComparator =
  Comparator<ConveyorRenderItem> { a, b ->
    val cy = a.yDp.compareTo(b.yDp)
    if (cy != 0) return@Comparator cy
    val cc = a.passenger.colInRow.compareTo(b.passenger.colInRow)
    if (cc != 0) return@Comparator cc
    a.passenger.id.compareTo(b.passenger.id)
  }

/**
 * Top Zone Overlay: Draws tight 4-column rows of glossy chibi passengers along the
 * Catmull-Rom U-shaped road & oval buffer loop in Y-sorted painter's order.
 * Reads [stateProvider] exclusively inside the Canvas draw lambda so 60fps passenger motion
 * executes 0 Compose recompositions.
 */
@Composable
fun ConveyorTrackView(
  stateProvider: () -> GameUiState,
  onViewportSized: (Float, Float) -> Unit,
  trackShape: TrackLoopShape,
  passengerSizeScale: Float,
  passengerHeadScale: Float,
  passengerWidthScale: Float,
  passengerHeightScale: Float,
  showLaneDebug: Boolean,
  modifier: Modifier = Modifier,
  drawRoadDashes: Boolean = false,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize().clipToBounds()) {
    val boxW = maxWidth
    val boxH = maxHeight
    val assets = rememberAssetManager()
    val laneGeom =
      remember(boxW.value, boxH.value, passengerSizeScale, trackShape) {
        LaneGeometry(boxW.value, boxH.value, passengerSizeScale, trackShape)
      }
    val renderPool = remember { ArrayList<ConveyorRenderItem>(256) }
    val activeItems = remember { ArrayList<ConveyorRenderItem>(256) }
    val coordScratch = remember { FloatArray(4) }

    androidx.compose.runtime.LaunchedEffect(boxW.value, boxH.value) {
      onViewportSized(boxW.value, boxH.value)
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
      val uiState = stateProvider()
      val passengers = uiState.passengers
      val conveyorOffsetPx = uiState.conveyorOffsetPx
      val dpToPx = 1.dp.toPx()

      // Rotating conveyor road belt: animated white dashed centerlines along the oval ring & arms
      val ringLenPx = laneGeom.ringLenDp * dpToPx
      if (drawRoadDashes && ringLenPx > 1f) {
        val targetPeriodPx = 22.dp.toPx()
        val periodCount = (ringLenPx / targetPeriodPx).roundToInt().coerceAtLeast(12)
        val exactPeriodPx = ringLenPx / periodCount
        val dashPx = exactPeriodPx * 0.44f
        val gapPx = (exactPeriodPx - dashPx).coerceAtLeast(1f)
        val phasePx = -((conveyorOffsetPx * dpToPx) % exactPeriodPx)
        val beltEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), phasePx)
        val beltStroke =
          Stroke(
            width = 3.2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = beltEffect,
          )
        val beltColor = Color(0xFFE4ECF7).copy(alpha = 0.82f)

        val ringPts = laneGeom.roadCenterlinePoints(ConveyorSegment.RING, steps = 144)
        val ringPath = Path().apply {
          ringPts.forEachIndexed { idx, pair ->
            val px = pair.first * dpToPx
            val py = pair.second * dpToPx
            if (idx == 0) moveTo(px, py) else lineTo(px, py)
          }
          close()
        }
        drawPath(path = ringPath, color = beltColor, style = beltStroke)

        for (armSeg in arrayOf(ConveyorSegment.LEFT_ARM, ConveyorSegment.RIGHT_ARM)) {
          val armPts = laneGeom.roadCenterlinePoints(armSeg, steps = 42, endFraction = 0.82f)
          val armPath = Path().apply {
            armPts.forEachIndexed { idx, pair ->
              val px = pair.first * dpToPx
              val py = pair.second * dpToPx
              if (idx == 0) moveTo(px, py) else lineTo(px, py)
            }
          }
          drawPath(path = armPath, color = beltColor, style = beltStroke)
        }
      }

      if (passengers.isNotEmpty()) {
        val maxVisibleYDp = boxH.value + 32f
        val minVisibleYDp = -(laneGeom.passengerSpriteHeightDp * passengerHeightScale * 1.25f)
        val halfSpriteWDp = laneGeom.passengerSpriteWidthDp * passengerWidthScale * 0.65f
        val minVisibleXDp = -halfSpriteWDp
        val maxVisibleXDp = boxW.value + halfSpriteWDp
        val spriteBaseWidthPx = laneGeom.passengerSpriteWidthDp * dpToPx
        val offscreenArmCullDist = -(laneGeom.rowSpacingDp * 2.5f + laneGeom.passengerSpriteHeightDp)

        activeItems.clear()
        var poolIdx = 0
        for (i in passengers.indices) {
          val p = passengers[i]
          if (p.segment != ConveyorSegment.RING && p.distDp < offscreenArmCullDist) continue
          laneGeom.writePassengerCoords(
            segment = p.segment,
            distDp = p.distDp,
            colInRow = p.colInRow,
            widthScale = passengerWidthScale,
            heightScale = passengerHeightScale,
            out4 = coordScratch,
          )
          val xDp = coordScratch[0]
          val yDp = coordScratch[1]
          if (yDp < minVisibleYDp || yDp > maxVisibleYDp) continue
          if (xDp < minVisibleXDp || xDp > maxVisibleXDp) continue
          val scale = laneGeom.passengerScale(p.segment, p.distDp)
          val item =
            if (poolIdx < renderPool.size) {
              renderPool[poolIdx].also {
                it.passenger = p
                it.xDp = xDp
                it.yDp = yDp
                it.scale = scale
                it.tx = coordScratch[2]
                it.ty = coordScratch[3]
              }
            } else {
              ConveyorRenderItem(p, xDp, yDp, scale, coordScratch[2], coordScratch[3]).also {
                renderPool.add(it)
              }
            }
          poolIdx++
          activeItems.add(item)
        }
        activeItems.sortWith(ConveyorItemComparator)

        for (i in activeItems.indices) {
          val item = activeItems[i]
          val p = item.passenger
          val beat = (conveyorOffsetPx * 0.068f) + (p.rowGroupId % 2) * 0.5f
          val facingRad = atan2(item.ty, item.tx)

          drawPassengerAsset(
            sprite = assets.getPassenger3DSheet(p.color),
            center = Offset(item.xDp * dpToPx, item.yDp * dpToPx),
            laneColumnWidthPx = spriteBaseWidthPx,
            color = p.color,
            uniformScale = item.scale,
            facingAngleRad = facingRad,
            beatPhase = beat,
            isWalking = p.isWalking,
            headScale = passengerHeadScale,
            widthScale = passengerWidthScale,
            heightScale = passengerHeightScale,
            compactSphericalChibi = true,
            tallUprightChibi = (trackShape == TrackLoopShape.LEVEL1_OVAL),
          )
        }
      }

      if (showLaneDebug) {
        val debugPaths = laneGeom.debugPaths()
        val columnDash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)
        debugPaths.forEachIndexed { idx, pts ->
          val kind = idx % 7
          val (strokeColor, strokeW, effect) = when (kind) {
            0, 6 -> Triple(Color.Cyan.copy(alpha = 0.92f), 2.dp.toPx(), null)
            3 -> Triple(Color.Yellow, 2.dp.toPx(), null)
            else -> Triple(Color(0xFF39FF14).copy(alpha = 0.85f), 1.2.dp.toPx(), columnDash)
          }
          val path = Path().apply {
            pts.forEachIndexed { pIdx, pair ->
              val px = pair.first * dpToPx
              val py = pair.second * dpToPx
              if (pIdx == 0) moveTo(px, py) else lineTo(px, py)
            }
          }
          drawPath(path = path, color = strokeColor, style = Stroke(width = strokeW, pathEffect = effect))
        }
      }
    }
  }
}

@Composable
fun ConveyorTrackView(
  passengers: List<ConveyorPassenger>,
  conveyorOffsetPx: Float,
  @Suppress("UNUSED_PARAMETER") remainingCount: Int,
  showLaneDebug: Boolean,
  onViewportSized: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
  drawRoadDashes: Boolean = false,
  passengerSizeScale: Float = 1.0f,
  passengerHeadScale: Float = 1.0f,
  passengerWidthScale: Float = 1.0f,
  passengerHeightScale: Float = 1.0f,
  trackShape: TrackLoopShape = TrackLoopShape.LEVEL1_OVAL,
) {
  val latestState =
    remember(passengers, conveyorOffsetPx) {
      GameUiState(passengers = passengers, conveyorOffsetPx = conveyorOffsetPx)
    }
  ConveyorTrackView(
    stateProvider = { latestState },
    onViewportSized = onViewportSized,
    trackShape = trackShape,
    passengerSizeScale = passengerSizeScale,
    passengerHeadScale = passengerHeadScale,
    passengerWidthScale = passengerWidthScale,
    passengerHeightScale = passengerHeightScale,
    showLaneDebug = showLaneDebug,
    modifier = modifier,
    drawRoadDashes = drawRoadDashes,
  )
}

@Composable
fun SideBushesOverlay(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    val bushRadiusBase = (w * 0.036f).coerceIn(10.dp.toPx(), 18.dp.toPx())

    val leftClusters = listOf(0.365f, 0.485f, 0.530f, 0.575f, 0.620f, 0.665f, 0.710f, 0.755f, 0.800f)
    for ((idx, yf) in leftClusters.withIndex()) {
      val r = bushRadiusBase * (if (idx % 2 == 0) 1.0f else 0.88f)
      drawBushCluster(center = Offset(w * 0.012f, h * yf), radius = r)
    }

    val rightClusters = listOf(0.365f, 0.515f, 0.560f, 0.605f, 0.650f, 0.695f, 0.740f, 0.785f)
    for ((idx, yf) in rightClusters.withIndex()) {
      val r = bushRadiusBase * (if (idx % 2 == 0) 0.96f else 1.04f)
      drawBushCluster(center = Offset(w * 0.988f, h * yf), radius = r)
    }
  }
}

private fun DrawScope.drawBushCluster(center: Offset, radius: Float) {
  val shadeGreen = Color(0xFF2B7A14)
  val midGreen = Color(0xFF4EC722)
  val highlightGreen = Color(0xFF8EF047)

  drawCircle(color = Color.Black.copy(alpha = 0.18f), radius = radius * 1.05f, center = Offset(center.x, center.y + radius * 0.22f))
  drawCircle(color = shadeGreen, radius = radius, center = center)
  drawCircle(color = midGreen, radius = radius * 0.86f, center = Offset(center.x, center.y - radius * 0.06f))
  drawCircle(color = highlightGreen, radius = radius * 0.52f, center = Offset(center.x - radius * 0.16f, center.y - radius * 0.24f))
}

/**
 * Aligned Waiting Bays Overlay: 8 evenly spaced slots (~40x76 px proportions).
 * Parked buses use the real top_front sprite ONLY, centered straight UP (rotation = 0),
 * ~90% of slot height, completely inside the slot with a teal/blue countdown pill below.
 */
private data class SlotDisplayMeta(
  val index: Int,
  val kind: SlotKind,
  val unlocked: Boolean,
  val hasParkedOccupant: Boolean,
  val occupantColor: VehicleColor?,
  val remainingCount: Int,
)

@Composable
fun WaitingSlotsRow(
  uiStateState: State<GameUiState>,
  onSlotTap: (Int) -> Unit,
  modifier: Modifier = Modifier,
  useWinterSlotLayout: Boolean = false,
) {
  val assets = rememberAssetManager()
  val textMeasurer = rememberTextMeasurer()

  val slotDisplayList by
    remember(uiStateState) {
      derivedStateOf {
        val state = uiStateState.value
        val slots = state.slots
        val vehicles = state.vehicles
        slots.map { slot ->
          var parked: VehicleEntity? = null
          val occId = slot.occupantVehicleId
          if (occId != null) {
            for (i in vehicles.indices) {
              val v = vehicles[i]
              if (v.id == occId) {
                if (v.stage == VehicleStage.PARKED) {
                  parked = v
                }
                break
              }
            }
          }
          SlotDisplayMeta(
            index = slot.index,
            kind = slot.kind,
            unlocked = slot.unlocked,
            hasParkedOccupant = parked != null,
            occupantColor = parked?.color,
            remainingCount = if (parked != null) (parked.capacity - parked.boardedCount).coerceAtLeast(0) else 0,
          )
        }
      }
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val w = maxWidth
    val h = maxHeight
    val bayWidth = (w * 0.095f).coerceAtLeast(34.dp)
    val bayHeight = (h * 0.090f).coerceAtLeast(64.dp)
    val activeCardCenterYNorm = slotCardCenterYNorm(useWinterSlotLayout)
    val activeSlotCenterYNorm = slotCenterYNorm(useWinterSlotLayout)
    val activeCardTiltDeg = slotCardTiltDeg(useWinterSlotLayout)
    val densityPx = LocalDensity.current.density

    // Single Canvas renders unlocked '+' bay covers + parked open-top buses without 60fps Compose recompositions
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cw = size.width
      val ch = size.height
      val uiState = uiStateState.value
      val slots = uiState.slots
      val vehicles = uiState.vehicles
      val jumpingPassengers = uiState.jumpingPassengers

      var anyUnlockedLocked = false
      for (i in slots.indices) {
        val s = slots[i]
        if (s.kind == SlotKind.LOCKED && s.unlocked) {
          anyUnlockedLocked = true
          break
        }
      }

      if (anyUnlockedLocked) {
        val cardW = if (useWinterSlotLayout) cw * 0.0750f else cw * 0.0760f
        val cardH = if (useWinterSlotLayout) ch * 0.0596f else ch * 0.0725f
        val borderInset =
          if (useWinterSlotLayout) (cardW * 0.058f).coerceAtLeast(1.7.dp.toPx())
          else (cardW * 0.056f).coerceAtLeast(1.8.dp.toPx())
        val innerW = (cardW - borderInset * 2f).coerceAtLeast(1f)
        val innerH = (cardH - borderInset * 2f).coerceAtLeast(1f)

        // Pass 1: Completely erase the baked '+' card + dashed border & shadow
        if (useWinterSlotLayout) {
          for (slot in slots) {
            if (slot.kind != SlotKind.LOCKED || !slot.unlocked) continue
            val scx = slotCenterXNorm(slot.index, true) * cw
            val scy = activeCardCenterYNorm * ch
            withTransform({
              translate(scx, scy)
              rotate(activeCardTiltDeg, pivot = Offset.Zero)
            }) {
              val eraseW = cardW * 1.28f
              val eraseH = cardH * 1.18f
              drawRoundRect(
                brush =
                  Brush.verticalGradient(
                    colors = listOf(Color(0xFFAAC2DA), Color(0xFFAFC4DF)),
                    startY = -eraseH * 0.5f,
                    endY = eraseH * 0.5f,
                  ),
                topLeft = Offset(-eraseW * 0.5f, -eraseH * 0.5f),
                size = Size(eraseW, eraseH),
                cornerRadius = CornerRadius(cardW * 0.24f),
              )
            }
          }
        } else {
          // Strictly clip below y=539.5 (the yellow strip ends at y=536, baked '+' cards start at y=544)
          val coverW941 = 941f * 0.0995f
          val coverH1672 = 1672f * 0.0795f
          val bakedCy1672 = 1672f * 0.3622f
          withTransform({
            scale(scaleX = cw / 941f, scaleY = ch / 1672f, pivot = Offset.Zero)
          }) {
            clipRect(left = 0f, top = 539.5f, right = 941f, bottom = 700f) {
              for (slot in slots) {
                if (slot.kind != SlotKind.LOCKED || !slot.unlocked) continue
                val bakedCx941 =
                  when (slot.index) {
                    5 -> 941f * 0.6350f
                    6 -> 941f * 0.7391f
                    7 -> 941f * 0.8438f
                    else -> continue
                  }

                withTransform({
                  translate(bakedCx941, bakedCy1672)
                  rotate(-17.2f, pivot = Offset.Zero)
                }) {
                  drawRoundRect(
                    brush =
                      Brush.verticalGradient(
                        colors = listOf(Color(0xFF8A9BBD), Color(0xFF8B9CBD), Color(0xFF8D9DBF)),
                        startY = -coverH1672 * 0.5f,
                        endY = coverH1672 * 0.5f,
                      ),
                    topLeft = Offset(-coverW941 * 0.5f, -coverH1672 * 0.5f),
                    size = Size(coverW941, coverH1672),
                    cornerRadius = CornerRadius(coverW941 * 0.18f),
                  )
                }
              }
            }
          }
        }

        // Pass 2: Draw exact stand replicas identical to stands 1..4
        for (slot in slots) {
          if (slot.kind != SlotKind.LOCKED || !slot.unlocked) continue
          val scx = slotCenterXNorm(slot.index, useWinterSlotLayout) * cw
          val scy = activeCardCenterYNorm * ch

          withTransform({
            translate(scx, scy)
            rotate(activeCardTiltDeg, pivot = Offset.Zero)
          }) {
            if (useWinterSlotLayout) {
              drawRoundRect(
                color = Color(0xFF5A678D),
                topLeft = Offset(-cardW * 0.5f - 0.5.dp.toPx(), -cardH * 0.5f - 0.3.dp.toPx()),
                size = Size(cardW + 1.1.dp.toPx(), cardH + 1.2.dp.toPx()),
                cornerRadius = CornerRadius(cardW * 0.23f),
              )
              drawRoundRect(
                color = Color(0xFFC6D4F5),
                topLeft = Offset(-cardW * 0.5f, -cardH * 0.5f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(cardW * 0.22f),
              )
              val lipW = (cardW - borderInset * 1.25f).coerceAtLeast(1f)
              val lipH = (cardH - borderInset * 1.25f).coerceAtLeast(1f)
              drawRoundRect(
                color = Color(0xFF1D2545),
                topLeft = Offset(-lipW * 0.5f, -lipH * 0.5f),
                size = Size(lipW, lipH),
                cornerRadius = CornerRadius(lipW * 0.19f),
              )
              drawRoundRect(
                brush =
                  Brush.verticalGradient(
                    colors = listOf(Color(0xFF2E3758), Color(0xFF303759), Color(0xFF2C3456)),
                    startY = -innerH * 0.5f,
                    endY = innerH * 0.5f,
                  ),
                topLeft = Offset(-innerW * 0.5f, -innerH * 0.5f),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(innerW * 0.18f),
              )
            } else {
              drawRoundRect(
                color = Color(0xFF566B9B),
                topLeft = Offset(-cardW * 0.5f - 0.6.dp.toPx(), -cardH * 0.5f - 0.6.dp.toPx()),
                size = Size(cardW + 1.4.dp.toPx(), cardH + 2.0.dp.toPx()),
                cornerRadius = CornerRadius(cardW * 0.24f),
              )
              drawRoundRect(
                color = Color(0xFFF6FAFF),
                topLeft = Offset(-cardW * 0.5f, -cardH * 0.5f),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(cardW * 0.23f),
              )
              drawRoundRect(
                brush =
                  Brush.verticalGradient(
                    colors = listOf(Color(0xFF152C8E), Color(0xFF152B8A), Color(0xFF142784)),
                    startY = -innerH * 0.5f,
                    endY = innerH * 0.5f,
                  ),
                topLeft = Offset(-innerW * 0.5f, -innerH * 0.5f),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(innerW * 0.19f),
              )
            }
          }
        }
      }

      // Pass 3: Draw parked open-top buses and seated passengers inside stands
      for (slot in slots) {
        val occId = slot.occupantVehicleId ?: continue
        var occupant: VehicleEntity? = null
        for (i in vehicles.indices) {
          val v = vehicles[i]
          if (v.id == occId) {
            occupant = v
            break
          }
        }
        if (occupant == null || occupant.stage != VehicleStage.PARKED) continue

        val topUpSprite = assets.getWaitingBayBusSprite(occupant.color, occupant.capacity)
        val passengerSprite = assets.getPassenger3DBusHead(occupant.color)
        val layout =
          computeParkedSlotBusLayout(
            canvasW = cw,
            canvasH = ch,
            densityPxPerDp = densityPx,
            slotIndex = slot.index,
            capacity = occupant.capacity,
            arriveScale = occupant.squashFactor,
            useWinterSlotLayout = useWinterSlotLayout,
          )
        if (topUpSprite == null) {
          drawMissingAssetError(
            textMeasurer = textMeasurer,
            message = "Missing\n${occupant.color.assetKey}",
            center = Offset(layout.centerX, layout.centerY),
            fontSizeSp = 7f,
          )
        } else {
          var inFlightCount = 0
          for (j in jumpingPassengers.indices) {
            if (jumpingPassengers[j].targetVehicleId == occupant.id) {
              inFlightCount++
            }
          }
          withTransform({
            translate(layout.centerX, layout.centerY)
            rotate(layout.tiltDeg, pivot = Offset.Zero)
          }) {
            drawOpenTopBusBody(
              topSprite = topUpSprite,
              passengerSprite = passengerSprite,
              vehicle = occupant,
              drawW = layout.drawW,
              drawH = layout.drawH,
              inFlightTowardRoof = inFlightCount,
              sunOpenWFrac = 204f / 256f,
              sunOpenHFrac = (topUpSprite.height - 110f) / topUpSprite.height.toFloat(),
              sunOpenCenterYFrac = -23f / topUpSprite.height.toFloat(),
            )
          }
        }
      }
    }

    for (slot in slotDisplayList) {
      val cx = w * slotCenterXNorm(slot.index, useWinterSlotLayout)
      val cy = h * activeSlotCenterYNorm

      Box(
        modifier =
          Modifier
            .offset(x = cx - bayWidth * 0.5f, y = cy - bayHeight * 0.5f)
            .width(bayWidth)
            .height(bayHeight)
            .clickable(
              interactionSource = remember(slot.index) { MutableInteractionSource() },
              indication = null,
              enabled = !slot.unlocked && slot.kind != SlotKind.VIP,
              onClick = { onSlotTap(slot.index) },
            )
            .testTag("waiting_slot_${slot.index}"),
        contentAlignment = Alignment.Center,
      ) {
        if (slot.kind == SlotKind.LOCKED && !slot.unlocked && slot.index in 1..4) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(SLOT_TILT_DEG, pivot = Offset(size.width * 0.5f, size.height * 0.5f)) {
              drawRoundRect(
                color = Color(0xCC242D46),
                topLeft = Offset(size.width * 0.08f, size.height * 0.08f),
                size = Size(size.width * 0.84f, size.height * 0.84f),
                cornerRadius = CornerRadius(6.dp.toPx()),
              )
              val plusR = min(size.width, size.height) * 0.19f
              val c = Offset(size.width * 0.5f, size.height * 0.5f)
              drawLine(
                color = Color(0xFF4ADE80),
                start = Offset(c.x - plusR, c.y),
                end = Offset(c.x + plusR, c.y),
                strokeWidth = 3.2.dp.toPx(),
              )
              drawLine(
                color = Color(0xFF4ADE80),
                start = Offset(c.x, c.y - plusR),
                end = Offset(c.x, c.y + plusR),
                strokeWidth = 3.2.dp.toPx(),
              )
            }
          }
        } else if (slot.kind == SlotKind.VIP && slot.unlocked && !slot.hasParkedOccupant) {
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(PlayGreen)
                .border(1.2.dp, Color.White, RoundedCornerShape(6.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
          ) {
            Text(
              text = "OPEN",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, fontFamily = FredokaFontFamily),
              color = Color.White,
            )
          }
        }
      }

      if (slot.hasParkedOccupant && slot.occupantColor != null) {
        val cardH = h * 0.0725f
        val tiltRad = (activeCardTiltDeg * PI / 180.0).toFloat()
        val pillW = w * 0.088f
        val pillH = (pillW * (19f / 60f)).coerceAtLeast(13.dp)
        val bottomCx = cx - cardH * 0.5f * sin(tiltRad)
        val bottomY = h * activeCardCenterYNorm + cardH * 0.5f * cos(tiltRad) + 2.dp
        BusSeatCounterPill(
          countText = slot.remainingCount.toString(),
          busColor = slot.occupantColor,
          modifier =
            Modifier
              .offset(x = bottomCx - pillW * 0.5f, y = bottomY)
              .size(width = pillW, height = pillH),
        )
      }
    }
  }
}

private object PillFontCache {
  @Volatile private var cachedBoldTypeface: Typeface? = null

  fun getBoldFredoka(context: android.content.Context): Typeface {
    cachedBoldTypeface?.let { return it }
    val appCtx = context.applicationContext
    val base = ResourcesCompat.getFont(appCtx, R.font.fredoka) ?: Typeface.DEFAULT_BOLD
    return Typeface.create(base, Typeface.BOLD).also { cachedBoldTypeface = it }
  }
}

@Composable
private fun BusSeatCounterPill(
  countText: String,
  busColor: VehicleColor,
  modifier: Modifier = Modifier,
) {
  val pillColor =
    when (busColor) {
      VehicleColor.GREEN -> Color(0xFF6BB715)
      VehicleColor.RED -> Color(0xFFE52D49)
      VehicleColor.WHITE -> Color(0xFFE2E3E2)
      VehicleColor.BLUE -> Color(0xFF217EFF)
      VehicleColor.YELLOW -> Color(0xFFF6CA08)
      VehicleColor.PINK -> Color(0xFFF54291)
      VehicleColor.PURPLE -> Color(0xFF8C42E8)
      VehicleColor.CYAN -> Color(0xFF1BD4E0)
      VehicleColor.ORANGE -> Color(0xFFFA800A)
      else -> busColor.fill
    }

  val context = LocalContext.current
  val digitTypeface = remember(context) { PillFontCache.getBoldFredoka(context) }
  val measurePaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }
  val outlinePaint = remember {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeJoin = Paint.Join.ROUND
      strokeCap = Paint.Cap.ROUND
      color = android.graphics.Color.rgb(10, 13, 18)
    }
  }
  val fillPaint = remember {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = android.graphics.Color.WHITE
    }
  }
  val sampleBounds = remember { android.graphics.Rect() }
  val actualBounds = remember { android.graphics.Rect() }

  Canvas(
    modifier =
      modifier
        .semantics { contentDescription = "$countText remaining" }
        .testTag("slot_counter_pill"),
  ) {
    val wPx = size.width
    val hPx = size.height
    val corner = CornerRadius(hPx * 0.28f, hPx * 0.28f)

    drawRoundRect(
      color = pillColor,
      topLeft = Offset.Zero,
      size = size,
      cornerRadius = corner,
    )

    measurePaint.typeface = digitTypeface
    measurePaint.textAlign = Paint.Align.CENTER
    measurePaint.textSize = hPx * 0.90f
    measurePaint.getTextBounds("8", 0, 1, sampleBounds)
    val refH = sampleBounds.height().toFloat().coerceAtLeast(1f)
    val targetDigitH = hPx * 0.66f
    measurePaint.textSize = measurePaint.textSize * (targetDigitH / refH)

    measurePaint.getTextBounds(countText, 0, countText.length, actualBounds)
    val maxTextW = wPx * 0.84f
    val measuredW = measurePaint.measureText(countText)
    if (measuredW > maxTextW && measuredW > 0f) {
      measurePaint.textSize = measurePaint.textSize * (maxTextW / measuredW)
      measurePaint.getTextBounds(countText, 0, countText.length, actualBounds)
    }

    val centerX = wPx * 0.5f
    val baselineY = hPx * 0.5f - (actualBounds.top + actualBounds.bottom) * 0.5f

    outlinePaint.typeface = digitTypeface
    outlinePaint.textAlign = Paint.Align.CENTER
    outlinePaint.textSize = measurePaint.textSize
    outlinePaint.strokeWidth = (measurePaint.textSize * 0.22f).coerceAtLeast(2.5f)

    fillPaint.typeface = digitTypeface
    fillPaint.textAlign = Paint.Align.CENTER
    fillPaint.textSize = measurePaint.textSize

    drawIntoCanvas { canvas ->
      val native = canvas.nativeCanvas
      native.drawText(countText, centerX, baselineY, outlinePaint)
      native.drawText(countText, centerX, baselineY, fillPaint)
    }
  }
}

/**
 * Middle Zone: Isometric diamond parking lot (~37 deg), sorted in back-to-front painter's order,
 * drawing crisp un-rotated upright clay ISO_1..4 bus sprites with smooth tap/shake/tutorial feedback.
 */
@Composable
fun ParkingLotCanvas(
  stateProvider: () -> GameUiState,
  gridCols: Int,
  gridRows: Int,
  tutorialVehicleId: Int?,
  onLotTap: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
  isOrthographicLot: Boolean = false,
  isVipSelectionActive: Boolean = false,
  uprightMysteryGlyph: Boolean = true,
  useWinterSlotLayout: Boolean = false,
  useGlossyPurpleGarages: Boolean = false,
  isExpandedWinterLot: Boolean = false,
) {
  val assets = rememberAssetManager()
  val textMeasurer = rememberTextMeasurer()
  val tunnelBadgeTextCache = remember { HashMap<Long, TextLayoutResult>(32) }
  val spawningByTunnelId = remember { HashMap<Int, VehicleEntity>(8) }
  val visibleIndoorTunnels = remember { ArrayList<TunnelState>(8) }
  val indoorById = remember { HashMap<Int, TunnelState>(8) }
  val lotVehicles = remember { ArrayList<VehicleEntity>(96) }
  val orthoComparator = remember {
    compareBy<VehicleEntity> { it.shuffleLiftOffset }
      .thenBy { it.y }
      .thenBy { it.x }
      .thenBy { it.id }
  }
  val isoComparator = remember {
    compareBy<VehicleEntity> { it.shuffleLiftOffset }
      .thenBy { IsoProjection.UY * it.x + IsoProjection.VY * it.y }
      .thenBy { IsoProjection.UX * it.x + IsoProjection.VX * it.y }
      .thenBy { it.id }
  }
  val tutorialHandBitmap = ImageBitmap.imageResource(id = R.drawable.ic_tutorial_hand)
  val purpleTunnelBitmap = ImageBitmap.imageResource(id = R.drawable.img_tunnel_portal_purple)
  val purpleTunnelFrameBitmap = ImageBitmap.imageResource(id = R.drawable.img_tunnel_portal_purple_frame)
  val glossyPurpleBackBitmap = ImageBitmap.imageResource(id = R.drawable.img_tunnel_glossy_purple_back)
  val glossyPurpleFrameBitmap = ImageBitmap.imageResource(id = R.drawable.img_tunnel_glossy_purple_frame)
  val handBob =
    if (tutorialVehicleId != null) {
      val infiniteTransition = rememberInfiniteTransition(label = "tutorial_pulse")
      val anim by
        infiniteTransition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec = infiniteRepeatable(tween(560, easing = FastOutSlowInEasing), RepeatMode.Reverse),
          label = "hand_bob",
        )
      anim
    } else {
      0f
    }

  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    Canvas(
      modifier =
        Modifier
          .fillMaxSize()
          .testTag("parking_lot_canvas")
          .pointerInput(gridCols, gridRows, isOrthographicLot, useWinterSlotLayout, isExpandedWinterLot) {
            detectTapGestures { offset ->
              val m =
                computeLotMetrics(
                  size.width.toFloat(),
                  size.height.toFloat(),
                  gridCols,
                  gridRows,
                  density,
                  isOrthographic = isOrthographicLot,
                  useWinterSlotLayout = useWinterSlotLayout,
                  isExpandedWinterLot = isExpandedWinterLot,
                )
              val (gx, gy) = m.screenToIso(offset.x, offset.y)
              onLotTap(gx, gy)
            }
          },
    ) {
      val uiState = stateProvider()
      val vehicles = uiState.vehicles
      val tunnels = uiState.tunnels
      val m =
        computeLotMetrics(
          size.width,
          size.height,
          gridCols,
          gridRows,
          density,
          isOrthographic = isOrthographicLot,
          useWinterSlotLayout = useWinterSlotLayout,
          isExpandedWinterLot = isExpandedWinterLot,
        )
      val cellPx = m.cellPx

      val indoorAspectH =
        purpleTunnelBitmap.height.toFloat() / purpleTunnelBitmap.width.toFloat().coerceAtLeast(1f)
      val indoorPortalW = cellPx * 1.66f
      val indoorPortalH = indoorPortalW * indoorAspectH

      spawningByTunnelId.clear()
      lotVehicles.clear()
      for (i in vehicles.indices) {
        val v = vehicles[i]
        when (v.stage) {
          VehicleStage.SPAWNING_FROM_TUNNEL -> {
            v.sourceTunnelId?.let { spawningByTunnelId[it] = v }
            lotVehicles.add(v)
          }
          VehicleStage.INTRO_SLIDING,
          VehicleStage.IN_LOT,
          VehicleStage.SHUFFLING -> lotVehicles.add(v)
          else -> {}
        }
      }

      visibleIndoorTunnels.clear()
      indoorById.clear()
      var usesDirectionalGarages = false
      for (i in tunnels.indices) {
        val t = tunnels[i]
        if (t.portalX != null && t.portalY != null && (t.queue.isNotEmpty() || spawningByTunnelId.containsKey(t.id))) {
          visibleIndoorTunnels.add(t)
          indoorById[t.id] = t
          if (t.spawnDirection != Direction.DOWN) {
            usesDirectionalGarages = true
          }
        }
      }

      // Layer 1: Side-edge tunnels + dark cave backdrop of active indoor tunnels (drawn BEHIND buses)
      for (tunnel in tunnels) {
        if (tunnel.portalX == null || tunnel.portalY == null) {
          val tGx = if (tunnel.side == TunnelSide.LEFT) -0.45f else gridCols + 0.45f
          val tGy = tunnel.row + 0.5f
          val tPos = m.isoToScreen(tGx, tGy)
          drawIsoTunnelPortal(
            tunnel = tunnel,
            center = tPos,
            cellSize = cellPx,
            textMeasurer = textMeasurer,
            textCache = tunnelBadgeTextCache,
          )
        }
      }
      for (tunnel in visibleIndoorTunnels) {
        val px = tunnel.portalX ?: continue
        val py = tunnel.portalY ?: continue
        val spawningBus = spawningByTunnelId[tunnel.id]
        val fadeAlpha =
          if (tunnel.queue.isEmpty() && spawningBus != null && spawningBus.animProgress >= 0.72f) {
            ((1f - spawningBus.animProgress) / 0.28f).coerceIn(0f, 1f)
          } else {
            1f
          }
        val tPos = m.isoToScreen(px, py)
        if (usesDirectionalGarages) {
          if (useGlossyPurpleGarages) {
            drawGlossyPurpleDirectionalTunnelBack(
              bitmap = glossyPurpleBackBitmap,
              direction = tunnel.spawnDirection,
              center = tPos,
              cellSize = cellPx,
              fadeAlpha = fadeAlpha,
            )
          } else {
            drawDirectionalIndoorGarageBack(
              direction = tunnel.spawnDirection,
              center = tPos,
              cellSize = cellPx,
              fadeAlpha = fadeAlpha,
            )
          }
        } else {
          val left = tPos.x - indoorPortalW * 0.5f
          val top = tPos.y - indoorPortalH * 0.5f
          drawImage(
            image = purpleTunnelBitmap,
            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
            dstSize = IntSize(indoorPortalW.roundToInt().coerceAtLeast(1), indoorPortalH.roundToInt().coerceAtLeast(1)),
            alpha = fadeAlpha,
          )
        }
      }

      // Layer 2: Lot vehicles (emerging tunnel buses are clipped cleanly so their rear stays inside)
      if (lotVehicles.size > 1) {
        lotVehicles.sortWith(if (isOrthographicLot) orthoComparator else isoComparator)
      }

      var tutorialTargetCenter: Offset? = null
      for (i in lotVehicles.indices) {
        val v = lotVehicles[i]
        val shakeJitter =
          if (v.shakePhase > 0f && !v.isHitWobble && v.bumpDurationSec < 0.27f) {
            sin(v.shakePhase * 28.0).toFloat() * 3.dp.toPx() * v.shakePhase
          } else {
            0f
          }
        val (sdx, sdy) =
          if (isOrthographicLot) v.effectiveDx to v.effectiveDy
          else isoScreenDirection(v.direction)
        val moveDx =
          if (v.bumpDirX != 0f || v.bumpDirY != 0f) v.bumpDirX
          else if (isOrthographicLot) v.effectiveDx else v.direction.dx
        val moveDy =
          if (v.bumpDirX != 0f || v.bumpDirY != 0f) v.bumpDirY
          else if (isOrthographicLot) v.effectiveDy else v.direction.dy
        val bx = v.x + moveDx * v.bumpOffset
        val by = v.y + moveDy * v.bumpOffset
        val basePos = m.isoToScreen(bx, by)
        val cx = basePos.x - sdy * shakeJitter
        val liftPx = v.shuffleLiftOffset * cellPx
        val cy = basePos.y + sdx * shakeJitter - liftPx

        if (v.stage == VehicleStage.SHUFFLING && v.shuffleLiftOffset > 0.005f) {
          val liftFrac = (v.shuffleLiftOffset / 0.44f).coerceIn(0f, 1f)
          drawOval(
            color = Color.Black.copy(alpha = 0.24f * liftFrac),
            topLeft = Offset(basePos.x - cellPx * 0.56f, basePos.y - cellPx * 0.26f + 3.dp.toPx()),
            size = Size(cellPx * 1.12f, cellPx * 0.52f),
          )
        }

        val srcIndoorTunnel =
          if (v.stage == VehicleStage.SPAWNING_FROM_TUNNEL && v.sourceTunnelId != null) {
            indoorById[v.sourceTunnelId]
          } else {
            null
          }

        val isRotatingNow = v.rotateAnimFromAngleDeg != null && v.rotateAnimDuration > 0f
        val rotateScaleMul =
          if (isRotatingNow) {
            val t = (v.rotateAnimElapsed / v.rotateAnimDuration).coerceIn(0f, 1f)
            1f + 0.065f * sin(t * PI).toFloat()
          } else {
            1f
          }
        val visualAngleOverride =
          if (v.shuffleRenderAngleDeg != null || isRotatingNow) v.currentVisualAngleDeg else null

        val drawThisVehicle: DrawScope.() -> Unit = {
          if (isOrthographicLot) {
            drawOrthoLotBusSprite(
              assets = assets,
              textMeasurer = textMeasurer,
              v = v,
              center = Offset(cx, cy),
              cellPx = cellPx,
              angleOverrideDeg = visualAngleOverride,
              scaleMul = rotateScaleMul,
              uprightMysteryGlyph = uprightMysteryGlyph,
            )
          } else {
            drawIsoLotBusSprite(
              assets = assets,
              textMeasurer = textMeasurer,
              v = v,
              center = Offset(cx, cy),
              cellPx = cellPx,
              angleOverrideDeg = visualAngleOverride,
            )
          }
        }

        if (srcIndoorTunnel?.portalX != null && srcIndoorTunnel.portalY != null) {
          val tCenter = m.isoToScreen(srcIndoorTunnel.portalX, srcIndoorTunnel.portalY)
          if (usesDirectionalGarages) {
            when (srcIndoorTunnel.spawnDirection) {
              Direction.UP ->
                clipRect(
                  left = 0f,
                  top = 0f,
                  right = size.width,
                  bottom = (tCenter.y + cellPx * 0.36f).coerceIn(0f, size.height),
                ) { drawThisVehicle() }
              Direction.DOWN ->
                clipRect(
                  left = 0f,
                  top = (tCenter.y - cellPx * 0.36f).coerceIn(0f, size.height),
                  right = size.width,
                  bottom = size.height,
                ) { drawThisVehicle() }
              Direction.LEFT ->
                clipRect(
                  left = 0f,
                  top = 0f,
                  right = (tCenter.x + cellPx * 0.36f).coerceIn(0f, size.width),
                  bottom = size.height,
                ) { drawThisVehicle() }
              Direction.RIGHT ->
                clipRect(
                  left = (tCenter.x - cellPx * 0.36f).coerceIn(0f, size.width),
                  top = 0f,
                  right = size.width,
                  bottom = size.height,
                ) { drawThisVehicle() }
              else -> drawThisVehicle()
            }
          } else {
            val tTop = tCenter.y - indoorPortalH * 0.5f
            val clipTopPx = (tTop + indoorPortalH * 0.52f).coerceIn(0f, size.height)
            clipRect(left = 0f, top = clipTopPx, right = size.width, bottom = size.height) {
              drawThisVehicle()
            }
          }
        } else {
          drawThisVehicle()
        }

        if (tutorialVehicleId == v.id && (v.stage == VehicleStage.IN_LOT || v.stage == VehicleStage.INTRO_SLIDING)) {
          tutorialTargetCenter = Offset(cx, cy)
        }
      }

      // Layer 3: Foreground tunnel roof & doorway arch + count badge
      for (tunnel in visibleIndoorTunnels) {
        val px = tunnel.portalX ?: continue
        val py = tunnel.portalY ?: continue
        val spawningBus = spawningByTunnelId[tunnel.id]
        val fadeAlpha =
          if (tunnel.queue.isEmpty() && spawningBus != null && spawningBus.animProgress >= 0.72f) {
            ((1f - spawningBus.animProgress) / 0.28f).coerceIn(0f, 1f)
          } else {
            1f
          }
        val tPos = m.isoToScreen(px, py)
        if (usesDirectionalGarages) {
          if (useGlossyPurpleGarages) {
            drawGlossyPurpleDirectionalTunnelShell(
              tunnel = tunnel,
              frameBitmap = glossyPurpleFrameBitmap,
              center = tPos,
              cellSize = cellPx,
              textMeasurer = textMeasurer,
              textCache = tunnelBadgeTextCache,
              fadeAlpha = fadeAlpha,
            )
          } else {
            drawDirectionalIndoorGarageShell(
              tunnel = tunnel,
              center = tPos,
              cellSize = cellPx,
              textMeasurer = textMeasurer,
              textCache = tunnelBadgeTextCache,
              fadeAlpha = fadeAlpha,
            )
          }
        } else {
          drawIndoorPurpleTunnelPortal(
            tunnel = tunnel,
            tunnelFrameBitmap = purpleTunnelFrameBitmap,
            center = tPos,
            cellSize = cellPx,
            textMeasurer = textMeasurer,
            textCache = tunnelBadgeTextCache,
            fadeAlpha = fadeAlpha,
          )
        }
      }

      tutorialTargetCenter?.let { target ->
        val rippleRadius = cellPx * (0.36f + 0.10f * handBob)
        drawCircle(
          color = Color.White.copy(alpha = 0.22f - 0.12f * handBob),
          radius = rippleRadius,
          center = target,
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.55f - 0.30f * handBob),
          radius = rippleRadius,
          center = target,
          style = Stroke(width = 1.6.dp.toPx()),
        )
        drawTutorialHand(
          handBitmap = tutorialHandBitmap,
          targetCenter = target,
          cellPx = cellPx,
          tapProgress = handBob,
        )
      }
    }
  }
}

private fun measureTunnelBadgeCount(
  textMeasurer: TextMeasurer,
  textCache: MutableMap<Long, TextLayoutResult>,
  count: Int,
  fontSizeSp: Float,
): TextLayoutResult {
  val sizeTenths = (fontSizeSp * 10f).roundToInt().toLong()
  val key = (sizeTenths shl 20) or count.toLong()
  return textCache[key]
    ?: textMeasurer.measure(
      text = count.toString(),
      style =
        TextStyle(
          fontFamily = FredokaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = (sizeTenths / 10f).sp,
          color = Color.White,
        ),
    ).also { textCache[key] = it }
}

private fun DrawScope.drawIsoTunnelPortal(
  tunnel: TunnelState,
  center: Offset,
  cellSize: Float,
  textMeasurer: TextMeasurer,
  textCache: MutableMap<Long, TextLayoutResult>,
) {
  val portalW = 24.dp.toPx()
  val portalH = cellSize * 0.92f
  val px = center.x - portalW * 0.5f
  val py = center.y - portalH * 0.5f
  val closed = tunnel.queue.isEmpty()

  drawRoundRect(
    color = if (closed) Color(0xFF7D8899) else Color(0xFFB35334),
    topLeft = Offset(px, py),
    size = Size(portalW, portalH),
    cornerRadius = CornerRadius(8.dp.toPx()),
  )
  drawRoundRect(
    color = OutlineInk,
    topLeft = Offset(px, py),
    size = Size(portalW, portalH),
    cornerRadius = CornerRadius(8.dp.toPx()),
    style = Stroke(width = 2.2.dp.toPx()),
  )
  drawRoundRect(
    color = if (closed) Color(0xFF5D6675) else Color(0xFF1A202C),
    topLeft = Offset(px + 4.dp.toPx(), py + 5.dp.toPx()),
    size = Size(portalW - 8.dp.toPx(), portalH - 10.dp.toPx()),
    cornerRadius = CornerRadius(5.dp.toPx()),
  )

  val badgeCenter = Offset(px + portalW * 0.5f, py - 2.dp.toPx())
  val badgeColor = if (closed) Color(0xFF9AA5B4) else AlertRed
  drawCircle(color = badgeColor, radius = 10.dp.toPx(), center = badgeCenter)
  drawCircle(color = Color.White, radius = 10.dp.toPx(), center = badgeCenter, style = Stroke(width = 2.dp.toPx()))
  val countLayout = measureTunnelBadgeCount(textMeasurer, textCache, tunnel.queue.size, 11f)
  drawText(
    textLayoutResult = countLayout,
    topLeft = Offset(badgeCenter.x - countLayout.size.width / 2f, badgeCenter.y - countLayout.size.height / 2f),
  )
}

private fun DrawScope.drawIndoorPurpleTunnelPortal(
  tunnel: TunnelState,
  tunnelFrameBitmap: ImageBitmap,
  center: Offset,
  cellSize: Float,
  textMeasurer: TextMeasurer,
  textCache: MutableMap<Long, TextLayoutResult>,
  fadeAlpha: Float = 1f,
) {
  val aspectH = tunnelFrameBitmap.height.toFloat() / tunnelFrameBitmap.width.toFloat().coerceAtLeast(1f)
  val portalW = cellSize * 1.66f
  val portalH = portalW * aspectH
  val left = center.x - portalW * 0.5f
  val top = center.y - portalH * 0.5f

  drawImage(
    image = tunnelFrameBitmap,
    dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
    dstSize = IntSize(portalW.roundToInt().coerceAtLeast(1), portalH.roundToInt().coerceAtLeast(1)),
    alpha = fadeAlpha,
  )

  if (tunnel.queue.isEmpty()) return

  val badgeSize = cellSize * 0.48f
  val badgeTopLeft = Offset(left - badgeSize * 0.14f, top - badgeSize * 0.08f)
  val corner = CornerRadius(badgeSize * 0.28f)
  val badgeColor = Color(0xFFE05D38)

  drawRoundRect(
    color = Color.Black.copy(alpha = 0.26f * fadeAlpha),
    topLeft = Offset(badgeTopLeft.x + 1.dp.toPx(), badgeTopLeft.y + 1.5.dp.toPx()),
    size = Size(badgeSize, badgeSize),
    cornerRadius = corner,
  )
  drawRoundRect(
    color = badgeColor.copy(alpha = fadeAlpha),
    topLeft = badgeTopLeft,
    size = Size(badgeSize, badgeSize),
    cornerRadius = corner,
  )
  drawRoundRect(
    color = Color.White.copy(alpha = fadeAlpha),
    topLeft = badgeTopLeft,
    size = Size(badgeSize, badgeSize),
    cornerRadius = corner,
    style = Stroke(width = 1.8.dp.toPx()),
  )
  drawRoundRect(
    color = OutlineInk.copy(alpha = fadeAlpha),
    topLeft = badgeTopLeft,
    size = Size(badgeSize, badgeSize),
    cornerRadius = corner,
    style = Stroke(width = 0.9.dp.toPx()),
  )

  val fontSizeSp = (cellSize * 0.29f / density).coerceIn(10f, 16f)
  val countLayout = measureTunnelBadgeCount(textMeasurer, textCache, tunnel.queue.size, fontSizeSp)
  val textTopLeft =
    Offset(
      badgeTopLeft.x + (badgeSize - countLayout.size.width) * 0.5f,
      badgeTopLeft.y + (badgeSize - countLayout.size.height) * 0.5f,
    )
  drawText(
    textLayoutResult = countLayout,
    color = OutlineInk.copy(alpha = fadeAlpha),
    topLeft = Offset(textTopLeft.x + 0.8.dp.toPx(), textTopLeft.y + 0.8.dp.toPx()),
  )
  drawText(
    textLayoutResult = countLayout,
    alpha = fadeAlpha,
    topLeft = textTopLeft,
  )
}

private fun DrawScope.drawDirectionalIndoorGarageBack(
  direction: Direction,
  center: Offset,
  cellSize: Float,
  fadeAlpha: Float = 1f,
) {
  val isHoriz = direction == Direction.LEFT || direction == Direction.RIGHT
  val domeW = cellSize * (if (isHoriz) 1.32f else 1.38f)
  val domeH = cellSize * (if (isHoriz) 1.34f else 1.24f)
  val left = center.x - domeW * 0.5f
  val top = center.y - domeH * 0.5f

  // Soft ground drop shadow beneath garage footprint
  drawRoundRect(
    color = Color(0xFF1F2A44).copy(alpha = 0.24f * fadeAlpha),
    topLeft = Offset(left - 1.dp.toPx(), top + 2.5.dp.toPx()),
    size = Size(domeW + 2.dp.toPx(), domeH + 2.dp.toPx()),
    cornerRadius = CornerRadius(domeW * 0.22f),
  )

  // Deep dark doorway cavity behind emerging bus rear
  val cavInsetX = domeW * 0.14f
  val cavInsetY = domeH * 0.14f
  val cavLeft =
    when (direction) {
      Direction.LEFT -> left - cellSize * 0.04f
      Direction.RIGHT -> left + domeW * 0.26f
      else -> left + cavInsetX
    }
  val cavTop =
    when (direction) {
      Direction.UP -> top - cellSize * 0.04f
      Direction.DOWN -> top + domeH * 0.26f
      else -> top + cavInsetY
    }
  val cavW =
    when (direction) {
      Direction.LEFT, Direction.RIGHT -> domeW * 0.72f
      else -> domeW - cavInsetX * 2f
    }
  val cavH =
    when (direction) {
      Direction.UP, Direction.DOWN -> domeH * 0.72f
      else -> domeH - cavInsetY * 2f
    }
  drawRoundRect(
    color = Color(0xFF101521).copy(alpha = fadeAlpha),
    topLeft = Offset(cavLeft, cavTop),
    size = Size(cavW, cavH),
    cornerRadius = CornerRadius(cellSize * 0.18f),
  )
}

private fun DrawScope.drawDirectionalIndoorGarageShell(
  tunnel: TunnelState,
  center: Offset,
  cellSize: Float,
  textMeasurer: TextMeasurer,
  textCache: MutableMap<Long, TextLayoutResult>,
  fadeAlpha: Float = 1f,
) {
  val dir = tunnel.spawnDirection
  val isHoriz = dir == Direction.LEFT || dir == Direction.RIGHT
  val domeW = cellSize * (if (isHoriz) 1.32f else 1.38f)
  val domeH = cellSize * (if (isHoriz) 1.34f else 1.24f)
  val left = center.x - domeW * 0.5f
  val top = center.y - domeH * 0.5f

  // Match exact screenshot colors: Top/Left icy-white, Right/Bottom soft periwinkle-lavender
  val isLavenderTint = dir == Direction.RIGHT || dir == Direction.DOWN
  val highlightCol = (if (isLavenderTint) Color(0xFFDCE2FA) else Color(0xFFF8FAFF)).copy(alpha = fadeAlpha)
  val midCol = (if (isLavenderTint) Color(0xFFA7B0DF) else Color(0xFFD5E0F7)).copy(alpha = fadeAlpha)
  val shadowCol = (if (isLavenderTint) Color(0xFF7B84BA) else Color(0xFF9AAAD8)).copy(alpha = fadeAlpha)
  val rimCol = (if (isLavenderTint) Color(0xFF5A6398) else Color(0xFF6E7DAE)).copy(alpha = fadeAlpha)

  // Draw directional 2.5D roof dome leaving doorway mouth open on `dir` side
  when (dir) {
    Direction.UP -> {
      val lipY = top + domeH * 0.14f
      // Side pillars flanking upper mouth
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(midCol, shadowCol),
            startY = top + domeH * 0.04f,
            endY = top + domeH,
          ),
        topLeft = Offset(left, top + domeH * 0.04f),
        size = Size(domeW, domeH * 0.96f),
        cornerRadius = CornerRadius(domeW * 0.24f),
      )
      drawRoundRect(
        color = rimCol,
        topLeft = Offset(left, top + domeH * 0.04f),
        size = Size(domeW, domeH * 0.96f),
        cornerRadius = CornerRadius(domeW * 0.24f),
        style = Stroke(width = 1.2.dp.toPx()),
      )
      // Dark arched mouth opening UP
      drawRoundRect(
        color = Color(0xFF101521).copy(alpha = fadeAlpha),
        topLeft = Offset(left + domeW * 0.14f, top - cellSize * 0.04f),
        size = Size(domeW * 0.72f, domeH * 0.34f),
        cornerRadius = CornerRadius(cellSize * 0.16f),
      )
      // Top-down curved icy-white roof starting cleanly below the doorway lip
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(highlightCol, midCol, shadowCol),
            startY = lipY,
            endY = top + domeH - 1.5.dp.toPx(),
          ),
        topLeft = Offset(left + 1.5.dp.toPx(), lipY),
        size = Size(domeW - 3.dp.toPx(), domeH * 0.84f),
        cornerRadius = CornerRadius(domeW * 0.20f),
      )
      // Soft top sheen highlight bar near doorway rim
      drawRoundRect(
        color = Color.White.copy(alpha = 0.78f * fadeAlpha),
        topLeft = Offset(left + domeW * 0.12f, lipY + domeH * 0.04f),
        size = Size(domeW * 0.76f, domeH * 0.18f),
        cornerRadius = CornerRadius(domeW * 0.12f),
      )
    }

    Direction.DOWN -> {
      val roofH = domeH * 0.62f
      // Base periwinkle shell
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(highlightCol, midCol, shadowCol),
            startY = top,
            endY = top + domeH,
          ),
        topLeft = Offset(left, top),
        size = Size(domeW, domeH * 0.96f),
        cornerRadius = CornerRadius(domeW * 0.24f),
      )
      drawRoundRect(
        color = rimCol,
        topLeft = Offset(left, top),
        size = Size(domeW, domeH * 0.96f),
        cornerRadius = CornerRadius(domeW * 0.24f),
        style = Stroke(width = 1.2.dp.toPx()),
      )
      // Dark arched tunnel mouth on the bottom face
      val mouthW = domeW * 0.68f
      val mouthH = domeH * 0.56f
      val mouthLeft = center.x - mouthW * 0.5f
      val mouthTop = top + domeH * 0.44f
      drawRoundRect(
        color = Color(0xFF101521).copy(alpha = fadeAlpha),
        topLeft = Offset(mouthLeft, mouthTop),
        size = Size(mouthW, mouthH),
        cornerRadius = CornerRadius(mouthW * 0.34f),
      )
      // Highlighted hood ridge above the arch
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(highlightCol, midCol),
            startY = top + 1.5.dp.toPx(),
            endY = top + roofH,
          ),
        topLeft = Offset(left + domeW * 0.08f, top + 1.5.dp.toPx()),
        size = Size(domeW * 0.84f, roofH * 0.68f),
        cornerRadius = CornerRadius(domeW * 0.18f),
      )
    }

    Direction.LEFT -> {
      // Base icy shell
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(highlightCol, midCol, shadowCol),
            startY = top,
            endY = top + domeH,
          ),
        topLeft = Offset(left + domeW * 0.04f, top),
        size = Size(domeW * 0.96f, domeH),
        cornerRadius = CornerRadius(domeH * 0.24f),
      )
      drawRoundRect(
        color = rimCol,
        topLeft = Offset(left + domeW * 0.04f, top),
        size = Size(domeW * 0.96f, domeH),
        cornerRadius = CornerRadius(domeH * 0.24f),
        style = Stroke(width = 1.2.dp.toPx()),
      )
      // Dark arched mouth opening LEFT
      val mouthW = domeW * 0.42f
      val mouthH = domeH * 0.70f
      drawRoundRect(
        color = Color(0xFF101521).copy(alpha = fadeAlpha),
        topLeft = Offset(left - cellSize * 0.04f, center.y - mouthH * 0.5f),
        size = Size(mouthW, mouthH),
        cornerRadius = CornerRadius(mouthW * 0.38f),
      )
      // Rightward-sloping icy roof dome (covers center + right side of garage, leaving mouth open)
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.92f * fadeAlpha), midCol, shadowCol),
            startY = top + 2.dp.toPx(),
            endY = top + domeH - 2.dp.toPx(),
          ),
        topLeft = Offset(left + domeW * 0.24f, top + 2.dp.toPx()),
        size = Size(domeW * 0.72f, domeH - 4.dp.toPx()),
        cornerRadius = CornerRadius(domeH * 0.22f),
      )
      // Subtle arch collar highlight along the left lip
      drawRoundRect(
        color = rimCol.copy(alpha = 0.55f * fadeAlpha),
        topLeft = Offset(left + domeW * 0.23f, top + 2.dp.toPx()),
        size = Size(domeW * 0.10f, domeH - 4.dp.toPx()),
        cornerRadius = CornerRadius(domeW * 0.05f),
      )
    }

    Direction.RIGHT -> {
      // Base lavender-periwinkle shell
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(highlightCol, midCol, shadowCol),
            startY = top,
            endY = top + domeH,
          ),
        topLeft = Offset(left, top),
        size = Size(domeW * 0.96f, domeH),
        cornerRadius = CornerRadius(domeH * 0.24f),
      )
      drawRoundRect(
        color = rimCol,
        topLeft = Offset(left, top),
        size = Size(domeW * 0.96f, domeH),
        cornerRadius = CornerRadius(domeH * 0.24f),
        style = Stroke(width = 1.2.dp.toPx()),
      )
      // Dark arched mouth opening RIGHT
      val mouthW = domeW * 0.42f
      val mouthH = domeH * 0.70f
      drawRoundRect(
        color = Color(0xFF101521).copy(alpha = fadeAlpha),
        topLeft = Offset(left + domeW - mouthW + cellSize * 0.04f, center.y - mouthH * 0.5f),
        size = Size(mouthW, mouthH),
        cornerRadius = CornerRadius(mouthW * 0.38f),
      )
      // Leftward roof dome covering left/center of garage
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(highlightCol, midCol, shadowCol),
            startY = top + 2.dp.toPx(),
            endY = top + domeH - 2.dp.toPx(),
          ),
        topLeft = Offset(left + domeW * 0.04f, top + 2.dp.toPx()),
        size = Size(domeW * 0.72f, domeH - 4.dp.toPx()),
        cornerRadius = CornerRadius(domeH * 0.22f),
      )
      drawRoundRect(
        color = rimCol.copy(alpha = 0.55f * fadeAlpha),
        topLeft = Offset(left + domeW * 0.67f, top + 2.dp.toPx()),
        size = Size(domeW * 0.10f, domeH - 4.dp.toPx()),
        cornerRadius = CornerRadius(domeW * 0.05f),
      )
    }

    else -> {}
  }

  if (tunnel.queue.isEmpty()) return

  // Square orange count badge matching Screenshot_2026_1201_122549_25d1e107.png
  val badgeSize = cellSize * 0.48f
  val badgeCenter =
    when (dir) {
      Direction.UP -> Offset(left + domeW * 0.88f, top + domeH * 0.06f)
      Direction.LEFT -> Offset(left + domeW * 0.28f, top - badgeSize * 0.12f)
      Direction.RIGHT -> Offset(left + domeW * 0.48f, center.y)
      Direction.DOWN -> Offset(left + domeW * 0.12f, top + domeH * 0.04f)
      else -> Offset(left + domeW * 0.12f, top + domeH * 0.04f)
    }
  val outerSize = badgeSize * 1.18f
  val outerTopLeft = Offset(badgeCenter.x - outerSize * 0.5f, badgeCenter.y - outerSize * 0.5f)
  val badgeTopLeft = Offset(badgeCenter.x - badgeSize * 0.5f, badgeCenter.y - badgeSize * 0.5f)
  val outerCorner = CornerRadius(outerSize * 0.22f)
  val innerCorner = CornerRadius(badgeSize * 0.20f)

  drawRoundRect(
    color = Color.Black.copy(alpha = 0.26f * fadeAlpha),
    topLeft = Offset(outerTopLeft.x + 1.dp.toPx(), outerTopLeft.y + 1.5.dp.toPx()),
    size = Size(outerSize, outerSize),
    cornerRadius = outerCorner,
  )
  drawRoundRect(
    color = Color(0xFFE0E7F4).copy(alpha = fadeAlpha),
    topLeft = outerTopLeft,
    size = Size(outerSize, outerSize),
    cornerRadius = outerCorner,
  )
  drawRoundRect(
    color = Color(0xFF6B7AA0).copy(alpha = fadeAlpha),
    topLeft = outerTopLeft,
    size = Size(outerSize, outerSize),
    cornerRadius = outerCorner,
    style = Stroke(width = 1.dp.toPx()),
  )
  drawRoundRect(
    color = Color(0xFFD85B34).copy(alpha = fadeAlpha),
    topLeft = badgeTopLeft,
    size = Size(badgeSize, badgeSize),
    cornerRadius = innerCorner,
  )

  val fontSizeSp = (cellSize * 0.29f / density).coerceIn(10f, 16f)
  val countLayout = measureTunnelBadgeCount(textMeasurer, textCache, tunnel.queue.size, fontSizeSp)
  val textTopLeft =
    Offset(
      badgeCenter.x - countLayout.size.width * 0.5f,
      badgeCenter.y - countLayout.size.height * 0.5f,
    )
  drawText(
    textLayoutResult = countLayout,
    color = OutlineInk.copy(alpha = fadeAlpha),
    topLeft = Offset(textTopLeft.x + 0.8.dp.toPx(), textTopLeft.y + 0.8.dp.toPx()),
  )
  drawText(
    textLayoutResult = countLayout,
    alpha = fadeAlpha,
    topLeft = textTopLeft,
  )
}

private fun glossyPurpleRotationDeg(direction: Direction): Float =
  when (direction) {
    Direction.LEFT -> 90f
    Direction.RIGHT -> -90f
    Direction.UP -> 180f
    else -> 0f
  }

private fun DrawScope.drawGlossyPurpleDirectionalTunnelBack(
  bitmap: ImageBitmap,
  direction: Direction,
  center: Offset,
  cellSize: Float,
  fadeAlpha: Float = 1f,
) {
  val aspectH = bitmap.height.toFloat() / bitmap.width.toFloat().coerceAtLeast(1f)
  val portalW = cellSize * 1.38f
  val portalH = portalW * aspectH
  val left = center.x - portalW * 0.5f
  val top = center.y - portalH * 0.5f

  withTransform({
    rotate(degrees = glossyPurpleRotationDeg(direction), pivot = center)
  }) {
    drawImage(
      image = bitmap,
      dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
      dstSize = IntSize(portalW.roundToInt().coerceAtLeast(1), portalH.roundToInt().coerceAtLeast(1)),
      alpha = fadeAlpha,
      filterQuality = FilterQuality.High,
    )
  }
}

private fun DrawScope.drawGlossyPurpleDirectionalTunnelShell(
  tunnel: TunnelState,
  frameBitmap: ImageBitmap,
  center: Offset,
  cellSize: Float,
  textMeasurer: TextMeasurer,
  textCache: MutableMap<Long, TextLayoutResult>,
  fadeAlpha: Float = 1f,
) {
  val dir = tunnel.spawnDirection
  val aspectH = frameBitmap.height.toFloat() / frameBitmap.width.toFloat().coerceAtLeast(1f)
  val portalW = cellSize * 1.38f
  val portalH = portalW * aspectH
  val left = center.x - portalW * 0.5f
  val top = center.y - portalH * 0.5f

  withTransform({
    rotate(degrees = glossyPurpleRotationDeg(dir), pivot = center)
  }) {
    drawImage(
      image = frameBitmap,
      dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
      dstSize = IntSize(portalW.roundToInt().coerceAtLeast(1), portalH.roundToInt().coerceAtLeast(1)),
      alpha = fadeAlpha,
      filterQuality = FilterQuality.High,
    )
  }

  if (tunnel.queue.isEmpty()) return

  val badgeSize = cellSize * 0.46f
  val badgeCenter =
    when (dir) {
      Direction.LEFT -> Offset(center.x - portalH * 0.24f, center.y - portalW * 0.48f)
      Direction.RIGHT -> Offset(center.x - portalH * 0.12f, center.y)
      Direction.UP -> Offset(center.x + portalW * 0.36f, center.y - portalH * 0.38f)
      else -> Offset(center.x - portalW * 0.36f, center.y - portalH * 0.38f)
    }
  val outerSize = badgeSize * 1.18f
  val outerTopLeft = Offset(badgeCenter.x - outerSize * 0.5f, badgeCenter.y - outerSize * 0.5f)
  val badgeTopLeft = Offset(badgeCenter.x - badgeSize * 0.5f, badgeCenter.y - badgeSize * 0.5f)
  val outerCorner = CornerRadius(outerSize * 0.22f)
  val innerCorner = CornerRadius(badgeSize * 0.20f)

  drawRoundRect(
    color = Color.Black.copy(alpha = 0.26f * fadeAlpha),
    topLeft = Offset(outerTopLeft.x + 1.dp.toPx(), outerTopLeft.y + 1.5.dp.toPx()),
    size = Size(outerSize, outerSize),
    cornerRadius = outerCorner,
  )
  drawRoundRect(
    color = Color.White.copy(alpha = fadeAlpha),
    topLeft = outerTopLeft,
    size = Size(outerSize, outerSize),
    cornerRadius = outerCorner,
  )
  drawRoundRect(
    color = Color(0xFF7B219F).copy(alpha = fadeAlpha),
    topLeft = outerTopLeft,
    size = Size(outerSize, outerSize),
    cornerRadius = outerCorner,
    style = Stroke(width = 1.dp.toPx()),
  )
  drawRoundRect(
    color = Color(0xFFE05D38).copy(alpha = fadeAlpha),
    topLeft = badgeTopLeft,
    size = Size(badgeSize, badgeSize),
    cornerRadius = innerCorner,
  )

  val fontSizeSp = (cellSize * 0.28f / density).coerceIn(10f, 16f)
  val countLayout = measureTunnelBadgeCount(textMeasurer, textCache, tunnel.queue.size, fontSizeSp)
  val textTopLeft =
    Offset(
      badgeCenter.x - countLayout.size.width * 0.5f,
      badgeCenter.y - countLayout.size.height * 0.5f,
    )
  drawText(
    textLayoutResult = countLayout,
    color = OutlineInk.copy(alpha = fadeAlpha),
    topLeft = Offset(textTopLeft.x + 0.8.dp.toPx(), textTopLeft.y + 0.8.dp.toPx()),
  )
  drawText(
    textLayoutResult = countLayout,
    alpha = fadeAlpha,
    topLeft = textTopLeft,
  )
}

private fun DrawScope.drawIsoLotBusSprite(
  assets: AssetManager,
  textMeasurer: TextMeasurer,
  v: VehicleEntity,
  center: Offset,
  cellPx: Float,
  angleOverrideDeg: Float? = null,
) {
  val isShuffleSpin = v.colorShuffleFlashTimer > 0f
  val shuffleP =
    if (isShuffleSpin) (1f - (v.colorShuffleFlashTimer / COLOR_SHUFFLE_FLASH_DURATION)).coerceIn(0f, 1f)
    else 0f
  val shuffleEased = shuffleP * shuffleP * (3f - 2f * shuffleP)
  val shuffleSpinDeg = if (isShuffleSpin) shuffleEased * 360f else 0f
  val shuffleScaleMul = if (isShuffleSpin) 1f + 0.14f * sin(shuffleP * PI).toFloat() else 1f
  val displayColor =
    if (isShuffleSpin && shuffleP < 0.5f) (v.colorShufflePrevColor ?: v.color)
    else v.color

  val normAngle = angleOverrideDeg?.let { ((it % 360f) + 360f) % 360f }
  val (view, quadrantCenterDeg) =
    if (normAngle == null) {
      isoViewForDirection(v.direction) to v.direction.angleDeg
    } else {
      when {
        normAngle >= 315f || normAngle < 45f -> BusView.ISO_1 to 0f
        normAngle < 135f -> BusView.ISO_2 to 90f
        normAngle < 225f -> BusView.ISO_3 to 180f
        else -> BusView.ISO_4 to 270f
      }
    }
  val residualDeg =
    if (normAngle == null) 0f
    else (((normAngle - quadrantCenterDeg + 540f) % 360f) - 180f) * 0.55f

  val sprite = assets.getBestIsoBusSprite(displayColor, view)
  if (sprite == null) {
    drawMissingAssetError(textMeasurer, "Missing bus_${displayColor.assetKey}", center, fontSizeSp = 8f)
    return
  }

  // Exact uniform cell-space scale matching IsoProjection.PX_PER_CELL inside SPRITE_SIZE_PX
  val drawSize = cellPx * (IsoProjection.SPRITE_SIZE_PX / IsoProjection.PX_PER_CELL) * v.squashFactor * shuffleScaleMul

  val totalRotateDeg = residualDeg + v.hitWobbleTiltDeg + shuffleSpinDeg
  withTransform({
    if (totalRotateDeg != 0f) {
      rotate(degrees = totalRotateDeg, pivot = center)
    }
  }) {
    drawImage(
      image = sprite,
      dstOffset = IntOffset((center.x - drawSize * 0.5f).roundToInt(), (center.y - drawSize * 0.5f).roundToInt()),
      dstSize = IntSize(drawSize.roundToInt().coerceAtLeast(1), drawSize.roundToInt().coerceAtLeast(1)),
      filterQuality = FilterQuality.High,
    )
  }

  if (v.flashRedTimer > 0f) {
    drawOval(
      color = AlertRed.copy(alpha = 0.42f),
      topLeft = Offset(center.x - cellPx * 0.72f, center.y - cellPx * 0.52f),
      size = Size(cellPx * 1.44f, cellPx * 1.04f),
    )
    drawOval(
      color = Color.White.copy(alpha = 0.88f),
      topLeft = Offset(center.x - cellPx * 0.72f, center.y - cellPx * 0.52f),
      size = Size(cellPx * 1.44f, cellPx * 1.04f),
      style = Stroke(width = 2.dp.toPx()),
    )
  }

  if (isShuffleSpin) {
    val sheenAlpha = sin(shuffleP * PI).toFloat() * 0.48f
    val wFlash = cellPx * 1.38f * shuffleScaleMul
    val hFlash = cellPx * 0.96f * shuffleScaleMul
    withTransform({
      if (shuffleSpinDeg != 0f) rotate(degrees = shuffleSpinDeg, pivot = center)
    }) {
      drawOval(
        color = Color.White.copy(alpha = sheenAlpha * 0.52f),
        topLeft = Offset(center.x - wFlash * 0.5f, center.y - hFlash * 0.5f),
        size = Size(wFlash, hFlash),
      )
      drawOval(
        color = Color(0xFFFFF6C2).copy(alpha = sheenAlpha * 0.95f),
        topLeft = Offset(center.x - wFlash * 0.5f, center.y - hFlash * 0.5f),
        size = Size(wFlash, hFlash),
        style = Stroke(width = 1.8.dp.toPx()),
      )
    }
  }
}

private fun DrawScope.drawOrthoLotBusSprite(
  assets: AssetManager,
  textMeasurer: TextMeasurer,
  v: VehicleEntity,
  center: Offset,
  cellPx: Float,
  angleOverrideDeg: Float? = null,
  lengthOverrideCells: Float? = null,
  widthOverrideCells: Float? = null,
  scaleMul: Float = 1f,
  alpha: Float = 1f,
  uprightMysteryGlyph: Boolean = true,
) {
  val isShuffleSpin = v.colorShuffleFlashTimer > 0f
  val shuffleP =
    if (isShuffleSpin) (1f - (v.colorShuffleFlashTimer / COLOR_SHUFFLE_FLASH_DURATION)).coerceIn(0f, 1f)
    else 0f
  val shuffleEased = shuffleP * shuffleP * (3f - 2f * shuffleP)
  val shuffleSpinDeg = if (isShuffleSpin) shuffleEased * 360f else 0f
  val shuffleScaleMul = if (isShuffleSpin) 1f + 0.14f * sin(shuffleP * PI).toFloat() else 1f
  val displayColor =
    if (isShuffleSpin && shuffleP < 0.5f) (v.colorShufflePrevColor ?: v.color)
    else v.color

  val renderAngle = (angleOverrideDeg ?: v.effectiveAngleDeg) + shuffleSpinDeg
  val normAngle = ((renderAngle % 360f) + 360f) % 360f
  val qAngle = (((normAngle / 15f).roundToInt() * 15) % 360).toFloat()
  val residualDeg = ((normAngle - qAngle + 540f) % 360f) - 180f
  val sprite =
    assets.getOrthoBusSprite(
      color = displayColor,
      angleDeg = qAngle,
      lengthInCells = lengthOverrideCells ?: v.lengthInCells,
      widthInCells = widthOverrideCells ?: v.widthInCells,
      isMystery = v.isMystery,
      uprightMysteryGlyph = uprightMysteryGlyph,
      isRotate = v.isRotate,
    )
  val drawSize =
    cellPx * (com.example.game.OrthoProjection.SPRITE_SIZE_PX / com.example.game.OrthoProjection.PX_PER_CELL) *
      v.squashFactor * scaleMul * shuffleScaleMul

  val totalRotateDeg = residualDeg + v.hitWobbleTiltDeg
  withTransform({
    if (totalRotateDeg != 0f) {
      rotate(degrees = totalRotateDeg, pivot = center)
    }
  }) {
    drawImage(
      image = sprite,
      dstOffset = IntOffset((center.x - drawSize * 0.5f).roundToInt(), (center.y - drawSize * 0.5f).roundToInt()),
      dstSize = IntSize(drawSize.roundToInt().coerceAtLeast(1), drawSize.roundToInt().coerceAtLeast(1)),
      alpha = alpha,
      filterQuality = FilterQuality.High,
    )
  }

  if (v.flashRedTimer > 0f) {
    val fw = v.lengthInCells * cellPx * 0.94f
    val fh = v.widthInCells * cellPx * 0.94f
    withTransform({
      translate(center.x, center.y)
      rotate(renderAngle, pivot = Offset.Zero)
    }) {
      drawRoundRect(
        color = AlertRed.copy(alpha = 0.45f),
        topLeft = Offset(-fw * 0.5f, -fh * 0.5f),
        size = Size(fw, fh),
        cornerRadius = CornerRadius(fh * 0.25f),
      )
      drawRoundRect(
        color = Color.White.copy(alpha = 0.88f),
        topLeft = Offset(-fw * 0.5f, -fh * 0.5f),
        size = Size(fw, fh),
        cornerRadius = CornerRadius(fh * 0.25f),
        style = Stroke(width = 2.dp.toPx()),
      )
    }
  }

  if (isShuffleSpin) {
    val sheenAlpha = sin(shuffleP * PI).toFloat() * 0.48f
    val fw = v.lengthInCells * cellPx * 0.94f * shuffleScaleMul
    val fh = v.widthInCells * cellPx * 0.94f * shuffleScaleMul
    withTransform({
      translate(center.x, center.y)
      rotate(renderAngle, pivot = Offset.Zero)
    }) {
      drawRoundRect(
        color = Color.White.copy(alpha = sheenAlpha * 0.46f),
        topLeft = Offset(-fw * 0.5f, -fh * 0.5f),
        size = Size(fw, fh),
        cornerRadius = CornerRadius(fh * 0.25f),
      )
      drawRoundRect(
        color = Color(0xFFFFF6C2).copy(alpha = sheenAlpha * 0.92f),
        topLeft = Offset(-fw * 0.5f, -fh * 0.5f),
        size = Size(fw, fh),
        cornerRadius = CornerRadius(fh * 0.25f),
        style = Stroke(width = 1.8.dp.toPx()),
      )
    }
  }
}

private fun DrawScope.drawTunnelPortal(
  tunnel: TunnelState,
  originX: Float,
  originY: Float,
  boardW: Float,
  cellSize: Float,
  textMeasurer: TextMeasurer,
) {
  val isLeft = tunnel.side == TunnelSide.LEFT
  val portalW = 24.dp.toPx()
  val portalH = cellSize * 0.86f
  val px = if (isLeft) originX - portalW + 4.dp.toPx() else originX + boardW - 4.dp.toPx()
  val py = originY + (tunnel.row + 0.5f) * cellSize - portalH * 0.5f
  val closed = tunnel.queue.isEmpty()

  drawRoundRect(
    color = if (closed) Color(0xFF7D8899) else Color(0xFFB35334),
    topLeft = Offset(px, py),
    size = Size(portalW, portalH),
    cornerRadius = CornerRadius(8.dp.toPx()),
  )
  drawRoundRect(
    color = OutlineInk,
    topLeft = Offset(px, py),
    size = Size(portalW, portalH),
    cornerRadius = CornerRadius(8.dp.toPx()),
    style = Stroke(width = 2.2.dp.toPx()),
  )
  drawRoundRect(
    color = if (closed) Color(0xFF5D6675) else Color(0xFF1A202C),
    topLeft = Offset(px + 4.dp.toPx(), py + 5.dp.toPx()),
    size = Size(portalW - 8.dp.toPx(), portalH - 10.dp.toPx()),
    cornerRadius = CornerRadius(5.dp.toPx()),
  )

  val badgeCenter = Offset(px + portalW * 0.5f, py - 2.dp.toPx())
  val badgeColor = if (closed) Color(0xFF9AA5B4) else AlertRed
  drawCircle(color = badgeColor, radius = 10.dp.toPx(), center = badgeCenter)
  drawCircle(color = Color.White, radius = 10.dp.toPx(), center = badgeCenter, style = Stroke(width = 2.dp.toPx()))
  val countLayout =
    textMeasurer.measure(
      text = tunnel.queue.size.toString(),
      style =
        TextStyle(
          fontFamily = FredokaFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = Color.White,
        ),
    )
  drawText(
    textLayoutResult = countLayout,
    topLeft = Offset(badgeCenter.x - countLayout.size.width / 2f, badgeCenter.y - countLayout.size.height / 2f),
  )
}

private fun seatColsForCapacity(capacity: Int): Int =
  if (capacity <= 24) 3 else 4

/**
 * Draws the open-top bus body centered at (0,0) inside the current Canvas transform:
 * - Opening grows from center in 0.25s up to 80% of bus width x 72% of roof length (leaving front windshield crisp).
 * - Rim in the bus's LIGHT shade, interior filled with the bus's MAIN color (never black/navy).
 * - 10 rows x 4 seats = 40 exact seats in the bus's DARK shade at 45% opacity.
 * - Boarded passenger heads fill row-by-row, left-to-right with matching 3D glossy chibi heads.
 */
private fun DrawScope.drawOpenTopBusBody(
  topSprite: ImageBitmap,
  passengerSprite: ImageBitmap?,
  vehicle: VehicleEntity,
  drawW: Float,
  drawH: Float,
  inFlightTowardRoof: Int = 0,
  alpha: Float = 1f,
  sunOpenWFrac: Float = 0.797f,
  sunOpenHFrac: Float = 0.771f,
  sunOpenCenterYFrac: Float = -0.048f,
) {
  drawImage(
    image = topSprite,
    dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
    dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
    alpha = alpha,
    filterQuality = FilterQuality.High,
  )

  val open = vehicle.roofOpenProgress.coerceIn(0f, 1f)
  if (open <= 0.05f) return

  val remainingToLand = (vehicle.capacity - vehicle.boardedCount).coerceAtLeast(0)
  val effectiveRemaining = (vehicle.capacity - vehicle.reservedCount).coerceAtLeast(0)
  val visibleHeads =
    if (inFlightTowardRoof > 0) {
      (vehicle.capacity - effectiveRemaining - inFlightTowardRoof).coerceIn(0, vehicle.capacity)
    } else {
      (vehicle.capacity - remainingToLand).coerceIn(0, vehicle.capacity)
    }

  val fullOpenW = drawW * sunOpenWFrac
  val fullOpenH = drawH * sunOpenHFrac
  val openCenterY = drawH * sunOpenCenterYFrac
  val fullTop = openCenterY - fullOpenH * 0.5f
  val fullLeft = -fullOpenW * 0.5f

  val curW = (fullOpenW * open).coerceAtLeast(2f)
  val curH = (fullOpenH * open).coerceAtLeast(2f)
  val curLeft = -curW * 0.5f
  val curTop = openCenterY - curH * 0.5f
  val cornerRadius = CornerRadius(min(curW, fullOpenW) * 0.14f)

  val style = Passenger3DStyleCache.get(vehicle.color)

  // Recessed cabin interior shaded gently in the bus's matching hue so bright 3D heads pop cleanly with zero dark border
  drawRoundRect(
    brush =
      Brush.verticalGradient(
        colors =
          listOf(
            style.sunTopColor.copy(alpha = style.sunTopColor.alpha * alpha),
            style.sunMidColor.copy(alpha = style.sunMidColor.alpha * alpha),
            style.sunBotColor.copy(alpha = style.sunBotColor.alpha * alpha),
          ),
        startY = curTop,
        endY = curTop + curH,
      ),
    topLeft = Offset(curLeft, curTop),
    size = Size(curW, curH),
    cornerRadius = cornerRadius,
  )

  val seatCols = seatColsForCapacity(vehicle.capacity)
  val rows = ((vehicle.capacity + seatCols - 1) / seatCols).coerceAtLeast(1)
  val padX = fullOpenW * 0.035f
  val padY = fullOpenH * 0.030f
  val usableW = (fullOpenW - padX * 2f).coerceAtLeast(4f)
  val usableH = (fullOpenH - padY * 2f).coerceAtLeast(4f)
  val colPitch = usableW / seatCols.toFloat()
  val rowPitch = usableH / rows.toFloat()

  if (open > 0.20f) {
    // Smooth, luminous, borderless 3D seated passenger heads (3-per-row for 16/24, 4-per-row for 40)
    val headR = min(colPitch * 0.45f, rowPitch * 0.55f).coerceAtLeast(2.0f)
    val seatWellW = colPitch * 0.78f
    val seatWellH = rowPitch * 0.74f
    val seatWellCorner = CornerRadius(min(seatWellW, seatWellH) * 0.24f)
    val seatWellStroke = Stroke(width = (headR * 0.12f).coerceAtLeast(0.7f))
    val busHeadScale = headR / 44f
    val busHeadDrawSize = (96f * busHeadScale).roundToInt().coerceAtLeast(1)

    clipRect(
      left = curLeft + 0.8f,
      top = curTop + 0.8f,
      right = curLeft + curW - 0.8f,
      bottom = curTop + curH - 0.8f,
    ) {
      val gridStartX = fullLeft + padX + colPitch * 0.5f
      val gridStartY = fullTop + padY + rowPitch * 0.5f
      var seatIdx = 0
      for (r in 0 until rows) {
        val sy = gridStartY + r * rowPitch
        val seatsInThisRow =
          if (r == rows - 1 && vehicle.capacity % seatCols != 0) {
            vehicle.capacity % seatCols
          } else {
            seatCols
          }
        val rowStartX =
          if (seatsInThisRow < seatCols) {
            fullLeft + (fullOpenW - (seatsInThisRow - 1) * colPitch) * 0.5f
          } else {
            gridStartX
          }

        for (c in 0 until seatsInThisRow) {
          if (seatIdx >= vehicle.capacity) break
          val sx = rowStartX + c * colPitch

          if (seatIdx >= visibleHeads) {
            // Crisp recessed empty seat indent
            drawRoundRect(
              color = style.seatWellFill.copy(alpha = style.seatWellFill.alpha * alpha),
              topLeft = Offset(sx - seatWellW * 0.5f, sy - seatWellH * 0.5f),
              size = Size(seatWellW, seatWellH),
              cornerRadius = seatWellCorner,
            )
            drawRoundRect(
              color = style.seatWellBorder.copy(alpha = style.seatWellBorder.alpha * alpha),
              topLeft = Offset(sx - seatWellW * 0.5f, sy - seatWellH * 0.5f),
              size = Size(seatWellW, seatWellH),
              cornerRadius = seatWellCorner,
              style = seatWellStroke,
            )
          } else {
            // 1. Soft hue-matched seated shoulders tucked cleanly beneath the head
            val shW = headR * 1.48f
            val shH = headR * 0.72f
            val shTop = sy + headR * 0.16f
            drawOval(
              color = style.shoulderColor.copy(alpha = style.shoulderColor.alpha * alpha),
              topLeft = Offset(sx - shW * 0.5f, shTop),
              size = Size(shW, shH),
            )

            // 2. Imported Three.js SphereGeometry(0.075) 3D seated passenger head
            val headCenterY = sy - headR * 0.06f
            if (passengerSprite != null) {
              drawImage(
                image = passengerSprite,
                dstOffset =
                  IntOffset(
                    (sx - 48f * busHeadScale).roundToInt(),
                    (headCenterY - 48f * busHeadScale).roundToInt(),
                  ),
                dstSize = IntSize(busHeadDrawSize, busHeadDrawSize),
                alpha = alpha,
                filterQuality = FilterQuality.High,
              )
            }
          }
          seatIdx++
        }
      }
    }
  }

  // Soft matching sunroof bezel rim
  drawRoundRect(
    color = vehicle.color.roofLight.copy(alpha = 0.62f * alpha),
    topLeft = Offset(curLeft, curTop),
    size = Size(curW, curH),
    cornerRadius = cornerRadius,
    style = Stroke(width = (colPitch * 0.14f).coerceAtLeast(1.0.dp.toPx())),
  )
}

/**
 * Draws a 1x2 (vertical) or 2x1 (horizontal) straight lattice bus with 4-6px neighbor gaps.
 */
private fun DrawScope.drawLotVehicleSprite(
  assets: AssetManager,
  textMeasurer: TextMeasurer,
  v: VehicleEntity,
  center: Offset,
  stridePx: Float,
  gapPx: Float,
  angleOverrideDeg: Float? = null,
) {
  val busLongPx = (v.lengthInCells * stridePx - gapPx * 0.35f).coerceAtLeast(stridePx * 0.90f)
  val busShortPx = (v.widthInCells * stridePx - gapPx * 0.20f).coerceAtLeast(stridePx * 0.60f)

  val isStaticHorizontal =
    angleOverrideDeg == null && (v.direction == Direction.LEFT || v.direction == Direction.RIGHT)
  if (isStaticHorizontal) {
    val horizSprite = assets.getBusSprite(v.color, BusView.HORIZ)
    if (horizSprite != null) {
      val drawW = busLongPx * v.squashFactor
      val drawH = busShortPx * v.squashFactor
      val flipRight = v.direction == Direction.RIGHT

      withTransform({
        translate(center.x, center.y)
        if (flipRight) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
      }) {
        drawOval(
          color = Color.Black.copy(alpha = 0.24f),
          topLeft = Offset(-drawW * 0.46f, -drawH * 0.34f + 2.5.dp.toPx()),
          size = Size(drawW * 0.92f, drawH * 0.84f),
        )
        drawImage(
          image = horizSprite,
          dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
          dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
          filterQuality = FilterQuality.High,
        )
        if (v.flashRedTimer > 0f) {
          drawRoundRect(
            color = AlertRed.copy(alpha = 0.50f),
            topLeft = Offset(-drawW * 0.48f, -drawH * 0.46f),
            size = Size(drawW * 0.96f, drawH * 0.92f),
            cornerRadius = CornerRadius(drawH * 0.25f),
          )
        }
      }
      return
    }
  }

  val isMovingDown =
    if (angleOverrideDeg != null) {
      val normAngle = ((angleOverrideDeg % 360f) + 360f) % 360f
      normAngle in 20f..160f
    } else {
      v.direction == Direction.DOWN ||
        v.direction == Direction.DOWN_LEFT ||
        v.direction == Direction.DOWN_RIGHT
    }
  val topView = if (isMovingDown) BusView.TOP_FRONT else BusView.TOP_REAR
  val topSprite = assets.getBusSprite(v.color, topView) ?: assets.getBusSprite(v.color, BusView.TOP_FRONT)
  if (topSprite == null) {
    drawMissingAssetError(
      textMeasurer = textMeasurer,
      message = "Missing\nbus_${v.color.assetKey}",
      center = center,
      fontSizeSp = 8f,
    )
    return
  }

  val baseAngleDeg = angleOverrideDeg ?: v.direction.angleDeg
  val rotationDeg =
    if (angleOverrideDeg == null && (v.direction == Direction.UP || v.direction == Direction.DOWN)) {
      0f
    } else if (isMovingDown) {
      baseAngleDeg - 90f
    } else {
      baseAngleDeg + 90f
    }
  val drawW = busShortPx * v.squashFactor
  val drawH = busLongPx * v.squashFactor
  val flashRed = v.flashRedTimer > 0f
  val passengerSprite = assets.getPassenger3DBusHead(v.color)

  withTransform({
    translate(center.x, center.y)
    rotate(rotationDeg, pivot = Offset.Zero)
  }) {
    drawOval(
      color = Color.Black.copy(alpha = 0.22f),
      topLeft = Offset(-drawW * 0.42f, -drawH * 0.42f + 2.5.dp.toPx()),
      size = Size(drawW * 0.88f, drawH * 0.88f),
    )
    drawOpenTopBusBody(
      topSprite = topSprite,
      passengerSprite = passengerSprite,
      vehicle = v,
      drawW = drawW,
      drawH = drawH,
    )
    if (flashRed) {
      drawRoundRect(
        color = AlertRed.copy(alpha = 0.50f),
        topLeft = Offset(-drawW * 0.48f, -drawH * 0.48f),
        size = Size(drawW * 0.96f, drawH * 0.96f),
        cornerRadius = CornerRadius(drawW * 0.22f),
      )
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(-drawW * 0.48f, -drawH * 0.48f),
        size = Size(drawW * 0.96f, drawH * 0.96f),
        cornerRadius = CornerRadius(drawW * 0.22f),
        style = Stroke(width = 2.dp.toPx()),
      )
    }
  }
}

/**
 * Draws an ImageBitmap inside [maxW] x [maxH] with a SINGLE uniform scale factor (never stretched).
 * Shows red error text if sprite is null (never draws rectangle placeholders).
 */
private fun DrawScope.drawSpriteUniform(
  sprite: ImageBitmap?,
  missingLabel: String,
  textMeasurer: TextMeasurer,
  center: Offset,
  maxW: Float,
  maxH: Float,
  flipHorizontal: Boolean = false,
  alpha: Float = 1f,
) {
  if (sprite == null) {
    drawMissingAssetError(textMeasurer, missingLabel, center, fontSizeSp = 8f)
    return
  }

  val scaleFactor = min(maxW / sprite.width.toFloat(), maxH / sprite.height.toFloat())
  val drawW = sprite.width * scaleFactor
  val drawH = sprite.height * scaleFactor

  withTransform({
    translate(center.x, center.y)
    if (flipHorizontal) {
      scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
    }
  }) {
    drawImage(
      image = sprite,
      dstOffset = IntOffset((-drawW * 0.5f).roundToInt(), (-drawH * 0.5f).roundToInt()),
      dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
      alpha = alpha,
    )
  }
}

private fun DrawScope.drawStripFrame(
  sheet: ImageBitmap,
  frameCount: Int,
  frameIndex: Int,
  center: Offset,
  maxW: Float,
  maxH: Float,
  flipHorizontal: Boolean = false,
  alpha: Float = 1f,
) {
  val safeCount = frameCount.coerceAtLeast(1)
  val frameW = (sheet.width / safeCount).coerceAtLeast(1)
  val frameH = sheet.height.coerceAtLeast(1)
  val clampedIdx = frameIndex.coerceIn(0, safeCount - 1)
  val scaleFactor = min(maxW / frameW.toFloat(), maxH / frameH.toFloat())
  val drawW = (frameW * scaleFactor).roundToInt().coerceAtLeast(1)
  val drawH = (frameH * scaleFactor).roundToInt().coerceAtLeast(1)

  withTransform({
    translate(center.x, center.y)
    if (flipHorizontal) {
      scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
    }
  }) {
    drawImage(
      image = sheet,
      srcOffset = IntOffset(clampedIdx * frameW, 0),
      srcSize = IntSize(frameW, frameH),
      dstOffset = IntOffset(-drawW / 2, -drawH / 2),
      dstSize = IntSize(drawW, drawH),
      alpha = alpha,
    )
  }
}

private fun DrawScope.drawTutorialHand(
  handBitmap: ImageBitmap,
  targetCenter: Offset,
  cellPx: Float,
  tapProgress: Float,
) {
  val handW = maxOf(62.dp.toPx(), cellPx * 1.48f)
  val handH = handW * (handBitmap.height.toFloat() / handBitmap.width.toFloat())
  val hoverOffsetX = (7f - 6f * tapProgress).dp.toPx() + cellPx * 0.06f
  val hoverOffsetY = (-3f + 7f * tapProgress).dp.toPx() + cellPx * 0.06f
  val pressScale = 1.04f - 0.12f * tapProgress
  val pressTilt = 3f - 6f * tapProgress
  val tipX = targetCenter.x + hoverOffsetX
  val tipY = targetCenter.y + hoverOffsetY
  val dstLeft = -(handW * 0.08f)
  val dstTop = -(handH * 0.08f)

  withTransform({
    translate(left = tipX, top = tipY)
    rotate(degrees = pressTilt, pivot = Offset.Zero)
    scale(scaleX = pressScale, scaleY = pressScale, pivot = Offset.Zero)
  }) {
    drawImage(
      image = handBitmap,
      srcOffset = IntOffset.Zero,
      srcSize = IntSize(handBitmap.width, handBitmap.height),
      dstOffset = IntOffset(dstLeft.roundToInt(), dstTop.roundToInt()),
      dstSize = IntSize(handW.roundToInt().coerceAtLeast(1), handH.roundToInt().coerceAtLeast(1)),
    )
  }
}

/**
 * Full-screen playfield overlay:
 * - DRIVING_TO_SLOT: ONE continuous smooth path of horizontal/vertical segments + rounded corners (~36px),
 *   arc-length ease-in-out motion (~380 px/s peak), top_front sprite ONLY rotated by path tangent,
 *   and 0.4s fading white circular dots along the traveled trail.
 * - DEPARTING_FULL: straight DOWN out of slot -> rounded right turn -> off right side through open border gap
 *   with horizontally flipped bus_<color>_side.png (speed lines trailing on the left).
 * - Jumping passengers (man_<color>.png uniform scale) arcing into bus roof in 0.30s.
 */
@Composable
fun PlayfieldEffectsOverlay(
  stateProvider: () -> GameUiState,
  gridCols: Int,
  gridRows: Int,
  totalSlots: Int,
  modifier: Modifier = Modifier,
  isOrthographicLot: Boolean = false,
  uprightMysteryGlyph: Boolean = true,
  useWinterSlotLayout: Boolean = false,
  passengerSizeScale: Float = 1.0f,
  passengerHeadScale: Float = 1.0f,
  passengerWidthScale: Float = 1.0f,
  passengerHeightScale: Float = 1.0f,
) {
  val assets = rememberAssetManager()
  val textMeasurer = rememberTextMeasurer()
  val scratchPath = remember { Path() }
  val floatingTextCache = remember { HashMap<String, Pair<TextLayoutResult, TextLayoutResult>>(16) }
  val drivingBusPosById = remember { HashMap<Int, Offset>(8) }

  Canvas(modifier = modifier.fillMaxSize()) {
    val uiState = stateProvider()
    val vehicles = uiState.vehicles
    val jumpingPassengers = uiState.jumpingPassengers
    val particles = uiState.particles
    val floatingTexts = uiState.floatingTexts
    val vipHelicopter = uiState.vipHelicopter
    val w = size.width
    val h = size.height
    drivingBusPosById.clear()

    val isExpandedWinterLot = uiState.levelNumber >= 17
    val lotTop = h * (if (useWinterSlotLayout) 0.448f else 0.452f)
    val lotH = h * (if (useWinterSlotLayout) 0.465f else 0.455f)
    val m =
      computeLotMetrics(
        w,
        lotH,
        gridCols,
        gridRows,
        density,
        isOrthographic = isOrthographicLot,
        useWinterSlotLayout = useWinterSlotLayout,
        isExpandedWinterLot = isExpandedWinterLot,
      )
    val cellPx = m.cellPx
    val gapPx = m.gapPx

    val entryLaneY = h * (if (useWinterSlotLayout) 0.442f else 0.448f)
    val rightGapY = h * 0.437f
    val leftRoadX = w * 0.088f
    val rightRoadX = w * 0.912f
    val botRoadY = h * 0.895f
    val cornerRadiusPx = (18f / 360f) * w

    val bayW = maxOf(w * 0.095f, 34.dp.toPx())
    val bayH = maxOf(h * 0.090f, 64.dp.toPx())
    val closeFraction = DEPART_CLOSE_FRACTION

    for (v in vehicles) {
      if (v.stage == VehicleStage.DEPARTING_FULL && v.slotIndex >= 0) {
        val p = v.animProgress.coerceIn(0f, 1f)
        val slotLayout =
          computeParkedSlotBusLayout(
            canvasW = w,
            canvasH = h,
            densityPxPerDp = 1.dp.toPx(),
            slotIndex = v.slotIndex,
            capacity = v.capacity,
            useWinterSlotLayout = useWinterSlotLayout,
          )
        val startPt = Offset(slotLayout.centerX, slotLayout.centerY)
        val exitLaneY = h * 0.430f
        val downDy = (exitLaneY - slotLayout.centerY).coerceAtLeast(18.dp.toPx())
        val tiltRad = (slotLayout.tiltDeg * PI / 180.0).toFloat()
        val straightOutDx = -sin(tiltRad) * (downDy / cos(tiltRad))
        val cornerPt = Offset(slotLayout.centerX + straightOutDx, exitLaneY)
        val endPt = Offset(w * 1.32f, exitLaneY)
        val seg1Len = hypot(cornerPt.x - startPt.x, cornerPt.y - startPt.y)
        val cutRadius = minOf(16.dp.toPx(), seg1Len * 0.34f, (endPt.x - cornerPt.x) * 0.45f).coerceAtLeast(2f)
        val pullLen = (seg1Len - cutRadius).coerceAtLeast(1f)
        val departCurve = smoothCornerPolyline(listOf(startPt, cornerPt, endPt), radiusPx = cutRadius, arcSteps = 12)
        val totalLen = samplePolyline(departCurve, 1f).totalLenPx.coerceAtLeast(1f)
        val pullFrac = (pullLen / totalLen).coerceIn(0.04f, 0.80f)

        val pathFrac =
          if (p <= 0.28f) {
            val t = (p / 0.28f).coerceIn(0f, 1f)
            val pullEase = t * (1.20f - 0.20f * t)
            pullFrac * pullEase
          } else {
            val t = ((p - 0.28f) / 0.72f).coerceIn(0f, 1f)
            val driveEase = 0.20f * t + 0.80f * t * t
            pullFrac + (1f - pullFrac) * driveEase
          }
        val sampled = samplePolyline(departCurve, pathFrac)
        val rotDeg = sampled.angleDeg - 90f

        // Subtle exhaust puffs trailing behind the rear of the departing open-top bus
        if (p > 0.14f) {
          val puffT = ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
          val puffSheet = assets.getExhaustPuffSheet()
          val rearRad = (rotDeg + 90f) * (PI / 180.0)
          val fwdX = cos(rearRad).toFloat()
          val fwdY = sin(rearRad).toFloat()
          for (sIdx in 0..3) {
            val trailLag = slotLayout.drawH * 0.52f + sIdx * 10.dp.toPx() + puffT * 14.dp.toPx()
            val puffAlpha = ((1f - sIdx * 0.22f) * (1f - puffT * 0.62f) * 0.80f).coerceIn(0f, 1f)
            val puffX = sampled.pos.x - fwdX * trailLag
            val puffY = sampled.pos.y - fwdY * trailLag + ((sIdx % 2) * 3 - 1.5f).dp.toPx()
            if (puffSheet != null) {
              val puffFrame = (sIdx * 2 + (puffT * 5f).roundToInt()).coerceIn(0, 8)
              val puffSize = (12.dp.toPx() + sIdx * 3.5.dp.toPx()) * (0.78f + 0.35f * puffT)
              drawStripFrame(
                sheet = puffSheet,
                frameCount = 9,
                frameIndex = puffFrame,
                center = Offset(puffX, puffY),
                maxW = puffSize,
                maxH = puffSize,
                alpha = puffAlpha,
              )
            } else {
              val puffR = (5.dp.toPx() + sIdx * 1.6.dp.toPx()) * (0.7f + 0.38f * puffT)
              drawCircle(
                color = Color(0xFFF2F6FB).copy(alpha = puffAlpha),
                radius = puffR,
                center = Offset(puffX, puffY),
              )
            }
          }
        }

        // Draw the exact open-top bus with all seated passengers (no roof close, no arrow sprite)
        val topUpSprite = assets.getWaitingBayBusSprite(v.color, v.capacity) ?: assets.getParkedBusSprite(v.color, v.capacity)
        val passengerSprite = assets.getPassenger3DBusHead(v.color)
        withTransform({
          translate(sampled.pos.x, sampled.pos.y)
          rotate(rotDeg, pivot = Offset.Zero)
        }) {
          drawOpenTopBusBody(
            topSprite = topUpSprite,
            passengerSprite = passengerSprite,
            vehicle = v.copy(roofOpenProgress = 1f, boardedCount = v.capacity, reservedCount = v.capacity),
            drawW = slotLayout.drawW,
            drawH = slotLayout.drawH,
            inFlightTowardRoof = 0,
            sunOpenWFrac = 204f / 256f,
            sunOpenHFrac = (topUpSprite.height - 110f) / topUpSprite.height.toFloat(),
            sunOpenCenterYFrac = -23f / topUpSprite.height.toFloat(),
          )
        }
        continue
      }

      if (v.stage != VehicleStage.DRIVING_TO_SLOT || v.slotIndex < 0) continue

      val exitPath =
        buildBusExitPath(
          canvasW = w,
          canvasH = h,
          density = density,
          gridCols = gridCols,
          gridRows = gridRows,
          isOrthographicLot = isOrthographicLot,
          vehicle = v,
          useWinterSlotLayout = useWinterSlotLayout,
          isExpandedWinterLot = isExpandedWinterLot,
        )
      val rawP = v.animProgress.coerceIn(0f, 1f)
      val easedT = exitEase(rawP)
      val sampled = exitPath.sampleAtFraction(easedT)
      drivingBusPosById[v.id] = sampled.pos

      val driveLenCells = if (isOrthographicLot) v.lengthInCells else 1.72f
      val driveWidCells = if (isOrthographicLot) v.widthInCells else 0.74f
      val busBodyHalfLen = driveLenCells * exitPath.cellPx * 0.42f
      val trailTipDist = (sampled.distPx - busBodyHalfLen).coerceAtLeast(0f)
      val arriveFade = 1f - ((rawP - 0.80f) / 0.20f).coerceIn(0f, 1f)
      drawTimedDotTrail(
        points = exitPath.points,
        currentDistPx = trailTipDist,
        windowPx = 76.dp.toPx(),
        dotSpacingPx = 7.5.dp.toPx(),
        dotRadiusPx = 2.0.dp.toPx(),
        maxAlpha = 0.36f * arriveFade,
      )

      val approachSpan = (exitPath.totalLenPx - exitPath.approachStartDistPx).coerceAtLeast(1f)
      val approachT = ((sampled.distPx - exitPath.approachStartDistPx) / approachSpan).coerceIn(0f, 1f)
      val lotBodyW = driveWidCells * 0.92f * exitPath.cellPx
      val lotBodyH = driveLenCells * 0.94f * exitPath.cellPx
      val targetScaleRatio =
        ((exitPath.slotDrawW / lotBodyW.coerceAtLeast(1f)) + (exitPath.slotDrawH / lotBodyH.coerceAtLeast(1f))) * 0.5f
      val driveScaleMul = 1f + (targetScaleRatio - 1f) * approachT

      val morphT = ((approachT - 0.46f) / 0.54f).coerceIn(0f, 1f)
      val driveAlpha = 1f - morphT
      val parkedAlpha = morphT

      if (driveAlpha > 0.01f) {
        if (isOrthographicLot) {
          drawOrthoLotBusSprite(
            assets = assets,
            textMeasurer = textMeasurer,
            v = v,
            center = sampled.pos,
            cellPx = exitPath.cellPx,
            angleOverrideDeg = sampled.angleDeg,
            scaleMul = driveScaleMul,
            alpha = driveAlpha,
            uprightMysteryGlyph = uprightMysteryGlyph,
          )
        } else {
          val blendStart = (exitPath.exitStraightEndDistPx - 8.dp.toPx()).coerceAtLeast(0f)
          val blendEnd = (exitPath.exitStraightEndDistPx + 24.dp.toPx()).coerceAtMost(exitPath.totalLenPx)
          val isoToOrthoT = ((sampled.distPx - blendStart) / (blendEnd - blendStart).coerceAtLeast(1f)).coerceIn(0f, 1f)
          if (isoToOrthoT < 0.999f) {
            val isoSprite = assets.getBestIsoBusSprite(v.color, isoViewForDirection(v.direction))
            if (isoSprite != null) {
              val driveDrawSize =
                exitPath.cellPx * (IsoProjection.SPRITE_SIZE_PX / IsoProjection.PX_PER_CELL) * driveScaleMul
              val deltaDeg = (((sampled.angleDeg - exitPath.initialAngleDeg + 540f) % 360f) - 180f) * 0.65f
              withTransform({
                if (abs(deltaDeg) > 0.05f) {
                  rotate(degrees = deltaDeg, pivot = sampled.pos)
                }
              }) {
                drawImage(
                  image = isoSprite,
                  dstOffset =
                    IntOffset(
                      (sampled.pos.x - driveDrawSize * 0.5f).roundToInt(),
                      (sampled.pos.y - driveDrawSize * 0.5f).roundToInt(),
                    ),
                  dstSize =
                    IntSize(
                      driveDrawSize.roundToInt().coerceAtLeast(1),
                      driveDrawSize.roundToInt().coerceAtLeast(1),
                    ),
                  alpha = (1f - isoToOrthoT) * driveAlpha,
                )
              }
            }
          }
          if (isoToOrthoT > 0.001f) {
            drawOrthoLotBusSprite(
              assets = assets,
              textMeasurer = textMeasurer,
              v = v,
              center = sampled.pos,
              cellPx = exitPath.cellPx,
              angleOverrideDeg = sampled.angleDeg,
              lengthOverrideCells = driveLenCells,
              widthOverrideCells = driveWidCells,
              scaleMul = driveScaleMul,
              alpha = isoToOrthoT * driveAlpha,
            )
          }
        }
      }

      if (parkedAlpha > 0.01f) {
        val topUpSprite = assets.getWaitingBayBusSprite(v.color, v.capacity) ?: assets.getParkedBusSprite(v.color, v.capacity)
        val passengerSprite = assets.getPassenger3DBusHead(v.color)
        val settleScale = 0.94f + 0.06f * morphT
        var inFlightCount = 0
        for (j in jumpingPassengers.indices) {
          if (jumpingPassengers[j].targetVehicleId == v.id) {
            inFlightCount++
          }
        }
        withTransform({
          translate(sampled.pos.x, sampled.pos.y)
          rotate(exitPath.slotTiltDeg, pivot = Offset.Zero)
        }) {
          drawOpenTopBusBody(
            topSprite = topUpSprite,
            passengerSprite = passengerSprite,
            vehicle = v,
            drawW = exitPath.slotDrawW * settleScale,
            drawH = exitPath.slotDrawH * settleScale,
            inFlightTowardRoof = inFlightCount,
            alpha = parkedAlpha,
            sunOpenWFrac = 204f / 256f,
            sunOpenHFrac = (topUpSprite.height - 110f) / topUpSprite.height.toFloat(),
            sunOpenCenterYFrac = -23f / topUpSprite.height.toFloat(),
          )
        }
      }
    }

    // 2. Jumping passengers (tilted forward diagonal arc smoothly into waiting/arriving bus open roof)
    val jumpColWidth = w * 0.0445f * passengerSizeScale.coerceIn(0.65f, 1.50f)
    val slotTiltDeg = slotCardTiltDeg(useWinterSlotLayout)
    for (jump in jumpingPassengers) {
      val p = jump.progress.coerceIn(0f, 1f)
      val horizT = p * p * (3f - 2f * p)
      val sx = jump.startNormX * w
      val sy = jump.startNormY * h
      val targetBus = vehicles.firstOrNull { it.id == jump.targetVehicleId }
      val targetSlotLayout =
        computeParkedSlotBusLayout(
          canvasW = w,
          canvasH = h,
          densityPxPerDp = 1.dp.toPx(),
          slotIndex = jump.targetSlotIndex,
          capacity = targetBus?.capacity ?: 16,
          useWinterSlotLayout = useWinterSlotLayout,
        )
      val settledEx = targetSlotLayout.centerX
      val settledEy = targetSlotLayout.centerY - targetSlotLayout.drawH * 0.04f
      val movingPos = drivingBusPosById[jump.targetVehicleId]
      val ex =
        if (movingPos != null) movingPos.x + (settledEx - movingPos.x) * horizT
        else settledEx
      val ey =
        if (movingPos != null) movingPos.y + (settledEy - movingPos.y) * horizT
        else settledEy

      val arcY = sin(p * PI).toFloat() * h * 0.080f
      val forwardCurveX = sin(p * PI).toFloat() * (ex - sx) * 0.045f
      val curX = sx + (ex - sx) * horizT + forwardCurveX
      val curY = sy + (ey - sy) * p - arcY
      val scaleIn = (1.0f - p * 0.34f).coerceIn(0.54f, 1.05f)
      val jumpAngleRad = atan2(ey - sy, ex - sx)
      val tiltedLandingDeg = slotTiltDeg * (p * p)

      withTransform({
        rotate(degrees = tiltedLandingDeg, pivot = Offset(curX, curY))
      }) {
        drawPassengerAsset(
          sprite = assets.getPassenger3DSheet(jump.color),
          center = Offset(curX, curY),
          laneColumnWidthPx = jumpColWidth,
          color = jump.color,
          alpha = (1f - (p - 0.84f).coerceAtLeast(0f) / 0.16f).coerceIn(0f, 1f),
          uniformScale = scaleIn,
          facingAngleRad = jumpAngleRad,
          beatPhase = p * 1.5f,
          isWalking = true,
          isHopping = true,
          hopProgress = p,
          headScale = passengerHeadScale,
          widthScale = passengerWidthScale,
          heightScale = passengerHeightScale,
          compactSphericalChibi = true,
        )
      }
    }

    // 3. Confetti, collision smoke puffs, impact sparks & dust particles
    val smokeSheet = assets.getExhaustPuffSheet()
    for (pt in particles) {
      if (pt.delaySec > 0f) continue
      val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
      val ageProgress = (1f - alpha).coerceIn(0f, 1f)
      val px = pt.x * w
      val py = pt.y * h
      when {
        pt.isStarburstFlash -> {
          val coreAlpha = (1f - ageProgress).coerceIn(0f, 1f)
          val coreRadius = (7.5.dp.toPx() * (1f - ageProgress * 0.45f)).coerceAtLeast(1.dp.toPx())
          drawCircle(
            color = Color.White.copy(alpha = coreAlpha * 0.55f),
            radius = coreRadius * 1.45f,
            center = Offset(px, py),
          )
          drawCircle(
            color = Color.White.copy(alpha = coreAlpha),
            radius = coreRadius * 0.72f,
            center = Offset(px, py),
          )
          val rayCount = 10
          val maxRayDp = pt.sizeDp.dp.toPx()
          val rayExtend = 0.28f + 0.72f * (1f - (1f - ageProgress) * (1f - ageProgress))
          val innerStart = (1.5.dp.toPx() + ageProgress * 5.dp.toPx())
          val baseRad = pt.rotationDeg * (PI / 180.0).toFloat()
          for (i in 0 until rayCount) {
            val angle = baseRad + (i.toFloat() / rayCount) * (2f * PI.toFloat())
            val lenFactor = if (i % 2 == 0) 1.0f else 0.62f
            val outerR = maxRayDp * lenFactor * rayExtend
            if (outerR > innerStart) {
              val dx = cos(angle)
              val dy = sin(angle)
              drawLine(
                color = Color.White.copy(alpha = coreAlpha),
                start = Offset(px + dx * innerStart, py + dy * innerStart),
                end = Offset(px + dx * outerR, py + dy * outerR),
                strokeWidth = (1.9.dp.toPx() * coreAlpha).coerceAtLeast(0.75.dp.toPx()),
                cap = StrokeCap.Round,
              )
            }
          }
        }
        pt.isExpandingRing -> {
          val easeOut = 1f - (1f - ageProgress) * (1f - ageProgress)
          val radius = 3.5.dp.toPx() + (pt.sizeDp.dp.toPx() - 3.5.dp.toPx()) * easeOut
          val ringAlpha = (alpha * alpha * 0.50f).coerceIn(0f, 0.50f)
          val strokeW = (3.8.dp.toPx() * (0.35f + 0.65f * alpha)).coerceAtLeast(1.dp.toPx())
          drawCircle(
            color = Color.White.copy(alpha = ringAlpha),
            radius = radius,
            center = Offset(px, py),
            style = Stroke(width = strokeW),
          )
        }
        pt.isTwinkleSparkle -> {
          val twinkleScale = sin(ageProgress * PI).toFloat().coerceIn(0f, 1f)
          val r = pt.sizeDp.dp.toPx() * (0.25f + 0.85f * twinkleScale)
          val inner = r * 0.26f
          val sparkAlpha = (twinkleScale * 1.15f).coerceIn(0f, 0.92f)
          scratchPath.reset()
          scratchPath.moveTo(0f, -r)
          scratchPath.quadraticTo(0f, 0f, r, 0f)
          scratchPath.quadraticTo(0f, 0f, 0f, r)
          scratchPath.quadraticTo(0f, 0f, -r, 0f)
          scratchPath.quadraticTo(0f, 0f, 0f, -r)
          scratchPath.close()
          withTransform({
            translate(px, py)
            rotate(degrees = pt.rotationDeg, pivot = Offset.Zero)
          }) {
            drawCircle(
              color = pt.color.copy(alpha = sparkAlpha * 0.34f),
              radius = inner * 1.8f,
              center = Offset.Zero,
            )
            drawPath(
              path = scratchPath,
              color = pt.color.copy(alpha = sparkAlpha),
            )
          }
        }
        pt.isYellowStar -> {
          val popScale =
            if (ageProgress < 0.22f) {
              val t = ageProgress / 0.22f
              0.35f + 0.80f * t
            } else if (ageProgress < 0.36f) {
              val t = (ageProgress - 0.22f) / 0.14f
              1.15f - 0.15f * t
            } else {
              1.0f
            }
          val starAlpha =
            if (ageProgress < 0.65f) 1f
            else ((1f - ageProgress) / 0.35f).coerceIn(0f, 1f)
          val outerR = pt.sizeDp.dp.toPx() * popScale
          val innerR = outerR * 0.44f
          scratchPath.reset()
          val rotRad = pt.rotationDeg * (PI / 180.0).toFloat()
          for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val a = rotRad - (PI.toFloat() * 0.5f) + i * (PI.toFloat() / 5f)
            val vx = px + cos(a) * r
            val vy = py + sin(a) * r
            if (i == 0) scratchPath.moveTo(vx, vy) else scratchPath.lineTo(vx, vy)
          }
          scratchPath.close()
          drawPath(
            path = scratchPath,
            color = pt.color.copy(alpha = starAlpha),
          )
          drawPath(
            path = scratchPath,
            color = Color(0xFFFFB800).copy(alpha = starAlpha * 0.75f),
            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round),
          )
        }
        pt.isTrailDot -> {
          val dotAlpha = (alpha * 0.42f).coerceIn(0f, 0.42f)
          val dotR = (pt.sizeDp.dp.toPx() * 0.5f * (0.65f + 0.35f * alpha)).coerceAtLeast(1.dp.toPx())
          drawCircle(
            color = Color.White.copy(alpha = dotAlpha),
            radius = dotR,
            center = Offset(px, py),
          )
        }
        pt.isConfetti -> {
          rotate(degrees = pt.life * 360f, pivot = Offset(px, py)) {
            drawRect(
              color = pt.color.copy(alpha = alpha),
              topLeft = Offset(px - pt.sizeDp.dp.toPx() * 0.5f, py - pt.sizeDp.dp.toPx() * 0.35f),
              size = Size(pt.sizeDp.dp.toPx(), pt.sizeDp.dp.toPx() * 0.65f),
            )
          }
        }
        pt.isSmokePuff -> {
          val puffSize = pt.sizeDp.dp.toPx() * (0.65f + ageProgress * 0.72f)
          val puffAlpha = (alpha * 1.15f).coerceIn(0f, 0.94f)
          if (smokeSheet != null && pt.sizeDp > 12f) {
            val frameIdx = (ageProgress * 8f).roundToInt().coerceIn(0, 8)
            drawStripFrame(
              sheet = smokeSheet,
              frameCount = 9,
              frameIndex = frameIdx,
              center = Offset(px, py),
              maxW = puffSize,
              maxH = puffSize,
              alpha = puffAlpha,
            )
          } else {
            drawCircle(
              color = pt.color.copy(alpha = puffAlpha * 0.62f),
              radius = puffSize * 0.45f,
              center = Offset(px, py),
            )
          }
        }
        pt.isSpark -> {
          val len = pt.sizeDp.dp.toPx() * (0.8f + alpha * 0.9f)
          val speed = hypot(pt.vx, pt.vy).coerceAtLeast(0.001f)
          val dx = (pt.vx / speed) * len
          val dy = (pt.vy / speed) * len
          drawLine(
            color = pt.color.copy(alpha = alpha),
            start = Offset(px - dx * 0.4f, py - dy * 0.4f),
            end = Offset(px + dx, py + dy),
            strokeWidth = (2.4.dp.toPx() * alpha).coerceAtLeast(1.dp.toPx()),
            cap = StrokeCap.Round,
          )
          drawCircle(
            color = Color.White.copy(alpha = alpha * 0.9f),
            radius = (1.6.dp.toPx() * alpha).coerceAtLeast(0.6f),
            center = Offset(px, py),
          )
        }
        else -> {
          drawCircle(
            color = pt.color.copy(alpha = alpha * 0.85f),
            radius = pt.sizeDp.dp.toPx() * 0.5f,
            center = Offset(px, py),
          )
        }
      }
    }

    // 4. Floating pop texts
    for (ft in floatingTexts) {
      val progress = (1f - (ft.life / ft.maxLife)).coerceIn(0f, 1f)
      val alpha =
        if (progress < 0.55f) 1f
        else ((1f - progress) / 0.45f).coerceIn(0f, 1f)
      val popScale =
        when {
          progress < 0.16f -> 0.65f + (progress / 0.16f) * 0.50f
          progress < 0.32f -> 1.15f - ((progress - 0.16f) / 0.16f) * 0.15f
          else -> 1f
        }
      val cacheKey = "${ft.text}|${ft.color.toArgb()}"
      val (outlineLayout, fillLayout) =
        floatingTextCache[cacheKey]
          ?: run {
            val baseStyle =
              TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
              )
            val measuredOutline =
              textMeasurer.measure(
                text = ft.text,
                style =
                  baseStyle.copy(
                    color = OutlineInk,
                    drawStyle = Stroke(width = 5.5f, join = StrokeJoin.Round),
                  ),
              )
            val measuredFill =
              textMeasurer.measure(
                text = ft.text,
                style = baseStyle.copy(color = ft.color),
              )
            (measuredOutline to measuredFill).also { floatingTextCache[cacheKey] = it }
          }
      val cx = ft.x * w
      val cy = ft.y * h
      withTransform({
        translate(cx, cy)
        scale(scaleX = popScale, scaleY = popScale, pivot = Offset.Zero)
      }) {
        val topLeft = Offset(-fillLayout.size.width / 2f, -fillLayout.size.height / 2f)
        drawText(textLayoutResult = outlineLayout, alpha = alpha, topLeft = topLeft)
        drawText(textLayoutResult = fillLayout, alpha = alpha, topLeft = topLeft)
      }
    }

    // 5. VIP Helicopter Airlift + Spinning Blue Rotor (rendered cleanly above playfield)
    if (vipHelicopter != null) {
      val airliftBus = vehicles.firstOrNull { it.id == vipHelicopter.targetVehicleId }
      val startLotScreen = m.isoToScreen(vipHelicopter.busStartX, vipHelicopter.busStartY)
      val startPos = Offset(startLotScreen.x, startLotScreen.y + lotTop)
      val cap = airliftBus?.capacity ?: 16
      val slotLayout =
        computeParkedSlotBusLayout(
          canvasW = w,
          canvasH = h,
          densityPxPerDp = 1.dp.toPx(),
          slotIndex = vipHelicopter.targetSlotIndex,
          capacity = cap,
          useWinterSlotLayout = useWinterSlotLayout,
        )
      val destPos = Offset(slotLayout.centerX, slotLayout.centerY)

      val heliBody = assets.getVipHelicopterBody()
      val rotorSheet = assets.getVipHelicopterRotorSheet()
      val heliW = maxOf(w * 0.27f, 96.dp.toPx())
      val heliH =
        if (heliBody != null) heliW * (heliBody.height.toFloat() / heliBody.width.toFloat())
        else heliW * 0.66f

      val hoverCablePx = 42.dp.toPx()
      val carryCablePx = 30.dp.toPx()
      val liftHeightPx = 18.dp.toPx()

      val rawBusDeg =
        if (airliftBus == null) {
          0f
        } else if (isOrthographicLot) {
          airliftBus.effectiveAngleDeg
        } else {
          val (sdx, sdy) = isoScreenDirection(airliftBus.direction)
          (atan2(sdy, sdx) * 180.0 / PI).toFloat()
        }
      val wrappedBusDeg = (((rawBusDeg % 360f) + 540f) % 360f) - 180f
      val busFlyLeft = abs(wrappedBusDeg) > 90f
      val busAlignedTiltDeg =
        if (busFlyLeft) {
          ((wrappedBusDeg + 360f) % 360f) - 180f
        } else {
          wrappedBusDeg
        }

      var busPos: Offset? = null
      var busScaleLift = 1f
      var busCarryFrac = 0f
      var cableAttachFrac = 0f
      var cableStartY = 0f
      var heliPos: Offset
      var bodyTiltDeg = busAlignedTiltDeg
      var phaseFlyLeft = busFlyLeft
      var heliScale = 1f
      var heliAlpha = 1f

      when (vipHelicopter.phase) {
        VipHeliPhase.APPROACHING_BUS -> {
          val t = vipHelicopter.phaseProgress.coerceIn(0f, 1f)
          val eased = 1f - (1f - t) * (1f - t) * (1f - t)
          val entryStartY = startPos.y - hoverCablePx - heliH * 0.28f - 90.dp.toPx()
          val entryEndY = startPos.y - hoverCablePx - heliH * 0.28f
          heliPos = Offset(startPos.x, entryStartY + (entryEndY - entryStartY) * eased)
          heliScale = 1.28f - 0.28f * eased
          heliAlpha = (t / 0.22f).coerceIn(0f, 1f)
          phaseFlyLeft = busFlyLeft
          bodyTiltDeg = busAlignedTiltDeg
          busPos = startPos
          busScaleLift = 1f
          busCarryFrac = 0f
          cableAttachFrac = 0f
        }
        VipHeliPhase.HOVER_GRABBING -> {
          val t = vipHelicopter.phaseProgress.coerceIn(0f, 1f)
          val hoverBob = sin(t * PI * 2.0).toFloat() * 2.5.dp.toPx()
          val lifted = (t * t) * liftHeightPx
          val curBusPos = Offset(startPos.x, startPos.y - lifted)
          busPos = curBusPos
          busScaleLift = 1f + 0.08f * t
          busCarryFrac = 0f
          cableAttachFrac = (t / 0.45f).coerceIn(0f, 1f)
          heliPos = Offset(startPos.x, startPos.y - hoverCablePx - heliH * 0.28f - lifted * 0.55f + hoverBob)
          phaseFlyLeft = busFlyLeft
          bodyTiltDeg = busAlignedTiltDeg
          cableStartY = heliPos.y
        }
        VipHeliPhase.CARRYING_TO_VIP -> {
          val t = vipHelicopter.phaseProgress.coerceIn(0f, 1f)
          val eased = t * t * (3f - 2f * t)
          val arcLift = sin(t * PI).toFloat() * 34.dp.toPx()
          val startLiftPos = Offset(startPos.x, startPos.y - liftHeightPx)
          val curBusPos =
            Offset(
              startLiftPos.x + (destPos.x - startLiftPos.x) * eased,
              startLiftPos.y + (destPos.y - startLiftPos.y) * eased - arcLift,
            )
          busPos = curBusPos
          busScaleLift = 1.08f - 0.06f * eased
          busCarryFrac = eased
          val curCable = carryCablePx * (1f - eased * 0.55f)
          heliPos = Offset(curBusPos.x, curBusPos.y - curCable - heliH * 0.24f)
          cableStartY = heliPos.y
          cableAttachFrac = (1f - ((t - 0.86f) / 0.14f).coerceIn(0f, 1f))
          phaseFlyLeft = busFlyLeft
          val targetCarryTilt = if (busFlyLeft) 0f else slotLayout.tiltDeg
          bodyTiltDeg = busAlignedTiltDeg + (targetCarryTilt - busAlignedTiltDeg) * eased
        }
        VipHeliPhase.FLYING_AWAY -> {
          val t = vipHelicopter.phaseProgress.coerceIn(0f, 1f)
          val eased = t * t
          val exitStartY = destPos.y - carryCablePx * 0.45f - heliH * 0.24f
          val exitEndY = -heliH * 1.15f
          heliPos = Offset(destPos.x, exitStartY + (exitEndY - exitStartY) * eased)
          heliScale = 1f + 0.16f * eased
          heliAlpha = (1f - ((t - 0.65f).coerceAtLeast(0f) / 0.35f)).coerceIn(0f, 1f)
          phaseFlyLeft = busFlyLeft
          bodyTiltDeg = if (busFlyLeft) 0f else slotLayout.tiltDeg
          busPos = null
          cableAttachFrac = 0f
        }
      }

      // Ground shadow under helicopter/bus
      val groundShadowCenter =
        if (busPos != null) {
          Offset(
            startPos.x + (destPos.x - startPos.x) * busCarryFrac,
            startPos.y + (destPos.y - startPos.y) * busCarryFrac + 14.dp.toPx(),
          )
        } else {
          Offset(heliPos.x, heliPos.y + heliH * 1.1f)
        }
      val shadowVis =
        if (heliPos.x < -heliW * 0.3f || heliPos.x > w + heliW * 0.3f) 0f
        else 0.24f
      if (shadowVis > 0.01f) {
        drawOval(
          color = Color.Black.copy(alpha = shadowVis),
          topLeft = Offset(groundShadowCenter.x - heliW * 0.28f, groundShadowCenter.y - heliH * 0.10f),
          size = Size(heliW * 0.56f, heliH * 0.20f),
        )
      }

      // Draw carried bus while it is still airlifted (APPROACHING_BUS / HOVER_GRABBING / CARRYING_TO_VIP)
      if (airliftBus != null && busPos != null && airliftBus.stage == VehicleStage.VIP_AIRLIFT) {
        val swayDeg =
          if (vipHelicopter.phase == VipHeliPhase.CARRYING_TO_VIP || vipHelicopter.phase == VipHeliPhase.HOVER_GRABBING) {
            sin(vipHelicopter.rotorTimerSec * 7.5).toFloat() * 2.5f * (1f - busCarryFrac)
          } else {
            0f
          }
        val morphT = ((busCarryFrac - 0.55f) / 0.45f).coerceIn(0f, 1f)
        val lotAlpha = 1f - morphT
        val parkedAlpha = morphT

        if (lotAlpha > 0.01f) {
          if (isOrthographicLot) {
            val lotBodyW = airliftBus.widthInCells * 0.92f * cellPx
            val lotBodyH = airliftBus.lengthInCells * 0.94f * cellPx
            val targetRatio =
              ((slotLayout.drawW / lotBodyW.coerceAtLeast(1f)) + (slotLayout.drawH / lotBodyH.coerceAtLeast(1f))) * 0.5f
            val curScale = busScaleLift + (targetRatio - busScaleLift) * busCarryFrac
            drawOrthoLotBusSprite(
              assets = assets,
              textMeasurer = textMeasurer,
              v = airliftBus,
              center = busPos,
              cellPx = cellPx,
              angleOverrideDeg = airliftBus.effectiveAngleDeg + swayDeg,
              scaleMul = curScale,
              alpha = lotAlpha,
              uprightMysteryGlyph = uprightMysteryGlyph,
            )
          } else {
            val lotSprite = assets.getBestIsoBusSprite(airliftBus.color, isoViewForDirection(airliftBus.direction))
            if (lotSprite != null) {
              val baseDrawSize = cellPx * (IsoProjection.SPRITE_SIZE_PX / IsoProjection.PX_PER_CELL)
              val targetSize = maxOf(slotLayout.drawW, slotLayout.drawH) * 1.45f
              val drawSize = (baseDrawSize * busScaleLift) + (targetSize - baseDrawSize * busScaleLift) * busCarryFrac
              withTransform({
                translate(busPos.x, busPos.y)
                rotate(swayDeg, pivot = Offset.Zero)
              }) {
                drawImage(
                  image = lotSprite,
                  dstOffset = IntOffset((-drawSize * 0.5f).roundToInt(), (-drawSize * 0.5f).roundToInt()),
                  dstSize = IntSize(drawSize.roundToInt().coerceAtLeast(1), drawSize.roundToInt().coerceAtLeast(1)),
                  alpha = lotAlpha,
                )
              }
            }
          }
        }

        if (parkedAlpha > 0.01f) {
          val parkedSprite = assets.getParkedBusSprite(airliftBus.color, airliftBus.capacity)
          val settleScale = 0.94f + 0.06f * morphT
          val pw = (slotLayout.drawW * settleScale).roundToInt().coerceAtLeast(1)
          val ph = (slotLayout.drawH * settleScale).roundToInt().coerceAtLeast(1)
          withTransform({
            translate(busPos.x, busPos.y)
            rotate(slotLayout.tiltDeg, pivot = Offset.Zero)
          }) {
            drawImage(
              image = parkedSprite,
              dstOffset = IntOffset(-pw / 2, -ph / 2),
              dstSize = IntSize(pw, ph),
              alpha = parkedAlpha,
            )
          }
        }

        // Hoist cable + golden grapple hook
        if (cableAttachFrac > 0.02f) {
          val hookEnd =
            Offset(
              heliPos.x + (busPos.x - heliPos.x) * cableAttachFrac,
              cableStartY + (busPos.y - cableStartY) * cableAttachFrac,
            )
          drawLine(
            color = Color(0xFF1F2937),
            start = Offset(heliPos.x, cableStartY),
            end = hookEnd,
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = Color(0xFFFFD54F),
            start = Offset(heliPos.x, cableStartY),
            end = hookEnd,
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawCircle(
            color = GoldCoin,
            radius = 4.0.dp.toPx(),
            center = hookEnd,
          )
          drawCircle(
            color = Color(0xFF1F2937),
            radius = 4.0.dp.toPx(),
            center = hookEnd,
            style = Stroke(width = 1.2.dp.toPx()),
          )
        }
      }

      // Draw glossy red/white helicopter body + spinning blue top rotor
      if (heliAlpha > 0.01f) {
        withTransform({
          translate(heliPos.x, heliPos.y)
          if (heliScale != 1f) scale(scaleX = heliScale, scaleY = heliScale, pivot = Offset.Zero)
          rotate(degrees = bodyTiltDeg, pivot = Offset.Zero)
        }) {
          if (heliBody != null) {
            withTransform({
              if (phaseFlyLeft) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
            }) {
              drawImage(
                image = heliBody,
                dstOffset = IntOffset((-heliW * 0.5f).roundToInt(), (-heliH * 0.5f).roundToInt()),
                dstSize = IntSize(heliW.roundToInt().coerceAtLeast(1), heliH.roundToInt().coerceAtLeast(1)),
                alpha = heliAlpha,
              )
            }
          }

          if (rotorSheet != null) {
            val cols = 4
            val rows = 3
            val cellW = rotorSheet.width / cols
            val cellH = rotorSheet.height / rows
            val mastX = (if (phaseFlyLeft) (0.5f - 0.525f) else (0.525f - 0.5f)) * heliW
            val mastY = (0.104f - 0.5f) * heliH
            val rotorSize = heliW * 1.54f
            val spinDeg = (vipHelicopter.rotorTimerSec * 560f) % 360f
            val blurCol = (vipHelicopter.rotorTimerSec * 20f).toInt() % 4
            val bladeCol = (vipHelicopter.rotorTimerSec * 16f).toInt() % 3

            withTransform({
              translate(mastX, mastY)
              scale(scaleX = 1f, scaleY = 0.40f, pivot = Offset.Zero)
              rotate(degrees = spinDeg, pivot = Offset.Zero)
            }) {
              // Subtle high-speed blue rotor disc aura underneath
              drawImage(
                image = rotorSheet,
                srcOffset = IntOffset(blurCol * cellW, 2 * cellH),
                srcSize = IntSize(cellW, cellH),
                dstOffset = IntOffset((-rotorSize * 0.5f).roundToInt(), (-rotorSize * 0.5f).roundToInt()),
                dstSize = IntSize(rotorSize.roundToInt().coerceAtLeast(1), rotorSize.roundToInt().coerceAtLeast(1)),
                alpha = 0.36f * heliAlpha,
              )
              // Clearly visible spinning 4-blade blue propeller
              drawImage(
                image = rotorSheet,
                srcOffset = IntOffset(bladeCol * cellW, 1 * cellH),
                srcSize = IntSize(cellW, cellH),
                dstOffset = IntOffset((-rotorSize * 0.5f).roundToInt(), (-rotorSize * 0.5f).roundToInt()),
                dstSize = IntSize(rotorSize.roundToInt().coerceAtLeast(1), rotorSize.roundToInt().coerceAtLeast(1)),
                alpha = 0.96f * heliAlpha,
              )
            }

            drawCircle(
              color = Color(0xFFE2E8F0).copy(alpha = heliAlpha),
              radius = (heliW * 0.034f).coerceAtLeast(2.dp.toPx()),
              center = Offset(mastX, mastY),
            )
            drawCircle(
              color = Color(0xFF1E3A8A).copy(alpha = heliAlpha),
              radius = (heliW * 0.034f).coerceAtLeast(2.dp.toPx()),
              center = Offset(mastX, mastY),
              style = Stroke(width = 1.4.dp.toPx()),
            )
          }
        }
      }
    }
  }
}

private data class PolylineSample(
  val pos: Offset,
  val angleDeg: Float,
  val distPx: Float,
  val totalLenPx: Float,
)

private fun cleanRectilinearWaypoints(points: List<Offset>): List<Offset> {
  val dedup = mutableListOf<Offset>()
  for (pt in points) {
    if (dedup.isEmpty() || hypot(pt.x - dedup.last().x, pt.y - dedup.last().y) > 2f) {
      dedup.add(pt)
    }
  }
  if (dedup.size <= 2) return dedup

  val simplified = mutableListOf(dedup.first())
  for (i in 1 until dedup.size - 1) {
    val a = simplified.last()
    val b = dedup[i]
    val c = dedup[i + 1]
    val cross = abs((b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x))
    val lenProd = hypot(b.x - a.x, b.y - a.y) * hypot(c.x - b.x, c.y - b.y)
    if (lenProd > 0.01f && cross / lenProd > 0.02f) {
      simplified.add(b)
    }
  }
  simplified.add(dedup.last())
  return simplified
}

private fun DrawScope.drawTimedDotTrail(
  points: List<Offset>,
  currentDistPx: Float,
  windowPx: Float,
  dotSpacingPx: Float,
  dotRadiusPx: Float,
  maxAlpha: Float = 0.36f,
) {
  if (points.size < 2 || currentDistPx < dotSpacingPx || maxAlpha <= 0.01f) return
  val minKeepDist = (currentDistPx - windowPx).coerceAtLeast(0f)

  var walked = 0f
  var nextSample = dotSpacingPx * 0.5f
  for (i in 0 until points.size - 1) {
    val a = points[i]
    val b = points[i + 1]
    val seg = hypot(b.x - a.x, b.y - a.y)
    if (seg <= 0.01f) continue
    while (nextSample <= walked + seg && nextSample <= currentDistPx) {
      if (nextSample >= minKeepDist) {
        val localT = ((nextSample - walked) / seg).coerceIn(0f, 1f)
        val px = a.x + (b.x - a.x) * localT
        val py = a.y + (b.y - a.y) * localT
        val freshness = ((nextSample - minKeepDist) / windowPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val alpha = (freshness * freshness * maxAlpha).coerceIn(0f, maxAlpha)
        val rad = dotRadiusPx * (0.45f + 0.55f * freshness)
        drawCircle(color = Color.White.copy(alpha = alpha), radius = rad, center = Offset(px, py))
      }
      nextSample += dotSpacingPx
    }
    walked += seg
    if (walked > currentDistPx) break
  }
}

private fun smoothCornerPolyline(
  points: List<Offset>,
  radiusPx: Float,
  arcSteps: Int = 6,
): List<Offset> {
  if (points.size <= 2) return points
  val out = mutableListOf(points.first())
  for (i in 1 until points.size - 1) {
    val prev = points[i - 1]
    val curr = points[i]
    val next = points[i + 1]
    val d1 = hypot(curr.x - prev.x, curr.y - prev.y)
    val d2 = hypot(next.x - curr.x, next.y - curr.y)
    if (d1 < 2f || d2 < 2f) {
      out.add(curr)
      continue
    }
    val cut = minOf(radiusPx, d1 * 0.45f, d2 * 0.45f)
    val pIn = Offset(curr.x - ((curr.x - prev.x) / d1) * cut, curr.y - ((curr.y - prev.y) / d1) * cut)
    val pOut = Offset(curr.x + ((next.x - curr.x) / d2) * cut, curr.y + ((next.y - curr.y) / d2) * cut)
    for (s in 0..arcSteps) {
      val t = s.toFloat() / arcSteps
      val inv = 1f - t
      val qx = inv * inv * pIn.x + 2f * inv * t * curr.x + t * t * pOut.x
      val qy = inv * inv * pIn.y + 2f * inv * t * curr.y + t * t * pOut.y
      out.add(Offset(qx, qy))
    }
  }
  out.add(points.last())
  return out
}

private fun samplePolyline(
  points: List<Offset>,
  fraction: Float,
): PolylineSample {
  if (points.size <= 1) {
    return PolylineSample(points.firstOrNull() ?: Offset.Zero, -90f, 0f, 0f)
  }
  val segLens = FloatArray(points.size - 1)
  var totalLen = 0f
  for (i in 0 until points.size - 1) {
    val d = hypot(points[i + 1].x - points[i].x, points[i + 1].y - points[i].y)
    segLens[i] = d
    totalLen += d
  }
  if (totalLen <= 0.001f) {
    return PolylineSample(points.last(), -90f, 0f, 0f)
  }

  val targetDist = fraction.coerceIn(0f, 1f) * totalLen
  var acc = 0f
  for (i in 0 until points.size - 1) {
    val seg = segLens[i]
    if (acc + seg >= targetDist || i == points.size - 2) {
      val localT = if (seg > 0.001f) ((targetDist - acc) / seg).coerceIn(0f, 1f) else 1f
      val pos =
        Offset(
          points[i].x + (points[i + 1].x - points[i].x) * localT,
          points[i].y + (points[i + 1].y - points[i].y) * localT,
        )
      val angle =
        (atan2((points[i + 1].y - points[i].y).toDouble(), (points[i + 1].x - points[i].x).toDouble()) * 180.0 / PI)
          .toFloat()
      return PolylineSample(pos, angle, targetDist, totalLen)
    }
    acc += seg
  }
  return PolylineSample(points.last(), -90f, totalLen, totalLen)
}
