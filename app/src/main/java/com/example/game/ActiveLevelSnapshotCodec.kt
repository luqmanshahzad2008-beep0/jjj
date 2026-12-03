package com.example.game

import org.json.JSONArray
import org.json.JSONObject

data class ActiveBoardStreamSnapshot(
  val targetVehicleId: Int,
  val targetSlotIndex: Int,
  val color: VehicleColor,
  val remainingToLaunch: Int,
  val centerRingOnly: Boolean,
)

data class ActiveLevelSnapshot(
  val levelNumber: Int,
  val vehicles: List<VehicleEntity>,
  val tunnels: List<TunnelState>,
  val slots: List<WaitingSlotState>,
  val passengers: List<ConveyorPassenger>,
  val activeBoardStreams: List<ActiveBoardStreamSnapshot>,
  val totalPassengersInLevel: Int,
  val boardedPassengersTotal: Int,
  val conveyorOffsetPx: Float,
  val usedRevive: Boolean,
  val bumpsCount: Int,
  val introRingFillComplete: Boolean,
  val introElapsedSec: Float,
  val introCommonSlideDist: Float,
  val armFeedLatched: Boolean,
  val armFeedPreferRight: Boolean,
  val nextEntityId: Int,
  val nextExitOrder: Int,
  val showBoardBoosterHand: Boolean,
  val showRefreshBoosterHand: Boolean,
  val showVipBoosterHand: Boolean,
  val laneWidthDp: Float,
  val laneHeightDp: Float,
)

object ActiveLevelSnapshotCodec {

  private const val SNAPSHOT_VERSION = 1

