package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.PI

enum class VehicleColor(
  val assetKey: String,
  val label: String,
  val fill: Color,
  val highlight: Color,
  val shade: Color,
  val passengerFill: Color,
  val roofLight: Color,
  val roofMain: Color,
  val roofDark: Color,
) {
  RED(
    assetKey = "red",
    label = "Red",
    fill = Color(0xFFF43A5C),
    highlight = Color(0xFFFF5C7A),
    shade = Color(0xFFA81632),
    passengerFill = Color(0xFFF23D5E),
    roofLight = Color(0xFFFF5C7A),
    roofMain = Color(0xFFF43A5C),
    roofDark = Color(0xFFA81632),
  ),
  PINK(
    assetKey = "pink",
    label = "Pink",
    fill = Color(0xFFF84894),
    highlight = Color(0xFFFF72B2),
    shade = Color(0xFFAC1A5C),
    passengerFill = Color(0xFFF752A6),
    roofLight = Color(0xFFFF72B2),
    roofMain = Color(0xFFF84894),
    roofDark = Color(0xFFAC1A5C),
  ),
  BLUE(
    assetKey = "blue",
    label = "Blue",
    fill = Color(0xFF2A8EFC),
    highlight = Color(0xFF44A6FF),
    shade = Color(0xFF1256B2),
    passengerFill = Color(0xFF268AFA),
    roofLight = Color(0xFF44A6FF),
    roofMain = Color(0xFF2A8EFC),
    roofDark = Color(0xFF1256B2),
  ),
  GREEN(
    assetKey = "green",
    label = "Green",
    fill = Color(0xFF80DE20),
    highlight = Color(0xFF98EF36),
    shade = Color(0xFF42960C),
    passengerFill = Color(0xFF7ADC1A),
    roofLight = Color(0xFF98EF36),
    roofMain = Color(0xFF80DE20),
    roofDark = Color(0xFF42960C),
  ),
  YELLOW(
    assetKey = "yellow",
    label = "Yellow",
    fill = Color(0xFFFCE012),
    highlight = Color(0xFFFFF548),
    shade = Color(0xFFC09204),
    passengerFill = Color(0xFFFFDB1A),
    roofLight = Color(0xFFFFF548),
    roofMain = Color(0xFFFCE012),
    roofDark = Color(0xFFC09204),
  ),
  PURPLE(
    assetKey = "purple",
    label = "Purple",
    fill = Color(0xFF8E44EA),
    highlight = Color(0xFFA462F6),
    shade = Color(0xFF541AA0),
    passengerFill = Color(0xFF9145ED),
    roofLight = Color(0xFFA462F6),
    roofMain = Color(0xFF8E44EA),
    roofDark = Color(0xFF541AA0),
  ),
  WHITE(
    assetKey = "white",
    label = "White",
    fill = Color(0xFFF2F5FA),
    highlight = Color(0xFFFFFFFF),
    shade = Color(0xFFA8B4C8),
    passengerFill = Color(0xFFF4F7FC),
    roofLight = Color(0xFFFFFFFF),
    roofMain = Color(0xFFF2F5FA),
    roofDark = Color(0xFFA8B4C8),
  ),
  CYAN(
    assetKey = "cyan",
    label = "Cyan",
    fill = Color(0xFF24DEE8),
    highlight = Color(0xFF4AF6F8),
    shade = Color(0xFF0A94A2),
    passengerFill = Color(0xFF1FD9F5),
    roofLight = Color(0xFF4AF6F8),
    roofMain = Color(0xFF24DEE8),
    roofDark = Color(0xFF0A94A2),
  ),
  ORANGE(
    assetKey = "orange",
    label = "Orange",
    fill = Color(0xFFFC860E),
    highlight = Color(0xFFFFA236),
    shade = Color(0xFFB24C04),
    passengerFill = Color(0xFFFD8014),
    roofLight = Color(0xFFFFA236),
    roofMain = Color(0xFFFC860E),
    roofDark = Color(0xFFB24C04),
  ),
  BROWN(
    assetKey = "brown",
    label = "Brown",
    fill = Color(0xFF90503A),
    highlight = Color(0xFFA8664E),
    shade = Color(0xFF582A1C),
    passengerFill = Color(0xFF94543D),
    roofLight = Color(0xFFA8664E),
    roofMain = Color(0xFF90503A),
    roofDark = Color(0xFF582A1C),
  );

  companion object {
    // All 9 bus colors matching the user-supplied 3D bus sprites
    val busColors: List<VehicleColor> =
      listOf(RED, BLUE, YELLOW, GREEN, PURPLE, ORANGE, PINK, BROWN, WHITE)
  }
}

