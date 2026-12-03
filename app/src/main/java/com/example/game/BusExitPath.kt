package com.example.game

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

val EXIT_SLOT_CENTERS_X_NORM = floatArrayOf(
  0.1280f, // Slot 0 (VIP)
  0.2370f, // Slot 1
  0.3360f, // Slot 2
  0.4350f, // Slot 3
  0.5340f, // Slot 4
  0.6340f, // Slot 5 (+ locked)
  0.7360f, // Slot 6 (+ locked)
  0.8400f, // Slot 7 (+ locked)
)
const val EXIT_SLOT_CARD_CENTER_Y_NORM = 0.3633f
const val EXIT_SLOT_CARD_TILT_DEG = -16.7f

val EXIT_SLOT_CENTERS_X_NORM_WINTER = floatArrayOf(
  0.1468f, // Slot 0 (VIP)
  0.2450f, // Slot 1
  0.3413f, // Slot 2
  0.4365f, // Slot 3
  0.5337f, // Slot 4
  0.6300f, // Slot 5 (+ locked)
  0.7262f, // Slot 6 (+ locked)
  0.8204f, // Slot 7 (+ locked)
)
const val EXIT_SLOT_CARD_CENTER_Y_NORM_WINTER = 0.3924f
const val EXIT_SLOT_CARD_TILT_DEG_WINTER = -15.0f

internal data class ExitPathSample(
  val pos: Offset,
  val angleDeg: Float,
  val distPx: Float,
  val totalLenPx: Float,
)

internal data class ExitPathData(
  val points: List<Offset>,
  val cumDist: FloatArray,
  val totalLenPx: Float,
  val cellPx: Float,
  val density: Float,
  val exitStraightEndDistPx: Float,
  val approachStartDistPx: Float,
  val entryLaneY: Float,
  val slotTargetCenter: Offset,
  val slotDrawW: Float,
  val slotDrawH: Float,
  val slotTiltDeg: Float,
  val usesLeftRoad: Boolean,
  val usesRightRoad: Boolean,
  val sideRoadMergeDistPx: Float,
  val exitPtY: Float,
  val initialAngleDeg: Float,
) {
  fun sampleAtFraction(fraction: Float): ExitPathSample {
    val targetDist = fraction.coerceIn(0f, 1f) * totalLenPx
    return sampleAtDist(targetDist)
  }

  fun sampleAtDist(targetDistRaw: Float): ExitPathSample {
    if (points.size <= 1 || totalLenPx <= 0.001f) {
      return ExitPathSample(points.firstOrNull() ?: Offset.Zero, initialAngleDeg, 0f, totalLenPx)
    }
    val targetDist = targetDistRaw.coerceIn(0f, totalLenPx)
    val pos = positionAtDist(targetDist)

    // Central-difference tangent over a short smooth window prevents quantized chord angle steps
    val win = (4.5f * density).coerceAtMost(totalLenPx * 0.25f).coerceAtLeast(0.5f)
    val dBehind = (targetDist - win).coerceAtLeast(0f)
    val dAhead = (targetDist + win).coerceAtMost(totalLenPx)
    val angleDeg =
      if (dAhead - dBehind > 0.05f) {
        val pBehind = positionAtDist(dBehind)
        val pAhead = positionAtDist(dAhead)
        (atan2((pAhead.y - pBehind.y).toDouble(), (pAhead.x - pBehind.x).toDouble()) * 180.0 / PI).toFloat()
      } else {
        initialAngleDeg
      }
    return ExitPathSample(pos = pos, angleDeg = angleDeg, distPx = targetDist, totalLenPx = totalLenPx)
  }

  private fun positionAtDist(dist: Float): Offset {
    if (dist <= 0f) return points.first()
    if (dist >= totalLenPx) return points.last()
    var lo = 0
    var hi = cumDist.size - 2
    while (lo < hi) {
      val mid = (lo + hi + 1) ushr 1
      if (cumDist[mid] <= dist) lo = mid else hi = mid - 1
    }
    val segStart = cumDist[lo]
    val segEnd = cumDist[lo + 1]
    val segLen = (segEnd - segStart).coerceAtLeast(1e-4f)
    val localT = ((dist - segStart) / segLen).coerceIn(0f, 1f)
    val a = points[lo]
    val b = points[lo + 1]
    return Offset(a.x + (b.x - a.x) * localT, a.y + (b.y - a.y) * localT)
  }
}

