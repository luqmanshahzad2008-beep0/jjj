package com.example.game

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class OrientedBox(
  val cx: Float,
  val cy: Float,
  val halfL: Float,
  val halfW: Float,
  val cosA: Float,
  val sinA: Float,
) {
  fun corners(): Array<Pair<Float, Float>> {
    val ux = cosA * halfL
    val uy = sinA * halfL
    val vx = -sinA * halfW
    val vy = cosA * halfW
    return arrayOf(
      Pair(cx + ux + vx, cy + uy + vy),
      Pair(cx + ux - vx, cy + uy - vy),
      Pair(cx - ux - vx, cy - uy - vy),
      Pair(cx - ux + vx, cy - uy + vy),
    )
  }
}

object CollisionEngine {

  fun boxFor(
    cx: Float,
    cy: Float,
    lengthInCells: Float,
    widthInCells: Float,
    angleDeg: Float,
    shrinkMargin: Float = 0.04f,
    shrinkWidthMargin: Float = 0.13f,
  ): OrientedBox {
    val angle = (angleDeg * kotlin.math.PI / 180.0).toFloat()
    return OrientedBox(
      cx = cx,
      cy = cy,
      halfL = (lengthInCells * 0.5f - shrinkMargin).coerceAtLeast(0.15f),
      halfW = (widthInCells * 0.5f - shrinkWidthMargin).coerceAtLeast(0.15f),
      cosA = cos(angle),
      sinA = sin(angle),
    )
  }

  fun boxFor(
    cx: Float,
    cy: Float,
    lengthInCells: Float,
    widthInCells: Float,
    direction: Direction,
    shrinkMargin: Float = 0.04f,
    shrinkWidthMargin: Float = 0.13f,
  ): OrientedBox =
    boxFor(
      cx = cx,
      cy = cy,
      lengthInCells = lengthInCells,
      widthInCells = widthInCells,
      angleDeg = direction.angleDeg,
      shrinkMargin = shrinkMargin,
      shrinkWidthMargin = shrinkWidthMargin,
    )

  fun boxForVehicle(v: VehicleEntity, cx: Float = v.x, cy: Float = v.y): OrientedBox {
    return boxFor(
      cx = cx,
      cy = cy,
      lengthInCells = v.lengthInCells,
      widthInCells = v.widthInCells,
      angleDeg = v.effectiveAngleDeg,
    )
  }

  fun overlaps(a: OrientedBox, b: OrientedBox): Boolean {
    // Quick bounding radius check
    val rA = a.halfL + a.halfW
    val rB = b.halfL + b.halfW
    val dx = b.cx - a.cx
    val dy = b.cy - a.cy
    if (dx * dx + dy * dy > (rA + rB) * (rA + rB)) return false

    val uAx = a.cosA
    val uAy = a.sinA
    val vAx = -a.sinA
    val vAy = a.cosA

    val uBx = b.cosA
    val uBy = b.sinA
    val vBx = -b.sinA
    val vBy = b.cosA

    val ruu = abs(uAx * uBx + uAy * uBy)
    val ruv = abs(uAx * vBx + uAy * vBy)
    val rvu = abs(vAx * uBx + vAy * uBy)
    val rvv = abs(vAx * vBx + vAy * vBy)

    if (abs(dx * uAx + dy * uAy) >= a.halfL + b.halfL * ruu + b.halfW * ruv) return false
    if (abs(dx * vAx + dy * vAy) >= a.halfW + b.halfL * rvu + b.halfW * rvv) return false
    if (abs(dx * uBx + dy * uBy) >= b.halfL + a.halfL * ruu + a.halfW * rvu) return false
    if (abs(dx * vBx + dy * vBy) >= b.halfW + a.halfL * ruv + a.halfW * rvv) return false

    return true
  }