  fun encode(
    state: GameUiState,
    activeBoardStreams: List<ActiveBoardStreamSnapshot>,
    introRingFillComplete: Boolean,
    introElapsedSec: Float,
    introCommonSlideDist: Float,
    armFeedLatched: Boolean,
    armFeedPreferRight: Boolean,
    nextEntityId: Int,
    nextExitOrder: Int,
    laneWidthDp: Float,
    laneHeightDp: Float,
  ): String? {
    if (state.outcome != GameOutcome.PLAYING && state.outcome != GameOutcome.PAUSED) {
      return null
    }

    val workingVehicles = state.vehicles.toMutableList()
    val workingSlots = state.slots.toMutableList()
    var workingBoardedTotal = state.boardedPassengersTotal

    // Settle any VIP helicopter airlift onto its VIP bay cleanly
    val heli = state.vipHelicopter
    if (heli != null) {
      val targetSlot = heli.targetSlotIndex
      val vIdx = workingVehicles.indexOfFirst { it.id == heli.targetVehicleId }
      if (vIdx >= 0 && targetSlot in workingSlots.indices) {
        val bus = workingVehicles[vIdx]
        workingVehicles[vIdx] =
          bus.copy(
            stage = VehicleStage.PARKED,
            slotIndex = targetSlot,
            animProgress = 1f,
            roofOpenProgress = 1f,
            isMystery = false,
          )
        workingSlots[targetSlot] =
          workingSlots[targetSlot].copy(unlocked = true, occupantVehicleId = bus.id)
      }
    }

    // Settle any mid-air jumping passengers into their target bus so no passengers are lost
    for (jump in state.jumpingPassengers) {
      val vIdx = workingVehicles.indexOfFirst { it.id == jump.targetVehicleId }
      if (vIdx >= 0) {
        val bus = workingVehicles[vIdx]
        if (bus.stage != VehicleStage.DEPARTING_FULL && bus.boardedCount < bus.capacity) {
          val nextBoarded = (bus.boardedCount + 1).coerceAtMost(bus.capacity)
          workingBoardedTotal += 1
          if (nextBoarded >= bus.capacity) {
            workingVehicles[vIdx] =
              bus.copy(
                boardedCount = nextBoarded,
                reservedCount = nextBoarded,
                stage = VehicleStage.DEPARTING_FULL,
                animProgress = 1f,
                roofOpenProgress = 1f,
              )
            val sIdx = bus.slotIndex
            if (sIdx in workingSlots.indices && workingSlots[sIdx].occupantVehicleId == bus.id) {
              val s = workingSlots[sIdx]
              workingSlots[sIdx] =
                if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
                else s.copy(occupantVehicleId = null)
            }
          } else {
            workingVehicles[vIdx] =
              bus.copy(
                boardedCount = nextBoarded,
                reservedCount = nextBoarded,
              )
          }
        }
      }
    }

    // Normalize remaining vehicles: omit departed buses, snap moving buses to stable states
    val normalizedVehicles = mutableListOf<VehicleEntity>()
    val parkedVehicleIdsBySlot = mutableMapOf<Int, Int>()
    for (v in workingVehicles) {
      when (v.stage) {
        VehicleStage.DEPARTING_FULL -> {
          // Already full & leaving: omit from board and ensure slot is freed
          val sIdx = v.slotIndex
          if (sIdx in workingSlots.indices && workingSlots[sIdx].occupantVehicleId == v.id) {
            val s = workingSlots[sIdx]
            workingSlots[sIdx] =
              if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
              else s.copy(occupantVehicleId = null)
          }
        }
        VehicleStage.INTRO_SLIDING,
        VehicleStage.SHUFFLING,
        VehicleStage.SPAWNING_FROM_TUNNEL -> {
          normalizedVehicles.add(
            v.copy(
              stage = VehicleStage.IN_LOT,
              x = v.targetX,
              y = v.targetY,
              startX = v.targetX,
              startY = v.targetY,
              animProgress = 1f,
              introDelayRemaining = 0f,
              bumpOffset = 0f,
              bumpMaxDist = 0f,
              shakePhase = 0f,
              bumpDirX = 0f,
              bumpDirY = 0f,
              hitWobbleTiltDeg = 0f,
              hitDelayRemaining = 0f,
              isHitWobble = false,
              flashRedTimer = 0f,
              colorShuffleFlashTimer = 0f,
              colorShufflePrevColor = null,
              bounceTimer = 0f,
              squashFactor = 1f,
              shuffleLiftOffset = 0f,
              shuffleRenderAngleDeg = null,
            )
          )
        }
        VehicleStage.VIP_AIRLIFT,
        VehicleStage.EXITING_LOT,
        VehicleStage.DRIVING_TO_SLOT,
        VehicleStage.PARKED -> {
          val sIdx = v.slotIndex
          if (sIdx in workingSlots.indices) {
            val clampedBoarded = v.boardedCount.coerceIn(0, v.capacity)
            if (clampedBoarded >= v.capacity) {
              val s = workingSlots[sIdx]
              if (s.occupantVehicleId == v.id) {
                workingSlots[sIdx] =
                  if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
                  else s.copy(occupantVehicleId = null)
              }
            } else {
              val fixed =
                v.copy(
                  stage = VehicleStage.PARKED,
                  slotIndex = sIdx,
                  boardedCount = clampedBoarded,
                  reservedCount = clampedBoarded,
                  animProgress = 1f,
                  roofOpenProgress = 1f,
                  isMystery = false,
                  bumpOffset = 0f,
                  bumpMaxDist = 0f,
                  shakePhase = 0f,
                  bumpDirX = 0f,
                  bumpDirY = 0f,
                  hitWobbleTiltDeg = 0f,
                  hitDelayRemaining = 0f,
                  isHitWobble = false,
                  flashRedTimer = 0f,
                  colorShuffleFlashTimer = 0f,
                  colorShufflePrevColor = null,
                  bounceTimer = 0f,
                  squashFactor = 1f,
                )
              normalizedVehicles.add(fixed)
              parkedVehicleIdsBySlot[sIdx] = fixed.id
              val s = workingSlots[sIdx]
              workingSlots[sIdx] =
                if (s.kind == SlotKind.VIP) s.copy(unlocked = true, occupantVehicleId = fixed.id)
                else s.copy(unlocked = true, occupantVehicleId = fixed.id)
            }
          }
        }
        VehicleStage.IN_LOT -> {
          normalizedVehicles.add(
            v.copy(
              bumpOffset = 0f,
              bumpMaxDist = 0f,
              shakePhase = 0f,
              bumpDirX = 0f,
              bumpDirY = 0f,
              hitWobbleTiltDeg = 0f,
              hitDelayRemaining = 0f,
              isHitWobble = false,
              flashRedTimer = 0f,
              colorShuffleFlashTimer = 0f,
              colorShufflePrevColor = null,
              bounceTimer = 0f,
              squashFactor = 1f,
            )
          )
        }
      }
    }

    // Reconcile slot occupancy against normalized parked vehicles
    for (idx in workingSlots.indices) {
      val s = workingSlots[idx]
      val expectedId = parkedVehicleIdsBySlot[idx]
      workingSlots[idx] =
        if (expectedId != null) {
          s.copy(unlocked = true, occupantVehicleId = expectedId)
        } else if (s.kind == SlotKind.VIP) {
          s.copy(unlocked = false, occupantVehicleId = null)
        } else {
          s.copy(occupantVehicleId = null)
        }
    }

    // If level is effectively complete already, do not save a resumable snapshot
    if (normalizedVehicles.isEmpty() && state.passengers.isEmpty()) {
      return null
    }

    val parkedIds = parkedVehicleIdsBySlot.values.toHashSet()
    val validStreams =
      activeBoardStreams.filter { it.targetVehicleId in parkedIds && it.remainingToLaunch > 0 }

    val root = JSONObject()
    root.put("version", SNAPSHOT_VERSION)
    root.put("levelNumber", state.levelNumber)
    root.put("totalPassengersInLevel", state.totalPassengersInLevel)
    root.put("boardedPassengersTotal", workingBoardedTotal)
    root.put("conveyorOffsetPx", state.conveyorOffsetPx.toDouble())
    root.put("usedRevive", state.usedRevive)
    root.put("bumpsCount", state.bumpsCount)
    root.put("introRingFillComplete", introRingFillComplete)
    root.put("introElapsedSec", introElapsedSec.toDouble())
    root.put("introCommonSlideDist", introCommonSlideDist.toDouble())
    root.put("armFeedLatched", armFeedLatched)
    root.put("armFeedPreferRight", armFeedPreferRight)
    root.put("nextEntityId", nextEntityId)
    root.put("nextExitOrder", nextExitOrder)
    root.put("showBoardBoosterHand", state.showBoardBoosterHand)
    root.put("showRefreshBoosterHand", state.showRefreshBoosterHand)
    root.put("showVipBoosterHand", state.showVipBoosterHand)
    root.put("laneWidthDp", laneWidthDp.toDouble())
    root.put("laneHeightDp", laneHeightDp.toDouble())

    val vehiclesArr = JSONArray()
    for (v in normalizedVehicles) {
      val obj = JSONObject()
      obj.put("id", v.id)
      obj.put("color", v.color.name)
      obj.put("direction", v.direction.name)
      obj.put("capacity", v.capacity)
      obj.put("x", v.x.toDouble())
      obj.put("y", v.y.toDouble())
      obj.put("stage", v.stage.name)
      obj.put("slotIndex", v.slotIndex)
      obj.put("boardedCount", v.boardedCount)
      obj.put("reservedCount", v.reservedCount)
      obj.put("exitOrder", v.exitOrder)
      obj.put("isMystery", v.isMystery)
      if (v.isRotate) obj.put("isRotate", true)
      if (v.customAngleDeg != null) obj.put("customAngleDeg", v.customAngleDeg.toDouble())
      if (v.lengthOverrideCells != null) obj.put("lengthOverrideCells", v.lengthOverrideCells.toDouble())
      if (v.widthOverrideCells != null) obj.put("widthOverrideCells", v.widthOverrideCells.toDouble())
      vehiclesArr.put(obj)
    }
    root.put("vehicles", vehiclesArr)

    val tunnelsArr = JSONArray()
    for (t in state.tunnels) {
      if (t.portalX != null && t.portalY != null && t.queue.isEmpty()) continue
      val tObj = JSONObject()
      tObj.put("id", t.id)
      tObj.put("side", t.side.name)
      tObj.put("row", t.row)
      if (t.portalX != null) tObj.put("portalX", t.portalX.toDouble())
      if (t.portalY != null) tObj.put("portalY", t.portalY.toDouble())
      if (t.spawnX != null) tObj.put("spawnX", t.spawnX.toDouble())
      if (t.spawnY != null) tObj.put("spawnY", t.spawnY.toDouble())
      tObj.put("spawnDirection", t.spawnDirection.name)
      val qArr = JSONArray()
      for (q in t.queue) {
        val qObj = JSONObject()
        qObj.put("color", q.color.name)
        qObj.put("direction", q.direction.name)
        qObj.put("capacity", q.capacity)
        if (q.lengthOverrideCells != null) qObj.put("lengthOverrideCells", q.lengthOverrideCells.toDouble())
        if (q.widthOverrideCells != null) qObj.put("widthOverrideCells", q.widthOverrideCells.toDouble())
        qArr.put(qObj)
      }
      tObj.put("queue", qArr)
      tunnelsArr.put(tObj)
    }
    root.put("tunnels", tunnelsArr)

    val slotsArr = JSONArray()
    for (s in workingSlots) {
      val sObj = JSONObject()
      sObj.put("index", s.index)
      sObj.put("kind", s.kind.name)
      sObj.put("unlocked", s.unlocked)
      if (s.occupantVehicleId != null) {
        sObj.put("occupantVehicleId", s.occupantVehicleId)
      }
      slotsArr.put(sObj)
    }
    root.put("slots", slotsArr)

    val passengersArr = JSONArray()
    for (p in state.passengers) {
      val pObj = JSONObject()
      pObj.put("id", p.id)
      pObj.put("color", p.color.name)
      pObj.put("queueIndex", p.queueIndex)
      pObj.put("trackPos", p.trackPos.toDouble())
      pObj.put("rowGroupId", p.rowGroupId)
      pObj.put("branch", p.branch)
      pObj.put("colInRow", p.colInRow)
      pObj.put("segment", p.segment.name)
      pObj.put("distDp", p.distDp.toDouble())
      pObj.put("isWalking", p.isWalking)
      passengersArr.put(pObj)
    }
    root.put("passengers", passengersArr)

    val streamsArr = JSONArray()
    for (st in validStreams) {
      val stObj = JSONObject()
      stObj.put("targetVehicleId", st.targetVehicleId)
      stObj.put("targetSlotIndex", st.targetSlotIndex)
      stObj.put("color", st.color.name)
      stObj.put("remainingToLaunch", st.remainingToLaunch)
      stObj.put("centerRingOnly", st.centerRingOnly)
      streamsArr.put(stObj)
    }
    root.put("activeBoardStreams", streamsArr)

    return root.toString()
  }