/**
 * C1-smooth speed profile:
 * - Quick acceleration out of the parking spot (0.00..0.10)
 * - Steady cruise speed along the exit road (0.10..0.76)
 * - Smooth deceleration as the bus glides into its parking slot (0.76..1.00)
 */
internal fun exitEase(rawProgress: Float): Float {
  val t = rawProgress.coerceIn(0f, 1f)
  val a = 0.10f
  val b = 0.24f
  val vc = 1f / (1f - 0.5f * (a + b))
  return when {
    t <= a -> 0.5f * vc * (t * t / a)
    t <= 1f - b -> 0.5f * vc * a + vc * (t - a)
    else -> {
      val u = (1f - t) / b
      1f - 0.5f * vc * b * u * u
    }
  }
}

private data class ExitPathCacheKey(
  val canvasW: Float,
  val canvasH: Float,
  val density: Float,
  val gridCols: Int,
  val gridRows: Int,
  val isOrthographicLot: Boolean,
  val useWinterSlotLayout: Boolean,
  val isExpandedWinterLot: Boolean,
  val startX: Float,
  val startY: Float,
  val slotIndex: Int,
  val effectiveDx: Float,
  val effectiveDy: Float,
  val directionOrdinal: Int,
  val capacity: Int,
  val lengthInCells: Float,
)

private val exitPathCacheLock = Any()
private val exitPathCache =
  object : LinkedHashMap<ExitPathCacheKey, ExitPathData>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<ExitPathCacheKey, ExitPathData>?): Boolean {
      return size > 64
    }
  }