  private fun boxesOverlap(
    ax: Float,
    ay: Float,
    aHalfL: Float,
    aHalfW: Float,
    aCosA: Float,
    aSinA: Float,
    b: OrientedBox,
  ): Boolean {
    val rA = aHalfL + aHalfW
    val rB = b.halfL + b.halfW
    val dx = b.cx - ax
    val dy = b.cy - ay
    if (dx * dx + dy * dy > (rA + rB) * (rA + rB)) return false

    val uAx = aCosA
    val uAy = aSinA
    val vAx = -aSinA
    val vAy = aCosA

    val uBx = b.cosA
    val uBy = b.sinA
    val vBx = -b.sinA
    val vBy = b.cosA

    val ruu = abs(uAx * uBx + uAy * uBy)
    val ruv = abs(uAx * vBx + uAy * vBy)
    val rvu = abs(vAx * uBx + vAy * uBy)
    val rvv = abs(vAx * vBx + vAy * vBy)

    if (abs(dx * uAx + dy * uAy) >= aHalfL + b.halfL * ruu + b.halfW * ruv) return false
    if (abs(dx * vAx + dy * vAy) >= aHalfW + b.halfL * rvu + b.halfW * rvv) return false
    if (abs(dx * uBx + dy * uBy) >= b.halfL + aHalfL * ruu + aHalfW * rvu) return false
    if (abs(dx * vBx + dy * vBy) >= b.halfW + aHalfL * ruv + aHalfW * rvv) return false

    return true
  }

  data class SweepResult(
    val isClear: Boolean,
    val blockerId: Int?,
    val freeDistance: Float,
  )

  fun checkPath(
    vehicle: VehicleEntity,
    othersInLot: List<VehicleEntity>,
    gridCols: Int,
    gridRows: Int,
    tunnels: List<TunnelState> = emptyList(),
  ): SweepResult {
    val step = 0.08f
    val maxDist = max(gridCols, gridRows).toFloat() + vehicle.lengthInCells + 2.0f
    var dist = step
    var lastClearDist = 0f

    val angle = (vehicle.effectiveAngleDeg * kotlin.math.PI / 180.0).toFloat()
    val vCosA = cos(angle)
    val vSinA = sin(angle)
    val vHalfL = (vehicle.lengthInCells * 0.5f - 0.04f).coerceAtLeast(0.15f)
    val vHalfW = (vehicle.widthInCells * 0.5f - 0.13f).coerceAtLeast(0.15f)
    val vDx = vehicle.effectiveDx
    val vDy = vehicle.effectiveDy

    val otherBoxes = ArrayList<OrientedBox>(othersInLot.size)
    val otherIds = IntArray(othersInLot.size)
    var otherCount = 0
    for (i in othersInLot.indices) {
      val other = othersInLot[i]
      if (other.id == vehicle.id) continue
      otherBoxes.add(boxForVehicle(other))
      otherIds[otherCount++] = other.id
    }

    var activeIndoorTunnelBoxes: ArrayList<OrientedBox>? = null
    if (tunnels.isNotEmpty()) {
      for (t in tunnels) {
        if (t.portalX != null && t.portalY != null && t.queue.isNotEmpty()) {
          if (activeIndoorTunnelBoxes == null) {
            activeIndoorTunnelBoxes = ArrayList(tunnels.size)
          }
          val isHoriz = t.spawnDirection == Direction.LEFT || t.spawnDirection == Direction.RIGHT
          activeIndoorTunnelBoxes.add(
            OrientedBox(
              cx = t.portalX,
              cy = t.portalY,
              halfL = if (isHoriz) 0.55f else 0.65f,
              halfW = if (isHoriz) 0.65f else 0.55f,
              cosA = 1f,
              sinA = 0f,
            )
          )
        }
      }
    }

    while (dist <= maxDist) {
      val nx = vehicle.x + vDx * dist
      val ny = vehicle.y + vDy * dist

      for (i in 0 until otherCount) {
        val otherBox = otherBoxes[i]
        if (boxesOverlap(nx, ny, vHalfL, vHalfW, vCosA, vSinA, otherBox)) {
          var lo = lastClearDist
          var hi = dist
          repeat(6) {
            val mid = (lo + hi) * 0.5f
            if (boxesOverlap(vehicle.x + vDx * mid, vehicle.y + vDy * mid, vHalfL, vHalfW, vCosA, vSinA, otherBox)) {
              hi = mid
            } else {
              lo = mid
            }
          }
          return SweepResult(
            isClear = false,
            blockerId = otherIds[i],
            freeDistance = lo,
          )
        }
      }

      if (activeIndoorTunnelBoxes != null) {
        for (i in activeIndoorTunnelBoxes.indices) {
          val tBox = activeIndoorTunnelBoxes[i]
          val fwdDot = (tBox.cx - vehicle.x) * vDx + (tBox.cy - vehicle.y) * vDy
          if (fwdDot <= 0f && boxesOverlap(vehicle.x, vehicle.y, vHalfL, vHalfW, vCosA, vSinA, tBox)) continue
          if (boxesOverlap(nx, ny, vHalfL, vHalfW, vCosA, vSinA, tBox)) {
            var lo = lastClearDist
            var hi = dist
            repeat(6) {
              val mid = (lo + hi) * 0.5f
              if (boxesOverlap(vehicle.x + vDx * mid, vehicle.y + vDy * mid, vHalfL, vHalfW, vCosA, vSinA, tBox)) {
                hi = mid
              } else {
                lo = mid
              }
            }
            return SweepResult(
              isClear = false,
              blockerId = null,
              freeDistance = lo,
            )
          }
        }
      }

      // If the vehicle center + halfLength has exited the lot bounds, path is clear
      val outX = nx < -vehicle.lengthInCells * 0.6f || nx > gridCols + vehicle.lengthInCells * 0.6f
      val outY = ny < -vehicle.lengthInCells * 0.6f || ny > gridRows + vehicle.lengthInCells * 0.6f
      if (outX || outY) {
        return SweepResult(isClear = true, blockerId = null, freeDistance = dist)
      }

      lastClearDist = dist
      dist += step
    }

    return SweepResult(isClear = true, blockerId = null, freeDistance = maxDist)
  }