  fun decode(rawJson: String): ActiveLevelSnapshot? {
    return try {
      val root = JSONObject(rawJson)
      if (root.optInt("version", 0) != SNAPSHOT_VERSION) return null
      val levelNumber = root.getInt("levelNumber").coerceAtLeast(1)

      val vehiclesArr = root.getJSONArray("vehicles")
      val vehicles = ArrayList<VehicleEntity>(vehiclesArr.length())
      for (i in 0 until vehiclesArr.length()) {
        val obj = vehiclesArr.getJSONObject(i)
        val color = VehicleColor.valueOf(obj.getString("color"))
        val dir = Direction.valueOf(obj.getString("direction"))
        val stage = VehicleStage.valueOf(obj.getString("stage"))
        val cap = obj.getInt("capacity")
        val boarded = obj.optInt("boardedCount", 0).coerceIn(0, cap)
        val x = obj.getDouble("x").toFloat()
        val y = obj.getDouble("y").toFloat()
        vehicles.add(
          VehicleEntity(
            id = obj.getInt("id"),
            color = color,
            direction = dir,
            capacity = cap,
            x = x,
            y = y,
            stage = stage,
            slotIndex = obj.optInt("slotIndex", -1),
            boardedCount = boarded,
            reservedCount = obj.optInt("reservedCount", boarded).coerceIn(boarded, cap),
            animProgress = 1f,
            startX = x,
            startY = y,
            targetX = x,
            targetY = y,
            roofOpenProgress = if (stage == VehicleStage.PARKED) 1f else 0f,
            exitOrder = obj.optInt("exitOrder", 0),
            customAngleDeg = if (obj.has("customAngleDeg")) obj.getDouble("customAngleDeg").toFloat() else null,
            isMystery = obj.optBoolean("isMystery", false),
            isRotate = obj.optBoolean("isRotate", false),
            lengthOverrideCells =
              if (obj.has("lengthOverrideCells")) obj.getDouble("lengthOverrideCells").toFloat() else null,
            widthOverrideCells =
              if (obj.has("widthOverrideCells")) obj.getDouble("widthOverrideCells").toFloat() else null,
          )
        )
      }

      val tunnelsArr = root.getJSONArray("tunnels")
      val tunnels = ArrayList<TunnelState>(tunnelsArr.length())
      for (i in 0 until tunnelsArr.length()) {
        val tObj = tunnelsArr.getJSONObject(i)
        val qArr = tObj.getJSONArray("queue")
        val queue = ArrayList<TunnelVehicleSpec>(qArr.length())
        for (j in 0 until qArr.length()) {
          val qObj = qArr.getJSONObject(j)
          queue.add(
            TunnelVehicleSpec(
              color = VehicleColor.valueOf(qObj.getString("color")),
              direction = Direction.valueOf(qObj.getString("direction")),
              capacity = qObj.getInt("capacity"),
              lengthOverrideCells =
                if (qObj.has("lengthOverrideCells")) qObj.getDouble("lengthOverrideCells").toFloat() else null,
              widthOverrideCells =
                if (qObj.has("widthOverrideCells")) qObj.getDouble("widthOverrideCells").toFloat() else null,
            )
          )
        }
        val portalX = if (tObj.has("portalX")) tObj.getDouble("portalX").toFloat() else null
        val portalY = if (tObj.has("portalY")) tObj.getDouble("portalY").toFloat() else null
        if (portalX != null && portalY != null && queue.isEmpty()) continue
        tunnels.add(
          TunnelState(
            id = tObj.getInt("id"),
            side = TunnelSide.valueOf(tObj.getString("side")),
            row = tObj.getInt("row"),
            queue = queue,
            portalX = portalX,
            portalY = portalY,
            spawnX = if (tObj.has("spawnX")) tObj.getDouble("spawnX").toFloat() else null,
            spawnY = if (tObj.has("spawnY")) tObj.getDouble("spawnY").toFloat() else null,
            spawnDirection = if (tObj.has("spawnDirection")) Direction.valueOf(tObj.getString("spawnDirection")) else Direction.DOWN,
          )
        )
      }

      val slotsArr = root.getJSONArray("slots")
      val slots = ArrayList<WaitingSlotState>(slotsArr.length())
      for (i in 0 until slotsArr.length()) {
        val sObj = slotsArr.getJSONObject(i)
        slots.add(
          WaitingSlotState(
            index = sObj.getInt("index"),
            kind = SlotKind.valueOf(sObj.getString("kind")),
            unlocked = sObj.getBoolean("unlocked"),
            occupantVehicleId =
              if (sObj.has("occupantVehicleId") && !sObj.isNull("occupantVehicleId")) {
                sObj.getInt("occupantVehicleId")
              } else {
                null
              },
          )
        )
      }

      val passengersArr = root.getJSONArray("passengers")
      val passengers = ArrayList<ConveyorPassenger>(passengersArr.length())
      for (i in 0 until passengersArr.length()) {
        val pObj = passengersArr.getJSONObject(i)
        passengers.add(
          ConveyorPassenger(
            id = pObj.getInt("id"),
            color = VehicleColor.valueOf(pObj.getString("color")),
            queueIndex = pObj.getInt("queueIndex"),
            trackPos = pObj.optDouble("trackPos", 0.0).toFloat(),
            rowGroupId = pObj.getInt("rowGroupId"),
            branch = pObj.getInt("branch"),
            colInRow = pObj.getInt("colInRow"),
            segment = ConveyorSegment.valueOf(pObj.getString("segment")),
            distDp = pObj.getDouble("distDp").toFloat(),
            isWalking = pObj.optBoolean("isWalking", true),
          )
        )
      }

      val streamsArr = root.optJSONArray("activeBoardStreams") ?: JSONArray()
      val streams = ArrayList<ActiveBoardStreamSnapshot>(streamsArr.length())
      for (i in 0 until streamsArr.length()) {
        val stObj = streamsArr.getJSONObject(i)
        streams.add(
          ActiveBoardStreamSnapshot(
            targetVehicleId = stObj.getInt("targetVehicleId"),
            targetSlotIndex = stObj.getInt("targetSlotIndex"),
            color = VehicleColor.valueOf(stObj.getString("color")),
            remainingToLaunch = stObj.getInt("remainingToLaunch"),
            centerRingOnly = stObj.optBoolean("centerRingOnly", false),
          )
        )
      }

      if (vehicles.isEmpty() && passengers.isEmpty()) return null

      ActiveLevelSnapshot(
        levelNumber = levelNumber,
        vehicles = vehicles,
        tunnels = tunnels,
        slots = slots,
        passengers = passengers,
        activeBoardStreams = streams,
        totalPassengersInLevel = root.getInt("totalPassengersInLevel"),
        boardedPassengersTotal = root.getInt("boardedPassengersTotal"),
        conveyorOffsetPx = root.optDouble("conveyorOffsetPx", 0.0).toFloat(),
        usedRevive = root.optBoolean("usedRevive", false),
        bumpsCount = root.optInt("bumpsCount", 0),
        introRingFillComplete = root.optBoolean("introRingFillComplete", true),
        introElapsedSec = root.optDouble("introElapsedSec", 0.0).toFloat(),
        introCommonSlideDist = root.optDouble("introCommonSlideDist", 0.0).toFloat(),
        armFeedLatched = root.optBoolean("armFeedLatched", false),
        armFeedPreferRight = root.optBoolean("armFeedPreferRight", false),
        nextEntityId = root.optInt("nextEntityId", 1),
        nextExitOrder = root.optInt("nextExitOrder", 1),
        showBoardBoosterHand = root.optBoolean("showBoardBoosterHand", false),
        showRefreshBoosterHand = root.optBoolean("showRefreshBoosterHand", false),
        showVipBoosterHand = root.optBoolean("showVipBoosterHand", false),
        laneWidthDp = root.optDouble("laneWidthDp", 411.0).toFloat(),
        laneHeightDp = root.optDouble("laneHeightDp", 915.0).toFloat(),
      )
    } catch (_: Throwable) {
      null
    }
  }
}
