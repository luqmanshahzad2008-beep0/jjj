package com.example.game

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsEngine
import com.example.data.GamePreferencesRepository
import com.example.data.PlayerProgress
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.PlayGreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

  val prefsRepo = GamePreferencesRepository(application)
  val soundEngine = SoundEffectsEngine(application)

  private val _progress = MutableStateFlow(PlayerProgress())
  val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var nextEntityId = 1
  private var nextExitOrder = 1
  private var conveyorSpeedDpPerSec = 40f
  private val perBusBoardingCooldown = mutableMapOf<Int, Float>()
  private val activeBoardStreams = mutableListOf<ActiveBoardStream>()
  private var comboCounter = 0
  private var comboResetTimer = 0f
  private var loseGraceTimer = 0f
  private var statusBannerTimer = 0f
  private var notEnoughCoinsJob: Job? = null
  private var hardIntroJob: Job? = null
  private var introRingFillComplete = false
  private var introElapsedSec = 0f
  private var introCommonSlideDist = 0f

  private data class IntroRowSpec(
    val rowGroupId: Int,
    val branch: Int,
    val targetFinalSegment: ConveyorSegment,
    val targetFinalDistDp: Float,
    val targetPathDist: Float,
  )
  private val introRowSpecs = mutableListOf<IntroRowSpec>()
  private var introRowSpecById: Map<Int, IntroRowSpec> = emptyMap()

  companion object {
    private const val INTRO_TOTAL_SEC = 3.5f
    private const val INTRO_INITIAL_PAUSE_SEC = 0.35f
  }

  private var armFeedLatched = false
  private var armFeedPreferRight = false
  private var hasStartedAnyLevel = false
  private var lotLayoutDirtyForMystery = false
  @Volatile private var hasPlayerActedInCurrentLevel = false
  @Volatile private var cachedSnapshotJson: String? = null
  @Volatile private var snapshotWriteGen = 0L
  private var pendingProgressWrites = 0
  private var laneGeometry = LaneGeometry(411f, 915f)

  private fun launchProgressWrite(block: suspend () -> Unit) {
    pendingProgressWrites++
    viewModelScope.launch {
      try {
        block()
      } finally {
        pendingProgressWrites = (pendingProgressWrites - 1).coerceAtLeast(0)
      }
    }
  }

  private fun buildCurrentSnapshotJson(): String? {
    if (!hasPlayerActedInCurrentLevel) return null
    val state = _uiState.value
    if (state.outcome != GameOutcome.PLAYING && state.outcome != GameOutcome.PAUSED) return null
    val streams =
      activeBoardStreams.map {
        ActiveBoardStreamSnapshot(
          targetVehicleId = it.targetVehicleId,
          targetSlotIndex = it.targetSlotIndex,
          color = it.color,
          remainingToLaunch = it.remainingToLaunch,
          centerRingOnly = it.centerRingOnly,
        )
      }
    return ActiveLevelSnapshotCodec.encode(
      state = state,
      activeBoardStreams = streams,
      introRingFillComplete = introRingFillComplete,
      introElapsedSec = introElapsedSec,
      introCommonSlideDist = introCommonSlideDist,
      armFeedLatched = armFeedLatched,
      armFeedPreferRight = armFeedPreferRight,
      nextEntityId = nextEntityId,
      nextExitOrder = nextExitOrder,
      laneWidthDp = laneGeometry.widthDp,
      laneHeightDp = laneGeometry.heightDp,
    )
  }

  fun saveMidLevelProgressIfActive() {
    val state = _uiState.value
    val currentLvl = state.levelNumber.coerceAtLeast(1)
    if (_progress.value.currentLevel != currentLvl) {
      _progress.value = _progress.value.copy(currentLevel = currentLvl)
    }
    val gen = ++snapshotWriteGen
    val canEncode =
      hasPlayerActedInCurrentLevel &&
        (state.outcome == GameOutcome.PLAYING || state.outcome == GameOutcome.PAUSED)
    if (!canEncode) {
      cachedSnapshotJson = null
      launchProgressWrite {
        if (gen == snapshotWriteGen) {
          prefsRepo.saveCurrentLevelAndSnapshot(currentLvl, null)
        }
      }
      return
    }
    val streams =
      activeBoardStreams.map {
        ActiveBoardStreamSnapshot(
          targetVehicleId = it.targetVehicleId,
          targetSlotIndex = it.targetSlotIndex,
          color = it.color,
          remainingToLaunch = it.remainingToLaunch,
          centerRingOnly = it.centerRingOnly,
        )
      }
    val snapIntroComplete = introRingFillComplete
    val snapIntroElapsed = introElapsedSec
    val snapIntroSlide = introCommonSlideDist
    val snapArmLatched = armFeedLatched
    val snapArmRight = armFeedPreferRight
    val snapNextId = nextEntityId
    val snapNextExitOrder = nextExitOrder
    val snapLaneW = laneGeometry.widthDp
    val snapLaneH = laneGeometry.heightDp

    launchProgressWrite {
      val json =
        withContext(Dispatchers.Default) {
          ActiveLevelSnapshotCodec.encode(
            state = state,
            activeBoardStreams = streams,
            introRingFillComplete = snapIntroComplete,
            introElapsedSec = snapIntroElapsed,
            introCommonSlideDist = snapIntroSlide,
            armFeedLatched = snapArmLatched,
            armFeedPreferRight = snapArmRight,
            nextEntityId = snapNextId,
            nextExitOrder = snapNextExitOrder,
            laneWidthDp = snapLaneW,
            laneHeightDp = snapLaneH,
          )
        }
      if (gen != snapshotWriteGen) return@launchProgressWrite
      if (json == cachedSnapshotJson) {
        prefsRepo.saveCurrentLevel(currentLvl)
        return@launchProgressWrite
      }
      cachedSnapshotJson = json
      prefsRepo.saveCurrentLevelAndSnapshot(currentLvl, json)
    }
  }

  fun onNavigateHomeFromGame() {
    val currentLvl = _uiState.value.levelNumber.coerceAtLeast(1)
    _progress.value = _progress.value.copy(currentLevel = currentLvl)
    saveMidLevelProgressIfActive()
    if (_uiState.value.outcome == GameOutcome.PAUSED) {
      _uiState.update { it.copy(outcome = GameOutcome.PLAYING) }
    }
    soundEngine.stopHelicopterSound()
  }

  private fun clearMidLevelProgress() {
    hasPlayerActedInCurrentLevel = false
    cachedSnapshotJson = null
    snapshotWriteGen++
    launchProgressWrite {
      prefsRepo.clearActiveLevelSnapshot()
    }
  }

  private data class ActiveBoardStream(
    val targetVehicleId: Int,
    val targetSlotIndex: Int,
    val color: VehicleColor,
    var remainingToLaunch: Int,
    var cooldownSec: Float = 0f,
    val centerRingOnly: Boolean = false,
  )

  init {
    LevelRepository.init(application)
    viewModelScope.launch {
      prefsRepo.progressFlow.collect { emitted ->
        val p =
          if (pendingProgressWrites > 0) {
            emitted.copy(
              currentLevel = _progress.value.currentLevel,
              coins = _progress.value.coins,
              boardBoosters = _progress.value.boardBoosters,
              refreshBoosters = _progress.value.refreshBoosters,
              vipBoosters = _progress.value.vipBoosters,
            )
          } else {
            emitted
          }
        _progress.value = p
        soundEngine.soundEnabled = p.soundEnabled
        soundEngine.vibrationEnabled = p.vibrationEnabled
        _uiState.update { state ->
          state.copy(
            coins = p.coins,
            boardBoosters = p.boardBoosters,
            refreshBoosters = p.refreshBoosters,
            vipBoosters = p.vipBoosters,
            soundEnabled = p.soundEnabled,
            vibrationEnabled = p.vibrationEnabled,
            cloudSaveEnabled = p.cloudSaveEnabled,
            languageLabel = p.languageLabel,
            passengerSizeScale = p.passengerSizeScale,
            passengerHeadScale = p.passengerHeadScale,
            passengerWidthScale = p.passengerWidthScale,
            passengerHeightScale = p.passengerHeightScale,
          )
        }
        val targetShape = trackShapeForLevel(_uiState.value.levelNumber)
        if (kotlin.math.abs(laneGeometry.passengerSizeScale - p.passengerSizeScale) > 0.001f ||
          laneGeometry.trackShape != targetShape
        ) {
          laneGeometry =
            LaneGeometry(
              widthDp = laneGeometry.widthDp,
              heightDp = laneGeometry.heightDp,
              passengerSizeScale = p.passengerSizeScale,
              trackShape = targetShape,
            )
        }
      }
    }
  }

  fun updateLaneViewport(widthDp: Float, heightDp: Float) {
    if (widthDp < 100f || heightDp < 100f) return
    val targetShape = trackShapeForLevel(_uiState.value.levelNumber)
    if (kotlin.math.abs(laneGeometry.widthDp - widthDp) < 4f &&
      kotlin.math.abs(laneGeometry.heightDp - heightDp) < 4f &&
      laneGeometry.trackShape == targetShape
    ) {
      return
    }
    val oldGeom = laneGeometry
    val newGeom = LaneGeometry(widthDp, heightDp, _uiState.value.passengerSizeScale, targetShape)
    laneGeometry = newGeom

    if (!introRingFillComplete && _uiState.value.passengers.isNotEmpty()) {
      val currentLevelDef = LevelRepository.getLevel(_uiState.value.levelNumber)
      buildIntroRowSpecs(currentLevelDef.passengerSequence, currentLevelDef.levelNumber)
      val rawP = ((introElapsedSec - INTRO_INITIAL_PAUSE_SEC) / (INTRO_TOTAL_SEC - INTRO_INITIAL_PAUSE_SEC)).coerceIn(0f, 1f)
      val easedP = rawP * rawP * (3f - 2f * rawP)
      val specByRow = introRowSpecs.associateBy { it.rowGroupId }
      _uiState.update { state ->
        val updated =
          state.passengers.map { p ->
            val spec = specByRow[p.rowGroupId]
            if (spec != null) {
              val (seg, dist) = computeRowSegmentAndDist(spec, easedP, newGeom, introCommonSlideDist)
              p.copy(segment = seg, distDp = dist, branch = spec.branch, isWalking = rawP > 0f)
            } else {
              p
            }
          }
        state.copy(passengers = updated)
      }
      return
    }

    // Rescale active conveyor positions proportionally while keeping queued arms behind the ring curb
    val oldLeftHold = (oldGeom.leftArmLenDp - oldGeom.armHoldStopOffsetDp).coerceAtLeast(0f)
    val newLeftHold = (newGeom.leftArmLenDp - newGeom.armHoldStopOffsetDp).coerceAtLeast(0f)
    val oldRightHold = (oldGeom.rightArmLenDp - oldGeom.armHoldStopOffsetDp).coerceAtLeast(0f)
    val newRightHold = (newGeom.rightArmLenDp - newGeom.armHoldStopOffsetDp).coerceAtLeast(0f)
    val rowScale = newGeom.rowSpacingDp / oldGeom.rowSpacingDp.coerceAtLeast(1f)

    _uiState.update { state ->
      if (state.passengers.isEmpty()) return@update state
      val rescaled =
        state.passengers.map { p ->
          val newDist =
            when (p.segment) {
              ConveyorSegment.RING ->
                (p.distDp / oldGeom.ringLenDp.coerceAtLeast(1f)) * newGeom.ringLenDp
              ConveyorSegment.LEFT_ARM ->
                if (p.distDp <= oldLeftHold) {
                  newLeftHold - (oldLeftHold - p.distDp) * rowScale
                } else {
                  val frac = ((p.distDp - oldLeftHold) / (oldGeom.leftArmLenDp - oldLeftHold).coerceAtLeast(1f)).coerceIn(0f, 1f)
                  newLeftHold + frac * (newGeom.leftArmLenDp - newLeftHold)
                }
              ConveyorSegment.RIGHT_ARM ->
                if (p.distDp <= oldRightHold) {
                  newRightHold - (oldRightHold - p.distDp) * rowScale
                } else {
                  val frac = ((p.distDp - oldRightHold) / (oldGeom.rightArmLenDp - oldRightHold).coerceAtLeast(1f)).coerceIn(0f, 1f)
                  newRightHold + frac * (newGeom.rightArmLenDp - newRightHold)
                }
            }
          p.copy(distDp = newDist)
        }
      state.copy(passengers = rescaled)
    }
  }

  fun toggleLaneDebug() {
    _uiState.update { it.copy(showLaneDebug = !it.showLaneDebug) }
  }

  fun setSpeedBoosted(boosted: Boolean) {
    _uiState.update { state ->
      val effective = boosted && state.outcome == GameOutcome.PLAYING
      if (state.isSpeedBoosted == effective) state else state.copy(isSpeedBoosted = effective)
    }
  }

  fun startLevel(
    levelNumber: Int = _progress.value.currentLevel,
    clearSavedSnapshot: Boolean = true,
  ) {
    val safeLevel = levelNumber.coerceAtLeast(1)
    if (_progress.value.currentLevel != safeLevel) {
      _progress.value = _progress.value.copy(currentLevel = safeLevel)
      launchProgressWrite {
        prefsRepo.saveCurrentLevel(safeLevel)
      }
    }
    hasStartedAnyLevel = true
    if (clearSavedSnapshot) {
      clearMidLevelProgress()
    } else {
      hasPlayerActedInCurrentLevel = false
    }
    val levelDef = LevelRepository.getLevel(safeLevel)
    val targetShape = trackShapeForLevel(levelDef.levelNumber)
    laneGeometry =
      LaneGeometry(
        widthDp = laneGeometry.widthDp,
        heightDp = laneGeometry.heightDp,
        passengerSizeScale = _progress.value.passengerSizeScale,
        trackShape = targetShape,
      )
    nextEntityId = 1
    nextExitOrder = 1
    conveyorSpeedDpPerSec = levelDef.conveyorSpeedDpPerSec
    perBusBoardingCooldown.clear()
    activeBoardStreams.clear()
    soundEngine.stopHelicopterSound()
    comboCounter = 0
    comboResetTimer = 0f
    loseGraceTimer = 0f
    statusBannerTimer = 0f
    notEnoughCoinsJob?.cancel()
    hardIntroJob?.cancel()
    introElapsedSec = 0f
    introRingFillComplete = false
    armFeedLatched = false
    armFeedPreferRight = false
    lotLayoutDirtyForMystery = false

    val vehicles =
      levelDef.vehicles.map { spec ->
        VehicleEntity(
          id = nextEntityId++,
          color = spec.color,
          direction = spec.direction,
          capacity = spec.capacity,
          x = spec.x,
          y = spec.y,
          stage = VehicleStage.IN_LOT,
          customAngleDeg = spec.customAngleDeg,
          isMystery = spec.isMystery,
          isRotate = spec.isRotate,
          lengthOverrideCells = spec.lengthOverrideCells,
          widthOverrideCells = spec.widthOverrideCells,
        )
      }
    val tunnels =
      levelDef.tunnels.map { t ->
        TunnelState(
          id = nextEntityId++,
          side = t.side,
          row = t.row,
          queue = t.queue,
          portalX = t.portalX,
          portalY = t.portalY,
          spawnX = t.spawnX,
          spawnY = t.spawnY,
          spawnDirection = t.spawnDirection,
        )
      }

    // 8 bays matching game_play_bg.png: Slot 0 = VIP, Slots 1..4 = freeSlots (4 -> 3 -> 2), Slots 5..7 = Locked
    val freeNormalCount = levelDef.freeSlots.coerceIn(2, 4)
    val slots =
      buildList {
        add(WaitingSlotState(index = 0, kind = SlotKind.VIP, unlocked = false))
        for (i in 1..4) {
          val isFree = i <= freeNormalCount
          add(
            WaitingSlotState(
              index = i,
              kind = if (isFree) SlotKind.NORMAL else SlotKind.LOCKED,
              unlocked = isFree,
            )
          )
        }
        for (i in 5..7) {
          add(WaitingSlotState(index = i, kind = SlotKind.LOCKED, unlocked = false))
        }
      }

    val passengers = buildInitialConveyorPassengers(levelDef.passengerSequence, levelDef.levelNumber)
    val initialTutorialId =
      if (levelDef.isTutorial) {
        CollisionEngine.firstUnblockedVehicleId(vehicles, levelDef.gridCols, levelDef.gridRows)
      } else {
        null
      }

    val isHardIntroLevel = levelDef.levelNumber == 8 || levelDef.levelNumber == 11
    val p = _progress.value
    _uiState.update { prev ->
      GameUiState(
        levelNumber = levelDef.levelNumber,
        gridCols = levelDef.gridCols,
        gridRows = levelDef.gridRows,
        isOrthographicLot = levelDef.isOrthographicLot,
        uprightMysteryGlyph = levelDef.uprightMysteryGlyph,
        vehicles = vehicles,
        tunnels = tunnels,
        slots = slots,
        passengers = passengers,
        totalPassengersInLevel = passengers.size,
        boardedPassengersTotal = 0,
        outcome = GameOutcome.PLAYING,
        isTutorial = levelDef.isTutorial,
        tutorialVehicleId = initialTutorialId,
        tutorialHintText = levelDef.tutorialHintText,
        coins = p.coins,
        boardBoosters = p.boardBoosters,
        refreshBoosters = p.refreshBoosters,
        vipBoosters = p.vipBoosters,
        soundEnabled = p.soundEnabled,
        vibrationEnabled = p.vibrationEnabled,
        cloudSaveEnabled = p.cloudSaveEnabled,
        languageLabel = p.languageLabel,
        passengerSizeScale = p.passengerSizeScale,
        passengerHeadScale = p.passengerHeadScale,
        passengerWidthScale = p.passengerWidthScale,
        passengerHeightScale = p.passengerHeightScale,
        showLaneDebug = prev.showLaneDebug,
        showBoardUnlockedPopup = false,
        showRefreshUnlockedPopup = false,
        showMysteryTruckUnlockedPopup = false,
        showRemoveUnlockedPopup = false,
        showTunnelUnlockedPopup = false,
        showNewSceneUnlockedPopup = false,
        showBoardBoosterHand = false,
        showRefreshBoosterHand = false,
        showVipBoosterHand = false,
        isVipSelectionActive = false,
        vipHelicopter = null,
        showNotEnoughCoinsBanner = false,
        notEnoughCoinsEventId = prev.notEnoughCoinsEventId,
        showHardIntroOverlay = isHardIntroLevel,
        hardIntroEventId = if (isHardIntroLevel) prev.hardIntroEventId + 1L else prev.hardIntroEventId,
      )
    }
    if (isHardIntroLevel) {
      hardIntroJob =
        viewModelScope.launch {
          delay(2700L)
          _uiState.update { it.copy(showHardIntroOverlay = false) }
        }
    }
  }

  private fun buildIntroRowSpecs(sequence: List<VehicleColor>, levelNumber: Int) {
    introRowSpecs.clear()
    val geom = laneGeometry
    val rowStep = geom.rowSpacingDp
    val rows = sequence.chunked(4)
    val maxRingRows = (geom.ringLenDp / rowStep).toInt().coerceAtLeast(12)
    val ringRowCount = minOf(rows.size, maxRingRows)
    val ringPitch = if (ringRowCount > 0) geom.ringLenDp / ringRowCount else rowStep
    val overflowCount = (rows.size - ringRowCount).coerceAtLeast(0)
    val splitBothArmsEvenly = levelNumber >= 2
    val leftOverflowCount = if (levelNumber == 1) overflowCount else overflowCount.coerceAtMost(48)
    val leftHoldDist = (geom.leftArmLenDp - geom.armHoldStopOffsetDp).coerceAtLeast(0f)
    val rightHoldDist = (geom.rightArmLenDp - geom.armHoldStopOffsetDp).coerceAtLeast(0f)
    val topArchLen = geom.forwardRingDistance(geom.leftEntryRingDistDp, geom.rightEntryRingDistDp)

    var leftRank = 0
    var rightRank = 0

    for (rowIdx in rows.indices) {
      if (rowIdx < ringRowCount) {
        val finalRingDist = geom.wrapRing(geom.boardingGateCenterDp - rowIdx * ringPitch)
        val distFromLeft = geom.forwardRingDistance(geom.leftEntryRingDistDp, finalRingDist)
        if (distFromLeft < topArchLen) {
          introRowSpecs.add(
            IntroRowSpec(
              rowGroupId = rowIdx,
              branch = 0,
              targetFinalSegment = ConveyorSegment.RING,
              targetFinalDistDp = finalRingDist,
              targetPathDist = geom.leftArmLenDp + distFromLeft,
            )
          )
        } else {
          val distFromRight = geom.forwardRingDistance(geom.rightEntryRingDistDp, finalRingDist)
          introRowSpecs.add(
            IntroRowSpec(
              rowGroupId = rowIdx,
              branch = 1,
              targetFinalSegment = ConveyorSegment.RING,
              targetFinalDistDp = finalRingDist,
              targetPathDist = geom.rightArmLenDp + distFromRight,
            )
          )
        }
      } else if (splitBothArmsEvenly) {
        val overflowIdx = rowIdx - ringRowCount
        if (overflowIdx % 2 == 0) {
          val d = leftHoldDist - (leftRank++) * rowStep
          introRowSpecs.add(
            IntroRowSpec(
              rowGroupId = rowIdx,
              branch = 0,
              targetFinalSegment = ConveyorSegment.LEFT_ARM,
              targetFinalDistDp = d,
              targetPathDist = d,
            )
          )
        } else {
          val d = rightHoldDist - (rightRank++) * rowStep
          introRowSpecs.add(
            IntroRowSpec(
              rowGroupId = rowIdx,
              branch = 1,
              targetFinalSegment = ConveyorSegment.RIGHT_ARM,
              targetFinalDistDp = d,
              targetPathDist = d,
            )
          )
        }
      } else if (rowIdx < ringRowCount + leftOverflowCount) {
        val rank = rowIdx - ringRowCount
        val d = leftHoldDist - rank * rowStep
        introRowSpecs.add(
          IntroRowSpec(
            rowGroupId = rowIdx,
            branch = 0,
            targetFinalSegment = ConveyorSegment.LEFT_ARM,
            targetFinalDistDp = d,
            targetPathDist = d,
          )
        )
      } else {
        val rank = rowIdx - (ringRowCount + leftOverflowCount)
        val d = rightHoldDist - rank * rowStep
        introRowSpecs.add(
          IntroRowSpec(
            rowGroupId = rowIdx,
            branch = 1,
            targetFinalSegment = ConveyorSegment.RIGHT_ARM,
            targetFinalDistDp = d,
            targetPathDist = d,
          )
        )
      }
    }

    val maxTargetPathL = introRowSpecs.filter { it.branch == 0 }.maxOfOrNull { it.targetPathDist } ?: 0f
    val maxTargetPathR = introRowSpecs.filter { it.branch == 1 }.maxOfOrNull { it.targetPathDist } ?: 0f
    val slideDistL = maxTargetPathL + 2.0f * rowStep
    val slideDistR = maxTargetPathR + 2.0f * rowStep
    introCommonSlideDist = maxOf(slideDistL, slideDistR)
    introRowSpecById = introRowSpecs.associateBy { it.rowGroupId }
  }

  private fun computeRowSegmentAndDist(
    spec: IntroRowSpec,
    progress: Float,
    geom: LaneGeometry,
    slideDist: Float,
  ): Pair<ConveyorSegment, Float> {
    if (progress >= 1f) {
      return spec.targetFinalSegment to spec.targetFinalDistDp
    }
    val curPathDist = spec.targetPathDist - (1f - progress) * slideDist
    return if (spec.branch == 0) {
      if (spec.targetFinalSegment == ConveyorSegment.RING && curPathDist > geom.leftArmLenDp) {
        val ringDist = geom.wrapRing(geom.leftEntryRingDistDp + (curPathDist - geom.leftArmLenDp))
        ConveyorSegment.RING to ringDist
      } else {
        ConveyorSegment.LEFT_ARM to curPathDist
      }
    } else {
      if (spec.targetFinalSegment == ConveyorSegment.RING && curPathDist > geom.rightArmLenDp) {
        val ringDist = geom.wrapRing(geom.rightEntryRingDistDp + (curPathDist - geom.rightArmLenDp))
        ConveyorSegment.RING to ringDist
      } else {
        ConveyorSegment.RIGHT_ARM to curPathDist
      }
    }
  }

  private fun buildInitialConveyorPassengers(
    sequence: List<VehicleColor>,
    levelNumber: Int = 1,
  ): List<ConveyorPassenger> {
    buildIntroRowSpecs(sequence, levelNumber)
    val geom = laneGeometry
    val specByRow = introRowSpecById
    val rows = sequence.chunked(4)
    val result = ArrayList<ConveyorPassenger>(sequence.size)
    var qIdx = 0

    for (rowIdx in rows.indices) {
      val rowColors = rows[rowIdx]
      val spec = specByRow[rowIdx]
      val (segment, distDp) =
        if (spec != null) {
          computeRowSegmentAndDist(spec, progress = 0f, geom = geom, slideDist = introCommonSlideDist)
        } else {
          ConveyorSegment.LEFT_ARM to -50f
        }
      val branch = spec?.branch ?: 0

      for (col in rowColors.indices) {
        result.add(
          ConveyorPassenger(
            id = nextEntityId++,
            color = rowColors[col],
            queueIndex = qIdx++,
            trackPos = 0f,
            rowGroupId = rowIdx,
            branch = branch,
            colInRow = col,
            segment = segment,
            distDp = distDp,
            isWalking = false,
          )
        )
      }
    }
    return result
  }

  fun onFrame(dtSecRaw: Float) {
    val state = _uiState.value
    if (state.outcome != GameOutcome.PLAYING) return

    val dt = dtSecRaw.coerceIn(0.001f, 0.05f)

    // Update timers
    if (perBusBoardingCooldown.isNotEmpty()) {
      val iter = perBusBoardingCooldown.entries.iterator()
      while (iter.hasNext()) {
        val entry = iter.next()
        val rem = entry.value - dt
        if (rem <= 0f) iter.remove() else entry.setValue(rem)
      }
    }
    if (comboResetTimer > 0f) {
      comboResetTimer -= dt
      if (comboResetTimer <= 0f) comboCounter = 0
    }
    if (statusBannerTimer > 0f) {
      statusBannerTimer -= dt
    }

    var vehicles = state.vehicles.toMutableList()
    var tunnels = state.tunnels.toMutableList()
    var slots = state.slots.toMutableList()
    var passengers = state.passengers.toMutableList()
    var jumps = state.jumpingPassengers.toMutableList()
    var particles = state.particles.toMutableList()
    var floats = state.floatingTexts.toMutableList()
    var boardedTotal = state.boardedPassengersTotal
    var tutorialId = state.tutorialVehicleId
    var didBusDepartThisFrame = false

    // 1. Update vehicles (bump/shake/flash, spawning, exiting, driving to slot, bounce, departing)
    val vehiclesToRemove = mutableSetOf<Int>()
    for (i in vehicles.indices) {
      var v = vehicles[i]
      if (v.flashRedTimer > 0f) {
        v = v.copy(flashRedTimer = (v.flashRedTimer - dt).coerceAtLeast(0f))
      }
      if (v.colorShuffleFlashTimer > 0f) {
        val nextShuffleTimer = (v.colorShuffleFlashTimer - dt).coerceAtLeast(0f)
        v =
          v.copy(
            colorShuffleFlashTimer = nextShuffleTimer,
            colorShufflePrevColor = if (nextShuffleTimer <= 0f) null else v.colorShufflePrevColor,
          )
      }
      if (v.rotateAnimDuration > 0f) {
        val nextElapsed = v.rotateAnimElapsed + dt
        v =
          if (nextElapsed >= v.rotateAnimDuration) {
            v.copy(
              rotateAnimFromAngleDeg = null,
              rotateAnimElapsed = 0f,
              rotateAnimDuration = 0f,
            )
          } else {
            v.copy(rotateAnimElapsed = nextElapsed)
          }
      }
      if (v.hitDelayRemaining > 0f) {
        val remDelay = v.hitDelayRemaining - dt
        if (remDelay > 0f) {
          v = v.copy(hitDelayRemaining = remDelay)
        } else {
          v = advanceBumpAnimation(v.copy(hitDelayRemaining = 0f), -remDelay)
        }
      } else if (v.shakePhase > 0f) {
        val prevPhase = v.shakePhase
        val nextV = advanceBumpAnimation(v, dt)
        if (!v.isHitWobble && v.bumpDurationSec >= 0.28f && nextV.shakePhase > 0f) {
          val prevP = 1f - prevPhase
          val nextP = 1f - nextV.shakePhase
          if (nextP < 0.48f && (prevP / 0.095f).toInt() != (nextP / 0.095f).toInt()) {
            val trailAdvance = nextV.bumpOffset - nextV.lengthInCells * 0.34f
            val trailGx = nextV.x + nextV.effectiveDx * trailAdvance
            val trailGy = nextV.y + nextV.effectiveDy * trailAdvance
            val (trailNx, trailNy) =
              isoGridToPlayfieldNorm(
                trailGx,
                trailGy,
                state.gridCols,
                state.gridRows,
                state.isOrthographicLot,
              )
            particles.add(
              Particle(
                id = nextEntityId++,
                x = trailNx,
                y = trailNy,
                vx = 0f,
                vy = 0f,
                color = Color.White,
                sizeDp = 3.4f,
                life = 0.22f,
                maxLife = 0.22f,
                isTrailDot = true,
              )
            )
          }
        }
        v = nextV
      } else if (v.bounceTimer > 0f) {
        val bt = (v.bounceTimer - dt * 2.2f).coerceAtLeast(0f)
        val normB = (bt / 0.24f).coerceIn(0f, 1f)
        v = v.copy(bounceTimer = bt, squashFactor = 1f + 0.036f * sin(normB * PI).toFloat())
      } else if (v.squashFactor != 1f) {
        v = v.copy(squashFactor = 1f)
      }

      when (v.stage) {
        VehicleStage.INTRO_SLIDING -> {
          if (v.introDelayRemaining > 0f) {
            v = v.copy(introDelayRemaining = (v.introDelayRemaining - dt).coerceAtLeast(0f))
          } else {
            val p = (v.animProgress + dt * 3.0f).coerceAtMost(1f)
            val eased = 1f - (1f - p) * (1f - p) * (1f - p)
            val ny = v.startY + (v.targetY - v.startY) * eased
            v =
              if (p >= 1f) {
                lotLayoutDirtyForMystery = true
                v.copy(
                  x = v.targetX,
                  y = v.targetY,
                  animProgress = 1f,
                  stage = VehicleStage.IN_LOT,
                  bounceTimer = 0.14f,
                )
              } else {
                v.copy(y = ny, animProgress = p)
              }
          }
        }

        VehicleStage.SPAWNING_FROM_TUNNEL -> {
          val p = (v.animProgress + dt * 2.1f).coerceAtMost(1f)
          val eased = 1f - (1f - p) * (1f - p)
          val nx = v.startX + (v.targetX - v.startX) * eased
          val ny = v.startY + (v.targetY - v.startY) * eased
          if (p >= 1f) {
            lotLayoutDirtyForMystery = true
            val srcId = v.sourceTunnelId
            if (srcId != null) {
              val srcTunnelIdx = tunnels.indexOfFirst { it.id == srcId }
              if (srcTunnelIdx >= 0) {
                val srcTunnel = tunnels[srcTunnelIdx]
                if (srcTunnel.portalX != null && srcTunnel.portalY != null && srcTunnel.queue.isEmpty()) {
                  val (pnx, pny) =
                    isoGridToPlayfieldNorm(
                      srcTunnel.portalX,
                      srcTunnel.portalY,
                      state.gridCols,
                      state.gridRows,
                      state.isOrthographicLot,
                    )
                  repeat(6) {
                    particles.add(
                      Particle(
                        id = nextEntityId++,
                        x = pnx + (Random.nextFloat() - 0.5f) * 0.04f,
                        y = pny + (Random.nextFloat() - 0.5f) * 0.03f,
                        vx = (Random.nextFloat() - 0.5f) * 0.10f,
                        vy = -0.04f - Random.nextFloat() * 0.06f,
                        color = Color(0xFFDAB6FF),
                        sizeDp = 7f + Random.nextFloat() * 4f,
                        life = 0.28f,
                        maxLife = 0.28f,
                        isSmokePuff = true,
                      )
                    )
                  }
                  tunnels.removeAt(srcTunnelIdx)
                }
              }
            }
            v =
              v.copy(
                x = v.targetX,
                y = v.targetY,
                animProgress = 1f,
                stage = VehicleStage.IN_LOT,
                sourceTunnelId = null,
              )
          } else {
            v = v.copy(x = nx, y = ny, animProgress = p)
          }
        }

        VehicleStage.DRIVING_TO_SLOT -> {
          // Handled in orderly multi-bus pass (Section 1b) below to preserve early roof opening & headway.
        }

        VehicleStage.PARKED -> {
          if (v.boardedCount >= v.capacity) {
            didBusDepartThisFrame = true
            soundEngine.playBusDepart()
            val sIdx = v.slotIndex
            if (sIdx in slots.indices && slots[sIdx].occupantVehicleId == v.id) {
              val s = slots[sIdx]
              slots[sIdx] =
                if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
                else s.copy(occupantVehicleId = null)
            }
            val slotXNorm = slotNormalizedX(sIdx.coerceAtLeast(0), slots.size)
            floats.add(
              FloatingText(
                id = nextEntityId++,
                x = slotXNorm,
                y = 0.315f,
                text = "FULL!",
                color = GoldCoin,
                life = 0.9f,
                maxLife = 0.9f,
              )
            )
            spawnSmokeCloud(particles, slotXNorm, 0.359f, count = 10)
            spawnConfettiBurst(particles, slotXNorm, 0.352f, count = 18)
            v =
              v.copy(
                stage = VehicleStage.DEPARTING_FULL,
                animProgress = 0f,
                roofOpenProgress = 1f,
              )
          } else if (v.roofOpenProgress < 1f) {
            v = v.copy(roofOpenProgress = (v.roofOpenProgress + dt / 0.16f).coerceAtMost(1f))
          }
        }

        VehicleStage.DEPARTING_FULL -> {
          // Keep sunroof open with all seated passengers inside; pull straight out first, then turn right & exit
          val p = (v.animProgress + dt / 0.78f).coerceAtMost(1f)
          val sIdx = v.slotIndex
          if (sIdx in slots.indices && slots[sIdx].occupantVehicleId == v.id) {
            val s = slots[sIdx]
            slots[sIdx] =
              if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
              else s.copy(occupantVehicleId = null)
          }
          v = v.copy(animProgress = p, roofOpenProgress = 1f)
          if (p >= 1f) {
            vehiclesToRemove.add(v.id)
          }
        }

        VehicleStage.SHUFFLING -> {
          val duration = 1.05f
          val t = (v.animProgress + dt / duration).coerceAtMost(1f)
          if (t >= 1f) {
            lotLayoutDirtyForMystery = true
            v =
              v.copy(
                x = v.targetX,
                y = v.targetY,
                animProgress = 1f,
                stage = VehicleStage.IN_LOT,
                shuffleLiftOffset = 0f,
                shuffleRenderAngleDeg = null,
                squashFactor = 1f,
                bounceTimer = 0.16f,
              )
          } else if (t < 0.46f) {
            val p1 = (t / 0.46f).coerceIn(0f, 1f)
            val posEase = 1f - (1f - p1) * (1f - p1)
            val angleEase = p1 * p1 * (3f - 2f * p1)
            val nx = v.startX + (v.shuffleMidX - v.startX) * posEase
            val ny = v.startY + (v.shuffleMidY - v.startY) * posEase
            val nAngle = v.shuffleStartAngleDeg + (v.shuffleMidAngleDeg - v.shuffleStartAngleDeg) * angleEase
            val lift = sin(p1 * PI * 0.5).toFloat() * 0.44f
            v =
              v.copy(
                x = nx,
                y = ny,
                animProgress = t,
                shuffleLiftOffset = lift,
                shuffleRenderAngleDeg = nAngle,
                squashFactor = 1f + 0.10f * (lift / 0.44f),
              )
          } else {
            val p2 = ((t - 0.46f) / 0.54f).coerceIn(0f, 1f)
            val posEase = p2 * p2 * (3f - 2f * p2)
            val nx = v.shuffleMidX + (v.targetX - v.shuffleMidX) * posEase
            val ny = v.shuffleMidY + (v.targetY - v.shuffleMidY) * posEase
            val targetAngle = v.effectiveAngleDeg
            val delta = (((targetAngle - v.shuffleMidAngleDeg) % 360f) + 540f) % 360f - 180f
            val nAngle = v.shuffleMidAngleDeg + delta * posEase
            val lift = cos(p2 * PI * 0.5).toFloat() * 0.44f
            v =
              v.copy(
                x = nx,
                y = ny,
                animProgress = t,
                shuffleLiftOffset = lift,
                shuffleRenderAngleDeg = nAngle,
                squashFactor = 1f + 0.10f * (lift / 0.44f),
              )
          }
        }

        else -> {}
      }
      vehicles[i] = v
    }
    if (vehiclesToRemove.isNotEmpty()) {
      vehicles.removeAll { it.id in vehiclesToRemove }
    }

    // 1b. Orderly, non-overlapping progress update for DRIVING_TO_SLOT vehicles
    val drivingIndices = ArrayList<Int>(8)
    for (idx in vehicles.indices) {
      val dv = vehicles[idx]
      if (dv.stage == VehicleStage.DRIVING_TO_SLOT && dv.slotIndex >= 0) {
        drivingIndices.add(idx)
      }
    }
    if (drivingIndices.size > 1) {
      drivingIndices.sortWith(compareBy<Int> { vehicles[it].exitOrder }.thenBy { vehicles[it].id })
    }

    if (drivingIndices.isNotEmpty()) {
      val viewW = laneGeometry.widthDp.coerceAtLeast(360f)
      val viewH = laneGeometry.heightDp.coerceAtLeast(720f)
      val pathsById = HashMap<Int, ExitPathData>(drivingIndices.size)
      val updatedSamples = HashMap<Int, ExitPathSample>(drivingIndices.size)
      for (idx in drivingIndices) {
        val dv = vehicles[idx]
        val path =
          buildBusExitPath(
            canvasW = viewW,
            canvasH = viewH,
            density = 1f,
            gridCols = state.gridCols,
            gridRows = state.gridRows,
            isOrthographicLot = state.isOrthographicLot,
            vehicle = dv,
            useWinterSlotLayout = (state.levelNumber >= 11),
            isExpandedWinterLot = (state.levelNumber >= 17),
          )
        pathsById[dv.id] = path
        updatedSamples[dv.id] = path.sampleAtFraction(exitEase(dv.animProgress))
      }

      for (idx in drivingIndices) {
        var dv = vehicles[idx]
        val path = pathsById[dv.id] ?: continue
        val duration = (path.totalLenPx / 410f).coerceIn(0.45f, 1.45f)
        val rawStep = dt / duration
        val p0 = dv.animProgress.coerceIn(0f, 1f)
        val pWant = (p0 + rawStep).coerceAtMost(1f)
        val curDist = exitEase(p0) * path.totalLenPx
        var maxDistAllowed = exitEase(pWant) * path.totalLenPx
        var speedFactor = 1f

        val curSample = updatedSamples[dv.id] ?: path.sampleAtFraction(exitEase(p0))
        val curRad = curSample.angleDeg * (PI / 180.0)
        val curFwdX = cos(curRad).toFloat()
        val curFwdY = sin(curRad).toFloat()

        for (otherIdx in drivingIndices) {
          if (otherIdx == idx) continue
          val other = vehicles[otherIdx]
          if (other.stage != VehicleStage.DRIVING_TO_SLOT) continue
          val otherPath = pathsById[other.id] ?: continue
          val otherSample = updatedSamples[other.id] ?: continue
          val isEarlier =
            other.exitOrder < dv.exitOrder ||
              (other.exitOrder == dv.exitOrder && other.id < dv.id)
          if (!isEarlier) continue

          if ((path.usesLeftRoad && otherPath.usesLeftRoad) ||
            (path.usesRightRoad && otherPath.usesRightRoad)
          ) {
            val otherPassedMerge = otherSample.pos.y <= path.exitPtY - other.lengthInCells * path.cellPx * 0.6f
            val otherNearTop = otherSample.pos.y <= path.entryLaneY + path.cellPx * 0.8f
            if (!otherPassedMerge && !otherNearTop) {
              val holdDist = path.sideRoadMergeDistPx.coerceAtLeast(curDist)
              val distToHold = holdDist - curDist
              if (distToHold <= 22f) {
                val slow = (distToHold / 22f).coerceIn(0f, 1f)
                speedFactor = minOf(speedFactor, slow)
              }
              maxDistAllowed = minOf(maxDistAllowed, holdDist)
            }
          }

          val dxToOther = otherSample.pos.x - curSample.pos.x
          val dyToOther = otherSample.pos.y - curSample.pos.y
          val aheadProj = dxToOther * curFwdX + dyToOther * curFwdY
          val otherIsAhead = aheadProj > dv.lengthInCells * path.cellPx * 0.14f

          val candSample = path.sampleAtDist(maxDistAllowed)
          val candGap =
            busCapsuleSurfaceGap(
              posA = candSample.pos,
              angleDegA = candSample.angleDeg,
              lenCellsA = dv.lengthInCells,
              widCellsA = dv.widthInCells,
              posB = otherSample.pos,
              angleDegB = otherSample.angleDeg,
              lenCellsB = other.lengthInCells,
              widCellsB = other.widthInCells,
              cellPx = path.cellPx,
            )
          val hardGap = if (otherIsAhead) 7f else 3f
          val softGap = hardGap + 18f
          if (candGap < softGap && (otherIsAhead || candGap < 2f)) {
            val curGap =
              busCapsuleSurfaceGap(
                posA = curSample.pos,
                angleDegA = curSample.angleDeg,
                lenCellsA = dv.lengthInCells,
                widCellsA = dv.widthInCells,
                posB = otherSample.pos,
                angleDegB = otherSample.angleDeg,
                lenCellsB = other.lengthInCells,
                widCellsB = other.widthInCells,
                cellPx = path.cellPx,
              )
            val movingCloser = candGap < curGap - 0.01f
            if (!otherIsAhead && !movingCloser) continue

            if (curGap <= hardGap) {
              if (movingCloser || (otherIsAhead && candGap <= curGap + 0.1f)) {
                maxDistAllowed = curDist
                speedFactor = 0f
              }
            } else {
              val slow = ((curGap - hardGap) / (softGap - hardGap)).coerceIn(0f, 1f)
              speedFactor = minOf(speedFactor, slow)
              if (candGap < hardGap) {
                var lo = curDist
                var hi = maxDistAllowed
                repeat(6) {
                  val mid = (lo + hi) * 0.5f
                  val ms = path.sampleAtDist(mid)
                  val g =
                    busCapsuleSurfaceGap(
                      posA = ms.pos,
                      angleDegA = ms.angleDeg,
                      lenCellsA = dv.lengthInCells,
                      widCellsA = dv.widthInCells,
                      posB = otherSample.pos,
                      angleDegB = otherSample.angleDeg,
                      lenCellsB = other.lengthInCells,
                      widCellsB = other.widthInCells,
                      cellPx = path.cellPx,
                    )
                  if (g >= hardGap) lo = mid else hi = mid
                }
                maxDistAllowed = minOf(maxDistAllowed, lo)
              }
            }
          }
        }

        val pScaled = (p0 + rawStep * speedFactor).coerceIn(p0, pWant)
        val scaledDist = exitEase(pScaled) * path.totalLenPx
        val finalP =
          if (scaledDist <= maxDistAllowed + 1e-3f) {
            pScaled
          } else {
            var lo = p0
            var hi = pScaled
            repeat(7) {
              val mid = (lo + hi) * 0.5f
              if (exitEase(mid) * path.totalLenPx <= maxDistAllowed) lo = mid else hi = mid
            }
            lo
          }

        val arriveRoofOpen = ((finalP - 0.62f) / 0.28f).coerceIn(0f, 1f)
        dv =
          if (finalP >= 0.999f) {
            if (dv.boardedCount >= dv.capacity) {
              didBusDepartThisFrame = true
              soundEngine.playBusDepart()
              val sIdx = dv.slotIndex
              if (sIdx in slots.indices && slots[sIdx].occupantVehicleId == dv.id) {
                val s = slots[sIdx]
                slots[sIdx] =
                  if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
                  else s.copy(occupantVehicleId = null)
              }
              val slotXNorm = slotNormalizedX(sIdx.coerceAtLeast(0), slots.size)
              floats.add(
                FloatingText(
                  id = nextEntityId++,
                  x = slotXNorm,
                  y = 0.315f,
                  text = "FULL!",
                  color = GoldCoin,
                  life = 0.9f,
                  maxLife = 0.9f,
                )
              )
              spawnSmokeCloud(particles, slotXNorm, 0.359f, count = 10)
              spawnConfettiBurst(particles, slotXNorm, 0.352f, count = 18)
              dv.copy(
                animProgress = 0f,
                stage = VehicleStage.DEPARTING_FULL,
                roofOpenProgress = 1f,
              )
            } else {
              dv.copy(
                animProgress = 1f,
                stage = VehicleStage.PARKED,
                bounceTimer = 0.24f,
                roofOpenProgress = maxOf(dv.roofOpenProgress, arriveRoofOpen, 0.95f),
              )
            }
          } else {
            dv.copy(
              animProgress = finalP,
              roofOpenProgress = maxOf(dv.roofOpenProgress, arriveRoofOpen),
            )
          }
        vehicles[idx] = dv
        if (dv.stage == VehicleStage.DRIVING_TO_SLOT) {
          updatedSamples[dv.id] = path.sampleAtFraction(exitEase(finalP))
        }
      }
    }

    // 1c. Update VIP Helicopter airlift state machine
    var heli = state.vipHelicopter
    if (heli != null) {
      val nextRotorTimer = heli.rotorTimerSec + dt
      heli =
        when (heli.phase) {
          VipHeliPhase.APPROACHING_BUS -> {
            val p = heli.phaseProgress + dt / 0.28f
            if (p >= 1f) {
              heli.copy(phase = VipHeliPhase.HOVER_GRABBING, phaseProgress = 0f, rotorTimerSec = nextRotorTimer)
            } else {
              heli.copy(phaseProgress = p, rotorTimerSec = nextRotorTimer)
            }
          }
          VipHeliPhase.HOVER_GRABBING -> {
            val p = heli.phaseProgress + dt / 0.26f
            if (p >= 1f) {
              heli.copy(phase = VipHeliPhase.CARRYING_TO_VIP, phaseProgress = 0f, rotorTimerSec = nextRotorTimer)
            } else {
              heli.copy(phaseProgress = p, rotorTimerSec = nextRotorTimer)
            }
          }
          VipHeliPhase.CARRYING_TO_VIP -> {
            val p = heli.phaseProgress + dt / 0.72f
            val vIdx = vehicles.indexOfFirst { it.id == heli.targetVehicleId }
            if (p >= 1f) {
              if (vIdx >= 0) {
                val bus = vehicles[vIdx]
                vehicles[vIdx] =
                  bus.copy(
                    stage = VehicleStage.PARKED,
                    slotIndex = heli.targetSlotIndex,
                    animProgress = 1f,
                    roofOpenProgress = 1f,
                    bounceTimer = 0.28f,
                    squashFactor = 1f,
                  )
                if (heli.targetSlotIndex in slots.indices) {
                  slots[heli.targetSlotIndex] =
                    slots[heli.targetSlotIndex].copy(unlocked = true, occupantVehicleId = bus.id)
                }
                val needed = (bus.capacity - bus.reservedCount).coerceAtLeast(0)
                if (needed > 0) {
                  activeBoardStreams.add(
                    ActiveBoardStream(
                      targetVehicleId = bus.id,
                      targetSlotIndex = heli.targetSlotIndex,
                      color = bus.color,
                      remainingToLaunch = needed,
                      cooldownSec = 0f,
                      centerRingOnly = false,
                    )
                  )
                }
              }
              soundEngine.playUnlock()
              val slotXNorm = slotNormalizedX(heli.targetSlotIndex, slots.size)
              spawnConfettiBurst(particles, slotXNorm, 0.354f, count = 12)
              heli.copy(phase = VipHeliPhase.FLYING_AWAY, phaseProgress = 0f, rotorTimerSec = nextRotorTimer)
            } else {
              if (vIdx >= 0) {
                vehicles[vIdx] = vehicles[vIdx].copy(animProgress = p, roofOpenProgress = 0f)
              }
              heli.copy(phaseProgress = p, rotorTimerSec = nextRotorTimer)
            }
          }
          VipHeliPhase.FLYING_AWAY -> {
            val p = heli.phaseProgress + dt / 0.34f
            if (p >= 1f) {
              soundEngine.stopHelicopterSound()
              null
            } else {
              heli.copy(phaseProgress = p, rotorTimerSec = nextRotorTimer)
            }
          }
        }
    }

    // 2. Spawn queued vehicles from tunnels when exit cell is clear
    if (tunnels.any { it.queue.isNotEmpty() }) {
      val lotBlockers =
        vehicles.mapNotNull {
          when {
            it.stage == VehicleStage.IN_LOT || it.stage == VehicleStage.SPAWNING_FROM_TUNNEL -> it
            it.stage == VehicleStage.SHUFFLING -> it.copy(x = it.targetX, y = it.targetY)
            it.stage == VehicleStage.DRIVING_TO_SLOT && it.animProgress < 0.14f -> it
            else -> null
          }
        }
      for (tIdx in tunnels.indices) {
        val tunnel = tunnels[tIdx]
        if (tunnel.queue.isEmpty()) continue
        val nextSpec = tunnel.queue.first()
        val length = nextSpec.lengthOverrideCells ?: vehicleLengthForCapacity(nextSpec.capacity)
        val spawnTargetX =
          tunnel.spawnX
            ?: if (tunnel.side == TunnelSide.LEFT) length * 0.5f + 0.12f
            else state.gridCols - length * 0.5f - 0.12f
        val spawnTargetY = tunnel.spawnY ?: (tunnel.row + 0.5f)
        val dummy =
          VehicleEntity(
            id = -1,
            color = nextSpec.color,
            direction = nextSpec.direction,
            capacity = nextSpec.capacity,
            x = spawnTargetX,
            y = spawnTargetY,
            lengthOverrideCells = nextSpec.lengthOverrideCells,
            widthOverrideCells = nextSpec.widthOverrideCells,
          )
        val box = CollisionEngine.boxForVehicle(dummy)
        val blocked = lotBlockers.any { CollisionEngine.overlaps(box, CollisionEngine.boxForVehicle(it)) }
        if (!blocked) {
          val startX =
            if (tunnel.portalX != null) tunnel.portalX - tunnel.spawnDirection.dx * 0.18f
            else if (tunnel.side == TunnelSide.LEFT) -1.0f else state.gridCols + 1.0f
          val startY =
            if (tunnel.portalY != null) tunnel.portalY - tunnel.spawnDirection.dy * 0.18f
            else spawnTargetY
          val spawnedVehicle =
            dummy.copy(
              id = nextEntityId++,
              x = startX,
              y = startY,
              startX = startX,
              startY = startY,
              targetX = spawnTargetX,
              targetY = spawnTargetY,
              stage = VehicleStage.SPAWNING_FROM_TUNNEL,
              animProgress = 0f,
              sourceTunnelId = tunnel.id,
            )
          vehicles.add(spawnedVehicle)
          tunnels[tIdx] = tunnel.copy(queue = tunnel.queue.drop(1))
        }
      }
    }

    // 3. Advance conveyor passengers cleanly BY ROW (all 4 columns in a row stay strictly abreast)
    val geom = laneGeometry
    val rowStep = geom.rowSpacingDp
    val maxRingRows = (geom.ringLenDp / rowStep).toInt().coerceAtLeast(12)
    val effectiveConveyorSpeed =
      if (state.isSpeedBoosted) conveyorSpeedDpPerSec * 3.0f else conveyorSpeedDpPerSec
    val moveStep = effectiveConveyorSpeed * dt

    if (!introRingFillComplete) {
      introElapsedSec += dt
      val rawP =
        ((introElapsedSec - INTRO_INITIAL_PAUSE_SEC) / (INTRO_TOTAL_SEC - INTRO_INITIAL_PAUSE_SEC))
          .coerceIn(0f, 1f)
      val easedP = rawP * rawP * (3f - 2f * rawP)
      val specByRow = introRowSpecById

      if (introElapsedSec >= INTRO_TOTAL_SEC) {
        introRingFillComplete = true
        // Snap to exact final resting positions and enable normal walking animation on ring
        for (idx in passengers.indices) {
          val p = passengers[idx]
          val spec = specByRow[p.rowGroupId]
          if (spec != null) {
            passengers[idx] =
              p.copy(
                segment = spec.targetFinalSegment,
                distDp = spec.targetFinalDistDp,
                branch = spec.branch,
                isWalking = (spec.targetFinalSegment == ConveyorSegment.RING),
              )
          }
        }
      } else {
        val walking = rawP > 0f
        for (idx in passengers.indices) {
          val p = passengers[idx]
          val spec = specByRow[p.rowGroupId]
          if (spec != null) {
            val (seg, dist) = computeRowSegmentAndDist(spec, easedP, geom, introCommonSlideDist)
            passengers[idx] =
              p.copy(
                segment = seg,
                distDp = dist,
                branch = spec.branch,
                isWalking = walking,
              )
          }
        }
      }
    } else {
      // 3a. Advance circular RING rows as synchronized 4-column rows
    val ringByRow = LinkedHashMap<Int, MutableList<Int>>()
    for (idx in passengers.indices) {
      if (passengers[idx].segment == ConveyorSegment.RING) {
        ringByRow.getOrPut(passengers[idx].rowGroupId) { mutableListOf() }.add(idx)
      }
    }
    if (ringByRow.isNotEmpty()) {
      val sortedRows =
        ringByRow.entries
          .map { (rowId, idxs) ->
            rowId to geom.wrapRing(passengers[idxs.first()].distDp) to idxs
          }
          .sortedBy { it.first.second }

      var maxGap = -1f
      var headPosInSorted = 0
      if (sortedRows.size >= 2) {
        for (k in sortedRows.indices) {
          val curDist = sortedRows[k].first.second
          val nextDist = sortedRows[(k + 1) % sortedRows.size].first.second
          val gap = geom.forwardRingDistance(curDist, nextDist)
          if (gap > maxGap) {
            maxGap = gap
            headPosInSorted = k
          }
        }
      }

      var prevRowMovedDist = 0f
      for (step in sortedRows.indices) {
        val posInSorted = (headPosInSorted - step + sortedRows.size) % sortedRows.size
        val (_, curRowDist) = sortedRows[posInSorted].first
        val rowIndices = sortedRows[posInSorted].second
        var nextDist = geom.wrapRing(curRowDist + moveStep)
        if (step > 0) {
          val gapAhead = geom.forwardRingDistance(nextDist, prevRowMovedDist)
          if (gapAhead > rowStep * 1.01f && gapAhead < geom.ringLenDp * 0.55f) {
            val extra = ((gapAhead - rowStep) * 5.5f * dt).coerceAtMost(moveStep * 1.15f)
            nextDist = geom.wrapRing(nextDist + extra)
          }
          val postGap = geom.forwardRingDistance(nextDist, prevRowMovedDist)
          if (postGap < rowStep * 0.99f) {
            nextDist = geom.wrapRing(prevRowMovedDist - rowStep)
          }
        }
        for (idx in rowIndices) {
          passengers[idx] = passengers[idx].copy(distDp = nextDist, isWalking = true)
        }
        prevRowMovedDist = nextDist
      }
    }

    // 3b. Hold feeder arms cleanly outside ring curbs until room opens on the ring; drain LEFT_ARM before RIGHT_ARM on all levels
    var currentRingRowCount = ringByRow.size
    val leftArmHasRows = passengers.any { it.segment == ConveyorSegment.LEFT_ARM }

    fun advanceArm(seg: ConveyorSegment, armLen: Float, entryRingDist: Float, allowRingEntry: Boolean, allowAdvance: Boolean): Boolean {
      val armByRow = LinkedHashMap<Int, MutableList<Int>>()
      for (idx in passengers.indices) {
        if (passengers[idx].segment == seg) {
          armByRow.getOrPut(passengers[idx].rowGroupId) { mutableListOf() }.add(idx)
        }
      }
      if (armByRow.isEmpty()) return false

      val sortedArmRows =
        armByRow.entries
          .map { (rowId, idxs) ->
            Triple(rowId, passengers[idxs.first()].distDp, idxs)
          }
          .sortedByDescending { it.second }

      val holdStopDist = (armLen - geom.armHoldStopOffsetDp).coerceAtLeast(0f)
      val transitDist = (armLen - holdStopDist).coerceAtLeast(1f)
      if (!allowAdvance) {
        // Freeze this arm completely in idle standing pose until LEFT_ARM is finished
        for ((_, _, rowIndices) in sortedArmRows) {
          for (idx in rowIndices) {
            if (passengers[idx].isWalking) {
              passengers[idx] = passengers[idx].copy(isWalking = false)
            }
          }
        }
        return false
      }

      var enteredRing = false
      var crossingCount = sortedArmRows.count { it.second > holdStopDist + 0.05f }
      var blockerDistOnArm = Float.MAX_VALUE
      for (rank in sortedArmRows.indices) {
        val (_, curDist, rowIndices) = sortedArmRows[rank]
        val alreadyCrossing = curDist > holdStopDist + 0.05f
        val crossT =
          if (alreadyCrossing) ((curDist - holdStopDist) / transitDist).coerceIn(0f, 1f)
          else 0f
        val stepMultiplier =
          if (alreadyCrossing) 1.0f + 1.15f * sin(crossT * PI).toFloat()
          else 1.0f
        var candidate = curDist + moveStep * stepMultiplier
        if (!alreadyCrossing && blockerDistOnArm < Float.MAX_VALUE) {
          val maxTarget = min(blockerDistOnArm - rowStep, holdStopDist)
          val gapAheadArm = (maxTarget - candidate).coerceAtLeast(0f)
          if (gapAheadArm > 0.02f) {
            candidate += (gapAheadArm * 6.5f * dt).coerceAtMost(moveStep * 1.25f)
          }
        }

        var allowedPastHold = alreadyCrossing
        if (candidate > holdStopDist) {
          if (alreadyCrossing) {
            if (candidate >= armLen) {
              if (currentRingRowCount < maxRingRows) {
                val ringStart = geom.wrapRing(entryRingDist + (candidate - armLen))
                for (idx in rowIndices) {
                  passengers[idx] = passengers[idx].copy(segment = ConveyorSegment.RING, distDp = ringStart, isWalking = true)
                }
                currentRingRowCount++
                crossingCount = (crossingCount - 1).coerceAtLeast(0)
                enteredRing = true
                blockerDistOnArm = armLen + (candidate - armLen)
                continue
              } else {
                // Ring became full while crossing; hold cleanly outside ring curb
                candidate = holdStopDist
                allowedPastHold = false
              }
            }
          } else {
            val canEnterByCapacity = allowRingEntry && (currentRingRowCount + crossingCount) < maxRingRows
            val ringDriftDuringEntry = transitDist / 1.70f
            val ringClear =
              canEnterByCapacity &&
                passengers.none { other ->
                  if (other.segment != ConveyorSegment.RING) return@none false
                  val curBehind = geom.forwardRingDistance(other.distDp, entryRingDist)
                  val arrivalDist = geom.wrapRing(other.distDp + ringDriftDuringEntry)
                  val arrBehind = geom.forwardRingDistance(arrivalDist, entryRingDist)
                  val arrAhead = geom.forwardRingDistance(entryRingDist, arrivalDist)
                  curBehind < rowStep * 0.96f || arrBehind < rowStep * 0.96f || arrAhead < rowStep * 0.96f
                }
            val spacingFromCrossingOk = blockerDistOnArm == Float.MAX_VALUE || (blockerDistOnArm - holdStopDist) >= rowStep * 0.96f
            if (ringClear && spacingFromCrossingOk) {
              candidate = holdStopDist + moveStep * 1.15f
              allowedPastHold = true
              crossingCount++
              if (candidate >= armLen) {
                val ringStart = geom.wrapRing(entryRingDist + (candidate - armLen))
                for (idx in rowIndices) {
                  passengers[idx] = passengers[idx].copy(segment = ConveyorSegment.RING, distDp = ringStart, isWalking = true)
                }
                currentRingRowCount++
                crossingCount = (crossingCount - 1).coerceAtLeast(0)
                enteredRing = true
                blockerDistOnArm = armLen + (candidate - armLen)
                continue
              }
            } else {
              candidate = holdStopDist
              allowedPastHold = false
            }
          }
        }

        val maxAllowed =
          if (allowedPastHold) blockerDistOnArm - rowStep
          else min(blockerDistOnArm - rowStep, holdStopDist)
        val clamped = min(candidate, maxAllowed)
        val moved = abs(clamped - curDist) > 0.001f && clamped > curDist + 0.001f
        for (idx in rowIndices) {
          passengers[idx] = passengers[idx].copy(distDp = clamped, isWalking = moved)
        }
        blockerDistOnArm = clamped
      }
      return enteredRing
    }

    // On ALL levels: drain LEFT_ARM 100% into the ring first; RIGHT_ARM stands still in queue until LEFT_ARM is empty.
    advanceArm(
      seg = ConveyorSegment.LEFT_ARM,
      armLen = geom.leftArmLenDp,
      entryRingDist = geom.leftEntryRingDistDp,
      allowRingEntry = true,
      allowAdvance = true,
    )
    advanceArm(
      seg = ConveyorSegment.RIGHT_ARM,
      armLen = geom.rightArmLenDp,
      entryRingDist = geom.rightEntryRingDistDp,
      allowRingEntry = !leftArmHasRows,
      allowAdvance = !leftArmHasRows,
    )

    // 4. Orderly 4-by-4 whole-row boarding inside the front boarding gate (starts early during final slot approach)
    fun isEligibleForGate(v: VehicleEntity): Boolean =
      v.slotIndex >= 0 &&
        ((v.stage == VehicleStage.PARKED && v.roofOpenProgress >= 0.10f) ||
          (v.stage == VehicleStage.DRIVING_TO_SLOT && v.animProgress >= 0.64f)) &&
        v.reservedCount < v.capacity &&
        (perBusBoardingCooldown[v.id] ?: 0f) <= 0f &&
        activeBoardStreams.none { it.targetVehicleId == v.id }

    var hasEligibleGateBus = false
    for (v in vehicles) {
      if (isEligibleForGate(v)) {
        hasEligibleGateBus = true
        break
      }
    }
    if (hasEligibleGateBus) {
      val gateGroups = LinkedHashMap<Int, ArrayList<Triple<Int, ConveyorPassenger, Float>>>(16)
      for (idx in passengers.indices) {
        val p = passengers[idx]
        val offset = geom.signedGateOffsetDp(p.segment, p.distDp) ?: continue
        gateGroups.getOrPut(p.rowGroupId) { ArrayList(4) }.add(Triple(idx, p, offset))
      }
      if (gateGroups.isNotEmpty()) {
        val gateRows = ArrayList<Pair<ArrayList<Triple<Int, ConveyorPassenger, Float>>, Float>>(gateGroups.size)
        for (group in gateGroups.values) {
          if (group.size > 1) {
            group.sortBy { it.second.colInRow }
          }
          gateRows.add(group to group[0].third)
        }
        if (gateRows.size > 1) {
          gateRows.sortByDescending { it.second }
        }

        val removedIndices = mutableListOf<Int>()
        val busesUsedThisFrame = mutableSetOf<Int>()
        for ((rowMembers, _) in gateRows) {
          val rowColor = rowMembers.first().second.color
          val uniformRow = rowMembers.all { it.second.color == rowColor }
          if (uniformRow) {
            val matchingBusIndices =
              vehicles
                .withIndex()
                .filter { (_, v) -> v.color == rowColor && isEligibleForGate(v) }
                .sortedBy { (_, v) -> v.slotIndex }
                .map { it.index }

            val totalSeatsAvail = matchingBusIndices.sumOf { vehicles[it].capacity - vehicles[it].reservedCount }
            if (totalSeatsAvail <= 0) continue

            // Board the whole 4-wide row together when seats allow (never leave 1-2 stragglers on a full row)
            val boardCount = minOf(rowMembers.size, totalSeatsAvail)
            if (boardCount < rowMembers.size && totalSeatsAvail < rowMembers.size) {
              // Partial last-seat fill only if the final matching bus only needed < 4 seats
              for (mIdx in 0 until boardCount) {
                val (passIdx, candidate, _) = rowMembers[mIdx]
                val targetBusIdx =
                  matchingBusIndices.firstOrNull { vehicles[it].reservedCount < vehicles[it].capacity } ?: break
                val bus = vehicles[targetBusIdx]
                vehicles[targetBusIdx] = bus.copy(reservedCount = bus.reservedCount + 1)
                busesUsedThisFrame.add(bus.id)
                removedIndices.add(passIdx)

                val (_, posDp) = geom.passengerCoords(candidate.segment, candidate.distDp, candidate.colInRow)
                jumps.add(
                  JumpingPassenger(
                    id = nextEntityId++,
                    color = candidate.color,
                    targetVehicleId = bus.id,
                    targetSlotIndex = bus.slotIndex,
                    startNormX = (posDp.first / geom.widthDp).coerceIn(0.05f, 0.95f),
                    startNormY = (posDp.second / geom.heightDp).coerceIn(0.05f, 0.44f),
                    progress = 0f,
                    speed = 1f / (0.24f + mIdx * 0.032f),
                  )
                )
                loseGraceTimer = 0f
              }
            } else {
              for ((mIdx, triple) in rowMembers.withIndex()) {
                val (passIdx, candidate, _) = triple
                val targetBusIdx =
                  matchingBusIndices.firstOrNull { vehicles[it].reservedCount < vehicles[it].capacity } ?: break
                val bus = vehicles[targetBusIdx]
                vehicles[targetBusIdx] = bus.copy(reservedCount = bus.reservedCount + 1)
                busesUsedThisFrame.add(bus.id)
                removedIndices.add(passIdx)

                val (_, posDp) = geom.passengerCoords(candidate.segment, candidate.distDp, candidate.colInRow)
                jumps.add(
                  JumpingPassenger(
                    id = nextEntityId++,
                    color = candidate.color,
                    targetVehicleId = bus.id,
                    targetSlotIndex = bus.slotIndex,
                    startNormX = (posDp.first / geom.widthDp).coerceIn(0.05f, 0.95f),
                    startNormY = (posDp.second / geom.heightDp).coerceIn(0.05f, 0.44f),
                    progress = 0f,
                    speed = 1f / (0.24f + mIdx * 0.032f),
                  )
                )
                loseGraceTimer = 0f
              }
            }
          } else {
            for ((mIdx, triple) in rowMembers.withIndex()) {
              val (passIdx, candidate, _) = triple
              val matchingBusIdx =
                vehicles
                  .withIndex()
                  .filter { (_, v) -> v.color == candidate.color && isEligibleForGate(v) }
                  .minByOrNull { (_, v) -> v.slotIndex }
                  ?.index
              if (matchingBusIdx != null) {
                val bus = vehicles[matchingBusIdx]
                vehicles[matchingBusIdx] = bus.copy(reservedCount = bus.reservedCount + 1)
                busesUsedThisFrame.add(bus.id)
                removedIndices.add(passIdx)

                val (_, posDp) = geom.passengerCoords(candidate.segment, candidate.distDp, candidate.colInRow)
                jumps.add(
                  JumpingPassenger(
                    id = nextEntityId++,
                    color = candidate.color,
                    targetVehicleId = bus.id,
                    targetSlotIndex = bus.slotIndex,
                    startNormX = (posDp.first / geom.widthDp).coerceIn(0.05f, 0.95f),
                    startNormY = (posDp.second / geom.heightDp).coerceIn(0.05f, 0.44f),
                    progress = 0f,
                    speed = 1f / (0.24f + mIdx * 0.032f),
                  )
                )
                loseGraceTimer = 0f
              }
            }
          }
        }
        for (busId in busesUsedThisFrame) {
          perBusBoardingCooldown[busId] = 0.03f
        }
        if (removedIndices.isNotEmpty()) {
          val removeSet = removedIndices.toHashSet()
          passengers = passengers.filterIndexed { index, _ -> index !in removeSet }.toMutableList()
          for (k in passengers.indices) {
            passengers[k] = passengers[k].copy(queueIndex = k)
          }
        }
      }
    }

    // 4b. Stream matching-color passengers one-by-one from the round track into active Board-booster buses
    if (activeBoardStreams.isNotEmpty()) {
      var anyRemovedByStream = false
      val streamIter = activeBoardStreams.iterator()
      while (streamIter.hasNext()) {
        val stream = streamIter.next()
        val vIdx = vehicles.indexOfFirst { it.id == stream.targetVehicleId }
        if (vIdx < 0) {
          streamIter.remove()
          continue
        }
        val bus = vehicles[vIdx]
        if (bus.stage == VehicleStage.DEPARTING_FULL || bus.reservedCount >= bus.capacity || stream.remainingToLaunch <= 0) {
          streamIter.remove()
          continue
        }
        if (bus.stage != VehicleStage.PARKED) {
          if (bus.stage == VehicleStage.DRIVING_TO_SLOT || bus.stage == VehicleStage.VIP_AIRLIFT) {
            continue
          }
          streamIter.remove()
          continue
        }
        stream.cooldownSec -= dt
        if (stream.cooldownSec <= 0f) {
          val matchEntry =
            if (stream.centerRingOnly) {
              passengers
                .withIndex()
                .filter { it.value.color == stream.color && it.value.segment == ConveyorSegment.RING }
                .minWithOrNull(
                  compareBy<IndexedValue<ConveyorPassenger>>(
                    { geom.forwardRingDistance(geom.wrapRing(it.value.distDp), geom.boardingGateCenterDp) },
                    { it.value.colInRow },
                    { it.value.queueIndex },
                  )
                )
            } else {
              val armRowStep = (geom.rowSpacingDp * 0.85f).coerceAtLeast(1f)
              passengers
                .withIndex()
                .filter { it.value.color == stream.color }
                .minWithOrNull(
                  compareBy<IndexedValue<ConveyorPassenger>>(
                    {
                      when (it.value.segment) {
                        ConveyorSegment.RING -> 0
                        ConveyorSegment.LEFT_ARM, ConveyorSegment.RIGHT_ARM -> 1
                      }
                    },
                    {
                      when (it.value.segment) {
                        ConveyorSegment.RING -> it.value.queueIndex
                        ConveyorSegment.LEFT_ARM -> {
                          val rem = (geom.leftArmLenDp - it.value.distDp).coerceAtLeast(0f)
                          (rem / armRowStep).toInt()
                        }
                        ConveyorSegment.RIGHT_ARM -> {
                          val rem = (geom.rightArmLenDp - it.value.distDp).coerceAtLeast(0f)
                          (rem / armRowStep).toInt()
                        }
                      }
                    },
                    { it.value.segment.ordinal },
                    { it.value.colInRow },
                    { it.value.queueIndex },
                  )
                )
            }
          if (matchEntry == null) {
            streamIter.remove()
          } else {
            val (passIdx, candidate) = matchEntry
            passengers.removeAt(passIdx)
            anyRemovedByStream = true
            vehicles[vIdx] = bus.copy(reservedCount = bus.reservedCount + 1)
            val (_, posDp) = geom.passengerCoords(candidate.segment, candidate.distDp, candidate.colInRow)
            jumps.add(
              JumpingPassenger(
                id = nextEntityId++,
                color = candidate.color,
                targetVehicleId = bus.id,
                targetSlotIndex = bus.slotIndex,
                startNormX = (posDp.first / geom.widthDp).coerceIn(0.03f, 0.97f),
                startNormY = (posDp.second / geom.heightDp).coerceIn(0.02f, 0.44f),
                progress = 0f,
                speed = 1f / 0.24f,
              )
            )
            stream.remainingToLaunch -= 1
            stream.cooldownSec = 0.042f
            loseGraceTimer = 0f
            if (stream.remainingToLaunch <= 0) {
              streamIter.remove()
            }
          }
        }
      }
      if (anyRemovedByStream) {
        for (k in passengers.indices) {
          passengers[k] = passengers[k].copy(queueIndex = k)
        }
      }
    }
    }

    // 5. Update jumping passengers (0.30s arc to bus roof)
    val finishedJumps = mutableListOf<JumpingPassenger>()
    for (i in jumps.indices) {
      val j = jumps[i]
      val nextP = j.progress + dt * j.speed
      if (nextP >= 1f) {
        finishedJumps.add(j)
      } else {
        jumps[i] = j.copy(progress = nextP)
      }
    }
    if (finishedJumps.isNotEmpty()) {
      jumps.removeAll(finishedJumps)
      for (j in finishedJumps) {
        val vIdx = vehicles.indexOfFirst { it.id == j.targetVehicleId }
        if (vIdx >= 0) {
          val bus = vehicles[vIdx]
          if (bus.stage == VehicleStage.DEPARTING_FULL) continue
          val newBoarded = (bus.boardedCount + 1).coerceAtMost(bus.capacity)
          boardedTotal++
          soundEngine.playPop(comboCounter)
          comboCounter = (comboCounter + 1).coerceAtMost(9)
          comboResetTimer = 0.8f

          val slotXNorm = slotNormalizedX(j.targetSlotIndex, slots.size)
          // Tiny roof pop sparkle on every passenger entry
          repeat(3) {
            particles.add(
              Particle(
                id = nextEntityId++,
                x = slotXNorm + (Random.nextFloat() - 0.5f) * 0.025f,
                y = 0.332f,
                vx = (Random.nextFloat() - 0.5f) * 0.14f,
                vy = -0.08f - Random.nextFloat() * 0.10f,
                color = Color.White,
                sizeDp = 5f,
                life = 0.24f,
                maxLife = 0.24f,
              )
            )
          }

          if (newBoarded >= bus.capacity) {
            if (bus.stage == VehicleStage.PARKED) {
              didBusDepartThisFrame = true
              soundEngine.playBusDepart()
              val sIdx = bus.slotIndex
              if (sIdx in slots.indices && slots[sIdx].occupantVehicleId == bus.id) {
                val s = slots[sIdx]
                slots[sIdx] =
                  if (s.kind == SlotKind.VIP) s.copy(unlocked = false, occupantVehicleId = null)
                  else s.copy(occupantVehicleId = null)
              }
              vehicles[vIdx] =
                bus.copy(
                  boardedCount = newBoarded,
                  stage = VehicleStage.DEPARTING_FULL,
                  animProgress = 0f,
                  roofOpenProgress = 1f,
                )
              floats.add(
                FloatingText(
                  id = nextEntityId++,
                  x = slotXNorm,
                  y = 0.315f,
                  text = "FULL!",
                  color = GoldCoin,
                  life = 0.9f,
                  maxLife = 0.9f,
                )
              )
              spawnSmokeCloud(particles, slotXNorm, 0.359f, count = 10)
              spawnConfettiBurst(particles, slotXNorm, 0.352f, count = 18)
            } else {
              vehicles[vIdx] = bus.copy(boardedCount = newBoarded)
            }
          } else {
            val nextBounce = if (bus.bounceTimer <= 0.02f) 0.24f else bus.bounceTimer
            vehicles[vIdx] = bus.copy(boardedCount = newBoarded, bounceTimer = nextBounce)
          }
        }
      }
    }

    // 6. Update particles and floating text
    if (particles.isNotEmpty()) {
      val aliveParticles = ArrayList<Particle>(particles.size)
      for (p in particles) {
        if (p.delaySec > 0f) {
          aliveParticles.add(p.copy(delaySec = (p.delaySec - dt).coerceAtLeast(0f)))
          continue
        }
        val nl = p.life - dt
        if (nl > 0f) {
          when {
            p.isStarburstFlash || p.isExpandingRing || p.isTrailDot -> {
              aliveParticles.add(p.copy(life = nl))
            }
            p.isTwinkleSparkle -> {
              val drag = (1f - 2.4f * dt).coerceAtLeast(0.75f)
              aliveParticles.add(
                p.copy(
                  x = p.x + p.vx * dt,
                  y = p.y + p.vy * dt,
                  vx = p.vx * drag,
                  vy = p.vy * drag,
                  rotationDeg = p.rotationDeg + 35f * dt,
                  life = nl,
                )
              )
            }
            p.isYellowStar -> {
              val drag = (1f - 5.2f * dt).coerceAtLeast(0.65f)
              aliveParticles.add(
                p.copy(
                  x = p.x + p.vx * dt,
                  y = p.y + p.vy * dt,
                  vx = p.vx * drag,
                  vy = p.vy * drag - 0.015f * dt,
                  rotationDeg = p.rotationDeg + 42f * dt,
                  life = nl,
                )
              )
            }
            p.isSmokePuff -> {
              val drag = (1f - 2.6f * dt).coerceAtLeast(0.75f)
              aliveParticles.add(
                p.copy(
                  x = p.x + p.vx * dt,
                  y = p.y + p.vy * dt,
                  vx = p.vx * drag,
                  vy = p.vy * drag - 0.12f * dt,
                  life = nl,
                )
              )
            }
            else -> {
              aliveParticles.add(
                p.copy(
                  x = p.x + p.vx * dt,
                  y = p.y + p.vy * dt,
                  vy = p.vy + 0.55f * dt,
                  life = nl,
                )
              )
            }
          }
        }
      }
      particles = aliveParticles
    }

    if (floats.isNotEmpty()) {
      val aliveFloats = ArrayList<FloatingText>(floats.size)
      for (f in floats) {
        val nl = f.life - dt
        if (nl > 0f) {
          aliveFloats.add(f.copy(y = f.y - 0.12f * dt, life = nl))
        }
      }
      floats = aliveFloats
    }

    val stillShuffling =
      vehicles.any { it.stage == VehicleStage.SHUFFLING || it.colorShuffleFlashTimer > 0f }

    // Reveal any '?' mystery buses whose forward path became clear (only when lot layout changed)
    if (lotLayoutDirtyForMystery && !stillShuffling && hasPlayerActedInCurrentLevel) {
      lotLayoutDirtyForMystery = false
      if (vehicles.any { it.stage == VehicleStage.IN_LOT && it.isMystery }) {
        if (revealClearMysteryVehicles(vehicles, particles, state.gridCols, state.gridRows, state.isOrthographicLot, tunnels)) {
          soundEngine.playUnlock()
        }
      }
    }

    // Update tutorial hint vehicle if cleared
    if (state.isTutorial && !stillShuffling) {
      val stillInLot =
        vehicles.any {
          it.id == tutorialId && (it.stage == VehicleStage.IN_LOT || it.stage == VehicleStage.INTRO_SLIDING)
        }
      if (!stillInLot) {
        tutorialId = CollisionEngine.firstUnblockedVehicleId(vehicles, state.gridCols, state.gridRows)
      }
    }

    // 7. Check Win & Lose conditions
    var nextOutcome = GameOutcome.PLAYING
    var starsEarned = state.starsEarned

    val allDone =
      passengers.isEmpty() &&
        jumps.isEmpty() &&
        heli == null &&
        vehicles.none {
          it.stage == VehicleStage.INTRO_SLIDING ||
            it.stage == VehicleStage.IN_LOT ||
            it.stage == VehicleStage.SHUFFLING ||
            it.stage == VehicleStage.SPAWNING_FROM_TUNNEL ||
            it.stage == VehicleStage.VIP_AIRLIFT ||
            it.stage == VehicleStage.EXITING_LOT ||
            it.stage == VehicleStage.DRIVING_TO_SLOT ||
            it.stage == VehicleStage.PARKED ||
            it.stage == VehicleStage.DEPARTING_FULL
        }

      if (allDone) {
      nextOutcome = GameOutcome.WON
      starsEarned =
        when {
          !state.usedRevive && state.bumpsCount <= 2 -> 3
          !state.usedRevive -> 2
          else -> 1
        }
      soundEngine.playWin()
      soundEngine.playApplause()
      spawnConfettiBurst(particles, 0.3f, 0.35f, 24)
      spawnConfettiBurst(particles, 0.7f, 0.35f, 24)
      hasPlayerActedInCurrentLevel = false
      cachedSnapshotJson = null
      val shouldAdvanceSaved = state.levelNumber >= _progress.value.currentLevel
      val targetSavedLevel =
        if (shouldAdvanceSaved) state.levelNumber + 1 else _progress.value.currentLevel
      _progress.value =
        _progress.value.copy(
          coins = _progress.value.coins + 50,
          currentLevel = targetSavedLevel,
        )
      launchProgressWrite {
        prefsRepo.adjustCoins(50)
        if (shouldAdvanceSaved) {
          prefsRepo.saveCurrentLevel(targetSavedLevel)
        }
        prefsRepo.clearActiveLevelSnapshot()
      }
    } else {
      val anyTransit =
        jumps.isNotEmpty() ||
          heli != null ||
          vehicles.any {
            it.stage == VehicleStage.SHUFFLING ||
              it.stage == VehicleStage.VIP_AIRLIFT ||
              it.stage == VehicleStage.EXITING_LOT ||
              it.stage == VehicleStage.DRIVING_TO_SLOT ||
              it.stage == VehicleStage.DEPARTING_FULL
          }
      val anyFreeSlot = slots.any { it.unlocked && it.occupantVehicleId == null }

      if (activeBoardStreams.isEmpty() && !anyTransit && !anyFreeSlot && passengers.isNotEmpty()) {
        val parkedColors =
          vehicles
            .filter { it.stage == VehicleStage.PARKED && it.reservedCount < it.capacity }
            .map { it.color }
            .toSet()
        // Any passenger on the ring can circulate past the boarding zone; arm passengers can only enter if ring advances
        val ringHasMatching =
          passengers.any { it.segment == ConveyorSegment.RING && it.color in parkedColors }
        if (!ringHasMatching) {
          // If ring has open capacity and the next reachable feeder rows match parked buses, keep playing
          val ringRowIds = HashSet<Int>(32)
          val leftArmMap = HashMap<Int, Float>(16)
          val rightArmMap = HashMap<Int, Float>(16)
          for (p in passengers) {
            when (p.segment) {
              ConveyorSegment.RING -> ringRowIds.add(p.rowGroupId)
              ConveyorSegment.LEFT_ARM -> {
                val cur = leftArmMap[p.rowGroupId]
                if (cur == null || p.distDp > cur) leftArmMap[p.rowGroupId] = p.distDp
              }
              ConveyorSegment.RIGHT_ARM -> {
                val cur = rightArmMap[p.rowGroupId]
                if (cur == null || p.distDp > cur) rightArmMap[p.rowGroupId] = p.distDp
              }
            }
          }
          val availableRingSlots = (maxRingRows - ringRowIds.size).coerceAtLeast(0)
          val reachableArmRows = HashSet<Int>(availableRingSlots.coerceAtLeast(4))
          if (availableRingSlots > 0) {
            if (leftArmMap.isNotEmpty()) {
              val leftSorted = leftArmMap.entries.sortedByDescending { it.value }
              for (entry in leftSorted) {
                if (reachableArmRows.size >= availableRingSlots) break
                reachableArmRows.add(entry.key)
              }
            }
            if (reachableArmRows.size < availableRingSlots && rightArmMap.isNotEmpty()) {
              val rightSorted = rightArmMap.entries.sortedByDescending { it.value }
              for (entry in rightSorted) {
                if (reachableArmRows.size >= availableRingSlots) break
                reachableArmRows.add(entry.key)
              }
            }
          }
          val canArmReach =
            reachableArmRows.isNotEmpty() &&
              passengers.any { it.rowGroupId in reachableArmRows && it.color in parkedColors }
          if (!canArmReach) {
            if (!introRingFillComplete) {
              loseGraceTimer = 0f
            } else {
              loseGraceTimer += dt
              if (loseGraceTimer >= 0.65f) {
                nextOutcome = GameOutcome.LOST
                soundEngine.playLose()
                clearMidLevelProgress()
              }
            }
          } else {
            loseGraceTimer = 0f
          }
        } else {
          loseGraceTimer = 0f
        }
      } else {
        loseGraceTimer = 0f
      }
    }

    val outVehicles =
      if (vehicles.size == state.vehicles.size && vehicles.indices.all { vehicles[it] === state.vehicles[it] }) {
        state.vehicles
      } else {
        vehicles
      }
    val outTunnels =
      if (tunnels.size == state.tunnels.size && tunnels.indices.all { tunnels[it] === state.tunnels[it] }) {
        state.tunnels
      } else {
        tunnels
      }
    val outSlots =
      if (slots.size == state.slots.size && slots.indices.all { slots[it] === state.slots[it] }) {
        state.slots
      } else {
        slots
      }
    val outPassengers =
      if (passengers.size == state.passengers.size && passengers.indices.all { passengers[it] === state.passengers[it] }) {
        state.passengers
      } else {
        passengers
      }
    val outJumps =
      if (jumps.size == state.jumpingPassengers.size && jumps.indices.all { jumps[it] === state.jumpingPassengers[it] }) {
        state.jumpingPassengers
      } else {
        jumps
      }
    val outParticles =
      if (particles.isEmpty() && state.particles.isEmpty()) {
        state.particles
      } else {
        particles
      }
    val outFloats =
      if (floats.isEmpty() && state.floatingTexts.isEmpty()) {
        state.floatingTexts
      } else {
        floats
      }

    _uiState.update {
      it.copy(
        vehicles = outVehicles,
        tunnels = outTunnels,
        slots = outSlots,
        passengers = outPassengers,
        jumpingPassengers = outJumps,
        particles = outParticles,
        floatingTexts = outFloats,
        boardedPassengersTotal = boardedTotal,
        conveyorOffsetPx = (it.conveyorOffsetPx + effectiveConveyorSpeed * dt) % 12000f,
        outcome = nextOutcome,
        isSpeedBoosted = if (nextOutcome == GameOutcome.PLAYING) it.isSpeedBoosted else false,
        starsEarned = starsEarned,
        tutorialVehicleId = tutorialId,
        statusBannerText = if (statusBannerTimer > 0f) it.statusBannerText else null,
        isShuffling = stillShuffling,
        vipHelicopter = heli,
      )
    }
    if (nextOutcome == GameOutcome.PLAYING && (didBusDepartThisFrame || vehiclesToRemove.isNotEmpty())) {
      saveMidLevelProgressIfActive()
    }
  }

  fun cancelVipSelection() {
    if (_uiState.value.isVipSelectionActive) {
      statusBannerTimer = 0f
      _uiState.update { it.copy(isVipSelectionActive = false, statusBannerText = null) }
    }
  }

  fun onLotTap(gridX: Float, gridY: Float) {
    val state = _uiState.value
    if (state.outcome != GameOutcome.PLAYING || state.isShuffling) return

    val tapped =
      state.vehicles.firstOrNull { v ->
        v.stage == VehicleStage.IN_LOT && CollisionEngine.pointHitsVehicle(gridX, gridY, v)
      }

    if (state.isVipSelectionActive) {
      if (tapped == null) {
        return
      }
      val vipSlotIdx = 0
      val vipSlot = state.slots.getOrNull(vipSlotIdx)
      if (state.vipHelicopter != null || (vipSlot != null && vipSlot.occupantVehicleId != null)) {
        soundEngine.playBonk()
        statusBannerTimer = 1.5f
        _uiState.update {
          it.copy(
            isVipSelectionActive = false,
            statusBannerText = "VIP stand is occupied!",
          )
        }
        return
      }
      val updatedSlots = state.slots.toMutableList()
      if (vipSlotIdx in updatedSlots.indices) {
        updatedSlots[vipSlotIdx] = updatedSlots[vipSlotIdx].copy(unlocked = true, occupantVehicleId = tapped.id)
      }
      val updatedVehicles =
        state.vehicles
          .map { v ->
            if (v.id == tapped.id) {
              v.copy(
                stage = VehicleStage.VIP_AIRLIFT,
                slotIndex = vipSlotIdx,
                startX = v.x,
                startY = v.y,
                targetX = v.x,
                targetY = v.y,
                animProgress = 0f,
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
                rotateAnimFromAngleDeg = null,
                rotateAnimElapsed = 0f,
                rotateAnimDuration = 0f,
              )
            } else {
              v
            }
          }
          .toMutableList()

      if (!tapped.isRotate) {
        rotateFlipEligibleVehicles(updatedVehicles)
      }

      val newParticles = state.particles.toMutableList()
      if (revealClearMysteryVehicles(updatedVehicles, newParticles, state.gridCols, state.gridRows, state.isOrthographicLot, state.tunnels)) {
        soundEngine.playUnlock()
      }

      soundEngine.startHelicopterSound()
      val updatedVipCount = (_uiState.value.vipBoosters - 1).coerceAtLeast(0)
      _progress.value = _progress.value.copy(vipBoosters = updatedVipCount)
      launchProgressWrite {
        prefsRepo.setBoosterCount(vip = updatedVipCount)
      }
      statusBannerTimer = 0f
      val heliState =
        VipHelicopterState(
          targetVehicleId = tapped.id,
          phase = VipHeliPhase.APPROACHING_BUS,
          phaseProgress = 0f,
          rotorTimerSec = 0f,
          busStartX = tapped.x,
          busStartY = tapped.y,
          targetSlotIndex = vipSlotIdx,
        )
      _uiState.update {
        it.copy(
          vehicles = updatedVehicles,
          slots = updatedSlots,
          particles = newParticles,
          isVipSelectionActive = false,
          vipBoosters = (it.vipBoosters - 1).coerceAtLeast(0),
          vipHelicopter = heliState,
          statusBannerText = null,
        )
      }
      hasPlayerActedInCurrentLevel = true
      saveMidLevelProgressIfActive()
      return
    }

    if (tapped == null) return
    if (tapped.shakePhase > 0f && !tapped.isHitWobble) return

    val lotBlockers =
      state.vehicles.mapNotNull {
        when (it.stage) {
          VehicleStage.IN_LOT, VehicleStage.SPAWNING_FROM_TUNNEL -> it
          VehicleStage.INTRO_SLIDING -> it.copy(x = it.targetX, y = it.targetY)
          else -> null
        }
      }
    val sweep = CollisionEngine.checkPath(tapped, lotBlockers, state.gridCols, state.gridRows, state.tunnels)

    val freeSlotIndex = state.slots.indexOfFirst { it.unlocked && it.occupantVehicleId == null }
    val isStandFull = freeSlotIndex < 0

    if (!sweep.isClear) {
      val hasFreeSpace = sweep.freeDistance >= 0.04f
      val lungeDist = if (hasFreeSpace) sweep.freeDistance else 0.04f
      val totalBumpSec = 0.30f
      val impactTimeSec = if (hasFreeSpace) totalBumpSec * 0.48f else 0.02f
      if (hasFreeSpace) {
        viewModelScope.launch {
          delay((impactTimeSec * 1000f).toLong())
          soundEngine.playTakBump()
        }
      } else {
        soundEngine.playTakBump()
      }
      val impactAdvance = lungeDist + tapped.lengthInCells * 0.46f
      val impactGx = tapped.x + tapped.effectiveDx * impactAdvance
      val impactGy = tapped.y + tapped.effectiveDy * impactAdvance
      val (impactNormX, impactNormY) =
        isoGridToPlayfieldNorm(
          impactGx,
          impactGy,
          state.gridCols,
          state.gridRows,
          state.isOrthographicLot,
        )
      val blockerVehicle = state.vehicles.firstOrNull { it.id == sweep.blockerId }
      val (blockerNormX, blockerNormY) =
        if (blockerVehicle != null) {
          isoGridToPlayfieldNorm(
            blockerVehicle.x,
            blockerVehicle.y,
            state.gridCols,
            state.gridRows,
            state.isOrthographicLot,
          )
        } else {
          impactNormX to impactNormY
        }

      val (tappedNormX, tappedNormY) =
        isoGridToPlayfieldNorm(
          tapped.x,
          tapped.y,
          state.gridCols,
          state.gridRows,
          state.isOrthographicLot,
        )
      val collisionParticles = state.particles.toMutableList()
      val collisionFloats = state.floatingTexts.toMutableList()
      spawnBlockedBumpEffects(
        list = collisionParticles,
        impactNx = impactNormX,
        impactNy = impactNormY,
        hitBusNx = blockerNormX,
        hitBusNy = blockerNormY,
        delaySec = impactTimeSec,
      )
      if (isStandFull) {
        spawnBusClickMaxEffect(
          particles = collisionParticles,
          floats = collisionFloats,
          nx = tappedNormX,
          ny = tappedNormY,
        )
      }

      val updated =
        state.vehicles.map { v ->
          when (v.id) {
            tapped.id ->
              v.copy(
                bumpOffset = 0f,
                bumpMaxDist = lungeDist,
                shakePhase = 1f,
                bumpDurationSec = totalBumpSec,
                bumpDirX = 0f,
                bumpDirY = 0f,
                hitWobbleTiltDeg = 0f,
                hitDelayRemaining = 0f,
                isHitWobble = false,
                squashFactor = 1f,
              )
            sweep.blockerId ->
              if (v.stage == VehicleStage.IN_LOT && !(v.shakePhase > 0f && !v.isHitWobble)) {
                v.copy(
                  flashRedTimer = 0f,
                  bumpOffset = 0f,
                  bumpMaxDist = 0.07f,
                  shakePhase = 1f,
                  bumpDurationSec = 0.22f,
                  bumpDirX = tapped.effectiveDx,
                  bumpDirY = tapped.effectiveDy,
                  hitWobbleTiltDeg = 0f,
                  hitDelayRemaining = impactTimeSec,
                  isHitWobble = true,
                  squashFactor = 1f,
                )
              } else {
                v
              }
            else -> v
          }
        }
      _uiState.update {
        it.copy(
          vehicles = updated,
          particles = collisionParticles,
          floatingTexts = collisionFloats,
          bumpsCount = it.bumpsCount + 1,
        )
      }
      return
    }

    if (isStandFull) {
      soundEngine.playBonk()
      val (nx, ny) =
        isoGridToPlayfieldNorm(
          tapped.x,
          tapped.y,
          state.gridCols,
          state.gridRows,
          state.isOrthographicLot,
        )
      val fullBayParticles = state.particles.toMutableList()
      val fullBayFloats = state.floatingTexts.toMutableList()
      spawnBusClickMaxEffect(
        particles = fullBayParticles,
        floats = fullBayFloats,
        nx = nx,
        ny = ny,
      )
      val updated =
        state.vehicles.map { v ->
          if (v.id == tapped.id) {
            v.copy(
              bumpOffset = 0f,
              bumpMaxDist = 0.14f,
              shakePhase = 0.9f,
              bumpDurationSec = 0.24f,
              bumpDirX = 0f,
              bumpDirY = 0f,
              hitWobbleTiltDeg = 0f,
              hitDelayRemaining = 0f,
              isHitWobble = false,
            )
          } else {
            v
          }
        }
      _uiState.update {
        it.copy(
          vehicles = updated,
          particles = fullBayParticles,
          floatingTexts = fullBayFloats,
        )
      }
      return
    }

    soundEngine.playBusTap()
    val updatedSlots = state.slots.toMutableList()
    updatedSlots[freeSlotIndex] = updatedSlots[freeSlotIndex].copy(occupantVehicleId = tapped.id)

    val assignedExitOrder = nextExitOrder++
    val updatedVehicles =
      state.vehicles
        .map { v ->
          if (v.id == tapped.id) {
            v.copy(
              stage = VehicleStage.DRIVING_TO_SLOT,
              slotIndex = freeSlotIndex,
              startX = v.x,
              startY = v.y,
              targetX = v.x,
              targetY = v.y,
              animProgress = 0f,
              exitOrder = assignedExitOrder,
              isMystery = false,
              bumpOffset = 0f,
              bumpMaxDist = 0f,
              shakePhase = 0f,
              bumpDirX = 0f,
              bumpDirY = 0f,
              hitWobbleTiltDeg = 0f,
              hitDelayRemaining = 0f,
              isHitWobble = false,
              squashFactor = 1f,
              rotateAnimFromAngleDeg = null,
              rotateAnimElapsed = 0f,
              rotateAnimDuration = 0f,
            )
          } else {
            v
          }
        }
        .toMutableList()

    if (!tapped.isRotate) {
      rotateFlipEligibleVehicles(updatedVehicles)
    }

    // Spawn dust puff particles at tapped vehicle
    val newParticles = state.particles.toMutableList()
    val (normX, normY) =
      isoGridToPlayfieldNorm(
        tapped.x,
        tapped.y,
        state.gridCols,
        state.gridRows,
        state.isOrthographicLot,
      )
    repeat(6) {
      newParticles.add(
        Particle(
          id = nextEntityId++,
          x = normX,
          y = normY,
          vx = (Random.nextFloat() - 0.5f) * 0.25f,
          vy = (Random.nextFloat() - 0.5f) * 0.25f,
          color = Color(0xFFE5ECF5),
          sizeDp = 7f,
          life = 0.4f,
          maxLife = 0.4f,
        )
      )
    }

    if (revealClearMysteryVehicles(updatedVehicles, newParticles, state.gridCols, state.gridRows, state.isOrthographicLot, state.tunnels)) {
      soundEngine.playUnlock()
    }

    _uiState.update {
      it.copy(
        vehicles = updatedVehicles,
        slots = updatedSlots,
        particles = newParticles,
      )
    }
    hasPlayerActedInCurrentLevel = true
    saveMidLevelProgressIfActive()
  }

  fun onSlotTapped(slotIndex: Int) {
    val state = _uiState.value
    if (state.outcome != GameOutcome.PLAYING) return
    val slot = state.slots.getOrNull(slotIndex) ?: return
    if (slot.unlocked || slot.kind == SlotKind.VIP) return

    soundEngine.playClick()
    if (slot.kind == SlotKind.LOCKED) {
      _uiState.update { it.copy(activeSlotUnlockIndex = slotIndex, shopNotice = null) }
    }
  }

  fun confirmUnlockSlot(slotIndex: Int) {
    val state = _uiState.value
    soundEngine.playClick()
    soundEngine.playUnlock()
    val updatedSlots =
      state.slots.mapIndexed { idx, s ->
        if (idx == slotIndex) s.copy(unlocked = true) else s
      }
    statusBannerTimer = 0f
    _uiState.update {
      it.copy(
        slots = updatedSlots,
        activeSlotUnlockIndex = null,
        shopNotice = null,
        statusBannerText = null,
      )
    }
    hasPlayerActedInCurrentLevel = true
    saveMidLevelProgressIfActive()
  }

  fun showStatusNotice(message: String) {
    soundEngine.playBonk()
    statusBannerTimer = 1.6f
    _uiState.update { it.copy(statusBannerText = message) }
  }

  private fun triggerNotEnoughCoinsBanner() {
    notEnoughCoinsJob?.cancel()
    _uiState.update {
      it.copy(
        showNotEnoughCoinsBanner = true,
        notEnoughCoinsEventId = it.notEnoughCoinsEventId + 1L,
        shopNotice = null,
      )
    }
    notEnoughCoinsJob =
      viewModelScope.launch {
        delay(1600L)
        _uiState.update { it.copy(showNotEnoughCoinsBanner = false) }
      }
  }

  fun onBoosterTapped(type: BoosterType) {
    val state = _uiState.value
    if (state.outcome != GameOutcome.PLAYING || state.isShuffling) return
    soundEngine.playClick()

    if (state.isVipSelectionActive && type != BoosterType.VIP_SLOT) {
      _uiState.update { it.copy(isVipSelectionActive = false, statusBannerText = null) }
    }

    val owned =
      when (type) {
        BoosterType.BOARD -> state.boardBoosters
        BoosterType.REFRESH -> state.refreshBoosters
        BoosterType.VIP_SLOT -> state.vipBoosters
      }

    if (type == BoosterType.BOARD && state.showBoardBoosterHand) {
      _uiState.update { it.copy(showBoardBoosterHand = false) }
    } else if (type == BoosterType.REFRESH && state.showRefreshBoosterHand) {
      _uiState.update { it.copy(showRefreshBoosterHand = false) }
    } else if (type == BoosterType.VIP_SLOT && state.showVipBoosterHand) {
      _uiState.update { it.copy(showVipBoosterHand = false) }
    }

    if (owned <= 0) {
      _uiState.update { it.copy(activeBoosterShop = type, shopNotice = null) }
      return
    }

    executeBooster(type)
  }

  fun buyAndUseBooster(type: BoosterType) {
    soundEngine.playClick()
    val state = _uiState.value
    if (state.coins < type.costCoins) {
      soundEngine.playBonk()
      triggerNotEnoughCoinsBanner()
      return
    }

    soundEngine.playDing()
    val newCoins = (state.coins - type.costCoins).coerceAtLeast(0)
    val newBoard = state.boardBoosters + if (type == BoosterType.BOARD) 1 else 0
    val newRefresh = state.refreshBoosters + if (type == BoosterType.REFRESH) 1 else 0
    val newVip = state.vipBoosters + if (type == BoosterType.VIP_SLOT) 1 else 0
    _progress.value =
      _progress.value.copy(
        coins = newCoins,
        boardBoosters = (_progress.value.boardBoosters + if (type == BoosterType.BOARD) 1 else 0).coerceAtLeast(newBoard),
        refreshBoosters = (_progress.value.refreshBoosters + if (type == BoosterType.REFRESH) 1 else 0).coerceAtLeast(newRefresh),
        vipBoosters = (_progress.value.vipBoosters + if (type == BoosterType.VIP_SLOT) 1 else 0).coerceAtLeast(newVip),
      )
    val targetBoard = _progress.value.boardBoosters
    val targetRefresh = _progress.value.refreshBoosters
    val targetVip = _progress.value.vipBoosters
    launchProgressWrite {
      prefsRepo.adjustCoins(-type.costCoins)
      when (type) {
        BoosterType.BOARD -> prefsRepo.setBoosterCount(board = targetBoard)
        BoosterType.REFRESH -> prefsRepo.setBoosterCount(refresh = targetRefresh)
        BoosterType.VIP_SLOT -> prefsRepo.setBoosterCount(vip = targetVip)
      }
    }
    statusBannerTimer = 0f
    _uiState.update {
      it.copy(
        coins = newCoins,
        boardBoosters = if (type == BoosterType.BOARD) it.boardBoosters + 1 else it.boardBoosters,
        refreshBoosters = if (type == BoosterType.REFRESH) it.refreshBoosters + 1 else it.refreshBoosters,
        vipBoosters = if (type == BoosterType.VIP_SLOT) it.vipBoosters + 1 else it.vipBoosters,
        activeBoosterShop = null,
        shopNotice = null,
        statusBannerText = null,
      )
    }
  }

  fun claimFreeBooster(type: BoosterType) {
    soundEngine.playClick()
    soundEngine.playUnlock()
    val state = _uiState.value
    val newBoard = (state.boardBoosters + if (type == BoosterType.BOARD) 1 else 0)
    val newRefresh = (state.refreshBoosters + if (type == BoosterType.REFRESH) 1 else 0)
    val newVip = (state.vipBoosters + if (type == BoosterType.VIP_SLOT) 1 else 0)
    _progress.value =
      _progress.value.copy(
        boardBoosters = (_progress.value.boardBoosters + if (type == BoosterType.BOARD) 1 else 0).coerceAtLeast(newBoard),
        refreshBoosters = (_progress.value.refreshBoosters + if (type == BoosterType.REFRESH) 1 else 0).coerceAtLeast(newRefresh),
        vipBoosters = (_progress.value.vipBoosters + if (type == BoosterType.VIP_SLOT) 1 else 0).coerceAtLeast(newVip),
      )
    val targetBoard = _progress.value.boardBoosters
    val targetRefresh = _progress.value.refreshBoosters
    val targetVip = _progress.value.vipBoosters
    launchProgressWrite {
      when (type) {
        BoosterType.BOARD -> prefsRepo.setBoosterCount(board = targetBoard)
        BoosterType.REFRESH -> prefsRepo.setBoosterCount(refresh = targetRefresh)
        BoosterType.VIP_SLOT -> prefsRepo.setBoosterCount(vip = targetVip)
      }
    }
    statusBannerTimer = 0f
    _uiState.update {
      it.copy(
        boardBoosters = if (type == BoosterType.BOARD) it.boardBoosters + 1 else it.boardBoosters,
        refreshBoosters = if (type == BoosterType.REFRESH) it.refreshBoosters + 1 else it.refreshBoosters,
        vipBoosters = if (type == BoosterType.VIP_SLOT) it.vipBoosters + 1 else it.vipBoosters,
        activeBoosterShop = null,
        shopNotice = null,
        statusBannerText = null,
      )
    }
  }

  fun buyBoosterFromShop(type: BoosterType) {
    soundEngine.playClick()
    val state = _uiState.value
    if (state.coins < type.costCoins) {
      soundEngine.playBonk()
      triggerNotEnoughCoinsBanner()
      return
    }
    soundEngine.playDing()
    _progress.value =
      _progress.value.copy(
        coins = (_progress.value.coins - type.costCoins).coerceAtLeast(0),
        boardBoosters = _progress.value.boardBoosters + if (type == BoosterType.BOARD) 1 else 0,
        refreshBoosters = _progress.value.refreshBoosters + if (type == BoosterType.REFRESH) 1 else 0,
        vipBoosters = _progress.value.vipBoosters + if (type == BoosterType.VIP_SLOT) 1 else 0,
      )
    val targetBoard = _progress.value.boardBoosters
    val targetRefresh = _progress.value.refreshBoosters
    val targetVip = _progress.value.vipBoosters
    launchProgressWrite {
      prefsRepo.adjustCoins(-type.costCoins)
      when (type) {
        BoosterType.BOARD -> prefsRepo.setBoosterCount(board = targetBoard)
        BoosterType.REFRESH -> prefsRepo.setBoosterCount(refresh = targetRefresh)
        BoosterType.VIP_SLOT -> prefsRepo.setBoosterCount(vip = targetVip)
      }
    }
    _uiState.update { it.copy(shopNotice = null) }
  }

  private fun executeBooster(type: BoosterType) {
    val state = _uiState.value
    when (type) {
      BoosterType.BOARD -> {
        var workingVehicles = state.vehicles.toMutableList()
        var workingSlots = state.slots.toMutableList()
        val streamingIds = activeBoardStreams.map { it.targetVehicleId }.toHashSet()

        var bufferedBuses =
          workingVehicles
            .filter {
              (it.stage == VehicleStage.PARKED || it.stage == VehicleStage.DRIVING_TO_SLOT) &&
                it.reservedCount < it.capacity &&
                it.id !in streamingIds
            }
            .sortedBy { it.slotIndex }

        if (bufferedBuses.isEmpty()) {
          val freeSlotIdx = workingSlots.indexOfFirst { it.unlocked && it.occupantVehicleId == null }
          val lotVehicles = workingVehicles.filter { it.stage == VehicleStage.IN_LOT }
          val ringColors =
            state.passengers
              .asSequence()
              .filter { it.segment == ConveyorSegment.RING }
              .map { it.color }
              .toSet()
          val trackColors = state.passengers.asSequence().map { it.color }.toSet()
          val autoPick =
            lotVehicles.firstOrNull { v ->
              v.color in ringColors && CollisionEngine.checkPath(v, lotVehicles, state.gridCols, state.gridRows, state.tunnels).isClear
            }
              ?: lotVehicles.firstOrNull { v ->
                v.color in trackColors && CollisionEngine.checkPath(v, lotVehicles, state.gridCols, state.gridRows, state.tunnels).isClear
              }
              ?: lotVehicles.firstOrNull { it.color in ringColors }
              ?: lotVehicles.firstOrNull { it.color in trackColors }

          if (freeSlotIdx >= 0 && autoPick != null) {
            workingSlots[freeSlotIdx] = workingSlots[freeSlotIdx].copy(occupantVehicleId = autoPick.id)
            val pickIdx = workingVehicles.indexOfFirst { it.id == autoPick.id }
            if (pickIdx >= 0) {
              workingVehicles[pickIdx] =
                autoPick.copy(
                  stage = VehicleStage.PARKED,
                  slotIndex = freeSlotIdx,
                  animProgress = 1f,
                  roofOpenProgress = 1f,
                  bounceTimer = 0.24f,
                  isMystery = false,
                )
              bufferedBuses = listOf(workingVehicles[pickIdx])
            }
          }
        }

        if (bufferedBuses.isEmpty()) {
          statusBannerTimer = 1.5f
          _uiState.update { it.copy(statusBannerText = "Park a bus in a waiting slot first!") }
          return
        }

        // Activate ALL matching buses in the waiting slots simultaneously, drawing from Ring & Left/Right arms
        val availableByColor = state.passengers.groupingBy { it.color }.eachCount().toMutableMap()
        val eligibleTargets = mutableListOf<Pair<Int, Int>>() // (busId, needed)
        for (cand in bufferedBuses) {
          val avail = availableByColor[cand.color] ?: 0
          val needed = (cand.capacity - cand.reservedCount).coerceAtLeast(0)
          if (avail > 0 && needed > 0) {
            eligibleTargets.add(cand.id to needed)
            availableByColor[cand.color] = (avail - minOf(avail, needed)).coerceAtLeast(0)
          }
        }

        if (eligibleTargets.isEmpty()) {
          statusBannerTimer = 1.5f
          _uiState.update { it.copy(statusBannerText = "No matching passengers left on track!") }
          return
        }

        val updatedVehicles = workingVehicles
        for ((idx, targetPair) in eligibleTargets.withIndex()) {
          val (targetId, needed) = targetPair
          val vIdx = updatedVehicles.indexOfFirst { it.id == targetId }
          if (vIdx < 0) continue
          val bus =
            updatedVehicles[vIdx].copy(
              stage = VehicleStage.PARKED,
              animProgress = 1f,
              roofOpenProgress = 1f,
              bounceTimer = 0.24f,
            )
          updatedVehicles[vIdx] = bus
          if (bus.slotIndex in workingSlots.indices && workingSlots[bus.slotIndex].occupantVehicleId != bus.id) {
            workingSlots[bus.slotIndex] =
              workingSlots[bus.slotIndex].copy(unlocked = true, occupantVehicleId = bus.id)
          }
          activeBoardStreams.add(
            ActiveBoardStream(
              targetVehicleId = bus.id,
              targetSlotIndex = bus.slotIndex,
              color = bus.color,
              remainingToLaunch = needed,
              cooldownSec = idx * 0.015f,
              centerRingOnly = false,
            )
          )
        }

        soundEngine.playWhoosh()
        loseGraceTimer = 0f
        val nextBoard = (_progress.value.boardBoosters - 1).coerceAtLeast(0)
        _progress.value = _progress.value.copy(boardBoosters = nextBoard)
        launchProgressWrite {
          prefsRepo.setBoosterCount(board = nextBoard)
        }
        _uiState.update {
          it.copy(
            vehicles = updatedVehicles,
            slots = workingSlots,
            boardBoosters = (it.boardBoosters - 1).coerceAtLeast(0),
          )
        }
        hasPlayerActedInCurrentLevel = true
        saveMidLevelProgressIfActive()
      }

      BoosterType.REFRESH -> {
        val inLotColored =
          state.vehicles.filter {
            (it.stage == VehicleStage.IN_LOT || it.stage == VehicleStage.INTRO_SLIDING) && !it.isMystery
          }
        if (inLotColored.size < 2) {
          soundEngine.playBonk()
          statusBannerTimer = 1.5f
          _uiState.update { it.copy(statusBannerText = "No colored buses left to shuffle!") }
          return
        }

        val rng = Random(System.nanoTime())
        val colorMapping = computeColorShuffleMapping(state.vehicles, rng)
        if (colorMapping.isEmpty()) {
          soundEngine.playBonk()
          statusBannerTimer = 1.5f
          _uiState.update { it.copy(statusBannerText = "All available bus colors match!") }
          return
        }

        val particles = state.particles.toMutableList()
        val updatedVehicles =
          state.vehicles.map { v ->
            val newColor = colorMapping[v.id]
            if (newColor != null) {
              val (nx, ny) =
                isoGridToPlayfieldNorm(
                  gx = v.x,
                  gy = v.y,
                  gridCols = state.gridCols,
                  gridRows = state.gridRows,
                  isOrthographicLot = state.isOrthographicLot,
                )
              spawnVehicleColorSparkles(
                list = particles,
                nx = nx,
                ny = ny,
                totalShuffledCount = colorMapping.size,
                rng = rng,
              )
              v.copy(
                color = newColor,
                colorShuffleFlashTimer = COLOR_SHUFFLE_FLASH_DURATION,
                colorShufflePrevColor = v.color,
              )
            } else {
              v
            }
          }

        soundEngine.playUnlock()
        val nextRefresh = (_progress.value.refreshBoosters - 1).coerceAtLeast(0)
        _progress.value = _progress.value.copy(refreshBoosters = nextRefresh)
        launchProgressWrite {
          prefsRepo.setBoosterCount(refresh = nextRefresh)
        }
        _uiState.update {
          it.copy(
            vehicles = updatedVehicles,
            particles = particles,
            isShuffling = true,
            refreshBoosters = nextRefresh,
            tutorialVehicleId = null,
          )
        }
        hasPlayerActedInCurrentLevel = true
        saveMidLevelProgressIfActive()
      }

      BoosterType.VIP_SLOT -> {
        if (state.isVipSelectionActive) {
          statusBannerTimer = 0f
          _uiState.update { it.copy(isVipSelectionActive = false, statusBannerText = null) }
          return
        }
        if (state.vipHelicopter != null) {
          soundEngine.playBonk()
          statusBannerTimer = 1.4f
          _uiState.update { it.copy(statusBannerText = "VIP Helicopter is already in flight!") }
          return
        }
        val vipSlot = state.slots.firstOrNull { it.kind == SlotKind.VIP }
        if (vipSlot != null && vipSlot.occupantVehicleId != null) {
          soundEngine.playBonk()
          statusBannerTimer = 1.5f
          _uiState.update { it.copy(statusBannerText = "VIP stand is occupied!") }
          return
        }
        if (state.vehicles.none { it.stage == VehicleStage.IN_LOT }) {
          soundEngine.playBonk()
          statusBannerTimer = 1.5f
          _uiState.update { it.copy(statusBannerText = "No buses left in the parking lot!") }
          return
        }
        statusBannerTimer = 0f
        _uiState.update {
          it.copy(
            isVipSelectionActive = true,
            statusBannerText = null,
          )
        }
      }
    }
  }



  private fun rotateFlipEligibleVehicles(vehicles: MutableList<VehicleEntity>) {
    for (i in vehicles.indices) {
      val v = vehicles[i]
      if (v.stage == VehicleStage.IN_LOT && v.isRotate) {
        val curVisual = v.currentVisualAngleDeg
        val flippedCustom = v.customAngleDeg?.let { ((it + 180f) % 360f + 360f) % 360f }
        vehicles[i] =
          v.copy(
            direction = v.direction.opposite(),
            customAngleDeg = flippedCustom,
            rotateAnimFromAngleDeg = curVisual,
            rotateAnimElapsed = 0f,
            rotateAnimDuration = 0.26f,
          )
      }
    }
  }

  private fun revealClearMysteryVehicles(
    vehicles: MutableList<VehicleEntity>,
    particles: MutableList<Particle>,
    gridCols: Int,
    gridRows: Int,
    isOrthographicLot: Boolean,
    tunnels: List<TunnelState> = emptyList(),
  ): Boolean {
    val blockers =
      vehicles.mapNotNull {
        when (it.stage) {
          VehicleStage.IN_LOT, VehicleStage.SPAWNING_FROM_TUNNEL -> it
          VehicleStage.INTRO_SLIDING -> it.copy(x = it.targetX, y = it.targetY)
          VehicleStage.SHUFFLING -> it.copy(x = it.targetX, y = it.targetY)
          else -> null
        }
      }
    var anyRevealed = false
    for (i in vehicles.indices) {
      val v = vehicles[i]
      if (v.stage != VehicleStage.IN_LOT || !v.isMystery) continue
      if (CollisionEngine.checkPath(v, blockers, gridCols, gridRows, tunnels).isClear) {
        vehicles[i] = v.copy(isMystery = false, bounceTimer = 0.28f)
        anyRevealed = true
        val (nx, ny) = isoGridToPlayfieldNorm(v.x, v.y, gridCols, gridRows, isOrthographicLot)
        repeat(10) { k ->
          val angle = (k.toFloat() / 10f) * (2f * PI.toFloat()) + Random.nextFloat() * 0.35f
          val speed = 0.12f + Random.nextFloat() * 0.16f
          particles.add(
            Particle(
              id = nextEntityId++,
              x = nx,
              y = ny,
              vx = cos(angle) * speed,
              vy = sin(angle) * speed - 0.05f,
              color = if (k % 2 == 0) GoldCoin else Color.White,
              sizeDp = 5.5f + Random.nextFloat() * 3f,
              life = 0.38f,
              maxLife = 0.38f,
              isSpark = true,
            )
          )
        }
      }
    }
    return anyRevealed
  }

  fun reviveFreeOnLose() {
    performReviveOnLose(costCoins = 0)
  }

  fun reviveOnLose() {
    performReviveOnLose(costCoins = 2000)
  }

  private fun performReviveOnLose(costCoins: Int) {
    soundEngine.playClick()
    val state = _uiState.value
    if (costCoins > 0 && state.coins < costCoins) {
      soundEngine.playBonk()
      triggerNotEnoughCoinsBanner()
      return
    }
    soundEngine.playDing()
    if (costCoins > 0) {
      _progress.value = _progress.value.copy(coins = (_progress.value.coins - costCoins).coerceAtLeast(0))
      launchProgressWrite { prefsRepo.adjustCoins(-costCoins) }
    }

    // Unlock one '+' locked bay if any remain locked
    val lockedIdx = state.slots.indexOfFirst { it.kind == SlotKind.LOCKED && !it.unlocked }
    val updatedSlots =
      if (lockedIdx >= 0) {
        soundEngine.playLockOpen()
        state.slots.mapIndexed { idx, s -> if (idx == lockedIdx) s.copy(unlocked = true) else s }
      } else {
        state.slots
      }

    val updatedParticles = state.particles.toMutableList()
    if (lockedIdx >= 0) {
      val slotX = slotNormalizedX(lockedIdx, updatedSlots.size)
      spawnConfettiBurst(updatedParticles, slotX, 0.352f, count = 14)
    }

    // Stream matching-color passengers from left/right roads and ring into ALL currently parked buses
    val parkedBuses =
      state.vehicles
        .filter { it.stage == VehicleStage.PARKED && it.reservedCount < it.capacity }
        .sortedBy { it.slotIndex }

    val updatedVehicles =
      state.vehicles.map { v ->
        if (v.stage == VehicleStage.PARKED && v.reservedCount < v.capacity) {
          v.copy(roofOpenProgress = 1f, bounceTimer = 0.22f)
        } else {
          v
        }
      }

    var addedAnyStream = false
    for ((idx, bus) in parkedBuses.withIndex()) {
      val needed = (bus.capacity - bus.reservedCount).coerceAtLeast(0)
      if (needed <= 0) continue
      if (activeBoardStreams.none { it.targetVehicleId == bus.id }) {
        activeBoardStreams.add(
          ActiveBoardStream(
            targetVehicleId = bus.id,
            targetSlotIndex = bus.slotIndex,
            color = bus.color,
            remainingToLaunch = needed,
            cooldownSec = idx * 0.045f,
            centerRingOnly = false,
          )
        )
        addedAnyStream = true
      }
    }
    if (addedAnyStream) {
      soundEngine.playWhoosh()
    }

    loseGraceTimer = 0f
    _uiState.update {
      it.copy(
        slots = updatedSlots,
        vehicles = updatedVehicles,
        particles = updatedParticles,
        outcome = GameOutcome.PLAYING,
        usedRevive = true,
        shopNotice = null,
      )
    }
    hasPlayerActedInCurrentLevel = true
    saveMidLevelProgressIfActive()
  }

  fun pauseGame() {
    soundEngine.playPauseClick()
    soundEngine.stopHelicopterSound()
    if (_uiState.value.outcome == GameOutcome.PLAYING) {
      _uiState.update { it.copy(outcome = GameOutcome.PAUSED, isSpeedBoosted = false) }
    }
    saveMidLevelProgressIfActive()
  }

  fun resumeGame() {
    soundEngine.playClick()
    if (_uiState.value.outcome == GameOutcome.PAUSED) {
      _uiState.update { it.copy(outcome = GameOutcome.PLAYING) }
      if (_uiState.value.vipHelicopter != null) {
        soundEngine.startHelicopterSound()
      }
    }
  }

  fun pauseHelicopterAudio() {
    soundEngine.stopHelicopterSound()
  }

  fun resumeHelicopterAudioIfActive() {
    val s = _uiState.value
    if (s.outcome == GameOutcome.PLAYING && s.vipHelicopter != null) {
      soundEngine.startHelicopterSound()
    }
  }

  suspend fun startSavedLevelIfNeeded(): Boolean {
    if (hasStartedAnyLevel) return hasPlayerActedInCurrentLevel
    val rawSnapshot = prefsRepo.readActiveLevelSnapshot()
    val snapshot = rawSnapshot?.let { ActiveLevelSnapshotCodec.decode(it) }
    if (snapshot != null) {
      if (!hasStartedAnyLevel) {
        cachedSnapshotJson = rawSnapshot
        restoreFromSnapshot(snapshot)
      }
      return true
    }
    val saved = prefsRepo.progressFlow.first()
    if (!hasStartedAnyLevel) {
      startLevel(saved.currentLevel, clearSavedSnapshot = false)
    }
    return false
  }

  suspend fun startOrResumeLevel(levelNumber: Int) {
    val current = _uiState.value
    if (
      hasPlayerActedInCurrentLevel &&
        current.levelNumber == levelNumber &&
        (current.outcome == GameOutcome.PLAYING || current.outcome == GameOutcome.PAUSED)
    ) {
      if (current.outcome == GameOutcome.PAUSED) {
        _uiState.update { it.copy(outcome = GameOutcome.PLAYING) }
        if (current.vipHelicopter != null) {
          soundEngine.startHelicopterSound()
        }
      }
      return
    }
    val rawSnapshot = cachedSnapshotJson ?: prefsRepo.readActiveLevelSnapshot()
    val snapshot = rawSnapshot?.let { ActiveLevelSnapshotCodec.decode(it) }
    if (snapshot != null && snapshot.levelNumber == levelNumber) {
      cachedSnapshotJson = rawSnapshot
      restoreFromSnapshot(snapshot)
    } else {
      startLevel(levelNumber, clearSavedSnapshot = true)
    }
  }

  private fun restoreFromSnapshot(snapshot: ActiveLevelSnapshot) {
    val safeLevel = snapshot.levelNumber.coerceAtLeast(1)
    if (_progress.value.currentLevel != safeLevel) {
      _progress.value = _progress.value.copy(currentLevel = safeLevel)
      launchProgressWrite {
        prefsRepo.saveCurrentLevel(safeLevel)
      }
    }
    hardIntroJob?.cancel()
    hasStartedAnyLevel = true
    hasPlayerActedInCurrentLevel = true
    val levelDef = LevelRepository.getLevel(safeLevel)
    val targetShape = trackShapeForLevel(levelDef.levelNumber)
    laneGeometry =
      LaneGeometry(
        widthDp = snapshot.laneWidthDp.coerceAtLeast(100f),
        heightDp = snapshot.laneHeightDp.coerceAtLeast(100f),
        passengerSizeScale = _progress.value.passengerSizeScale,
        trackShape = targetShape,
      )
    conveyorSpeedDpPerSec = levelDef.conveyorSpeedDpPerSec
    perBusBoardingCooldown.clear()
    activeBoardStreams.clear()
    for (st in snapshot.activeBoardStreams) {
      activeBoardStreams.add(
        ActiveBoardStream(
          targetVehicleId = st.targetVehicleId,
          targetSlotIndex = st.targetSlotIndex,
          color = st.color,
          remainingToLaunch = st.remainingToLaunch,
          cooldownSec = 0f,
          centerRingOnly = st.centerRingOnly,
        )
      )
    }
    soundEngine.stopHelicopterSound()
    comboCounter = 0
    comboResetTimer = 0f
    loseGraceTimer = 0f
    statusBannerTimer = 0f
    introRingFillComplete = snapshot.introRingFillComplete
    introElapsedSec = snapshot.introElapsedSec
    introCommonSlideDist = snapshot.introCommonSlideDist
    armFeedLatched = snapshot.armFeedLatched
    armFeedPreferRight = snapshot.armFeedPreferRight
    lotLayoutDirtyForMystery = true
    if (!introRingFillComplete) {
      buildIntroRowSpecs(levelDef.passengerSequence, levelDef.levelNumber)
    }
    val maxVehicleId = snapshot.vehicles.maxOfOrNull { it.id } ?: 0
    val maxPassId = snapshot.passengers.maxOfOrNull { it.id } ?: 0
    val maxTunnelId = snapshot.tunnels.maxOfOrNull { it.id } ?: 0
    nextEntityId = maxOf(snapshot.nextEntityId, maxVehicleId + 1, maxPassId + 1, maxTunnelId + 1)
    nextExitOrder = snapshot.nextExitOrder.coerceAtLeast(1)

    val tutorialId =
      if (levelDef.isTutorial) {
        CollisionEngine.firstUnblockedVehicleId(snapshot.vehicles, levelDef.gridCols, levelDef.gridRows)
      } else {
        null
      }

    val p = _progress.value
    _uiState.update { prev ->
      GameUiState(
        levelNumber = levelDef.levelNumber,
        gridCols = levelDef.gridCols,
        gridRows = levelDef.gridRows,
        isOrthographicLot = levelDef.isOrthographicLot,
        uprightMysteryGlyph = levelDef.uprightMysteryGlyph,
        vehicles = snapshot.vehicles,
        tunnels = snapshot.tunnels,
        slots = snapshot.slots,
        passengers = snapshot.passengers,
        totalPassengersInLevel = snapshot.totalPassengersInLevel,
        boardedPassengersTotal = snapshot.boardedPassengersTotal,
        conveyorOffsetPx = snapshot.conveyorOffsetPx,
        outcome = GameOutcome.PLAYING,
        isTutorial = levelDef.isTutorial,
        tutorialVehicleId = tutorialId,
        tutorialHintText = levelDef.tutorialHintText,
        coins = p.coins,
        boardBoosters = p.boardBoosters,
        refreshBoosters = p.refreshBoosters,
        vipBoosters = p.vipBoosters,
        soundEnabled = p.soundEnabled,
        vibrationEnabled = p.vibrationEnabled,
        cloudSaveEnabled = p.cloudSaveEnabled,
        languageLabel = p.languageLabel,
        passengerSizeScale = p.passengerSizeScale,
        passengerHeadScale = p.passengerHeadScale,
        passengerWidthScale = p.passengerWidthScale,
        passengerHeightScale = p.passengerHeightScale,
        usedRevive = snapshot.usedRevive,
        bumpsCount = snapshot.bumpsCount,
        showLaneDebug = prev.showLaneDebug,
        showBoardBoosterHand = snapshot.showBoardBoosterHand,
        showRefreshBoosterHand = snapshot.showRefreshBoosterHand,
        showVipBoosterHand = snapshot.showVipBoosterHand,
        isVipSelectionActive = false,
        vipHelicopter = null,
      )
    }
  }

  fun jumpToLevel(level: Int, playClickSound: Boolean = true) {
    val targetLevel = level.coerceAtLeast(1)
    if (playClickSound) {
      soundEngine.playClick()
    }
    _progress.value = _progress.value.copy(currentLevel = targetLevel)
    launchProgressWrite {
      prefsRepo.saveCurrentLevelAndSnapshot(targetLevel, null)
    }
    startLevel(targetLevel, clearSavedSnapshot = true)
    _uiState.update { state ->
      state.copy(
        boardBoosters = if (targetLevel >= 2) state.boardBoosters.coerceAtLeast(1) else state.boardBoosters,
        refreshBoosters = if (targetLevel >= 3) state.refreshBoosters.coerceAtLeast(1) else state.refreshBoosters,
        vipBoosters = if (targetLevel >= 5) state.vipBoosters.coerceAtLeast(1) else state.vipBoosters,
      )
    }
  }

  fun openLevelDirectly(level: Int) {
    val targetLevel = level.coerceAtLeast(1)
    viewModelScope.launch {
      val saved = prefsRepo.progressFlow.first()
      if (saved.currentLevel < targetLevel) {
        prefsRepo.saveCurrentLevel(targetLevel)
      }
      if (targetLevel >= 2 && saved.boardBoosters <= 0) {
        prefsRepo.setBoosterCount(board = 1)
      }
      if (targetLevel >= 3 && saved.refreshBoosters <= 0) {
        prefsRepo.setBoosterCount(refresh = 1)
      }
      if (targetLevel >= 5 && saved.vipBoosters <= 0) {
        prefsRepo.setBoosterCount(vip = 1)
        _uiState.update { it.copy(vipBoosters = it.vipBoosters.coerceAtLeast(1)) }
      }
    }
    startLevel(targetLevel, clearSavedSnapshot = true)
  }

  fun restartLevel() {
    soundEngine.playClick()
    startLevel(_uiState.value.levelNumber, clearSavedSnapshot = true)
  }

  fun resetProgressToLevel1() {
    soundEngine.playClick()
    hasPlayerActedInCurrentLevel = false
    cachedSnapshotJson = null
    _progress.value = _progress.value.copy(currentLevel = 1)
    launchProgressWrite {
      prefsRepo.saveCurrentLevel(1)
      prefsRepo.clearActiveLevelSnapshot()
    }
  }

  fun nextLevel() {
    val state = _uiState.value
    soundEngine.playClick()
    if (state.levelNumber == 1 && state.outcome == GameOutcome.WON && !state.showBoardUnlockedPopup) {
      soundEngine.playUnlock()
      _uiState.update { it.copy(showBoardUnlockedPopup = true) }
    } else if (state.levelNumber == 2 && state.outcome == GameOutcome.WON && !state.showRefreshUnlockedPopup) {
      soundEngine.playUnlock()
      _uiState.update { it.copy(showRefreshUnlockedPopup = true) }
    } else if (state.levelNumber == 3 && state.outcome == GameOutcome.WON && !state.showMysteryTruckUnlockedPopup) {
      soundEngine.playUnlock()
      _uiState.update { it.copy(showMysteryTruckUnlockedPopup = true) }
    } else if (state.levelNumber == 4 && state.outcome == GameOutcome.WON && !state.showRemoveUnlockedPopup) {
      soundEngine.playUnlock()
      _uiState.update { it.copy(showRemoveUnlockedPopup = true) }
    } else if (state.levelNumber == 8 && state.outcome == GameOutcome.WON && !state.showTunnelUnlockedPopup) {
      soundEngine.playUnlock()
      _uiState.update { it.copy(showTunnelUnlockedPopup = true) }
    } else if (state.levelNumber == 10 && state.outcome == GameOutcome.WON && !state.showNewSceneUnlockedPopup) {
      soundEngine.playUnlock()
      _uiState.update { it.copy(showNewSceneUnlockedPopup = true) }
    } else {
      startLevel(state.levelNumber + 1)
    }
  }

  fun claimWinBonusAndNext(bonusCoins: Int = 400) {
    soundEngine.playClick()
    soundEngine.playUnlock()
    val state = _uiState.value
    viewModelScope.launch { prefsRepo.adjustCoins(bonusCoins) }
    if (state.levelNumber == 1 && state.outcome == GameOutcome.WON && !state.showBoardUnlockedPopup) {
      _uiState.update { it.copy(showBoardUnlockedPopup = true) }
    } else if (state.levelNumber == 2 && state.outcome == GameOutcome.WON && !state.showRefreshUnlockedPopup) {
      _uiState.update { it.copy(showRefreshUnlockedPopup = true) }
    } else if (state.levelNumber == 3 && state.outcome == GameOutcome.WON && !state.showMysteryTruckUnlockedPopup) {
      _uiState.update { it.copy(showMysteryTruckUnlockedPopup = true) }
    } else if (state.levelNumber == 4 && state.outcome == GameOutcome.WON && !state.showRemoveUnlockedPopup) {
      _uiState.update { it.copy(showRemoveUnlockedPopup = true) }
    } else if (state.levelNumber == 8 && state.outcome == GameOutcome.WON && !state.showTunnelUnlockedPopup) {
      _uiState.update { it.copy(showTunnelUnlockedPopup = true) }
    } else if (state.levelNumber == 10 && state.outcome == GameOutcome.WON && !state.showNewSceneUnlockedPopup) {
      _uiState.update { it.copy(showNewSceneUnlockedPopup = true) }
    } else {
      startLevel(state.levelNumber + 1)
    }
  }

  fun confirmTunnelUnlockedAndStartNextLevel() {
    soundEngine.playClick()
    soundEngine.playLockOpen()
    val nextLvl = (_uiState.value.levelNumber + 1).coerceAtLeast(9)
    startLevel(nextLvl)
  }

  fun confirmNewSceneUnlockedAndStartNextLevel() {
    soundEngine.playClick()
    soundEngine.playLockOpen()
    val nextLvl = (_uiState.value.levelNumber + 1).coerceAtLeast(11)
    startLevel(nextLvl)
  }

  fun confirmRemoveUnlockedAndStartNextLevel() {
    soundEngine.playClick()
    soundEngine.playLockOpen()
    val currentVip = _progress.value.vipBoosters
    val grantedVip = currentVip.coerceAtLeast(1)
    if (currentVip <= 0) {
      _progress.value = _progress.value.copy(vipBoosters = grantedVip)
      viewModelScope.launch { prefsRepo.setBoosterCount(vip = grantedVip) }
    }
    val nextLvl = (_uiState.value.levelNumber + 1).coerceAtLeast(5)
    startLevel(nextLvl)
    _uiState.update { state ->
      state.copy(
        vipBoosters = state.vipBoosters.coerceAtLeast(grantedVip),
        showVipBoosterHand = true,
      )
    }
  }

  fun confirmMysteryTruckUnlockedAndStartNextLevel() {
    soundEngine.playClick()
    soundEngine.playLockOpen()
    val nextLvl = (_uiState.value.levelNumber + 1).coerceAtLeast(4)
    startLevel(nextLvl)
  }

  fun confirmRefreshUnlockedAndStartNextLevel() {
    soundEngine.playClick()
    soundEngine.playLockOpen()
    val currentRefresh = _progress.value.refreshBoosters
    if (currentRefresh <= 0) {
      viewModelScope.launch { prefsRepo.setBoosterCount(refresh = 1) }
    }
    val nextLvl = (_uiState.value.levelNumber + 1).coerceAtLeast(3)
    startLevel(nextLvl)
    _uiState.update { state ->
      state.copy(
        refreshBoosters = state.refreshBoosters.coerceAtLeast(1),
        showRefreshBoosterHand = true,
      )
    }
  }

  fun confirmBoardUnlockedAndStartNextLevel() {
    soundEngine.playClick()
    soundEngine.playLockOpen()
    val currentBoard = _progress.value.boardBoosters
    if (currentBoard <= 0) {
      viewModelScope.launch { prefsRepo.setBoosterCount(board = 1) }
    }
    val nextLvl = (_uiState.value.levelNumber + 1).coerceAtLeast(2)
    startLevel(nextLvl)

    // Pre-park one 24-capacity bus matching a round-track passenger color in the first parking slot
    _uiState.update { state ->
      val freeSlotIdx = state.slots.indexOfFirst { it.unlocked && it.occupantVehicleId == null }
      val lotVehicles = state.vehicles.filter { it.stage == VehicleStage.IN_LOT }
      val ringCounts =
        state.passengers
          .asSequence()
          .filter { it.segment == ConveyorSegment.RING }
          .groupingBy { it.color }
          .eachCount()
      val ringColors = ringCounts.keys
      val trackColors = state.passengers.asSequence().map { it.color }.toSet()

      val chosenBus =
        if (freeSlotIdx >= 0) {
          lotVehicles.firstOrNull { v ->
            v.capacity == 24 &&
              (ringCounts[v.color] ?: 0) >= 24 &&
              CollisionEngine.checkPath(v, lotVehicles, state.gridCols, state.gridRows, state.tunnels).isClear
          }
            ?: lotVehicles.firstOrNull { v ->
              v.capacity == 24 && (ringCounts[v.color] ?: 0) >= 24
            }
            ?: lotVehicles.firstOrNull { v ->
              v.capacity == 24 &&
                v.color in ringColors &&
                CollisionEngine.checkPath(v, lotVehicles, state.gridCols, state.gridRows, state.tunnels).isClear
            }
            ?: lotVehicles.firstOrNull { v ->
              v.capacity == 24 && v.color in ringColors
            }
            ?: lotVehicles.firstOrNull { v ->
              v.color in ringColors && CollisionEngine.checkPath(v, lotVehicles, state.gridCols, state.gridRows, state.tunnels).isClear
            }
            ?: lotVehicles.firstOrNull { v ->
              v.color in trackColors && CollisionEngine.checkPath(v, lotVehicles, state.gridCols, state.gridRows, state.tunnels).isClear
            }
            ?: lotVehicles.firstOrNull { it.color in ringColors }
        } else {
          null
        }

      if (freeSlotIdx >= 0 && chosenBus != null) {
        val updatedSlots =
          state.slots.mapIndexed { idx, s ->
            if (idx == freeSlotIdx) s.copy(occupantVehicleId = chosenBus.id) else s
          }
        val updatedVehicles =
          state.vehicles.map { v ->
            if (v.id == chosenBus.id) {
              v.copy(
                stage = VehicleStage.PARKED,
                slotIndex = freeSlotIdx,
                animProgress = 1f,
                roofOpenProgress = 1f,
                boardedCount = 0,
                reservedCount = 0,
              )
            } else {
              v
            }
          }
        state.copy(
          vehicles = updatedVehicles,
          slots = updatedSlots,
          boardBoosters = state.boardBoosters.coerceAtLeast(1),
          showBoardBoosterHand = true,
        )
      } else {
        state.copy(
          boardBoosters = state.boardBoosters.coerceAtLeast(1),
          showBoardBoosterHand = true,
        )
      }
    }
  }

  fun toggleHelp(show: Boolean) {
    soundEngine.playClick()
    _uiState.update { it.copy(showHelpDialog = show) }
  }

  fun toggleMainShop(show: Boolean) {
    soundEngine.playClick()
    _uiState.update { it.copy(showMainShopDialog = show, shopNotice = null) }
  }

  fun dismissBoosterShop() {
    soundEngine.playClick()
    _uiState.update { it.copy(activeBoosterShop = null, shopNotice = null) }
  }

  fun dismissSlotUnlock() {
    soundEngine.playClick()
    _uiState.update { it.copy(activeSlotUnlockIndex = null, shopNotice = null) }
  }

  fun toggleSound(enabled: Boolean) {
    if (enabled) {
      soundEngine.soundEnabled = true
      soundEngine.playClick()
    } else {
      soundEngine.playClick()
      soundEngine.stopHelicopterSound()
      soundEngine.soundEnabled = false
    }
    viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
  }

  fun toggleVibration(enabled: Boolean) {
    soundEngine.playClick()
    viewModelScope.launch { prefsRepo.setVibrationEnabled(enabled) }
  }

  fun toggleCloudSave(enabled: Boolean) {
    soundEngine.playClick()
    viewModelScope.launch { prefsRepo.setCloudSaveEnabled(enabled) }
  }

  fun cycleLanguage() {
    soundEngine.playClick()
    val next = if (_progress.value.languageLabel == "English") "اردو" else "English"
    viewModelScope.launch { prefsRepo.setLanguageLabel(next) }
  }

  fun setPassengerSizeScale(scale: Float) {
    val clamped = scale.coerceIn(0.65f, 1.50f)
    laneGeometry = LaneGeometry(laneGeometry.widthDp, laneGeometry.heightDp, clamped, laneGeometry.trackShape)
    _uiState.update { it.copy(passengerSizeScale = clamped) }
    viewModelScope.launch { prefsRepo.setPassengerSizeScale(clamped) }
  }

  fun setPassengerHeadScale(scale: Float) {
    val clamped = scale.coerceIn(0.65f, 1.65f)
    _uiState.update { it.copy(passengerHeadScale = clamped) }
    viewModelScope.launch { prefsRepo.setPassengerHeadScale(clamped) }
  }

  fun setPassengerWidthScale(scale: Float) {
    val clamped = scale.coerceIn(0.65f, 1.65f)
    _uiState.update { it.copy(passengerWidthScale = clamped) }
    viewModelScope.launch { prefsRepo.setPassengerWidthScale(clamped) }
  }

  fun setPassengerHeightScale(scale: Float) {
    val clamped = scale.coerceIn(0.65f, 1.65f)
    _uiState.update { it.copy(passengerHeightScale = clamped) }
    viewModelScope.launch { prefsRepo.setPassengerHeightScale(clamped) }
  }

  fun resetPassengerTuning() {
    laneGeometry = LaneGeometry(laneGeometry.widthDp, laneGeometry.heightDp, 1.0f, laneGeometry.trackShape)
    _uiState.update {
      it.copy(
        passengerSizeScale = 1.0f,
        passengerHeadScale = 1.0f,
        passengerWidthScale = 1.0f,
        passengerHeightScale = 1.0f,
      )
    }
    viewModelScope.launch { prefsRepo.resetPassengerTuning() }
  }

  fun claimStarterPack() {
    soundEngine.playClick()
    soundEngine.playUnlock()
    viewModelScope.launch { prefsRepo.claimStarterPack() }
    _uiState.update { it.copy(shopNotice = "Starter Pack claimed! +1000 coins & x2 boosters") }
  }

  fun unlockNoAds() {
    soundEngine.playClick()
    soundEngine.playUnlock()
    viewModelScope.launch { prefsRepo.unlockNoAds() }
    _uiState.update { it.copy(shopNotice = "No Ads activated!") }
  }

  fun claimNoAdsPack() {
    soundEngine.playClick()
    soundEngine.playUnlock()
    viewModelScope.launch { prefsRepo.claimNoAdsPack() }
    _uiState.update { it.copy(shopNotice = "No Ads Pack claimed! +1000 coins & x1 boosters") }
  }

  fun claimSmallPack() {
    soundEngine.playClick()
    soundEngine.playUnlock()
    viewModelScope.launch { prefsRepo.claimSmallPack() }
    _uiState.update { it.copy(shopNotice = "Small Pack added! +5000 coins & x1 boosters") }
  }

  fun addBonusCoins(amount: Int) {
    soundEngine.playClick()
    soundEngine.playUnlock()
    viewModelScope.launch { prefsRepo.adjustCoins(amount) }
    _uiState.update { it.copy(shopNotice = "+$amount coins added!") }
  }

  private fun slotNormalizedX(
    slotIndex: Int,
    @Suppress("UNUSED_PARAMETER") totalSlots: Int,
    isWinter: Boolean = (_uiState.value.levelNumber >= 11),
  ): Float {
    val centers = if (isWinter) EXIT_SLOT_CENTERS_X_NORM_WINTER else EXIT_SLOT_CENTERS_X_NORM
    return if (slotIndex in centers.indices) centers[slotIndex]
    else (0.1280f + slotIndex * 0.1010f).coerceIn(0.08f, 0.92f)
  }

  private fun isoGridToPlayfieldNorm(
    gx: Float,
    gy: Float,
    gridCols: Int,
    gridRows: Int,
    isOrthographicLot: Boolean = false,
  ): Pair<Float, Float> {
    val isWinter = (_uiState.value.levelNumber >= 11)
    val isExpandedWinter = (_uiState.value.levelNumber >= 17)
    val w = laneGeometry.widthDp.coerceAtLeast(320f)
    val h = laneGeometry.heightDp.coerceAtLeast(600f)
    val lotTop = h * (if (isWinter) 0.448f else 0.452f)
    val lotH = h * (if (isWinter) 0.465f else 0.455f)
    val du = gx - gridCols * 0.5f
    val dv = gy - gridRows * 0.5f
    if (isOrthographicLot) {
      val spanX = gridCols.toFloat().coerceAtLeast(4f)
      val spanY = gridRows.toFloat().coerceAtLeast(4f)
      val fillW =
        when {
          gridCols == 14 && gridRows == 16 -> 0.91f
          gridCols == 14 && gridRows == 11 && isExpandedWinter -> 0.87f
          gridCols == 14 && gridRows == 11 && isWinter -> 0.77f
          gridCols == 13 && gridRows == 14 -> 0.91f
          gridCols == 12 && gridRows == 14 -> 0.91f
          gridCols == 12 && gridRows == 13 && isWinter -> 0.855f
          gridCols == 12 && gridRows == 13 -> 0.86f
          else -> 0.80f
        }
      val fillH =
        when {
          gridCols == 14 && gridRows == 16 -> 0.965f
          gridCols == 14 && gridRows == 11 && isExpandedWinter -> 0.85f
          gridCols == 14 && gridRows == 11 && isWinter -> 0.72f
          gridCols == 13 && gridRows == 14 -> 0.975f
          gridCols == 12 && gridRows == 14 -> 0.975f
          gridCols == 12 && gridRows == 13 && isWinter -> 0.910f
          gridCols == 12 && gridRows == 13 -> 0.88f
          else -> 0.84f
        }
      val cellByW = (w * fillW) / spanX
      val cellByH = (lotH * fillH) / spanY
      val cellDp = min(cellByW, cellByH).coerceIn(14f, 44f)
      val centerX =
        w *
          when {
            gridCols == 14 && gridRows == 16 -> 0.493f
            gridCols == 14 && gridRows == 11 && isWinter -> 0.498f
            gridCols == 12 && gridRows == 13 && isWinter -> 0.500f
            else -> 0.495f
          }
      val centerY =
        lotTop +
          lotH *
          when {
            gridCols == 14 && gridRows == 16 -> 0.484f
            gridCols == 14 && gridRows == 11 && isExpandedWinter -> 0.460f
            gridCols == 14 && gridRows == 11 && isWinter -> 0.428f
            gridCols == 13 && gridRows == 14 -> 0.478f
            gridCols == 12 && gridRows == 14 -> 0.495f
            gridCols == 12 && gridRows == 13 && isWinter -> 0.480f
            else -> 0.515f
          }
      val sx = centerX + du * cellDp
      val sy = centerY + dv * cellDp
      return (sx / w).coerceIn(0.04f, 0.96f) to (sy / h).coerceIn(0.42f, 0.94f)
    }
    val spanX = (gridCols * IsoProjection.UX + gridRows * IsoProjection.VX).coerceAtLeast(3.5f)
    val spanY = (gridCols * abs(IsoProjection.UY) + gridRows * IsoProjection.VY).coerceAtLeast(3.5f)
    val cellByW = (w * 0.88f) / spanX
    val cellByH = (lotH * 0.90f) / spanY
    val cellDp = min(cellByW, cellByH).coerceIn(18f, 44f)
    val centerX = w * 0.49f
    val centerY = lotTop + lotH * 0.49f
    val sx = centerX + (du * IsoProjection.UX + dv * IsoProjection.VX) * cellDp
    val sy = centerY + (du * IsoProjection.UY + dv * IsoProjection.VY) * cellDp
    return (sx / w).coerceIn(0.04f, 0.96f) to (sy / h).coerceIn(0.42f, 0.94f)
  }

  private fun spawnBusClickMaxEffect(
    particles: MutableList<Particle>,
    floats: MutableList<FloatingText>,
    nx: Float,
    ny: Float,
  ) {
    floats.add(
      FloatingText(
        id = nextEntityId++,
        x = nx,
        y = (ny - 0.020f).coerceAtLeast(0.36f),
        text = "Max",
        color = Color.White,
        life = 0.85f,
        maxLife = 0.85f,
      )
    )
    // Light, airy smoke puffs at the bus position
    repeat(4) { i ->
      val angle = (i.toFloat() / 4f) * (2f * PI.toFloat()) + 0.35f + Random.nextFloat() * 0.45f
      val speed = 0.024f + Random.nextFloat() * 0.028f
      val puffLife = 0.40f + Random.nextFloat() * 0.10f
      particles.add(
        Particle(
          id = nextEntityId++,
          x = nx + (Random.nextFloat() - 0.5f) * 0.018f,
          y = ny + (Random.nextFloat() - 0.5f) * 0.012f,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed * 0.6f - 0.042f,
          color = if (i % 2 == 0) Color(0xFFF4F7FB) else Color(0xFFDDE6F2),
          sizeDp = 14f + Random.nextFloat() * 5f,
          life = puffLife,
          maxLife = puffLife,
          isSmokePuff = true,
        )
      )
    }
    // Fine light dust specks drifting outward
    repeat(4) { i ->
      val angle = (i.toFloat() / 4f) * (2f * PI.toFloat()) + Random.nextFloat() * 0.6f
      val speed = 0.042f + Random.nextFloat() * 0.032f
      val dustLife = 0.32f + Random.nextFloat() * 0.10f
      particles.add(
        Particle(
          id = nextEntityId++,
          x = nx + (Random.nextFloat() - 0.5f) * 0.016f,
          y = ny + (Random.nextFloat() - 0.5f) * 0.012f,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed * 0.7f - 0.030f,
          color = Color(0xFFEAF0F7),
          sizeDp = 6.5f + Random.nextFloat() * 2.5f,
          life = dustLife,
          maxLife = dustLife,
          isSmokePuff = true,
        )
      )
    }
  }

  private fun spawnBlockedBumpEffects(
    list: MutableList<Particle>,
    impactNx: Float,
    impactNy: Float,
    hitBusNx: Float,
    hitBusNy: Float,
    delaySec: Float,
  ) {
    // 1. Bright white flash with spiky starburst (thin white rays shooting outward), 0.15s
    list.add(
      Particle(
        id = nextEntityId++,
        x = impactNx,
        y = impactNy,
        vx = 0f,
        vy = 0f,
        color = Color.White,
        sizeDp = 22f,
        life = 0.15f,
        maxLife = 0.15f,
        delaySec = delaySec,
        isStarburstFlash = true,
        rotationDeg = Random.nextFloat() * 30f,
      )
    )
    // 2a. Soft translucent white expanding smoke ring, 0.30s
    list.add(
      Particle(
        id = nextEntityId++,
        x = impactNx,
        y = impactNy,
        vx = 0f,
        vy = 0f,
        color = Color.White,
        sizeDp = 28f,
        life = 0.30f,
        maxLife = 0.30f,
        delaySec = delaySec,
        isExpandingRing = true,
      )
    )
    // 2b. A few tiny white dust puffs
    repeat(4) { i ->
      val angle = (i.toFloat() / 4f) * (2f * PI.toFloat()) + 0.4f + Random.nextFloat() * 0.4f
      val speed = 0.032f + Random.nextFloat() * 0.030f
      val puffLife = 0.28f + Random.nextFloat() * 0.05f
      list.add(
        Particle(
          id = nextEntityId++,
          x = impactNx + (Random.nextFloat() - 0.5f) * 0.014f,
          y = impactNy + (Random.nextFloat() - 0.5f) * 0.010f,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed * 0.7f - 0.025f,
          color = Color.White,
          sizeDp = 7.5f + Random.nextFloat() * 2.5f,
          life = puffLife,
          maxLife = puffLife,
          delaySec = delaySec,
          isSmokePuff = true,
        )
      )
    }
    // 3. 3 small yellow five-point stars popping out near the hit bus, staying ~0.4s then fading
    val starBaseX = impactNx + (hitBusNx - impactNx) * 0.42f
    val starBaseY = impactNy + (hitBusNy - impactNy) * 0.42f
    val starCount = 3
    repeat(starCount) { i ->
      val angle = -PI.toFloat() * 0.85f + i * (PI.toFloat() * 0.35f) + (Random.nextFloat() - 0.5f) * 0.2f
      val speed = 0.08f + Random.nextFloat() * 0.04f
      list.add(
        Particle(
          id = nextEntityId++,
          x = starBaseX + (Random.nextFloat() - 0.5f) * 0.016f,
          y = starBaseY - 0.008f,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed - 0.03f,
          color = Color(0xFFFFE14D),
          sizeDp = 5.0f + Random.nextFloat() * 1.2f,
          life = 0.40f,
          maxLife = 0.40f,
          delaySec = delaySec,
          isYellowStar = true,
          rotationDeg = Random.nextFloat() * 45f,
        )
      )
    }
  }

  private fun spawnSmokeCloud(
    list: MutableList<Particle>,
    nx: Float,
    ny: Float,
    count: Int,
  ) {
    repeat(count) { i ->
      list.add(
        Particle(
          id = nextEntityId++,
          x = nx - Random.nextFloat() * 0.04f,
          y = ny + (Random.nextFloat() - 0.5f) * 0.025f,
          vx = -0.14f - Random.nextFloat() * 0.16f,
          vy = -0.06f - Random.nextFloat() * 0.08f,
          color = if (i % 2 == 0) Color(0xFFF3F6FA) else Color(0xFFD6E0EC),
          sizeDp = 12f + Random.nextFloat() * 8f,
          life = 0.65f,
          maxLife = 0.65f,
          isConfetti = false,
        )
      )
    }
  }

  private fun spawnVehicleColorSparkles(
    list: MutableList<Particle>,
    nx: Float,
    ny: Float,
    totalShuffledCount: Int,
    rng: Random,
  ) {
    val sparkleCount = if (totalShuffledCount <= 16) 2 else 1
    repeat(sparkleCount) { i ->
      val angle = rng.nextFloat() * 2f * PI.toFloat()
      val speed = 0.014f + rng.nextFloat() * 0.022f
      val life = 0.44f + rng.nextFloat() * 0.14f
      val isWarmGold = (i % 2 == 1)
      list.add(
        Particle(
          id = nextEntityId++,
          x = nx + (rng.nextFloat() - 0.5f) * 0.032f,
          y = ny + (rng.nextFloat() - 0.5f) * 0.020f - 0.004f,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed * 0.55f - 0.020f,
          color = if (isWarmGold) Color(0xFFFFF3B0) else Color.White,
          sizeDp = 5.8f + rng.nextFloat() * 2.6f,
          life = life,
          maxLife = life,
          delaySec = rng.nextFloat() * 0.10f,
          isTwinkleSparkle = true,
          rotationDeg = rng.nextFloat() * 45f,
        )
      )
    }
  }

  private fun spawnConfettiBurst(
    list: MutableList<Particle>,
    nx: Float,
    ny: Float,
    count: Int,
  ) {
    val colors = listOf(GoldCoin, PlayGreen, Color(0xFFFF4655), Color(0xFF16C8E8), Color(0xFF8E44EC))
    repeat(count) { i ->
      val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + Random.nextFloat() * 0.4f
      val speed = 0.18f + Random.nextFloat() * 0.28f
      list.add(
        Particle(
          id = nextEntityId++,
          x = nx,
          y = ny,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed - 0.18f,
          color = colors[i % colors.size],
          sizeDp = 6f + Random.nextFloat() * 4f,
          life = 0.85f,
          maxLife = 0.85f,
          isConfetti = true,
        )
      )
    }
  }

  private fun advanceBumpAnimation(v: VehicleEntity, dt: Float): VehicleEntity {
    val duration = v.bumpDurationSec.coerceAtLeast(0.05f)
    val nextPhase = (v.shakePhase - dt / duration).coerceAtLeast(0f)
    if (nextPhase <= 0f) {
      return v.copy(
        shakePhase = 0f,
        bumpOffset = 0f,
        bumpMaxDist = 0f,
        bumpDirX = 0f,
        bumpDirY = 0f,
        hitWobbleTiltDeg = 0f,
        hitDelayRemaining = 0f,
        isHitWobble = false,
        squashFactor = 1f,
      )
    }
    if (v.isHitWobble) {
      val wobbleP = (1f - nextPhase).coerceIn(0f, 1f)
      val shift = sin(wobbleP * PI).toFloat() * v.bumpMaxDist
      val tilt = sin(wobbleP * PI * 2.0).toFloat() * (1f - wobbleP) * 4.5f
      return v.copy(
        shakePhase = nextPhase,
        bumpOffset = shift,
        hitWobbleTiltDeg = tilt,
        squashFactor = 1f,
      )
    }
    val progress = (1f - nextPhase).coerceIn(0f, 1f)
    val forwardFrac = 0.48f
    val lunge =
      if (progress < forwardFrac) {
        val f = (progress / forwardFrac).coerceIn(0f, 1f)
        f * f * (3f - 2f * f)
      } else {
        val r = ((progress - forwardFrac) / (1f - forwardFrac)).coerceIn(0f, 1f)
        1f - r * r * (3f - 2f * r)
      }
    val targetDist = if (v.bumpMaxDist > 0f) v.bumpMaxDist else v.bumpOffset
    return v.copy(
      shakePhase = nextPhase,
      bumpOffset = targetDist * lunge,
      hitWobbleTiltDeg = 0f,
      squashFactor = 1f,
    )
  }

  override fun onCleared() {
    val finalJson = buildCurrentSnapshotJson()
    if (finalJson != null && finalJson != cachedSnapshotJson) {
      cachedSnapshotJson = finalJson
      CoroutineScope(Dispatchers.IO).launch {
        prefsRepo.saveActiveLevelSnapshot(finalJson)
      }
    }
    super.onCleared()
    soundEngine.release()
  }
}