enum class Direction(val dx: Float, val dy: Float, val angleDeg: Float) {
  RIGHT(1f, 0f, 0f),
  DOWN_RIGHT(0.70710677f, 0.70710677f, 45f),
  DOWN(0f, 1f, 90f),
  DOWN_LEFT(-0.70710677f, 0.70710677f, 135f),
  LEFT(-1f, 0f, 180f),
  UP_LEFT(-0.70710677f, -0.70710677f, 225f),
  UP(0f, -1f, 270f),
  UP_RIGHT(0.70710677f, -0.70710677f, 315f);

  val angleRad: Float
    get() = (angleDeg * PI / 180.0).toFloat()

  val isDiagonal: Boolean
    get() = this == UP_LEFT || this == UP_RIGHT || this == DOWN_LEFT || this == DOWN_RIGHT

  fun opposite(): Direction =
    when (this) {
      RIGHT -> LEFT
      DOWN_RIGHT -> UP_LEFT
      DOWN -> UP
      DOWN_LEFT -> UP_RIGHT
      LEFT -> RIGHT
      UP_LEFT -> DOWN_RIGHT
      UP -> DOWN
      UP_RIGHT -> DOWN_LEFT
    }
}

enum class TunnelSide {
  LEFT,
  RIGHT,
}

enum class VehicleStage {
  INTRO_SLIDING,
  IN_LOT,
  SHUFFLING,
  SPAWNING_FROM_TUNNEL,
  VIP_AIRLIFT,
  EXITING_LOT,
  DRIVING_TO_SLOT,
  PARKED,
  DEPARTING_FULL,
}

enum class VipHeliPhase {
  APPROACHING_BUS,
  HOVER_GRABBING,
  CARRYING_TO_VIP,
  FLYING_AWAY,
}

data class VipHelicopterState(
  val targetVehicleId: Int,
  val phase: VipHeliPhase,
  val phaseProgress: Float = 0f,
  val rotorTimerSec: Float = 0f,
  val busStartX: Float,
  val busStartY: Float,
  val targetSlotIndex: Int = 0,
)

data class VehicleSpec(
  val x: Float,
  val y: Float,
  val color: VehicleColor,
  val direction: Direction,
  val capacity: Int,
  val customAngleDeg: Float? = null,
  val isMystery: Boolean = false,
  val isRotate: Boolean = false,
  val lengthOverrideCells: Float? = null,
  val widthOverrideCells: Float? = null,
)

data class TunnelVehicleSpec(
  val color: VehicleColor,
  val direction: Direction,
  val capacity: Int,
  val lengthOverrideCells: Float? = null,
  val widthOverrideCells: Float? = null,
)

data class TunnelSpec(
  val side: TunnelSide,
  val row: Int,
  val queue: List<TunnelVehicleSpec>,
  val portalX: Float? = null,
  val portalY: Float? = null,
  val spawnX: Float? = null,
  val spawnY: Float? = null,
  val spawnDirection: Direction = Direction.DOWN,
)

data class LevelDefinition(
  val levelNumber: Int,
  val gridCols: Int,
  val gridRows: Int,
  val vehicles: List<VehicleSpec>,
  val tunnels: List<TunnelSpec> = emptyList(),
  val passengerSequence: List<VehicleColor>,
  val conveyorSpeedDpPerSec: Float = 40f,
  val freeSlots: Int = 4,
  val isTutorial: Boolean = false,
  val tutorialHintText: String? = null,
  val isOrthographicLot: Boolean = false,
  val uprightMysteryGlyph: Boolean = true,
)

fun vehicleLengthForCapacity(capacity: Int): Float =
  when {
    capacity <= 16 -> 1.24f
    capacity <= 24 -> 1.50f
    else -> 1.72f
  }

const val DEPART_CLOSE_FRACTION = 0.26f / 0.96f