internal fun buildBusExitPath(
  canvasW: Float,
  canvasH: Float,
  density: Float,
  gridCols: Int,
  gridRows: Int,
  isOrthographicLot: Boolean,
  vehicle: VehicleEntity,
  useWinterSlotLayout: Boolean = false,
  isExpandedWinterLot: Boolean = false,
): ExitPathData {
  val key =
    ExitPathCacheKey(
      canvasW = canvasW,
      canvasH = canvasH,
      density = density,
      gridCols = gridCols,
      gridRows = gridRows,
      isOrthographicLot = isOrthographicLot,
      useWinterSlotLayout = useWinterSlotLayout,
      isExpandedWinterLot = isExpandedWinterLot,
      startX = vehicle.startX,
      startY = vehicle.startY,
      slotIndex = vehicle.slotIndex,
      effectiveDx = if (isOrthographicLot) vehicle.effectiveDx else 0f,
      effectiveDy = if (isOrthographicLot) vehicle.effectiveDy else 0f,
      directionOrdinal = if (isOrthographicLot) -1 else vehicle.direction.ordinal,
      capacity = vehicle.capacity,
      lengthInCells = vehicle.lengthInCells,
    )
  synchronized(exitPathCacheLock) {
    exitPathCache[key]?.let { return it }
  }
  val safeW = canvasW.coerceAtLeast(100f)
  val safeH = canvasH.coerceAtLeast(100f)
  val lotTop = safeH * (if (useWinterSlotLayout) 0.448f else 0.452f)
  val lotH = safeH * (if (useWinterSlotLayout) 0.465f else 0.455f)

  val cellPx: Float
  val startPt: Offset
  if (isOrthographicLot) {
    val spanX = gridCols.toFloat().coerceAtLeast(4f)
    val spanY = gridRows.toFloat().coerceAtLeast(4f)
    val fillW =
      when {
        gridCols == 14 && gridRows == 16 -> 0.91f
        gridCols == 14 && gridRows == 11 && isExpandedWinterLot -> 0.87f
        gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.77f
        gridCols == 13 && gridRows == 14 -> 0.91f
        gridCols == 12 && gridRows == 14 -> 0.91f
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
        gridCols == 12 && gridRows == 14 -> 0.975f
        gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.910f
        gridCols == 12 && gridRows == 13 -> 0.88f
        else -> 0.84f
      }
    val cellByW = (safeW * fillW) / spanX
    val cellByH = (lotH * fillH) / spanY
    cellPx = min(cellByW, cellByH).coerceIn(14f * density, 44f * density)
    val centerX =
      safeW *
        when {
          gridCols == 14 && gridRows == 16 -> 0.493f
          gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.498f
          gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.500f
          else -> 0.495f
        }
    val centerY =
      lotTop +
        lotH *
        when {
          gridCols == 14 && gridRows == 16 -> 0.484f
          gridCols == 14 && gridRows == 11 && isExpandedWinterLot -> 0.460f
          gridCols == 14 && gridRows == 11 && useWinterSlotLayout -> 0.428f
          gridCols == 13 && gridRows == 14 -> 0.478f
          gridCols == 12 && gridRows == 14 -> 0.495f
          gridCols == 12 && gridRows == 13 && useWinterSlotLayout -> 0.480f
          else -> 0.515f
        }
    val du = vehicle.startX - gridCols * 0.5f
    val dv = vehicle.startY - gridRows * 0.5f
    startPt = Offset(centerX + du * cellPx, centerY + dv * cellPx)
  } else {
    val spanX = (gridCols * IsoProjection.UX + gridRows * IsoProjection.VX).coerceAtLeast(3.5f)
    val spanY = (gridCols * abs(IsoProjection.UY) + gridRows * IsoProjection.VY).coerceAtLeast(3.5f)
    val cellByW = (safeW * 0.88f) / spanX
    val cellByH = (lotH * 0.90f) / spanY
    cellPx = min(cellByW, cellByH).coerceIn(18f * density, 44f * density)
    val centerX = safeW * 0.49f
    val centerY = lotTop + lotH * 0.49f
    val du = vehicle.startX - gridCols * 0.5f
    val dv = vehicle.startY - gridRows * 0.5f
    startPt =
      Offset(
        centerX + (du * IsoProjection.UX + dv * IsoProjection.VX) * cellPx,
        centerY + (du * IsoProjection.UY + dv * IsoProjection.VY) * cellPx,
      )
  }

  val activeSlotCenters = if (useWinterSlotLayout) EXIT_SLOT_CENTERS_X_NORM_WINTER else EXIT_SLOT_CENTERS_X_NORM
  val slotCx =
    (if (vehicle.slotIndex in activeSlotCenters.indices) activeSlotCenters[vehicle.slotIndex]
    else 0.1313f + vehicle.slotIndex * 0.104f) * safeW
  val cardW = safeW * 0.0760f
  val cardH = safeH * 0.0725f
  val borderInset = maxOf(cardW * 0.056f, 1.8f * density)
  val innerW = (cardW - borderInset * 2f).coerceAtLeast(1f)
  val innerH = (cardH - borderInset * 2f).coerceAtLeast(1f)
  val targetHeightFrac =
    when {
      vehicle.capacity <= 16 -> 0.78f
      vehicle.capacity <= 24 -> 0.89f
      else -> 1.00f
    }
  val slotDrawW = (innerW * 0.92f).coerceAtLeast(1f)
  val slotDrawH = (innerH * targetHeightFrac).coerceAtLeast(1f)
  val topMargin =
    when {
      vehicle.capacity <= 16 -> innerH * 0.015f
      vehicle.capacity <= 24 -> innerH * 0.008f
      else -> 0f
    }
  val targetLocalY = -innerH * 0.5f + topMargin + slotDrawH * 0.5f
  val activeTiltDeg = if (useWinterSlotLayout) EXIT_SLOT_CARD_TILT_DEG_WINTER else EXIT_SLOT_CARD_TILT_DEG
  val tiltRad = (activeTiltDeg * PI / 180.0).toFloat()
  val slotCardCy = (if (useWinterSlotLayout) EXIT_SLOT_CARD_CENTER_Y_NORM_WINTER else EXIT_SLOT_CARD_CENTER_Y_NORM) * safeH
  val slotTarget =
    Offset(
      x = slotCx - targetLocalY * sin(tiltRad),
      y = slotCardCy + targetLocalY * cos(tiltRad),
    )

  val isLevel14CompactWinter = isOrthographicLot && gridCols == 14 && gridRows == 11 && useWinterSlotLayout && !isExpandedWinterLot
  val entryLaneY = safeH * (if (useWinterSlotLayout) 0.442f else 0.448f)
  val leftRoadX =
    safeW *
      when {
        isLevel14CompactWinter -> 0.086f
        useWinterSlotLayout -> 0.056f
        isOrthographicLot && gridCols >= 13 -> 0.062f
        else -> 0.078f
      }
  val rightRoadX =
    safeW *
      when {
        isLevel14CompactWinter -> 0.916f
        useWinterSlotLayout -> 0.944f
        isOrthographicLot && gridCols >= 13 -> 0.938f
        else -> 0.922f
      }
  val botRoadY =
    safeH *
      when {
        isLevel14CompactWinter -> 0.836f
        useWinterSlotLayout -> 0.905f
        else -> 0.895f
      }
  val cornerRadiusPx = (18f / 360f) * safeW

  val (rawDx, rawDy) =
    if (isOrthographicLot) {
      vehicle.effectiveDx to vehicle.effectiveDy
    } else {
      when (vehicle.direction) {
        Direction.RIGHT, Direction.UP_RIGHT -> IsoProjection.UX to IsoProjection.UY
        Direction.DOWN, Direction.DOWN_RIGHT -> IsoProjection.VX to IsoProjection.VY
        Direction.LEFT, Direction.DOWN_LEFT -> -IsoProjection.UX to -IsoProjection.UY
        Direction.UP, Direction.UP_LEFT -> -IsoProjection.VX to -IsoProjection.VY
      }
    }
  val dirLen = hypot(rawDx.toDouble(), rawDy.toDouble()).toFloat().coerceAtLeast(1e-4f)
  val ux = rawDx / dirLen
  val uy = rawDy / dirLen
  val initialAngleDeg = (atan2(uy.toDouble(), ux.toDouble()) * 180.0 / PI).toFloat()

  val tX =
    when {
      ux < -0.01f -> ((leftRoadX - startPt.x) / ux).let { if (it > 1f * density) it else Float.MAX_VALUE }
      ux > 0.01f -> ((rightRoadX - startPt.x) / ux).let { if (it > 1f * density) it else Float.MAX_VALUE }
      else -> Float.MAX_VALUE
    }
  val tY =
    when {
      uy < -0.01f -> ((entryLaneY - startPt.y) / uy).let { if (it > 1f * density) it else Float.MAX_VALUE }
      uy > 0.01f -> ((botRoadY - startPt.y) / uy).let { if (it > 1f * density) it else Float.MAX_VALUE }
      else -> Float.MAX_VALUE
    }
  val hitT =
    min(tX, tY).let { minHit ->
      if (minHit == Float.MAX_VALUE) cellPx * 0.45f else minHit
    }
  val exitPt = Offset(startPt.x + ux * hitT, startPt.y + uy * hitT)

  val upDist = (entryLaneY - slotTarget.y).coerceAtLeast(4f * density)
  val bayEntryX = (slotTarget.x - tan(tiltRad) * upDist).coerceIn(leftRoadX, rightRoadX)

  var usesLeftRoad = false
  var usesRightRoad = false

  val rawWaypoints = buildList {
    add(startPt)
    add(exitPt)
    if (exitPt.y > entryLaneY + 4f * density) {
      val sideX =
        when {
          ux < -0.15f -> leftRoadX
          ux > 0.15f -> rightRoadX
          else -> if (abs(exitPt.x - leftRoadX) <= abs(exitPt.x - rightRoadX)) leftRoadX else rightRoadX
        }
      usesLeftRoad = abs(sideX - leftRoadX) < 1f
      usesRightRoad = abs(sideX - rightRoadX) < 1f
      if (abs(exitPt.x - sideX) > 4f * density) {
        add(Offset(sideX, exitPt.y))
      }
      add(Offset(sideX, entryLaneY))
      if (abs(bayEntryX - sideX) > 10f * density) {
        add(Offset(bayEntryX, entryLaneY))
      }
    } else {
      val clampedX = exitPt.x.coerceIn(leftRoadX, rightRoadX)
      if (abs(exitPt.y - entryLaneY) > 4f * density) {
        add(Offset(clampedX, entryLaneY))
      }
      if (abs(bayEntryX - clampedX) > 8f * density) {
        add(Offset(bayEntryX, entryLaneY))
      }
    }
    add(slotTarget)
  }

  val waypoints = cleanExitWaypoints(rawWaypoints, minSegPx = 3f * density)
  val curvedPoints = roundExitCorners(waypoints, radiusPx = cornerRadiusPx, arcSteps = 24)

  val cumDist = FloatArray(curvedPoints.size)
  var acc = 0f
  for (i in 1 until curvedPoints.size) {
    acc += hypot(curvedPoints[i].x - curvedPoints[i - 1].x, curvedPoints[i].y - curvedPoints[i - 1].y)
    cumDist[i] = acc
  }
  val totalLenPx = acc.coerceAtLeast(1f)

  val firstSegLen =
    if (waypoints.size >= 2) hypot(waypoints[1].x - waypoints[0].x, waypoints[1].y - waypoints[0].y)
    else totalLenPx
  val firstCut =
    if (waypoints.size >= 3) {
      val d2 = hypot(waypoints[2].x - waypoints[1].x, waypoints[2].y - waypoints[1].y)
      minOf(cornerRadiusPx, firstSegLen * 0.45f, d2 * 0.45f)
    } else {
      0f
    }
  val exitStraightEndDistPx = (firstSegLen - firstCut).coerceIn(0f, totalLenPx)

  val lastSegLen =
    if (waypoints.size >= 2) {
      val n = waypoints.size
      hypot(waypoints[n - 1].x - waypoints[n - 2].x, waypoints[n - 1].y - waypoints[n - 2].y)
    } else {
      totalLenPx
    }
  val lastCut =
    if (waypoints.size >= 3) {
      val n = waypoints.size
      val prevLen = hypot(waypoints[n - 2].x - waypoints[n - 3].x, waypoints[n - 2].y - waypoints[n - 3].y)
      minOf(cornerRadiusPx, lastSegLen * 0.45f, prevLen * 0.45f)
    } else {
      0f
    }
  val approachStartDistPx = (totalLenPx - (lastSegLen + lastCut * 0.35f)).coerceIn(0f, totalLenPx)

  val busHalfLenPx = vehicle.lengthInCells * cellPx * 0.46f
  val sideRoadMergeDistPx = (firstSegLen - busHalfLenPx - 6f * density).coerceAtLeast(0f)

  val result =
    ExitPathData(
      points = curvedPoints,
      cumDist = cumDist,
      totalLenPx = totalLenPx,
      cellPx = cellPx,
      density = density,
      exitStraightEndDistPx = exitStraightEndDistPx,
      approachStartDistPx = approachStartDistPx,
      entryLaneY = entryLaneY,
      slotTargetCenter = slotTarget,
      slotDrawW = slotDrawW,
      slotDrawH = slotDrawH,
      slotTiltDeg = activeTiltDeg,
      usesLeftRoad = usesLeftRoad,
      usesRightRoad = usesRightRoad,
      sideRoadMergeDistPx = sideRoadMergeDistPx,
      exitPtY = exitPt.y,
      initialAngleDeg = initialAngleDeg,
    )
  synchronized(exitPathCacheLock) {
    exitPathCache[key] = result
  }
  return result
}