  /**
   * Verifies with backtracking DFS (and visited-state memoization) whether there exists
   * a valid tap order to clear all vehicles in the lot and queued tunnels.
   */
  fun canClearAll(
    lotVehicles: List<VehicleEntity>,
    tunnels: List<TunnelState>,
    gridCols: Int,
    gridRows: Int,
  ): Boolean {
    if (tunnels.all { it.queue.isEmpty() } && lotVehicles.size <= 64) {
      return solveLotDfs(lotVehicles, gridCols, gridRows)
    }
    return solveWithTunnelsDfs(
      active = lotVehicles,
      tunnelQueues = tunnels.map { it to it.queue },
      gridCols = gridCols,
      gridRows = gridRows,
      nextSyntheticId = 100_000,
      stepsRemaining = 120,
    )
  }

  private fun solveLotDfs(
    lotVehicles: List<VehicleEntity>,
    gridCols: Int,
    gridRows: Int,
  ): Boolean {
    val n = lotVehicles.size
    if (n == 0) return true

    // Precompute which vehicles block each vehicle i along its straight exit path
    val blockersMask = LongArray(n)
    val boxes = Array(n) { boxForVehicle(lotVehicles[it]) }
    for (i in 0 until n) {
      val v = lotVehicles[i]
      val b = boxes[i]
      val step = 0.08f
      val maxDist = max(gridCols, gridRows).toFloat() + v.lengthInCells + 2.0f
      var dist = step
      var mask = 0L
      val vDx = v.effectiveDx
      val vDy = v.effectiveDy
      while (dist <= maxDist) {
        val nx = v.x + vDx * dist
        val ny = v.y + vDy * dist
        for (j in 0 until n) {
          if (i == j) continue
          if (boxesOverlap(nx, ny, b.halfL, b.halfW, b.cosA, b.sinA, boxes[j])) {
            mask = mask or (1L shl j)
          }
        }
        val outX = nx < -v.lengthInCells * 0.6f || nx > gridCols + v.lengthInCells * 0.6f
        val outY = ny < -v.lengthInCells * 0.6f || ny > gridRows + v.lengthInCells * 0.6f
        if (outX || outY) break
        dist += step
      }
      blockersMask[i] = mask
    }

    val fullMask = if (n == 64) -1L else (1L shl n) - 1L
    val failedStates = HashSet<Long>()
    var visitedStates = 0

    fun dfs(presentMask: Long): Boolean {
      if (presentMask == 0L) return true
      if (presentMask in failedStates) return false
      if (++visitedStates > 8000) return false

      for (i in 0 until n) {
        if ((presentMask and (1L shl i)) == 0L) continue
        if ((blockersMask[i] and presentMask) == 0L) {
          if (dfs(presentMask xor (1L shl i))) return true
        }
      }
      failedStates.add(presentMask)
      return false
    }

    return dfs(fullMask)
  }