data class VehicleEntity(
  val id: Int,
  val color: VehicleColor,
  val direction: Direction,
  val capacity: Int,
  val x: Float,
  val y: Float,
  val stage: VehicleStage = VehicleStage.IN_LOT,
  val slotIndex: Int = -1,
  val boardedCount: Int = 0,
  val reservedCount: Int = 0,
  val bumpOffset: Float = 0f,
  val bumpMaxDist: Float = 0f,
  val shakePhase: Float = 0f,
  val bumpDurationSec: Float = 0.56f,
  val bumpDirX: Float = 0f,
  val bumpDirY: Float = 0f,
  val hitWobbleTiltDeg: Float = 0f,
  val hitDelayRemaining: Float = 0f,
  val isHitWobble: Boolean = false,
  val flashRedTimer: Float = 0f,
  val colorShuffleFlashTimer: Float = 0f,
  val colorShufflePrevColor: VehicleColor? = null,
  val animProgress: Float = 0f,
  val introDelayRemaining: Float = 0f,
  val startX: Float = x,
  val startY: Float = y,
  val targetX: Float = x,
  val targetY: Float = y,
  val bounceTimer: Float = 0f,
  val squashFactor: Float = 1f,
  val roofOpenProgress: Float = 0f,
  val shuffleStartAngleDeg: Float = direction.angleDeg,
  val shuffleMidX: Float = x,
  val shuffleMidY: Float = y,
  val shuffleMidAngleDeg: Float = direction.angleDeg,
  val shuffleLiftOffset: Float = 0f,
  val shuffleRenderAngleDeg: Float? = null,
  val exitOrder: Int = 0,
  val customAngleDeg: Float? = null,
  val isMystery: Boolean = false,
  val isRotate: Boolean = false,
  val rotateAnimFromAngleDeg: Float? = null,
  val rotateAnimElapsed: Float = 0f,
  val rotateAnimDuration: Float = 0f,
  val lengthOverrideCells: Float? = null,
  val widthOverrideCells: Float? = null,
  val sourceTunnelId: Int? = null,
) {
  val lengthInCells: Float
    get() = lengthOverrideCells ?: vehicleLengthForCapacity(capacity)

  val widthInCells: Float
    get() = widthOverrideCells ?: 0.84f

  val effectiveAngleDeg: Float
    get() = customAngleDeg ?: direction.angleDeg

  val currentVisualAngleDeg: Float
    get() {
      val from = rotateAnimFromAngleDeg
      val dur = rotateAnimDuration
      if (from == null || dur <= 0f) return shuffleRenderAngleDeg ?: effectiveAngleDeg
      val t = (rotateAnimElapsed / dur).coerceIn(0f, 1f)
      val eased = t * t * (3f - 2f * t)
      val target = effectiveAngleDeg
      val cwDelta = (((target - from) % 360f) + 360f) % 360f
      val delta = if (cwDelta in 179f..181f) 180f else ((target - from + 540f) % 360f) - 180f
      return ((from + delta * eased) % 360f + 360f) % 360f
    }

  val effectiveAngleRad: Float
    get() = (effectiveAngleDeg * PI / 180.0).toFloat()

  val effectiveDx: Float
    get() = if (customAngleDeg != null) kotlin.math.cos(effectiveAngleRad) else direction.dx

  val effectiveDy: Float
    get() = if (customAngleDeg != null) kotlin.math.sin(effectiveAngleRad) else direction.dy
}

data class TunnelState(
  val id: Int,
  val side: TunnelSide,
  val row: Int,
  val queue: List<TunnelVehicleSpec>,
  val portalX: Float? = null,
  val portalY: Float? = null,
  val spawnX: Float? = null,
  val spawnY: Float? = null,
  val spawnDirection: Direction = Direction.DOWN,
)

enum class SlotKind {
  VIP,
  NORMAL,
  LOCKED,
  TEMP_REVIVE,
}

data class WaitingSlotState(
  val index: Int,
  val kind: SlotKind,
  val unlocked: Boolean,
  val occupantVehicleId: Int? = null,
)

data class ConveyorPassenger(
  val id: Int,
  val color: VehicleColor,
  val queueIndex: Int,
  val trackPos: Float, // legacy normalized hint
  val rowGroupId: Int = 0,
  val branch: Int = 0, // 0 = left feeder, 1 = right feeder
  val colInRow: Int = 0, // 0..3 strictly inside the 4-column lane
  val segment: ConveyorSegment = ConveyorSegment.RING,
  val distDp: Float = 0f,
  val isWalking: Boolean = true,
)

data class JumpingPassenger(
  val id: Int,
  val color: VehicleColor,
  val targetVehicleId: Int,
  val targetSlotIndex: Int,
  val startNormX: Float,
  val startNormY: Float,
  val progress: Float = 0f, // 0f..1f
  val speed: Float = 1f / 0.35f,
)