private fun cleanExitWaypoints(points: List<Offset>, minSegPx: Float): List<Offset> {
  if (points.size <= 2) return points
  val dedup = mutableListOf<Offset>()
  for (i in points.indices) {
    val pt = points[i]
    if (dedup.isEmpty()) {
      dedup.add(pt)
    } else if (i == points.lastIndex) {
      if (hypot(pt.x - dedup.last().x, pt.y - dedup.last().y) <= minSegPx && dedup.size > 1) {
        dedup[dedup.lastIndex] = pt
      } else if (hypot(pt.x - dedup.last().x, pt.y - dedup.last().y) > 0.5f) {
        dedup.add(pt)
      }
    } else if (hypot(pt.x - dedup.last().x, pt.y - dedup.last().y) > minSegPx) {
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
    if (lenProd > 0.01f && cross / lenProd > 0.015f) {
      simplified.add(b)
    }
  }
  simplified.add(dedup.last())
  return simplified
}

private fun roundExitCorners(
  points: List<Offset>,
  radiusPx: Float,
  arcSteps: Int = 24,
): List<Offset> {
  if (points.size <= 2) return points
  val out = mutableListOf(points.first())
  for (i in 1 until points.size - 1) {
    val prev = points[i - 1]
    val curr = points[i]
    val next = points[i + 1]
    val d1 = hypot(curr.x - prev.x, curr.y - prev.y)
    val d2 = hypot(next.x - curr.x, next.y - curr.y)
    if (d1 < 1.5f || d2 < 1.5f) {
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

/**
 * Signed surface gap in dp/px between two oriented bus capsules.
 * Negative means overlapping; positive means clear gap between bodies.
 */
internal fun busCapsuleSurfaceGap(
  posA: Offset,
  angleDegA: Float,
  lenCellsA: Float,
  widCellsA: Float,
  posB: Offset,
  angleDegB: Float,
  lenCellsB: Float,
  widCellsB: Float,
  cellPx: Float,
): Float {
  val rA = widCellsA * cellPx * 0.39f
  val halfSpineA = (lenCellsA * cellPx * 0.46f - rA).coerceAtLeast(0.5f)
  val radA = angleDegA * (PI / 180.0)
  val dxA = cos(radA).toFloat() * halfSpineA
  val dyA = sin(radA).toFloat() * halfSpineA
  val a0 = Offset(posA.x - dxA, posA.y - dyA)
  val a1 = Offset(posA.x + dxA, posA.y + dyA)

  val rB = widCellsB * cellPx * 0.39f
  val halfSpineB = (lenCellsB * cellPx * 0.46f - rB).coerceAtLeast(0.5f)
  val radB = angleDegB * (PI / 180.0)
  val dxB = cos(radB).toFloat() * halfSpineB
  val dyB = sin(radB).toFloat() * halfSpineB
  val b0 = Offset(posB.x - dxB, posB.y - dyB)
  val b1 = Offset(posB.x + dxB, posB.y + dyB)

  val centerDist = segmentToSegmentDistance(a0, a1, b0, b1)
  return centerDist - (rA + rB)
}

private fun segmentToSegmentDistance(p1: Offset, q1: Offset, p2: Offset, q2: Offset): Float {
  val d1x = q1.x - p1.x
  val d1y = q1.y - p1.y
  val d2x = q2.x - p2.x
  val d2y = q2.y - p2.y
  val rx = p1.x - p2.x
  val ry = p1.y - p2.y

  val a = d1x * d1x + d1y * d1y
  val e = d2x * d2x + d2y * d2y
  val f = d2x * rx + d2y * ry

  val s: Float
  val t: Float
  if (a <= 1e-6f && e <= 1e-6f) {
    return hypot(rx, ry)
  } else if (a <= 1e-6f) {
    s = 0f
    t = (f / e).coerceIn(0f, 1f)
  } else {
    val c = d1x * rx + d1y * ry
    if (e <= 1e-6f) {
      t = 0f
      s = (-c / a).coerceIn(0f, 1f)
    } else {
      val b = d1x * d2x + d1y * d2y
      val denom = a * e - b * b
      var sTmp = if (denom != 0f) ((b * f - c * e) / denom).coerceIn(0f, 1f) else 0f
      var tTmp = (b * sTmp + f) / e
      if (tTmp < 0f) {
        tTmp = 0f
        sTmp = (-c / a).coerceIn(0f, 1f)
      } else if (tTmp > 1f) {
        tTmp = 1f
        sTmp = ((b - c) / a).coerceIn(0f, 1f)
      }
      s = sTmp
      t = tTmp
    }
  }

  val cx = p1.x + d1x * s - (p2.x + d2x * t)
  val cy = p1.y + d1y * s - (p2.y + d2y * t)
  return hypot(cx, cy)
}