  private fun solveWithTunnelsDfs(
    active: List<VehicleEntity>,
    tunnelQueues: List<Pair<TunnelState, List<TunnelVehicleSpec>>>,
    gridCols: Int,
    gridRows: Int,
    nextSyntheticId: Int,
    stepsRemaining: Int,
  ): Boolean {
    val curActive = active.toMutableList()
    val curQueues = tunnelQueues.map { it.first to it.second.toMutableList() }
    var synthId = nextSyntheticId

    var spawned: Boolean
    do {
      spawned = false
      for ((tunnel, q) in curQueues) {
        if (q.isEmpty()) continue
        val nextSpec = q.first()
        val length = nextSpec.lengthOverrideCells ?: vehicleLengthForCapacity(nextSpec.capacity)
        val spawnX =
          tunnel.spawnX
            ?: if (tunnel.side == TunnelSide.LEFT) length * 0.5f + 0.12f
            else gridCols - length * 0.5f - 0.12f
        val spawnY = tunnel.spawnY ?: (tunnel.row + 0.5f)
        val candidate =
          VehicleEntity(
            id = synthId,
            color = nextSpec.color,
            direction = nextSpec.direction,
            capacity = nextSpec.capacity,
            x = spawnX,
            y = spawnY,
            lengthOverrideCells = nextSpec.lengthOverrideCells,
            widthOverrideCells = nextSpec.widthOverrideCells,
          )
        val candidateBox = boxForVehicle(candidate)
        if (curActive.none { overlaps(candidateBox, boxForVehicle(it)) }) {
          q.removeAt(0)
          curActive.add(candidate)
          synthId++
          spawned = true
        }
      }
    } while (spawned)

    if (curActive.isEmpty() && curQueues.all { it.second.isEmpty() }) return true
    if (curQueues.all { it.second.isEmpty() } && curActive.size <= 64) {
      return solveLotDfs(curActive, gridCols, gridRows)
    }
    if (stepsRemaining <= 0) return false

    val activeTunnels =
      curQueues.mapNotNull { (t, q) ->
        if (t.portalX != null && q.isNotEmpty()) t.copy(queue = q) else null
      }
    val clearCandidates = curActive.filter { checkPath(it, curActive, gridCols, gridRows, activeTunnels).isClear }
    if (clearCandidates.isEmpty()) return false

    for (candidate in clearCandidates.take(4)) {
      val nextActive = curActive.filter { it.id != candidate.id }
      val nextQueues = curQueues.map { it.first to it.second.toList() }
      if (solveWithTunnelsDfs(nextActive, nextQueues, gridCols, gridRows, synthId, stepsRemaining - 1)) {
        return true
      }
    }
    return false
  }

  fun isGreedySolvable(
    lotVehicles: List<VehicleEntity>,
    gridCols: Int,
    gridRows: Int,
  ): Boolean {
    val remaining = lotVehicles.toMutableList()
    while (remaining.isNotEmpty()) {
      val free = remaining.firstOrNull { checkPath(it, remaining, gridCols, gridRows).isClear } ?: return false
      remaining.remove(free)
    }
    return true
  }

  fun firstUnblockedVehicleId(
    lotVehicles: List<VehicleEntity>,
    gridCols: Int,
    gridRows: Int,
  ): Int? {
    return lotVehicles.firstOrNull { v ->
      (v.stage == VehicleStage.IN_LOT || v.stage == VehicleStage.INTRO_SLIDING) &&
        checkPath(v, lotVehicles, gridCols, gridRows).isClear
    }?.id
  }

  fun pointHitsVehicle(px: Float, py: Float, v: VehicleEntity, extraPadding: Float = 0.08f): Boolean {
    val dx = px - v.x
    val dy = py - v.y
    val cosA = cos(-v.effectiveAngleRad)
    val sinA = sin(-v.effectiveAngleRad)
    val localX = dx * cosA - dy * sinA
    val localY = dx * sinA + dy * cosA
    return abs(localX) <= (v.lengthInCells * 0.5f + extraPadding) &&
      abs(localY) <= (v.widthInCells * 0.5f + extraPadding)
  }
}