data class Particle(
  val id: Int,
  val x: Float, // normalized 0..1 within playfield
  val y: Float,
  val vx: Float,
  val vy: Float,
  val color: Color,
  val sizeDp: Float,
  val life: Float,
  val maxLife: Float,
  val isConfetti: Boolean = false,
  val isSmokePuff: Boolean = false,
  val isSpark: Boolean = false,
  val delaySec: Float = 0f,
  val isStarburstFlash: Boolean = false,
  val isExpandingRing: Boolean = false,
  val isYellowStar: Boolean = false,
  val isTrailDot: Boolean = false,
  val isTwinkleSparkle: Boolean = false,
  val rotationDeg: Float = 0f,
)

data class FloatingText(
  val id: Int,
  val x: Float,
  val y: Float,
  val text: String,
  val color: Color,
  val life: Float,
  val maxLife: Float,
)

enum class BoosterType(
  val title: String,
  val description: String,
  val costCoins: Int,
) {
  BOARD(
    title = "Board",
    description = "Instantly pulls matching passengers from anywhere on the track into parked buses.",
    costCoins = 200,
  ),
  REFRESH(
    title = "Refresh",
    description = "Shuffles the colors of visible buses in the parking lot.",
    costCoins = 200,
  ),
  VIP_SLOT(
    title = "VIP Helicopter",
    description = "Air-lifts any bus to the VIP stand and boards matching passengers from the center loop.",
    costCoins = 200,
  ),
}

enum class GameOutcome {
  PLAYING,
  PAUSED,
  WON,
  LOST,
}

data class GameUiState(
  val levelNumber: Int = 1,
  val gridCols: Int = 5,
  val gridRows: Int = 5,
  val isOrthographicLot: Boolean = false,
  val uprightMysteryGlyph: Boolean = true,
  val vehicles: List<VehicleEntity> = emptyList(),
  val tunnels: List<TunnelState> = emptyList(),
  val slots: List<WaitingSlotState> = emptyList(),
  val passengers: List<ConveyorPassenger> = emptyList(),
  val jumpingPassengers: List<JumpingPassenger> = emptyList(),
  val particles: List<Particle> = emptyList(),
  val floatingTexts: List<FloatingText> = emptyList(),
  val totalPassengersInLevel: Int = 0,
  val boardedPassengersTotal: Int = 0,
  val conveyorOffsetPx: Float = 0f,
  val outcome: GameOutcome = GameOutcome.PLAYING,
  val starsEarned: Int = 3,
  val isTutorial: Boolean = false,
  val tutorialVehicleId: Int? = null,
  val tutorialHintText: String? = null,
  val statusBannerText: String? = null,
  val coins: Int = 160,
  val boardBoosters: Int = 1,
  val refreshBoosters: Int = 0,
  val vipBoosters: Int = 0,
  val soundEnabled: Boolean = true,
  val vibrationEnabled: Boolean = true,
  val cloudSaveEnabled: Boolean = true,
  val languageLabel: String = "English",
  val activeBoosterShop: BoosterType? = null,
  val activeSlotUnlockIndex: Int? = null,
  val showHelpDialog: Boolean = false,
  val showMainShopDialog: Boolean = false,
  val shopNotice: String? = null,
  val usedRevive: Boolean = false,
  val bumpsCount: Int = 0,
  val showLaneDebug: Boolean = false,
  val isSpeedBoosted: Boolean = false,
  val passengerSizeScale: Float = 1.0f,
  val passengerHeadScale: Float = 1.0f,
  val passengerWidthScale: Float = 1.0f,
  val passengerHeightScale: Float = 1.0f,
  val showBoardUnlockedPopup: Boolean = false,
  val showRefreshUnlockedPopup: Boolean = false,
  val showMysteryTruckUnlockedPopup: Boolean = false,
  val showRemoveUnlockedPopup: Boolean = false,
  val showTunnelUnlockedPopup: Boolean = false,
  val showNewSceneUnlockedPopup: Boolean = false,
  val showBoardBoosterHand: Boolean = false,
  val showRefreshBoosterHand: Boolean = false,
  val showVipBoosterHand: Boolean = false,
  val isShuffling: Boolean = false,
  val isVipSelectionActive: Boolean = false,
  val vipHelicopter: VipHelicopterState? = null,
  val showNotEnoughCoinsBanner: Boolean = false,
  val notEnoughCoinsEventId: Long = 0L,
  val showHardIntroOverlay: Boolean = false,
  val hardIntroEventId: Long = 0L,
)