internal const val COLOR_SHUFFLE_FLASH_DURATION = 0.52f

internal fun computeColorShuffleMapping(
  vehicles: List<VehicleEntity>,
  rng: Random = Random.Default,
): Map<Int, VehicleColor> {
  val eligible =
    vehicles.filter {
      (it.stage == VehicleStage.IN_LOT || it.stage == VehicleStage.INTRO_SLIDING) && !it.isMystery
    }
  if (eligible.size < 2) return emptyMap()

  val result = HashMap<Int, VehicleColor>(eligible.size)
  val byCapacity = eligible.groupBy { it.capacity }
  for ((_, group) in byCapacity) {
    if (group.size < 2) continue
    val originalColors = group.map { it.color }
    if (originalColors.distinct().size < 2) continue

    var bestPerm = originalColors
    var bestChanged = -1
    repeat(40) {
      val candidate = originalColors.shuffled(rng)
      val changed = candidate.indices.count { candidate[it] != originalColors[it] }
      if (changed > bestChanged) {
        bestChanged = changed
        bestPerm = candidate
      }
    }
    if (bestChanged <= 0) {
      val mutable = originalColors.toMutableList()
      val diffIdx = mutable.indexOfFirst { it != mutable[0] }
      if (diffIdx > 0) {
        val tmp = mutable[0]
        mutable[0] = mutable[diffIdx]
        mutable[diffIdx] = tmp
        bestPerm = mutable
      }
    }

    group.forEachIndexed { idx, vehicle ->
      val assigned = bestPerm[idx]
      if (assigned != vehicle.color) {
        result[vehicle.id] = assigned
      }
    }
  }
  return result
}
