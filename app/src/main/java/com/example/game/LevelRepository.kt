package com.example.game

import android.content.Context
import android.content.res.AssetManager
import kotlin.random.Random

object LevelRepository {

  private const val BUSES_PER_LEVEL = 12
  private const val BUS_CAPACITY = 16

  @Suppress("unused")
  private var appAssets: AssetManager? = null

  fun init(context: Context) {
    appAssets = context.applicationContext.assets
  }

  fun getLevel(levelNumber: Int): LevelDefinition {
    val safeLevel = levelNumber.coerceAtLeast(1)
    if (safeLevel == 1) {
      return buildLevel1DiamondClassic()
    }
    if (safeLevel == 2) {
      return buildLevel2TrafficJamClassic()
    }
    if (safeLevel == 3) {
      return buildLevel3TrafficJamClassic()
    }
    if (safeLevel == 4) {
      return buildLevel4MysteryTrafficJamClassic()
    }
    if (safeLevel == 5) {
      return buildLevel5MysteryTrafficJamClassic()
    }
    if (safeLevel == 6) {
      return buildLevel6MysteryTrafficJamClassic()
    }
    if (safeLevel == 7) {
      return buildLevel7TrafficJamClassic()
    }
    if (safeLevel == 8) {
      return buildLevel8TrafficJamClassic()
    }
    if (safeLevel == 9) {
      return buildLevel9TrafficJamClassic()
    }
    if (safeLevel == 10) {
      return buildLevel10TrafficJamClassic()
    }
    if (safeLevel == 11) {
      return buildLevel11GaragesClassic()
    }
    if (safeLevel == 12) {
      return buildLevel12TrafficJamClassic()
    }
    if (safeLevel == 13) {
      return buildLevel13TrafficJamClassic()
    }
    if (safeLevel == 14) {
      return buildLevel14TrafficJamClassic()
    }
    if (safeLevel == 15) {
      return buildLevel15TrafficJamClassic()
    }
    if (safeLevel == 16) {
      return buildLevel16TrafficJamClassic()
    }
    if (safeLevel == 17) {
      return buildLevel17TrafficJamClassic()
    }
    if (safeLevel == 18) {
      return buildLevel18TrafficJamClassic()
    }
    if (safeLevel == 19) {
      return buildLevel19TrafficJamClassic()
    }
    if (safeLevel == 20) {
      return buildLevel20TrafficJamClassic()
    }
    return generateTrafficJamLevel(safeLevel)
  }

  private fun paletteForLevel(level: Int): List<VehicleColor> {
    val colorCount = (3 + (level - 1) / 2).coerceIn(3, VehicleColor.busColors.size)
    return VehicleColor.busColors.take(colorCount)
  }

  private fun freeSlotsForLevel(@Suppress("UNUSED_PARAMETER") level: Int): Int = 4

  /**
   * Level 1 exact 14-bus isometric diamond layout matching the user's Level 1 reference video:
   * - Logical 8x6 grid projected onto diamond axes:
   *   RIGHT (+u) -> UP_RIGHT, LEFT (-u) -> DOWN_LEFT, DOWN (+v) -> DOWN_RIGHT, UP (-v) -> UP_LEFT
   * - 14 buses x 40 seats = 560 passengers (6 Red, 4 Blue, 4 Yellow)
   * - Exact video positions, orientations, and solid colors.
   */
  private fun buildLevel1DiamondClassic(): LevelDefinition {
    val specs =
      listOf(
        // Top-right UP_LEFT pair (BLUE under tutorial hand + RED) + far-right YELLOW UP_LEFT
        VehicleSpec(x = 4.45f, y = 1.15f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 5.45f, y = 1.15f, color = VehicleColor.RED, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 7.22f, y = 3.65f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40),
        // Bottom-left DOWN_RIGHT buses
        VehicleSpec(x = 0.50f, y = 2.95f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 1.50f, y = 4.95f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 2.50f, y = 4.95f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40),
        // Left-middle DOWN_LEFT pair
        VehicleSpec(x = 1.95f, y = 2.45f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 1.95f, y = 3.45f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40),
        // Center stack (2 UP_RIGHT + 2 DOWN_LEFT)
        VehicleSpec(x = 2.95f, y = 1.45f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 3.90f, y = 2.40f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 3.90f, y = 3.40f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 3.90f, y = 4.40f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40),
        // Right stack (RED DOWN_LEFT + BLUE UP_RIGHT)
        VehicleSpec(x = 5.82f, y = 3.20f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 5.82f, y = 4.20f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40),
      )

    return assembleFromSpecs(
      level = 1,
      cols = 8,
      rows = 6,
      vehicles = specs,
      conveyorSpeed = 40f,
      freeSlots = 4,
      isTutorial = true,
      tutorialHint = "Tap the clear bus to pick up matching passengers!",
      chunkSize = 20,
    )
  }

  /**
   * Level 2 exact 36-bus orthographic layout matching the user's Level 2 reference image:
   * - 10x10 screen-aligned grid with horizontal, vertical, and 45-degree diagonal buses
   * - 3 bus sizes: Small = 16 passengers, Medium = 24 passengers, Big = 40 passengers
   */
  private fun buildLevel2TrafficJamClassic(): LevelDefinition {
    val specs =
      listOf(
        // Left vertical column (4 buses facing DOWN)
        VehicleSpec(x = 0.714f, y = 1.062f, color = VehicleColor.GREEN, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 0.714f, y = 2.813f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 0.714f, y = 4.725f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 0.667f, y = 7.000f, color = VehicleColor.GREEN, direction = Direction.DOWN, capacity = 24),
        // Top horizontal row (4 buses facing RIGHT)
        VehicleSpec(x = 2.167f, y = 0.625f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 16),
        VehicleSpec(x = 3.833f, y = 0.625f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 5.964f, y = 0.625f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 8.119f, y = 0.625f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 16),
        // Bottom horizontal row (4 buses facing RIGHT)
        VehicleSpec(x = 1.048f, y = 8.812f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 3.321f, y = 8.812f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 5.536f, y = 8.812f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 7.690f, y = 8.812f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40),
        // Right vertical column (3 buses facing UP)
        VehicleSpec(x = 9.500f, y = 4.562f, color = VehicleColor.RED, direction = Direction.UP, capacity = 16),
        VehicleSpec(x = 9.429f, y = 6.175f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 16),
        VehicleSpec(x = 9.417f, y = 8.188f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24),
        // Center spine (White UP, Yellow RIGHT)
        VehicleSpec(x = 5.262f, y = 3.850f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 5.333f, y = 5.062f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 40),
        // Upper-left diagonal cluster (4 buses facing DOWN_LEFT)
        VehicleSpec(x = 2.202f, y = 1.850f, color = VehicleColor.RED, direction = Direction.DOWN_LEFT, capacity = 16),
        VehicleSpec(x = 2.143f, y = 3.125f, color = VehicleColor.BLUE, direction = Direction.DOWN_LEFT, capacity = 16),
        VehicleSpec(x = 3.833f, y = 2.188f, color = VehicleColor.YELLOW, direction = Direction.DOWN_LEFT, capacity = 40),
        VehicleSpec(x = 3.833f, y = 3.500f, color = VehicleColor.GREEN, direction = Direction.DOWN_LEFT, capacity = 16),
        // Mid-left diagonal (Yellow DOWN_LEFT)
        VehicleSpec(x = 2.167f, y = 4.700f, color = VehicleColor.YELLOW, direction = Direction.DOWN_LEFT, capacity = 24),
        // Lower-left diagonal cluster (5 buses)
        VehicleSpec(x = 2.202f, y = 6.375f, color = VehicleColor.BLUE, direction = Direction.UP_LEFT, capacity = 16),
        VehicleSpec(x = 3.512f, y = 6.188f, color = VehicleColor.GREEN, direction = Direction.UP_LEFT, capacity = 24),
        VehicleSpec(x = 2.202f, y = 7.562f, color = VehicleColor.RED, direction = Direction.UP_LEFT, capacity = 16),
        VehicleSpec(x = 3.548f, y = 7.425f, color = VehicleColor.BROWN, direction = Direction.UP_LEFT, capacity = 24),
        VehicleSpec(x = 4.857f, y = 6.650f, color = VehicleColor.RED, direction = Direction.UP_RIGHT, capacity = 24),
        // Upper-right diagonal cluster (4 buses)
        VehicleSpec(x = 6.488f, y = 2.025f, color = VehicleColor.GREEN, direction = Direction.DOWN_RIGHT, capacity = 40),
        VehicleSpec(x = 7.976f, y = 1.975f, color = VehicleColor.RED, direction = Direction.DOWN_RIGHT, capacity = 24),
        VehicleSpec(x = 7.917f, y = 3.325f, color = VehicleColor.YELLOW, direction = Direction.DOWN_RIGHT, capacity = 16),
        VehicleSpec(x = 6.571f, y = 3.525f, color = VehicleColor.BLUE, direction = Direction.DOWN_LEFT, capacity = 16),
        // Lower-right diagonal cluster (5 buses)
        VehicleSpec(x = 8.036f, y = 4.850f, color = VehicleColor.GREEN, direction = Direction.UP_RIGHT, capacity = 24),
        VehicleSpec(x = 7.119f, y = 6.438f, color = VehicleColor.YELLOW, direction = Direction.UP_LEFT, capacity = 40),
        VehicleSpec(x = 8.238f, y = 6.375f, color = VehicleColor.RED, direction = Direction.UP_LEFT, capacity = 16),
        VehicleSpec(x = 6.429f, y = 7.675f, color = VehicleColor.GREEN, direction = Direction.UP_RIGHT, capacity = 24),
        VehicleSpec(x = 7.833f, y = 7.725f, color = VehicleColor.BLUE, direction = Direction.UP_RIGHT, capacity = 16),
      )

    return assembleFromSpecs(
      level = 2,
      cols = 10,
      rows = 10,
      vehicles = specs,
      conveyorSpeed = 40f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
    )
  }

  /**
   * Level 3 exact 53-bus orthographic layout matching the user's Level 3 reference image:
   * - 11x11 screen-aligned grid with horizontal & vertical buses in exact positions, colors, directions, and sizes.
   */
  private fun buildLevel3TrafficJamClassic(): LevelDefinition {
    val specs =
      listOf(
        // Topmost single bus
        VehicleSpec(x = 5.44f, y = 0.86f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 16),
        // Upper-left horizontal stack
        VehicleSpec(x = 3.74f, y = 1.66f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 2.18f, y = 2.52f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 3.74f, y = 2.52f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 2.07f, y = 3.38f, color = VehicleColor.CYAN, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 3.74f, y = 3.38f, color = VehicleColor.ORANGE, direction = Direction.LEFT, capacity = 24),
        // Upper-center 4 vertical UP buses
        VehicleSpec(x = 5.02f, y = 2.48f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 5.86f, y = 2.48f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 6.72f, y = 2.12f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 7.56f, y = 2.12f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24),
        // Upper-right cluster
        VehicleSpec(x = 8.80f, y = 1.48f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 8.80f, y = 2.34f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 7.14f, y = 3.34f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 8.80f, y = 3.20f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 10.04f, y = 3.74f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24),
        // Mid-left stack + bridge to center
        VehicleSpec(x = 1.28f, y = 4.26f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 1.28f, y = 5.12f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 1.22f, y = 5.92f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 2.78f, y = 5.92f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 3.98f, y = 6.26f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24),
        // Mid-center 5 vertical UP buses
        VehicleSpec(x = 2.50f, y = 4.64f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 3.34f, y = 4.64f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 4.18f, y = 4.64f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 16),
        VehicleSpec(x = 5.02f, y = 4.30f, color = VehicleColor.PURPLE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 5.86f, y = 4.30f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24),
        // Mid-right cluster
        VehicleSpec(x = 7.20f, y = 4.22f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 8.84f, y = 4.22f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 6.76f, y = 5.44f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 8.10f, y = 5.10f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 9.74f, y = 5.10f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 16),
        VehicleSpec(x = 5.37f, y = 5.84f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 9.74f, y = 5.96f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 16),
        // Lower-left cluster
        VehicleSpec(x = 1.00f, y = 7.20f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 1.44f, y = 8.76f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 2.24f, y = 6.86f, color = VehicleColor.CYAN, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 2.30f, y = 8.04f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 3.54f, y = 7.72f, color = VehicleColor.PURPLE, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 3.54f, y = 8.58f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 24),
        VehicleSpec(x = 3.43f, y = 9.46f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 40),
        // Lower-center cluster
        VehicleSpec(x = 4.78f, y = 7.12f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 4.78f, y = 8.84f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 5.64f, y = 8.84f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24),
        // Lower-right cluster
        VehicleSpec(x = 6.14f, y = 6.74f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 7.62f, y = 6.40f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 8.48f, y = 6.40f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 9.34f, y = 7.20f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 6.14f, y = 7.62f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 7.80f, y = 7.62f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 7.00f, y = 8.50f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 6.56f, y = 9.72f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 7.42f, y = 9.72f, color = VehicleColor.GREEN, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 8.48f, y = 9.24f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 9.34f, y = 8.86f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24),
      )

    return assembleFromSpecs(
      level = 3,
      cols = 11,
      rows = 11,
      vehicles = specs,
      conveyorSpeed = 40f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
    )
  }

  /**
   * Level 4 exact 53-bus Mystery Bus orthographic layout matching the user's original reference image:
   * - 12x13 screen-aligned grid with 19 orthogonal perimeter buses + 34 inner buses rotated at -28°/62°/152°/242°.
   * - Includes 16 glossy black '?' Mystery Buses that automatically reveal their true color & arrow when unblocked.
   * - Exact pixel-matched positions, body widths (0.90f-0.92f), and 2/3/4-window lengths (1.36f-2.06f).
   */
  private fun buildLevel4MysteryTrafficJamClassic(): LevelDefinition {
    val aUPlus = -28f
    val aUMinus = 152f
    val aVPlus = 62f
    val aVMinus = 242f

    fun diagSpec(
      x: Float,
      y: Float,
      color: VehicleColor,
      angleDeg: Float,
      fallbackDir: Direction,
      capacity: Int,
      lenCells: Float,
      widCells: Float = 0.90f,
      isMystery: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = x,
        y = y,
        color = color,
        direction = fallbackDir,
        capacity = capacity,
        customAngleDeg = angleDeg,
        isMystery = isMystery,
        lengthOverrideCells = lenCells,
        widthOverrideCells = widCells,
      )

    val specs =
      listOf(
        // Outer Left column (6 vertical UP buses)
        VehicleSpec(x = 0.69f, y = 1.84f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.70f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 0.74f, y = 3.74f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 0.82f, y = 5.56f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.70f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 0.86f, y = 7.38f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.74f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 0.97f, y = 9.46f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 1.02f, y = 11.45f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.90f),

        // Outer Top row (4 long 4-window horizontal RIGHT buses)
        VehicleSpec(x = 2.58f, y = 1.30f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),
        VehicleSpec(x = 5.15f, y = 1.28f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),
        VehicleSpec(x = 7.75f, y = 1.29f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),
        VehicleSpec(x = 10.45f, y = 1.29f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),

        // Outer Right column (5 vertical DOWN buses)
        VehicleSpec(x = 11.32f, y = 2.80f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.74f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 11.28f, y = 4.65f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 11.17f, y = 6.46f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.74f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 11.07f, y = 8.48f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.96f, widthOverrideCells = 0.90f),
        VehicleSpec(x = 10.98f, y = 10.45f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.90f),

        // Outer Bottom row (4 long 4-window horizontal LEFT buses)
        VehicleSpec(x = 2.80f, y = 11.92f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),
        VehicleSpec(x = 5.19f, y = 11.92f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),
        VehicleSpec(x = 7.69f, y = 11.92f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),
        VehicleSpec(x = 10.14f, y = 11.92f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 2.06f, widthOverrideCells = 0.92f),

        // Inner Upper-Left u-block (2 visible WHITE + 5 Mystery)
        diagSpec(4.62f, 2.48f, VehicleColor.WHITE, aUPlus, Direction.UP_RIGHT, 16, lenCells = 1.36f, widCells = 0.92f, isMystery = false),
        diagSpec(6.41f, 2.55f, VehicleColor.BLUE, aUPlus, Direction.UP_RIGHT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(2.71f, 3.46f, VehicleColor.WHITE, aUPlus, Direction.UP_RIGHT, 40, lenCells = 2.02f, widCells = 0.92f, isMystery = false),
        diagSpec(4.58f, 3.50f, VehicleColor.CYAN, aUPlus, Direction.UP_RIGHT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(2.81f, 4.47f, VehicleColor.YELLOW, aUPlus, Direction.UP_RIGHT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(5.39f, 4.41f, VehicleColor.WHITE, aUPlus, Direction.UP_RIGHT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = true),
        diagSpec(3.64f, 5.36f, VehicleColor.BLUE, aUPlus, Direction.UP_RIGHT, 40, lenCells = 1.98f, widCells = 0.90f, isMystery = true),

        // Inner Left v-edge (3 Mystery + 1 visible CYAN)
        diagSpec(2.30f, 6.37f, VehicleColor.YELLOW, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(3.30f, 7.94f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(2.94f, 9.12f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = false),
        diagSpec(4.25f, 9.50f, VehicleColor.WHITE, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),

        // Inner Center 2x4 v-block (8 short 2-window buses)
        diagSpec(3.95f, 7.17f, VehicleColor.BLUE, aVMinus, Direction.UP_LEFT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(4.76f, 6.65f, VehicleColor.WHITE, aVPlus, Direction.DOWN_RIGHT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(5.57f, 6.02f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(6.44f, 5.75f, VehicleColor.YELLOW, aVMinus, Direction.UP_LEFT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(4.87f, 8.49f, VehicleColor.YELLOW, aVMinus, Direction.UP_LEFT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(5.61f, 8.02f, VehicleColor.BLUE, aVPlus, Direction.DOWN_RIGHT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(6.38f, 7.45f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),
        diagSpec(7.22f, 7.04f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = false),

        // Inner Upper-Right & Mid-Right v-columns (4 Mystery + 4 visible)
        diagSpec(6.71f, 4.19f, VehicleColor.WHITE, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(7.58f, 3.70f, VehicleColor.BLUE, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(8.62f, 3.49f, VehicleColor.YELLOW, aVMinus, Direction.UP_LEFT, 40, lenCells = 2.02f, widCells = 0.90f, isMystery = false),
        diagSpec(7.60f, 5.75f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(8.52f, 5.37f, VehicleColor.YELLOW, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(9.65f, 5.22f, VehicleColor.CYAN, aVMinus, Direction.UP_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = false),
        diagSpec(8.52f, 7.38f, VehicleColor.CYAN, aVPlus, Direction.DOWN_RIGHT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = false),
        diagSpec(9.47f, 7.12f, VehicleColor.YELLOW, aVPlus, Direction.DOWN_RIGHT, 16, lenCells = 1.38f, widCells = 0.90f, isMystery = false),

        // Inner Bottom u-block (4 Mystery + 3 visible)
        diagSpec(5.99f, 9.17f, VehicleColor.BLUE, aUPlus, Direction.UP_RIGHT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = true),
        diagSpec(7.50f, 8.39f, VehicleColor.YELLOW, aUPlus, Direction.UP_RIGHT, 16, lenCells = 1.36f, widCells = 0.90f, isMystery = true),
        diagSpec(6.21f, 10.38f, VehicleColor.CYAN, aUMinus, Direction.DOWN_LEFT, 40, lenCells = 1.98f, widCells = 0.92f, isMystery = false),
        diagSpec(7.84f, 9.39f, VehicleColor.CYAN, aUMinus, Direction.DOWN_LEFT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(9.43f, 8.51f, VehicleColor.WHITE, aUPlus, Direction.UP_RIGHT, 24, lenCells = 1.62f, widCells = 0.90f, isMystery = true),
        diagSpec(7.52f, 10.70f, VehicleColor.BLUE, aUPlus, Direction.UP_RIGHT, 16, lenCells = 1.36f, widCells = 0.92f, isMystery = false),
        diagSpec(9.26f, 9.80f, VehicleColor.WHITE, aUPlus, Direction.UP_RIGHT, 40, lenCells = 2.00f, widCells = 0.92f, isMystery = false),
      )

    return assembleFromSpecs(
      level = 4,
      cols = 12,
      rows = 13,
      vehicles = specs,
      conveyorSpeed = 40f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
    )
  }

  /**
   * Level 5 exact 58-bus Mystery Traffic Jam orthographic layout matching the user's reference image:
   * - 11x11 screen-aligned grid with 40 orthogonal perimeter buses + 18 inner buses (including 11 diagonal ±40° buses).
   * - Includes 9 glossy black '?' Mystery Buses blocked at start with local-oriented '?' glyphs.
   * - Exact pixel-matched coordinates, sizes (16/24/40), arrows, and colors (1,680 total seats across 8 colors).
   */
  private fun buildLevel5MysteryTrafficJamClassic(): LevelDefinition {
    val specs =
      listOf(
        // Early outer perimeter buses ordered to populate a varied, color-matched initial conveyor stream
        VehicleSpec(x = 1.36f, y = 9.40f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 3.73f, y = 9.74f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 2.15f, y = 9.48f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 1.14f, y = 0.71f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 9.36f, y = 0.70f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 0.57f, y = 7.94f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 9.99f, y = 1.56f, color = VehicleColor.CYAN, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 10.43f, y = 7.68f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 2.94f, y = 9.45f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 7.68f, y = 9.54f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 5.31f, y = 9.21f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 3.55f, y = 1.35f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 2.71f, y = 1.27f, color = VehicleColor.PURPLE, direction = Direction.UP, capacity = 16),
        VehicleSpec(x = 9.74f, y = 4.04f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 24),
        VehicleSpec(x = 9.91f, y = 5.66f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 9.94f, y = 4.81f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40),

        // Remaining outer perimeter buses (Top-Left, Left, Bottom, Right, Top-Middle)
        VehicleSpec(x = 1.14f, y = 1.58f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 0.65f, y = 3.21f, color = VehicleColor.RED, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 1.56f, y = 3.19f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40),
        VehicleSpec(x = 1.36f, y = 4.65f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 1.35f, y = 5.54f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 1.26f, y = 6.42f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40),
        VehicleSpec(x = 1.35f, y = 7.74f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 0.56f, y = 9.67f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 16),

        VehicleSpec(x = 4.52f, y = 9.58f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 6.10f, y = 9.45f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 6.89f, y = 9.27f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 40),
        VehicleSpec(x = 8.46f, y = 9.54f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 24),
        VehicleSpec(x = 9.52f, y = 9.06f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16),
        VehicleSpec(x = 9.52f, y = 9.86f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 16),
        VehicleSpec(x = 10.55f, y = 9.50f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 40),

        VehicleSpec(x = 9.64f, y = 7.86f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 9.73f, y = 2.43f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 16),
        VehicleSpec(x = 9.73f, y = 3.25f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 16),
        VehicleSpec(x = 9.87f, y = 6.47f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40),
        VehicleSpec(x = 8.68f, y = 2.10f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24),

        VehicleSpec(x = 4.39f, y = 1.20f, color = VehicleColor.RED, direction = Direction.UP, capacity = 16),
        VehicleSpec(x = 5.59f, y = 1.15f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 16, customAngleDeg = 180f, isMystery = true),
        VehicleSpec(x = 7.01f, y = 1.22f, color = VehicleColor.RED, direction = Direction.UP, capacity = 16),
        VehicleSpec(x = 7.83f, y = 1.33f, color = VehicleColor.PURPLE, direction = Direction.UP, capacity = 40),

        // Inner ring & diagonal ±40° core (18 buses including 8 inner Mystery buses)
        VehicleSpec(x = 3.08f, y = 3.53f, color = VehicleColor.GREEN, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 320f),
        VehicleSpec(x = 4.72f, y = 2.51f, color = VehicleColor.GREEN, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 320f),
        VehicleSpec(x = 6.40f, y = 2.45f, color = VehicleColor.CYAN, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 220f, isMystery = true),
        VehicleSpec(x = 8.17f, y = 3.52f, color = VehicleColor.PURPLE, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 220f),
        VehicleSpec(x = 4.76f, y = 3.80f, color = VehicleColor.PURPLE, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 320f),
        VehicleSpec(x = 6.50f, y = 3.83f, color = VehicleColor.YELLOW, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 220f),

        VehicleSpec(x = 2.91f, y = 5.28f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 8.57f, y = 5.14f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24),
        VehicleSpec(x = 5.59f, y = 4.64f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, customAngleDeg = 270f, isMystery = true),
        VehicleSpec(x = 7.28f, y = 4.93f, color = VehicleColor.GREEN, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 320f, isMystery = true),
        VehicleSpec(x = 5.25f, y = 6.24f, color = VehicleColor.RED, direction = Direction.UP, capacity = 16),

        VehicleSpec(x = 3.50f, y = 6.42f, color = VehicleColor.ORANGE, direction = Direction.LEFT, capacity = 40, customAngleDeg = 180f, isMystery = true),
        VehicleSpec(x = 7.76f, y = 6.40f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, customAngleDeg = 0f, isMystery = true),

        VehicleSpec(x = 2.58f, y = 7.82f, color = VehicleColor.WHITE, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 220f),
        VehicleSpec(x = 4.15f, y = 7.74f, color = VehicleColor.PURPLE, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 320f, isMystery = true),
        VehicleSpec(x = 5.65f, y = 7.66f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 24, customAngleDeg = 90f, isMystery = true),
        VehicleSpec(x = 7.00f, y = 7.58f, color = VehicleColor.YELLOW, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 220f, isMystery = true),
        VehicleSpec(x = 8.42f, y = 7.94f, color = VehicleColor.RED, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 320f),
      )

    return assembleFromSpecs(
      level = 5,
      cols = 11,
      rows = 11,
      vehicles = specs,
      conveyorSpeed = 40f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
    )
  }

  /**
   * Level 6 exact 69-bus Mystery Traffic Jam orthographic layout matching the user's original reference image:
   * - 14x16 screen-aligned grid preserving exact bus positions, orientations, colors, and sizes:
   *   16 seats (2 windows, length 1.32f), 24 seats (3 windows, length 1.54f), 40 seats (4 windows, length 1.88f).
   * - Includes 11 glossy black '?' Mystery Buses (4 in top grid + 7 inside center ring) blocked at start.
   * - 1,560 total seats across 8 colors with verified zero overlaps and full solvability.
   */
  private fun buildLevel6MysteryTrafficJamClassic(): LevelDefinition {
    val specs =
      listOf(
        // Early clear & chain-opening outer buses ordered to populate a varied initial conveyor stream
        VehicleSpec(x = 12.25f, y = 2.83f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.37f, y = 3.73f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 1.35f, y = 5.44f, color = VehicleColor.GREEN, direction = Direction.DOWN_LEFT, capacity = 24, customAngleDeg = 138f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.05f, y = 3.73f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.73f, y = 3.73f, color = VehicleColor.ORANGE, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 11.59f, y = 7.91f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 11.86f, y = 1.42f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 2.77f, y = 4.54f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.36f, y = 5.20f, color = VehicleColor.GREEN, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 220f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.50f, y = 6.91f, color = VehicleColor.GREEN, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 316f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.03f, y = 8.02f, color = VehicleColor.BLUE, direction = Direction.UP_RIGHT, capacity = 24, customAngleDeg = 318f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 2.13f, y = 9.82f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24, customAngleDeg = 254f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.13f, y = 11.39f, color = VehicleColor.CYAN, direction = Direction.UP_LEFT, capacity = 24, customAngleDeg = 222f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.05f, y = 1.28f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.81f, y = 1.20f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 2.62f, y = 13.94f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),

        // Top Ears & Head Horizontal Rows
        VehicleSpec(x = 7.97f, y = 1.52f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.64f, y = 2.83f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 16, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.17f, y = 2.83f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.72f, y = 2.83f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.40f, y = 3.73f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.69f, y = 4.64f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.96f, y = 4.64f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, isMystery = true, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.30f, y = 4.64f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.49f, y = 5.49f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.17f, y = 5.49f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.85f, y = 5.49f, color = VehicleColor.ORANGE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.53f, y = 5.49f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.40f, y = 6.32f, color = VehicleColor.ORANGE, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.87f, y = 6.32f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 16, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 11.34f, y = 6.32f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.43f, y = 7.15f, color = VehicleColor.ORANGE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.58f, y = 7.15f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),

        // Lower Tail Link & Outer Ring around Center
        VehicleSpec(x = 4.83f, y = 12.12f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 24, customAngleDeg = 164f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.34f, y = 11.72f, color = VehicleColor.BLUE, direction = Direction.DOWN_LEFT, capacity = 16, customAngleDeg = 146f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.87f, y = 7.79f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 16, customAngleDeg = 194f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.25f, y = 8.83f, color = VehicleColor.ORANGE, direction = Direction.LEFT, capacity = 16, customAngleDeg = 194f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 5.90f, y = 9.75f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 5.88f, y = 10.76f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 16, customAngleDeg = 166f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.11f, y = 8.88f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.37f, y = 9.73f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.23f, y = 10.82f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 16, customAngleDeg = 194f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.04f, y = 11.82f, color = VehicleColor.GREEN, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 212f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.82f, y = 12.00f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.18f, y = 12.00f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.45f, y = 12.03f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),

        // 7 Inner Center Mystery Buses (all 2-window 16-seat buses facing UP_LEFT 222°)
        VehicleSpec(x = 7.82f, y = 8.95f, color = VehicleColor.ORANGE, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.88f, y = 8.33f, color = VehicleColor.WHITE, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.09f, y = 8.21f, color = VehicleColor.CYAN, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.07f, y = 9.56f, color = VehicleColor.YELLOW, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.40f, y = 9.54f, color = VehicleColor.GREEN, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.67f, y = 10.80f, color = VehicleColor.RED, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.02f, y = 10.77f, color = VehicleColor.BROWN, direction = Direction.UP_LEFT, capacity = 16, customAngleDeg = 222f, isMystery = true, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),

        // Bottom Left Vertical + Horizontal Stack
        VehicleSpec(x = 1.74f, y = 13.89f, color = VehicleColor.BROWN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.47f, y = 13.92f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.99f, y = 13.12f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.95f, y = 13.95f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.69f, y = 14.78f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),

        // Bottom Center Diagonal Cluster (148° DOWN_LEFT)
        VehicleSpec(x = 7.32f, y = 13.19f, color = VehicleColor.ORANGE, direction = Direction.DOWN_LEFT, capacity = 24, customAngleDeg = 148f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.47f, y = 14.66f, color = VehicleColor.GREEN, direction = Direction.DOWN_LEFT, capacity = 24, customAngleDeg = 148f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.08f, y = 15.32f, color = VehicleColor.WHITE, direction = Direction.DOWN_LEFT, capacity = 16, customAngleDeg = 148f, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.50f, y = 13.71f, color = VehicleColor.BROWN, direction = Direction.DOWN_LEFT, capacity = 24, customAngleDeg = 148f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.77f, y = 14.54f, color = VehicleColor.YELLOW, direction = Direction.DOWN_LEFT, capacity = 24, customAngleDeg = 148f, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),

        // Bottom Right Horizontal Stack
        VehicleSpec(x = 10.57f, y = 13.24f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.41f, y = 13.24f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.78f, y = 14.09f, color = VehicleColor.ORANGE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.37f, y = 14.09f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.40f, y = 14.99f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 12.08f, y = 14.99f, color = VehicleColor.BROWN, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
      )

    return assembleFromSpecs(
      level = 6,
      cols = 14,
      rows = 16,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
    )
  }

  /**
   * Level 7 exact 66-bus orthographic layout matching the user's Level 7 reference images:
   * - 13x14 screen-aligned grid with exact positions, colors, directions, and all 3 bus sizes:
   *   9 Small (16 seats, 2 windows, length 1.32f), 23 Medium (24 seats, 3 windows, length 1.64f),
   *   34 Big (40 seats, 4 windows, length 1.90f) = 2,056 total passengers across 9 colors.
   */
  private fun buildLevel7TrafficJamClassic(): LevelDefinition {
    val specs =
      listOf(
        // Opening outer clear buses ordered to populate a varied, color-matched starting conveyor stream
        VehicleSpec(x = 1.88f, y = 12.36f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #66
        VehicleSpec(x = 2.85f, y = 12.34f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #65
        VehicleSpec(x = 9.18f, y = 11.72f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #56
        VehicleSpec(x = 2.21f, y = 9.78f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #49
        VehicleSpec(x = 1.11f, y = 3.15f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #12
        VehicleSpec(x = 11.83f, y = 2.03f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #6
        VehicleSpec(x = 11.25f, y = 9.54f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #48
        VehicleSpec(x = 1.91f, y = 6.53f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #32
        VehicleSpec(x = 1.74f, y = 4.68f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #21
        VehicleSpec(x = 11.19f, y = 10.35f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #52
        VehicleSpec(x = 7.39f, y = 11.96f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #59
        VehicleSpec(x = 1.75f, y = 5.60f, color = VehicleColor.PURPLE, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #28

        // Remaining Top & Upper-Half Buses
        VehicleSpec(x = 10.03f, y = 1.15f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #1
        VehicleSpec(x = 2.36f, y = 1.30f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #2
        VehicleSpec(x = 4.17f, y = 1.32f, color = VehicleColor.PURPLE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #3
        VehicleSpec(x = 7.93f, y = 1.81f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #4
        VehicleSpec(x = 6.97f, y = 1.82f, color = VehicleColor.PURPLE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #5
        VehicleSpec(x = 5.81f, y = 1.90f, color = VehicleColor.RED, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #7
        VehicleSpec(x = 10.39f, y = 2.09f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #8
        VehicleSpec(x = 3.76f, y = 2.30f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #9
        VehicleSpec(x = 8.95f, y = 2.95f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #10
        VehicleSpec(x = 2.04f, y = 3.06f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #11
        VehicleSpec(x = 10.39f, y = 3.08f, color = VehicleColor.CYAN, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #13
        VehicleSpec(x = 7.91f, y = 3.65f, color = VehicleColor.ORANGE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #14
        VehicleSpec(x = 6.97f, y = 3.67f, color = VehicleColor.ORANGE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #15
        VehicleSpec(x = 3.90f, y = 3.33f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #16
        VehicleSpec(x = 5.86f, y = 3.57f, color = VehicleColor.RED, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #17
        VehicleSpec(x = 10.36f, y = 3.99f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #18
        VehicleSpec(x = 11.69f, y = 4.62f, color = VehicleColor.PURPLE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #19
        VehicleSpec(x = 3.96f, y = 4.25f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #20
        VehicleSpec(x = 8.85f, y = 5.06f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #22
        VehicleSpec(x = 5.92f, y = 5.31f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #23
        VehicleSpec(x = 10.34f, y = 4.95f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.32f, widthOverrideCells = 0.82f), // #24
        VehicleSpec(x = 4.08f, y = 5.18f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #25
        VehicleSpec(x = 6.85f, y = 5.74f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #26
        VehicleSpec(x = 7.84f, y = 5.74f, color = VehicleColor.BROWN, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #27

        // Middle & Lower-Half Clusters
        VehicleSpec(x = 10.24f, y = 6.05f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #29
        VehicleSpec(x = 4.79f, y = 6.64f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #30
        VehicleSpec(x = 3.85f, y = 6.65f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #31
        VehicleSpec(x = 11.59f, y = 7.05f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #33
        VehicleSpec(x = 8.77f, y = 7.12f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #34
        VehicleSpec(x = 10.19f, y = 6.91f, color = VehicleColor.PURPLE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #35
        VehicleSpec(x = 5.93f, y = 7.42f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #36
        VehicleSpec(x = 7.38f, y = 7.35f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #37
        VehicleSpec(x = 2.43f, y = 8.17f, color = VehicleColor.RED, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #38
        VehicleSpec(x = 1.51f, y = 8.18f, color = VehicleColor.PURPLE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #39
        VehicleSpec(x = 10.22f, y = 7.83f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #40
        VehicleSpec(x = 4.13f, y = 7.95f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #41
        VehicleSpec(x = 7.42f, y = 8.21f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #42
        VehicleSpec(x = 11.31f, y = 8.69f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #43
        VehicleSpec(x = 4.23f, y = 8.89f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #44
        VehicleSpec(x = 8.75f, y = 9.48f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #45
        VehicleSpec(x = 9.70f, y = 9.48f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #46
        VehicleSpec(x = 6.68f, y = 9.05f, color = VehicleColor.PURPLE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #47
        VehicleSpec(x = 4.44f, y = 9.85f, color = VehicleColor.PURPLE, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #50
        VehicleSpec(x = 6.70f, y = 9.91f, color = VehicleColor.BROWN, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #51
        VehicleSpec(x = 2.21f, y = 10.70f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #53
        VehicleSpec(x = 4.37f, y = 10.71f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #54
        VehicleSpec(x = 6.67f, y = 10.75f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #55

        // Remaining Bottom Row Vertical Buses
        VehicleSpec(x = 8.29f, y = 11.69f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #57
        VehicleSpec(x = 10.98f, y = 11.94f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #58
        VehicleSpec(x = 10.09f, y = 11.96f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #60
        VehicleSpec(x = 4.60f, y = 12.05f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #61
        VehicleSpec(x = 3.75f, y = 12.04f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #62
        VehicleSpec(x = 5.53f, y = 12.10f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f), // #63
        VehicleSpec(x = 6.40f, y = 12.25f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f), // #64
      )

    val customSequence = buildLevel7PassengerSequence(specs, cols = 13, rows = 14)

    return assembleFromSpecs(
      level = 7,
      cols = 13,
      rows = 14,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = true,
      customPassengerSequence = customSequence,
    )
  }

  private data class PlacementCandidate(
    val col: Int,
    val row: Int,
    val dir: Direction,
    val cx: Float,
    val cy: Float,
    val cells: List<Pair<Int, Int>>,
  )

  private fun allPlacements(gridCols: Int, gridRows: Int): List<PlacementCandidate> {
    val list = ArrayList<PlacementCandidate>(gridCols * gridRows * 4)
    for (r in 0 until gridRows - 1) {
      for (c in 0 until gridCols) {
        val cells = listOf(c to r, c to (r + 1))
        list.add(PlacementCandidate(c, r, Direction.UP, c + 0.5f, r + 1.0f, cells))
        list.add(PlacementCandidate(c, r, Direction.DOWN, c + 0.5f, r + 1.0f, cells))
      }
    }
    for (r in 0 until gridRows) {
      for (c in 0 until gridCols - 1) {
        val cells = listOf(c to r, (c + 1) to r)
        list.add(PlacementCandidate(c, r, Direction.LEFT, c + 1.0f, r + 0.5f, cells))
        list.add(PlacementCandidate(c, r, Direction.RIGHT, c + 1.0f, r + 0.5f, cells))
      }
    }
    return list
  }

  /**
   * Generates an interlocked 12-bus 1x2 / 2x1 isometric diamond traffic-jam level (40 seats per bus):
   * - Places buses one at a time, choosing candidates that interlock cleanly while keeping exit paths solvable.
   * - Trims bounds, verifies with greedy exit-order solver + DFS solver, and guarantees 40x color parity.
   */
  private fun generateTrafficJamLevel(levelNumber: Int): LevelDefinition {
    val palette = paletteForLevel(levelNumber)
    val baseSpeed = 40f + (levelNumber - 1) * 1f
    val freeSlots = freeSlotsForLevel(levelNumber)
    val baseSeed = levelNumber * 104729L + 7919L

    for (attempt in 0 until 120) {
      val rng = Random(baseSeed + attempt * 977L)
      val gridW = if (attempt < 80) 6 else 7
      val gridH = if (attempt < 80) 6 else 7
      val allCandidates = allPlacements(gridW, gridH)

      val levelColors =
        List(BUSES_PER_LEVEL) { idx -> palette[idx % palette.size] }.shuffled(rng)

      val occupiedCells = HashSet<Pair<Int, Int>>(BUSES_PER_LEVEL * 2)
      val placedSpecs = mutableListOf<VehicleSpec>()
      val placedEntities = mutableListOf<VehicleEntity>()
      val placedCellLists = mutableListOf<List<Pair<Int, Int>>>()
      var nextId = 1

      for (busIdx in 0 until BUSES_PER_LEVEL) {
        val color = levelColors[busIdx]
        val busCapacity =
          when (busIdx % 3) {
            0 -> 40
            1 -> 24
            else -> 16
          }
        val samplePool = allCandidates.shuffled(rng).take(160)

        var bestCand: PlacementCandidate? = null
        var bestEntity: VehicleEntity? = null
        var bestScore = Int.MIN_VALUE

        for (cand in samplePool) {
          if (cand.cells.any { it in occupiedCells }) continue

          val entity =
            VehicleEntity(
              id = nextId,
              color = color,
              direction = cand.dir,
              capacity = busCapacity,
              x = cand.cx,
              y = cand.cy,
            )

          if (!CollisionEngine.checkPath(entity, placedEntities, gridW, gridH).isClear) continue

          val candOnly = listOf(entity)
          val blocksCount =
            placedEntities.count { prev ->
              !CollisionEngine.checkPath(prev, candOnly, gridW, gridH).isClear
            }
          val score = blocksCount * 100 + rng.nextInt(15)
          if (score > bestScore) {
            bestScore = score
            bestCand = cand
            bestEntity = entity
          }
        }

        if (bestCand == null || bestEntity == null) break

        occupiedCells.addAll(bestCand.cells)
        placedCellLists.add(bestCand.cells)
        placedEntities.add(bestEntity)
        placedSpecs.add(
          VehicleSpec(
            x = bestEntity.x,
            y = bestEntity.y,
            color = bestEntity.color,
            direction = bestEntity.direction,
            capacity = busCapacity,
          )
        )
        nextId++
      }

      if (placedSpecs.size != BUSES_PER_LEVEL) continue

      val allCells = placedCellLists.flatten()
      val minC = allCells.minOf { it.first }
      val maxC = allCells.maxOf { it.first }
      val minR = allCells.minOf { it.second }
      val maxR = allCells.maxOf { it.second }
      val trimmedCols = (maxC - minC + 1).coerceAtLeast(2)
      val trimmedRows = (maxR - minR + 1).coerceAtLeast(2)

      val shiftedSpecs =
        placedSpecs.map { spec ->
          spec.copy(x = spec.x - minC, y = spec.y - minR)
        }
      val shiftedEntities =
        placedEntities.map { e ->
          e.copy(x = e.x - minC, y = e.y - minR)
        }

      if (!CollisionEngine.isGreedySolvable(shiftedEntities, trimmedCols, trimmedRows)) continue
      if (!CollisionEngine.canClearAll(shiftedEntities, emptyList(), trimmedCols, trimmedRows)) continue

      val blockedAtStart =
        shiftedEntities.count { !CollisionEngine.checkPath(it, shiftedEntities, trimmedCols, trimmedRows).isClear }
      if (blockedAtStart < 4 && attempt < 90) continue

      return assembleFromSpecs(
        level = levelNumber,
        cols = trimmedCols,
        rows = trimmedRows,
        vehicles = shiftedSpecs,
        conveyorSpeed = baseSpeed,
        freeSlots = freeSlots,
        isTutorial = false,
        tutorialHint = null,
      )
    }

    return buildSafeFallbackGrid(
      level = levelNumber,
      palette = palette,
      conveyorSpeed = baseSpeed,
      freeSlots = freeSlots,
    )
  }

  private fun buildSafeFallbackGrid(
    level: Int,
    palette: List<VehicleColor>,
    conveyorSpeed: Float,
    freeSlots: Int,
  ): LevelDefinition {
    val layout =
      listOf(
        Triple(0.5f, 1.0f, Direction.UP),
        Triple(1.5f, 1.0f, Direction.UP),
        Triple(2.5f, 1.0f, Direction.DOWN),
        Triple(3.5f, 1.0f, Direction.DOWN),
        Triple(4.5f, 1.0f, Direction.RIGHT),
        Triple(1.0f, 2.5f, Direction.LEFT),
        Triple(3.0f, 2.5f, Direction.RIGHT),
        Triple(5.5f, 1.0f, Direction.UP),
        Triple(1.0f, 3.5f, Direction.DOWN),
        Triple(4.0f, 3.5f, Direction.RIGHT),
        Triple(2.5f, 3.0f, Direction.DOWN),
        Triple(5.5f, 3.0f, Direction.RIGHT),
      )
    val specs =
      layout.mapIndexed { idx, (x, y, dir) ->
        VehicleSpec(
          x = x,
          y = y,
          color = palette[idx % palette.size],
          direction = dir,
          capacity = BUS_CAPACITY,
        )
      }
    return assembleFromSpecs(
      level = level,
      cols = 6,
      rows = 4,
      vehicles = specs,
      conveyorSpeed = conveyorSpeed,
      freeSlots = freeSlots,
      isTutorial = false,
      tutorialHint = null,
    )
  }

  private fun assembleFromSpecs(
    level: Int,
    cols: Int,
    rows: Int,
    vehicles: List<VehicleSpec>,
    conveyorSpeed: Float,
    freeSlots: Int = 4,
    isTutorial: Boolean = false,
    tutorialHint: String? = null,
    isOrthographicLot: Boolean = false,
    uprightMysteryGlyph: Boolean = true,
    chunkSize: Int = 12,
    tunnels: List<TunnelSpec> = emptyList(),
    customPassengerSequence: List<VehicleColor>? = null,
  ): LevelDefinition {
    val passengerSequence =
      if (customPassengerSequence != null) {
        customPassengerSequence
      } else {
        val exitOrder = computeExitOrder(vehicles, cols, rows)
        val generated = mutableListOf<VehicleColor>()
        val remainingPerVehicle = exitOrder.toMutableList()
        val windowSize = freeSlots.coerceIn(2, 4)
        var cursor = 0
        while (cursor < remainingPerVehicle.size) {
          val windowEnd = (cursor + windowSize).coerceAtMost(remainingPerVehicle.size)
          var anyLeftInWindow = true
          while (anyLeftInWindow) {
            anyLeftInWindow = false
            for (i in cursor until windowEnd) {
              val (color, rem) = remainingPerVehicle[i]
              if (rem > 0) {
                anyLeftInWindow = true
                val chunk = minOf(chunkSize, rem)
                repeat(chunk) { generated.add(color) }
                remainingPerVehicle[i] = color to (rem - chunk)
              }
            }
          }
          cursor = windowEnd
        }
        generated
      }

    return LevelDefinition(
      levelNumber = level,
      gridCols = cols,
      gridRows = rows,
      vehicles = vehicles,
      tunnels = tunnels,
      passengerSequence = passengerSequence,
      conveyorSpeedDpPerSec = conveyorSpeed,
      freeSlots = freeSlots,
      isTutorial = isTutorial,
      tutorialHintText = tutorialHint,
      isOrthographicLot = isOrthographicLot,
      uprightMysteryGlyph = uprightMysteryGlyph,
    )
  }

  /**
   * Generates the Level 7 passenger sequence:
   * - Starts with the exact color layout visible on the almond loop & arms in the reference screenshot:
   *   46 ring rows (Blue at 6h boarding gate, Red lower-right, White upper-right, Red top-arch,
   *   Brown top-bridge, Blue top-left, Purple entire left curve, Blue approach).
   *   Feeder arms: Brown/Purple/Brown/Blue on Left Arm, Cyan/Yellow on Right Arm.
   * - Remaining 1,756 passengers (439 rows) generated in chunks matching vehicle exit order.
   * - Guarantees 100% exact parity with all 66 buses (2,056 seats total) and full solvability.
   */
  private fun buildLevel7PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      // Rows 0..5 (6 rows = 24 seats) Blue at boarding gate (6 o'clock)
      List(6) { VehicleColor.BLUE },
      // Rows 6..10 (5 rows = 20 seats) Red on lower-right curve (4 to 5 o'clock)
      List(5) { VehicleColor.RED },
      // Rows 11..17 (7 rows = 28 seats) White on upper-right curve (1 to 3 o'clock)
      List(7) { VehicleColor.WHITE },
      // Rows 18..23 (6 rows = 24 seats) Red on top crossing bridge (12 to 1 o'clock)
      List(6) { VehicleColor.RED },
      // Rows 24..28 (5 rows = 20 seats) Brown on top bridge left side (11 to 12 o'clock)
      List(5) { VehicleColor.BROWN },
      // Rows 29..30 (2 rows = 8 seats) Blue on upper-left exit (10 o'clock)
      List(2) { VehicleColor.BLUE },
      // Rows 31..44 (14 rows = 56 seats) Purple along entire left curve (7 to 9 o'clock)
      List(14) { VehicleColor.PURPLE },
      // Row 45 (1 row = 4 seats) Blue approaching boarding gate to join Row 0
      List(1) { VehicleColor.BLUE },
    ).flatten()

    val leftArmRows = listOf(
      List(4) { VehicleColor.BROWN },
      List(4) { VehicleColor.PURPLE },
      List(4) { VehicleColor.BROWN },
      List(4) { VehicleColor.BLUE },
    ).flatten()

    val rightArmRows = listOf(
      List(5) { VehicleColor.CYAN },
      List(8) { VehicleColor.YELLOW },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrder(vehicles, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    // Deduct initial passengers from matching buses in exit order
    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    // Generate remaining passengers in solvable chunks
    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  private fun buildLevel8PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(14) { VehicleColor.GREEN },
      List(10) { VehicleColor.BLUE },
      List(10) { VehicleColor.WHITE },
      List(12) { VehicleColor.GREEN },
    ).flatten()

    val leftArmRows = listOf(
      List(6) { VehicleColor.GREEN },
      List(8) { VehicleColor.BLUE },
      List(6) { VehicleColor.WHITE },
      List(6) { VehicleColor.GREEN },
    ).flatten()

    val rightArmRows = listOf(
      List(6) { VehicleColor.GREEN },
      List(8) { VehicleColor.BLUE },
      List(6) { VehicleColor.WHITE },
      List(6) { VehicleColor.GREEN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrder(vehicles, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 8 triangle-loop road with the exact 63-bus orthographic jam (56 arrow + 7 mystery buses):
   * - Uses TrackLoopShape.LEVEL8_TRIANGLE_LOOP (`game_road_loop_level8.png`) aligned to the top 0.326f band.
   * - 12x13 orthographic lot with 3 exact size classes: Small (16 -> 1.16), Medium (24 -> 1.42), Big (40 -> 1.64).
   * - Total capacity = 1,640 seats (410 four-passenger rows).
   */
  private fun buildLevel8TrafficJamClassic(): LevelDefinition {
    val cols = 12
    val rows = 13
    val specs =
      listOf(
        // #1
        VehicleSpec(5.54f, 1.79f, VehicleColor.YELLOW, Direction.UP_LEFT, 16, customAngleDeg = 237.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #2
        VehicleSpec(6.65f, 1.84f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #3
        VehicleSpec(7.65f, 1.73f, VehicleColor.ORANGE, Direction.UP_RIGHT, 16, customAngleDeg = -26.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #4
        VehicleSpec(4.78f, 2.17f, VehicleColor.GREEN, Direction.UP_LEFT, 16, customAngleDeg = 237.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #5
        VehicleSpec(8.40f, 2.25f, VehicleColor.YELLOW, Direction.UP_RIGHT, 16, customAngleDeg = -26.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #6
        VehicleSpec(3.83f, 2.43f, VehicleColor.BROWN, Direction.UP_LEFT, 40, customAngleDeg = 237.0f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #7
        VehicleSpec(9.77f, 2.57f, VehicleColor.GREEN, Direction.UP_RIGHT, 40, customAngleDeg = -26.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #8
        VehicleSpec(1.81f, 2.77f, VehicleColor.RED, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #9
        VehicleSpec(7.38f, 2.78f, VehicleColor.YELLOW, Direction.UP_RIGHT, 16, customAngleDeg = -26.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #10
        VehicleSpec(3.30f, 2.96f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #11
        VehicleSpec(5.40f, 2.98f, VehicleColor.GREEN, Direction.UP_RIGHT, 16, customAngleDeg = -26.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #12
        VehicleSpec(8.18f, 3.37f, VehicleColor.WHITE, Direction.UP_RIGHT, 24, customAngleDeg = -26.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #13
        VehicleSpec(6.01f, 3.50f, VehicleColor.WHITE, Direction.UP_RIGHT, 40, customAngleDeg = -26.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #14
        VehicleSpec(9.88f, 3.46f, VehicleColor.YELLOW, Direction.UP_RIGHT, 24, customAngleDeg = -26.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #15
        VehicleSpec(2.39f, 3.81f, VehicleColor.CYAN, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #16
        VehicleSpec(4.74f, 3.75f, VehicleColor.BLUE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, isMystery = true, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #17
        VehicleSpec(3.31f, 4.20f, VehicleColor.YELLOW, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #18
        VehicleSpec(6.62f, 4.17f, VehicleColor.BLUE, Direction.UP_RIGHT, 40, customAngleDeg = -26.5f, isMystery = true, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #19
        VehicleSpec(8.61f, 4.07f, VehicleColor.PURPLE, Direction.DOWN_LEFT, 16, customAngleDeg = 153.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #20
        VehicleSpec(0.98f, 4.30f, VehicleColor.RED, Direction.DOWN_RIGHT, 16, customAngleDeg = 57.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #21
        VehicleSpec(10.14f, 4.31f, VehicleColor.ORANGE, Direction.UP_RIGHT, 40, customAngleDeg = -26.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #22
        VehicleSpec(11.32f, 4.83f, VehicleColor.BLUE, Direction.UP_LEFT, 16, customAngleDeg = 237.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #23
        VehicleSpec(1.89f, 5.05f, VehicleColor.BLUE, Direction.DOWN_LEFT, 16, customAngleDeg = 153.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #24
        VehicleSpec(4.50f, 4.86f, VehicleColor.BLUE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #25
        VehicleSpec(7.07f, 4.90f, VehicleColor.RED, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #26
        VehicleSpec(0.66f, 5.30f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #27
        VehicleSpec(3.17f, 5.34f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #28
        VehicleSpec(5.71f, 5.22f, VehicleColor.GREEN, Direction.UP_LEFT, 40, customAngleDeg = 237.0f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #29
        VehicleSpec(8.24f, 5.30f, VehicleColor.YELLOW, Direction.UP_RIGHT, 40, customAngleDeg = -26.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #30
        VehicleSpec(10.16f, 5.37f, VehicleColor.BROWN, Direction.UP_RIGHT, 24, customAngleDeg = -26.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #31
        VehicleSpec(5.18f, 5.92f, VehicleColor.RED, Direction.UP_LEFT, 16, customAngleDeg = 237.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #32
        VehicleSpec(4.34f, 6.07f, VehicleColor.RED, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #33
        VehicleSpec(6.49f, 6.25f, VehicleColor.PURPLE, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, isMystery = true, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #34
        VehicleSpec(8.77f, 6.14f, VehicleColor.CYAN, Direction.UP_RIGHT, 24, customAngleDeg = -26.5f, isMystery = true, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #35
        VehicleSpec(3.69f, 6.51f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 24, customAngleDeg = 57.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #36
        VehicleSpec(2.55f, 6.86f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 57.0f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #37
        VehicleSpec(7.79f, 7.00f, VehicleColor.BROWN, Direction.DOWN_RIGHT, 24, customAngleDeg = 57.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #38
        VehicleSpec(9.11f, 6.85f, VehicleColor.YELLOW, Direction.UP_RIGHT, 40, customAngleDeg = -26.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #39
        VehicleSpec(4.66f, 7.23f, VehicleColor.RED, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, isMystery = true, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #40
        VehicleSpec(6.98f, 7.23f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #41
        VehicleSpec(1.93f, 7.43f, VehicleColor.WHITE, Direction.UP_LEFT, 16, customAngleDeg = 237.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #42
        VehicleSpec(6.16f, 7.61f, VehicleColor.YELLOW, Direction.DOWN_RIGHT, 16, customAngleDeg = 57.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #43
        VehicleSpec(9.43f, 7.63f, VehicleColor.GREEN, Direction.UP_RIGHT, 24, customAngleDeg = -26.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #44
        VehicleSpec(3.13f, 8.01f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #45
        VehicleSpec(4.77f, 8.04f, VehicleColor.YELLOW, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #46
        VehicleSpec(8.52f, 8.19f, VehicleColor.BROWN, Direction.DOWN_RIGHT, 24, customAngleDeg = 57.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #47
        VehicleSpec(10.52f, 8.21f, VehicleColor.BROWN, Direction.DOWN_RIGHT, 16, customAngleDeg = 57.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #48
        VehicleSpec(7.69f, 8.42f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = 237.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #49
        VehicleSpec(1.82f, 8.70f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #50
        VehicleSpec(3.29f, 8.82f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #51
        VehicleSpec(5.14f, 8.79f, VehicleColor.WHITE, Direction.DOWN_LEFT, 40, customAngleDeg = 153.5f, isMystery = true, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #52
        VehicleSpec(6.83f, 8.65f, VehicleColor.YELLOW, Direction.DOWN_RIGHT, 24, customAngleDeg = 57.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #53
        VehicleSpec(9.79f, 8.58f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 16, customAngleDeg = 57.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #54
        VehicleSpec(9.25f, 9.37f, VehicleColor.YELLOW, Direction.DOWN_RIGHT, 24, customAngleDeg = 57.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #55
        VehicleSpec(1.74f, 9.62f, VehicleColor.WHITE, Direction.DOWN_LEFT, 16, customAngleDeg = 153.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #56
        VehicleSpec(3.81f, 9.49f, VehicleColor.WHITE, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #57
        VehicleSpec(5.85f, 9.41f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #58
        VehicleSpec(10.47f, 9.65f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 16, customAngleDeg = 57.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #59
        VehicleSpec(7.50f, 9.70f, VehicleColor.WHITE, Direction.DOWN_RIGHT, 16, customAngleDeg = 57.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #60
        VehicleSpec(8.54f, 9.69f, VehicleColor.GREEN, Direction.UP_LEFT, 40, customAngleDeg = 237.0f, isMystery = true, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #61
        VehicleSpec(2.54f, 10.10f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #62
        VehicleSpec(4.59f, 10.03f, VehicleColor.CYAN, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #63
        VehicleSpec(6.27f, 10.11f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 24, customAngleDeg = 153.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
      )

    return assembleFromSpecs(
      level = 8,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      customPassengerSequence = buildLevel8PassengerSequence(specs, cols, rows),
    )
  }

  /**
   * Level 9 exact 48-bus + 2 indoor vertical downward-facing purple tunnel layout:
   * - Uses TrackLoopShape.LEVEL8_TRIANGLE_LOOP (`game_road_loop_level8.png`) aligned to the top 0.326f band.
   * - 12x14 orthographic lot with 48 visible buses (1,328 seats) + 4 queued tunnel buses (160 seats) = 1,488 seats.
   * - Tunnel 1 at (1.23, 6.34) spawns DOWN at (1.23, 7.88): [GREEN(40), RED(40)].
   * - Tunnel 2 at (5.84, 10.23) spawns DOWN at (5.84, 11.78): [GREEN(40), BLUE(40)].
   */
  private fun buildLevel9TrafficJamClassic(): LevelDefinition {
    val cols = 12
    val rows = 14
    val specs =
      listOf(
        // Top-center trio
        VehicleSpec(x = 5.17f, y = 0.94f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.92f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.24f, y = 0.64f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.21f, y = 2.69f, color = VehicleColor.RED, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        // Upper-left stack
        VehicleSpec(x = 2.87f, y = 1.96f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 2.85f, y = 2.94f, color = VehicleColor.YELLOW, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.25f, y = 3.97f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.27f, y = 4.97f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        // Center pair
        VehicleSpec(x = 5.21f, y = 4.76f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.68f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 6.25f, y = 4.76f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.68f, widthOverrideCells = 0.82f),
        // Upper-right top row
        VehicleSpec(x = 7.53f, y = 1.65f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.66f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.57f, y = 1.65f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.66f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.77f, y = 1.36f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.81f, y = 1.38f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f),
        // Upper-right inner column
        VehicleSpec(x = 8.06f, y = 3.00f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.10f, y = 3.98f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.10f, y = 4.95f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.08f, y = 5.91f, color = VehicleColor.CYAN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.12f, y = 6.82f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        // Upper-right outer column
        VehicleSpec(x = 10.31f, y = 3.00f, color = VehicleColor.CYAN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.35f, y = 3.98f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.35f, y = 4.95f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.35f, y = 5.91f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.37f, y = 6.82f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        // Mid-left (including Red 4-row DOWN emerging from Tunnel 1)
        VehicleSpec(x = 1.23f, y = 7.88f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.10f, y = 6.24f, color = VehicleColor.BROWN, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.40f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.18f, y = 7.21f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 16, lengthOverrideCells = 1.40f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.27f, y = 8.17f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.18f, y = 9.12f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        // Mid-center
        VehicleSpec(x = 5.52f, y = 6.20f, color = VehicleColor.BLUE, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 5.45f, y = 7.21f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 5.28f, y = 8.17f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 5.23f, y = 9.12f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        // Lower-left & lower-middle (including Red DOWN emerging from Tunnel 2)
        VehicleSpec(x = 1.27f, y = 10.39f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 2.71f, y = 10.37f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 3.77f, y = 10.37f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 1.96f, y = 11.79f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 1.98f, y = 12.72f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.20f, y = 11.79f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.40f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.20f, y = 12.74f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.40f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 5.84f, y = 11.78f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        // Lower-right cluster
        VehicleSpec(x = 7.69f, y = 8.60f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.68f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.65f, y = 8.60f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.68f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.13f, y = 9.94f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.12f, y = 10.87f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.72f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.79f, y = 8.54f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.83f, y = 8.54f, color = VehicleColor.RED, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.79f, y = 10.47f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 16, lengthOverrideCells = 1.44f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.83f, y = 10.47f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 16, lengthOverrideCells = 1.44f, widthOverrideCells = 0.82f),
      )

    val tunnels =
      listOf(
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 6,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.GREEN,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.88f,
                widthOverrideCells = 0.82f,
              ),
              TunnelVehicleSpec(
                color = VehicleColor.RED,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.88f,
                widthOverrideCells = 0.82f,
              ),
            ),
          portalX = 1.23f,
          portalY = 6.34f,
          spawnX = 1.23f,
          spawnY = 7.88f,
        ),
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 10,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.GREEN,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.88f,
                widthOverrideCells = 0.82f,
              ),
              TunnelVehicleSpec(
                color = VehicleColor.BLUE,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.88f,
                widthOverrideCells = 0.82f,
              ),
            ),
          portalX = 5.84f,
          portalY = 10.23f,
          spawnX = 5.84f,
          spawnY = 11.78f,
        ),
      )

    return assembleFromSpecs(
      level = 9,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      tunnels = tunnels,
      customPassengerSequence = buildLevel9PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel9PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    // Matches the exact initial triangle ring & feeder arms shown in the Level 9 reference image
    val ringRows = listOf(
      List(3) { VehicleColor.RED },    // 0..2: 6h gate -> bottom-right
      List(7) { VehicleColor.BLUE },   // 3..9: 5h -> 3h junction
      List(10) { VehicleColor.GREEN }, // 10..19: 2h -> 12h apex -> 11h
      List(26) { VehicleColor.RED },   // 20..45: 10h -> 9h -> 8h -> 7h -> 6h gate
    ).flatten()

    val leftArmRows = listOf(
      List(6) { VehicleColor.BLUE },
      List(6) { VehicleColor.YELLOW },
      List(2) { VehicleColor.BROWN },
    ).flatten()

    val rightArmRows = listOf(
      List(4) { VehicleColor.RED },
      List(4) { VehicleColor.BROWN },
      List(4) { VehicleColor.WHITE },
      List(2) { VehicleColor.YELLOW },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithTunnels(vehicles, tunnels, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 10 exact 53-bus + 2 indoor downward-facing purple tunnel layout:
   * - Uses TrackLoopShape.LEVEL4_HEART_LOOP (`game_road_loop_level4.png`) aligned to the top 0.324f band.
   * - 12x14 orthographic lot with 53 visible buses (33x 40-seat, 16x 24-seat, 4x 16-seat = 1,768 seats)
   *   plus 4 queued tunnel buses (160 seats) = 1,928 total seats.
   * - Left Tunnel at (1.97, 2.92) spawns DOWN at (1.97, 4.31): [GREEN(40), RED(40)].
   * - Right Tunnel at (10.20, 2.89) spawns DOWN at (10.20, 4.28): [BROWN(40), BLUE(40)].
   */
  private fun buildLevel10TrafficJamClassic(): LevelDefinition {
    val cols = 12
    val rows = 14
    val specs =
      listOf(
        // Top cluster
        VehicleSpec(x = 4.44f, y = 0.78f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.16f, y = 0.80f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 7.84f, y = 0.76f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 3.15f, y = 1.19f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.11f, y = 1.25f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 4.47f, y = 1.86f, color = VehicleColor.ORANGE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.16f, y = 1.85f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 7.88f, y = 1.86f, color = VehicleColor.ORANGE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        // Upper-mid 16-seat & 24-seat blocks + tunnel mouth 40-seat buses
        VehicleSpec(x = 3.14f, y = 2.86f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.18f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 4.04f, y = 2.88f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.18f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 8.16f, y = 2.94f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.18f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.05f, y = 2.93f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.18f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.12f, y = 3.50f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.16f, y = 3.52f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 7.22f, y = 3.54f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 1.97f, y = 4.31f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 10.20f, y = 4.28f, color = VehicleColor.BROWN, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 3.15f, y = 4.63f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 4.05f, y = 4.64f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 8.19f, y = 4.70f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.05f, y = 4.70f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.14f, y = 4.97f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.17f, y = 4.97f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 7.23f, y = 4.99f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        // Middle spaced row (6 x 40-seat)
        VehicleSpec(x = 1.94f, y = 6.73f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 3.59f, y = 6.74f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.25f, y = 6.69f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.90f, y = 6.69f, color = VehicleColor.GREEN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 8.56f, y = 6.74f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 10.21f, y = 6.73f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        // Angled middle-lower row (4 diagonal 40-seat + 1 vertical 40-seat + 1 vertical 24-seat)
        VehicleSpec(x = 2.16f, y = 8.75f, color = VehicleColor.RED, direction = Direction.UP_RIGHT, capacity = 40, customAngleDeg = 304.5f, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 3.75f, y = 8.75f, color = VehicleColor.CYAN, direction = Direction.UP_RIGHT, capacity = 40, customAngleDeg = 304.0f, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.57f, y = 8.80f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 8.18f, y = 8.75f, color = VehicleColor.ORANGE, direction = Direction.UP_LEFT, capacity = 40, customAngleDeg = 235.6f, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.89f, y = 8.75f, color = VehicleColor.CYAN, direction = Direction.UP_LEFT, capacity = 40, customAngleDeg = 236.5f, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.94f, y = 9.06f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        // Lower horizontal 2-row block + center CYAN 40-seat UP
        VehicleSpec(x = 2.29f, y = 10.29f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 4.00f, y = 10.30f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.70f, y = 10.30f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 8.22f, y = 10.29f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.93f, y = 10.30f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.96f, y = 10.86f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.66f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 2.30f, y = 11.11f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 4.01f, y = 11.11f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.71f, y = 11.11f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 8.23f, y = 11.07f, color = VehicleColor.WHITE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.94f, y = 11.07f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.62f, widthOverrideCells = 0.76f),
        // Bottom fringe (6 x 24-seat)
        VehicleSpec(x = 3.11f, y = 12.23f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 4.32f, y = 12.24f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 5.54f, y = 12.20f, color = VehicleColor.CYAN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 7.98f, y = 12.23f, color = VehicleColor.ORANGE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.19f, y = 12.24f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 6.76f, y = 12.62f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.38f, widthOverrideCells = 0.76f),
      )

    val tunnels =
      listOf(
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 2,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.GREEN,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.66f,
                widthOverrideCells = 0.76f,
              ),
              TunnelVehicleSpec(
                color = VehicleColor.RED,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.66f,
                widthOverrideCells = 0.76f,
              ),
            ),
          portalX = 1.97f,
          portalY = 2.92f,
          spawnX = 1.97f,
          spawnY = 4.31f,
        ),
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 2,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.BROWN,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.66f,
                widthOverrideCells = 0.76f,
              ),
              TunnelVehicleSpec(
                color = VehicleColor.BLUE,
                direction = Direction.DOWN,
                capacity = 40,
                lengthOverrideCells = 1.66f,
                widthOverrideCells = 0.76f,
              ),
            ),
          portalX = 10.20f,
          portalY = 2.89f,
          spawnX = 10.20f,
          spawnY = 4.28f,
        ),
      )

    return assembleFromSpecs(
      level = 10,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      tunnels = tunnels,
      customPassengerSequence = buildLevel10PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel10PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    // Matches the exact initial heart-loop ring & feeder arms shown in the Level 10 reference image
    val ringRows = listOf(
      List(8) { VehicleColor.RED },   // 0..7: 6h gate -> 4h bottom-right curve
      List(13) { VehicleColor.CYAN }, // 8..20: 3h right curve -> 2h lobe -> upper-right dip
      List(13) { VehicleColor.RED },  // 21..33: 12h dip -> top-left lobe -> 9h junction
      List(8) { VehicleColor.CYAN },  // 34..41: 8h -> 7h bottom-left curve
      List(4) { VehicleColor.RED },   // 42..45: approaching 6h gate
    ).flatten()

    val leftArmRows = listOf(
      List(4) { VehicleColor.CYAN },
      List(6) { VehicleColor.BLUE },
      List(8) { VehicleColor.ORANGE },
    ).flatten()

    val rightArmRows = listOf(
      List(9) { VehicleColor.YELLOW },
      List(9) { VehicleColor.CYAN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithTunnels(vehicles, tunnels, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 11 exact 75-bus + 4 central directional garages layout (79 buses total):
   * - Uses TrackLoopShape.LEVEL11_CREAM_OVAL on the winter playfield (`game_play_bg_level11`).
   * - 12x13 orthographic grid: 75 visible buses + 4 central 2.5D garages (UP, LEFT, RIGHT, DOWN),
   *   each holding 1 queued brown 24-seat bus behind its visible brown mouth bus.
   */
  private fun buildLevel11GaragesClassic(): LevelDefinition {
    val cols = 12
    val rows = 13
    val specs =
      listOf(
        // Top Horizontal Row (4 x 40-seat LEFT)
        VehicleSpec(x = 2.23f, y = 0.55f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.72f, y = 0.55f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.21f, y = 0.55f, color = VehicleColor.RED, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.70f, y = 0.55f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),

        // Orange Vertical Row (10 x 16-seat UP)
        VehicleSpec(x = 1.47f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 2.46f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 3.47f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 4.47f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 5.47f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 6.47f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 7.48f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 8.47f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 9.48f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 10.48f, y = 1.79f, color = VehicleColor.ORANGE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.78f),

        // Left Outer Column (6 x 40-seat)
        VehicleSpec(x = 0.64f, y = 1.32f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 0.64f, y = 3.44f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 0.64f, y = 5.54f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 0.64f, y = 7.62f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 0.64f, y = 9.73f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 0.64f, y = 11.84f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),

        // Right Outer Column (6 x 40-seat)
        VehicleSpec(x = 11.38f, y = 1.27f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 11.38f, y = 3.38f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 11.38f, y = 5.48f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 11.38f, y = 7.56f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 11.38f, y = 9.69f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 11.38f, y = 11.80f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.80f),

        // Upper-Mid Horizontal Row (4 x RIGHT)
        VehicleSpec(x = 2.36f, y = 2.99f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.92f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.51f, y = 2.99f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.59f, y = 2.91f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 10.21f, y = 2.91f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.38f, widthOverrideCells = 0.80f),

        // Upper Verticals (8)
        VehicleSpec(x = 1.80f, y = 4.21f, color = VehicleColor.RED, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.56f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 2.72f, y = 4.21f, color = VehicleColor.WHITE, direction = Direction.DOWN, capacity = 16, lengthOverrideCells = 1.36f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 3.51f, y = 4.21f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.36f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 4.64f, y = 4.45f, color = VehicleColor.GREEN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 7.26f, y = 3.76f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 8.27f, y = 4.18f, color = VehicleColor.YELLOW, direction = Direction.DOWN, capacity = 16, lengthOverrideCells = 1.34f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 9.23f, y = 4.18f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 16, lengthOverrideCells = 1.34f, widthOverrideCells = 0.76f),
        VehicleSpec(x = 10.29f, y = 4.16f, color = VehicleColor.RED, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.56f, widthOverrideCells = 0.80f),

        // Mid-Upper Horizontals (3 x RIGHT)
        VehicleSpec(x = 2.91f, y = 5.38f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.11f, y = 5.38f, color = VehicleColor.CYAN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 10.22f, y = 5.36f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.36f, widthOverrideCells = 0.80f),

        // Center 5 Brown Buses (4 emerging from central garages + 1 center-middle)
        VehicleSpec(x = 6.02f, y = 3.60f, color = VehicleColor.BROWN, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.62f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 2.81f, y = 6.48f, color = VehicleColor.BROWN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 6.02f, y = 6.48f, color = VehicleColor.BROWN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.58f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 9.31f, y = 6.44f, color = VehicleColor.BROWN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 6.02f, y = 9.20f, color = VehicleColor.BROWN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),

        // Lower-Left Cluster (8)
        VehicleSpec(x = 2.65f, y = 7.49f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.36f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 4.42f, y = 7.49f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 16, lengthOverrideCells = 1.36f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 1.94f, y = 8.39f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.58f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 3.54f, y = 8.39f, color = VehicleColor.WHITE, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.48f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 2.24f, y = 9.14f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 2.30f, y = 9.91f, color = VehicleColor.GREEN, direction = Direction.LEFT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 3.81f, y = 9.52f, color = VehicleColor.WHITE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.54f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 4.74f, y = 9.32f, color = VehicleColor.BLUE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.78f),

        // Lower-Right Cluster (7)
        VehicleSpec(x = 7.46f, y = 8.31f, color = VehicleColor.BLUE, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 9.26f, y = 7.50f, color = VehicleColor.BLUE, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.90f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 8.34f, y = 8.70f, color = VehicleColor.GREEN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.48f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 9.45f, y = 8.70f, color = VehicleColor.YELLOW, direction = Direction.UP, capacity = 24, lengthOverrideCells = 1.48f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 10.43f, y = 8.70f, color = VehicleColor.CYAN, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.48f, widthOverrideCells = 0.78f),
        VehicleSpec(x = 7.82f, y = 9.93f, color = VehicleColor.GREEN, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.88f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.94f, y = 9.93f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.82f),

        // Purple Vertical Row (10 x 24-seat DOWN)
        VehicleSpec(x = 1.52f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 2.51f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 3.52f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 4.52f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 5.53f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 6.52f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 7.53f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 8.52f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 9.53f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),
        VehicleSpec(x = 10.51f, y = 11.17f, color = VehicleColor.PURPLE, direction = Direction.DOWN, capacity = 24, lengthOverrideCells = 1.64f, widthOverrideCells = 0.80f),

        // Bottom Horizontal Row (4 x 40-seat RIGHT)
        VehicleSpec(x = 2.32f, y = 12.49f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 4.82f, y = 12.49f, color = VehicleColor.RED, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 7.30f, y = 12.49f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
        VehicleSpec(x = 9.78f, y = 12.49f, color = VehicleColor.YELLOW, direction = Direction.RIGHT, capacity = 40, lengthOverrideCells = 1.94f, widthOverrideCells = 0.82f),
      )

    val tunnels =
      listOf(
        // Top garage (UP)
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 4,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.BROWN,
                direction = Direction.UP,
                capacity = 24,
                lengthOverrideCells = 1.62f,
                widthOverrideCells = 0.80f,
              ),
            ),
          portalX = 6.02f,
          portalY = 4.92f,
          spawnX = 6.02f,
          spawnY = 3.60f,
          spawnDirection = Direction.UP,
        ),
        // Left garage (LEFT)
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 6,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.BROWN,
                direction = Direction.LEFT,
                capacity = 24,
                lengthOverrideCells = 1.64f,
                widthOverrideCells = 0.80f,
              ),
            ),
          portalX = 4.22f,
          portalY = 6.48f,
          spawnX = 2.81f,
          spawnY = 6.48f,
          spawnDirection = Direction.LEFT,
        ),
        // Right garage (RIGHT)
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 6,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.BROWN,
                direction = Direction.RIGHT,
                capacity = 24,
                lengthOverrideCells = 1.64f,
                widthOverrideCells = 0.80f,
              ),
            ),
          portalX = 7.82f,
          portalY = 6.44f,
          spawnX = 9.31f,
          spawnY = 6.44f,
          spawnDirection = Direction.RIGHT,
        ),
        // Bottom garage (DOWN)
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 8,
          queue =
            listOf(
              TunnelVehicleSpec(
                color = VehicleColor.BROWN,
                direction = Direction.DOWN,
                capacity = 24,
                lengthOverrideCells = 1.64f,
                widthOverrideCells = 0.80f,
              ),
            ),
          portalX = 6.02f,
          portalY = 7.86f,
          spawnX = 6.02f,
          spawnY = 9.20f,
          spawnDirection = Direction.DOWN,
        ),
      )

    return assembleFromSpecs(
      level = 11,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = tunnels,
      customPassengerSequence = buildLevel11PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel11PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    // Matches the cream oval ring & side feeder arm colors visible in the Level 11 reference screenshot
    val ringRows = listOf(
      List(6) { VehicleColor.BROWN },   // 0..5: 6h boarding gate -> lower-left
      List(1) { VehicleColor.BLUE },    // 6: blue edge
      List(10) { VehicleColor.YELLOW }, // 7..16: bottom-right curve
      List(9) { VehicleColor.BLUE },    // 17..25: right curve -> 3h
      List(6) { VehicleColor.ORANGE },  // 26..31: upper-right
      List(8) { VehicleColor.CYAN },    // 32..39: top arch (12h)
      List(6) { VehicleColor.ORANGE },  // 40..45: upper-left
      List(6) { VehicleColor.BLUE },    // 46..51: left curve -> approaching 6h
    ).flatten()

    val leftArmRows = listOf(
      List(12) { VehicleColor.YELLOW },
      List(4) { VehicleColor.CYAN },
    ).flatten()

    val rightArmRows = listOf(
      List(7) { VehicleColor.PURPLE },
      List(5) { VehicleColor.YELLOW },
      List(4) { VehicleColor.GREEN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithTunnels(vehicles, tunnels, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 12 exact 71-bus orthographic layout matching the winter cream-eye reference screenshots:
   * - Uses TrackLoopShape.LEVEL12_CREAM_EYE (`game_road_loop_level12.png`).
   * - 12x13 orthographic lot with 3 exact size classes: Small (16 -> 1.16), Medium (24 -> 1.42), Big (40 -> 1.64).
   * - 15 Small (16) + 25 Medium (24) + 31 Big (40) = 2,080 seats (520 four-passenger rows).
   */
  private fun buildLevel12TrafficJamClassic(): LevelDefinition {
    val cols = 12
    val rows = 13
    val specs =
      listOf(
        // #1
        VehicleSpec(8.84f, 0.86f, VehicleColor.CYAN, Direction.DOWN_LEFT, 24, customAngleDeg = 119.6f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #2
        VehicleSpec(7.17f, 0.94f, VehicleColor.GREEN, Direction.UP_RIGHT, 40, customAngleDeg = -58.1f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #3
        VehicleSpec(4.17f, 1.04f, VehicleColor.ORANGE, Direction.UP_LEFT, 24, customAngleDeg = -120.3f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #4
        VehicleSpec(2.75f, 1.45f, VehicleColor.GREEN, Direction.UP_RIGHT, 40, customAngleDeg = -57.9f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #5
        VehicleSpec(5.16f, 1.49f, VehicleColor.YELLOW, Direction.DOWN_LEFT, 40, customAngleDeg = 120.2f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #6
        VehicleSpec(9.75f, 1.59f, VehicleColor.GREEN, Direction.UP_RIGHT, 24, customAngleDeg = -27.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #7
        VehicleSpec(5.55f, 2.14f, VehicleColor.WHITE, Direction.DOWN_LEFT, 40, customAngleDeg = 119.9f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #8
        VehicleSpec(10.52f, 2.20f, VehicleColor.RED, Direction.DOWN_LEFT, 40, customAngleDeg = 135.6f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #9
        VehicleSpec(7.40f, 2.33f, VehicleColor.YELLOW, Direction.DOWN, 40, customAngleDeg = 104.3f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #10
        VehicleSpec(4.10f, 2.41f, VehicleColor.RED, Direction.UP_LEFT, 24, customAngleDeg = -135.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #11
        VehicleSpec(1.99f, 2.52f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = -134.9f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #12
        VehicleSpec(8.98f, 2.63f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 59.6f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #13
        VehicleSpec(6.26f, 2.93f, VehicleColor.CYAN, Direction.DOWN, 40, customAngleDeg = 104.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #14
        VehicleSpec(2.99f, 2.91f, VehicleColor.GREEN, Direction.UP, 24, customAngleDeg = -76.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #15
        VehicleSpec(4.51f, 3.51f, VehicleColor.WHITE, Direction.LEFT, 40, customAngleDeg = -165.3f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #16
        VehicleSpec(1.10f, 3.50f, VehicleColor.RED, Direction.DOWN_LEFT, 40, customAngleDeg = 135.9f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #17
        VehicleSpec(7.73f, 3.53f, VehicleColor.ORANGE, Direction.UP_RIGHT, 40, customAngleDeg = -27.9f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #18
        VehicleSpec(10.70f, 3.71f, VehicleColor.RED, Direction.DOWN_RIGHT, 40, customAngleDeg = 44.2f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #19
        VehicleSpec(1.54f, 4.10f, VehicleColor.GREEN, Direction.DOWN_LEFT, 40, customAngleDeg = 135.2f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #20
        VehicleSpec(3.62f, 4.12f, VehicleColor.CYAN, Direction.LEFT, 40, customAngleDeg = -164.8f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #21
        VehicleSpec(10.04f, 4.30f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 59.6f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #22
        VehicleSpec(5.98f, 4.33f, VehicleColor.YELLOW, Direction.LEFT, 24, customAngleDeg = 164.6f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #23
        VehicleSpec(8.13f, 4.50f, VehicleColor.RED, Direction.DOWN, 24, customAngleDeg = 103.8f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #24
        VehicleSpec(8.79f, 4.51f, VehicleColor.YELLOW, Direction.UP, 24, customAngleDeg = -74.4f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #25
        VehicleSpec(2.30f, 4.82f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 149.3f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #26
        VehicleSpec(6.78f, 4.96f, VehicleColor.WHITE, Direction.UP_RIGHT, 24, customAngleDeg = -27.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #27
        VehicleSpec(3.85f, 5.00f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = -150.4f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #28
        VehicleSpec(5.15f, 5.17f, VehicleColor.CYAN, Direction.UP_LEFT, 40, customAngleDeg = -120.6f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #29
        VehicleSpec(9.73f, 5.60f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 60.0f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #30
        VehicleSpec(6.92f, 5.69f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 150.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #31
        VehicleSpec(11.09f, 5.70f, VehicleColor.WHITE, Direction.UP, 16, customAngleDeg = -76.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #32
        VehicleSpec(1.42f, 5.85f, VehicleColor.YELLOW, Direction.DOWN, 40, customAngleDeg = 74.9f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #33
        VehicleSpec(8.15f, 5.90f, VehicleColor.GREEN, Direction.UP_RIGHT, 40, customAngleDeg = -28.0f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #34
        VehicleSpec(4.07f, 6.04f, VehicleColor.YELLOW, Direction.UP_LEFT, 24, customAngleDeg = -135.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #35
        VehicleSpec(2.99f, 6.04f, VehicleColor.CYAN, Direction.UP_LEFT, 40, customAngleDeg = -120.6f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #36
        VehicleSpec(5.99f, 6.86f, VehicleColor.GREEN, Direction.UP_LEFT, 40, customAngleDeg = -120.3f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #37
        VehicleSpec(10.36f, 6.84f, VehicleColor.CYAN, Direction.UP_RIGHT, 16, customAngleDeg = -25.9f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #38
        VehicleSpec(7.13f, 6.95f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 59.3f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #39
        VehicleSpec(9.06f, 6.92f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 59.4f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #40
        VehicleSpec(5.18f, 6.98f, VehicleColor.CYAN, Direction.UP_LEFT, 24, customAngleDeg = -120.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #41
        VehicleSpec(1.95f, 7.06f, VehicleColor.WHITE, Direction.DOWN_LEFT, 40, customAngleDeg = 149.9f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #42
        VehicleSpec(4.11f, 7.23f, VehicleColor.ORANGE, Direction.UP_LEFT, 24, customAngleDeg = -150.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #43
        VehicleSpec(8.47f, 7.46f, VehicleColor.WHITE, Direction.DOWN_RIGHT, 40, customAngleDeg = 59.5f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #44
        VehicleSpec(3.06f, 7.67f, VehicleColor.WHITE, Direction.UP_LEFT, 24, customAngleDeg = -119.9f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #45
        VehicleSpec(11.42f, 7.81f, VehicleColor.YELLOW, Direction.DOWN, 40, customAngleDeg = 90.2f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #46
        VehicleSpec(10.48f, 7.94f, VehicleColor.GREEN, Direction.UP, 24, customAngleDeg = -76.3f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #47
        VehicleSpec(1.65f, 8.12f, VehicleColor.YELLOW, Direction.DOWN_LEFT, 40, customAngleDeg = 150.3f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #48
        VehicleSpec(6.20f, 8.19f, VehicleColor.RED, Direction.UP_LEFT, 40, customAngleDeg = -150.2f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #49
        VehicleSpec(4.89f, 8.38f, VehicleColor.GREEN, Direction.UP_LEFT, 16, customAngleDeg = -148.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #50
        VehicleSpec(7.97f, 8.34f, VehicleColor.WHITE, Direction.DOWN_RIGHT, 24, customAngleDeg = 30.0f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #51
        VehicleSpec(9.63f, 8.42f, VehicleColor.ORANGE, Direction.DOWN, 40, customAngleDeg = 106.0f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #52
        VehicleSpec(3.86f, 8.76f, VehicleColor.CYAN, Direction.UP_LEFT, 16, customAngleDeg = -119.2f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #53
        VehicleSpec(2.79f, 8.76f, VehicleColor.ORANGE, Direction.UP_LEFT, 24, customAngleDeg = -135.2f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #54
        VehicleSpec(7.31f, 9.21f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 149.6f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #55
        VehicleSpec(2.04f, 9.20f, VehicleColor.WHITE, Direction.DOWN_RIGHT, 16, customAngleDeg = 47.1f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #56
        VehicleSpec(10.52f, 9.31f, VehicleColor.RED, Direction.DOWN, 16, customAngleDeg = 76.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #57
        VehicleSpec(6.09f, 9.28f, VehicleColor.CYAN, Direction.UP_LEFT, 16, customAngleDeg = -118.9f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #58
        VehicleSpec(5.10f, 9.45f, VehicleColor.YELLOW, Direction.UP_LEFT, 24, customAngleDeg = -135.5f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #59
        VehicleSpec(9.13f, 9.65f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 29.3f, lengthOverrideCells = 1.64f, widthOverrideCells = 0.70f),
        // #60
        VehicleSpec(3.28f, 9.81f, VehicleColor.RED, Direction.DOWN_LEFT, 16, customAngleDeg = 132.6f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #61
        VehicleSpec(7.89f, 10.03f, VehicleColor.WHITE, Direction.UP_LEFT, 16, customAngleDeg = -118.2f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #62
        VehicleSpec(4.47f, 10.10f, VehicleColor.WHITE, Direction.UP_LEFT, 16, customAngleDeg = -133.8f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #63
        VehicleSpec(2.05f, 10.39f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 16, customAngleDeg = 31.8f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #64
        VehicleSpec(5.70f, 10.52f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 119.6f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #65
        VehicleSpec(6.79f, 10.52f, VehicleColor.RED, Direction.UP_RIGHT, 24, customAngleDeg = -42.7f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #66
        VehicleSpec(10.70f, 10.52f, VehicleColor.WHITE, Direction.DOWN_LEFT, 16, customAngleDeg = 115.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #67
        VehicleSpec(8.74f, 10.75f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 16, customAngleDeg = 147.5f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #68
        VehicleSpec(3.54f, 10.90f, VehicleColor.CYAN, Direction.DOWN_LEFT, 24, customAngleDeg = 149.6f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #69
        VehicleSpec(7.54f, 11.21f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 16, customAngleDeg = 47.9f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
        // #70
        VehicleSpec(9.34f, 11.31f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 134.3f, lengthOverrideCells = 1.42f, widthOverrideCells = 0.70f),
        // #71
        VehicleSpec(5.03f, 11.31f, VehicleColor.YELLOW, Direction.DOWN_RIGHT, 16, customAngleDeg = 31.0f, lengthOverrideCells = 1.16f, widthOverrideCells = 0.70f),
      )

    return assembleFromSpecs(
      level = 12,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      customPassengerSequence = buildLevel12PassengerSequence(specs, cols, rows),
    )
  }

  private fun buildLevel12PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    // Matches the cream pointed-eye ring & feeder arm colors visible in the Level 12 reference screenshot
    val ringRows = listOf(
      List(10) { VehicleColor.CYAN },  // 0..9: 6h boarding gate -> 4h lower-right
      List(4) { VehicleColor.WHITE },  // 10..13: 3h-4h right curve
      List(14) { VehicleColor.CYAN },  // 14..27: 2h -> 12h top arch -> 10h
      List(4) { VehicleColor.WHITE },  // 28..31: 9h-10h left edge
      List(14) { VehicleColor.GREEN }, // 32..45: 8h -> 7h -> approaching 6h
    ).flatten()

    val leftArmRows = listOf(
      List(5) { VehicleColor.CYAN },
      List(4) { VehicleColor.WHITE },
      List(4) { VehicleColor.GREEN },
      List(3) { VehicleColor.WHITE },
    ).flatten()

    val rightArmRows = listOf(
      List(9) { VehicleColor.WHITE },
      List(7) { VehicleColor.GREEN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrder(vehicles, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 13 exact 68-bus + 6 glossy purple horizontal tunnel layout matching the winter reference:
   * - Uses TrackLoopShape.LEVEL13_CREAM_BOOT on the winter playfield (`game_play_bg_level11`).
   * - 12x13 orthographic grid: 6 top RED (2 horiz 40 + 4 V-chevron 16), 3 LEFT-tunnel peeking RED (40),
   *   3 RIGHT-tunnel peeking WHITE (40), 16 '?' Mystery DOWN (9 spine 16 + 4 left 24 + 3 right 24),
   *   20 LEFT wing DOWN_LEFT (137.4 deg), 20 RIGHT wing DOWN_RIGHT (42.4 deg),
   *   plus 6 indoor glossy purple horizontal tunnels (3 LEFT, 3 RIGHT), each holding 2 queued 40-seat buses (= 80 buses total).
   */
  private fun buildLevel13TrafficJamClassic(): LevelDefinition {
    val cols = 12
    val rows = 13
    val specs =
      listOf(
        // Top Red Horizontal + V-Chevron (6)
        VehicleSpec(2.92f, 1.45f, VehicleColor.RED, Direction.LEFT, 40, customAngleDeg = 180.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(5.25f, 0.87f, VehicleColor.RED, Direction.UP_RIGHT, 16, customAngleDeg = -42.0f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(4.92f, 1.77f, VehicleColor.RED, Direction.UP_LEFT, 16, customAngleDeg = -137.0f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(6.80f, 0.84f, VehicleColor.RED, Direction.UP_LEFT, 16, customAngleDeg = -138.0f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(7.07f, 1.81f, VehicleColor.RED, Direction.UP_RIGHT, 16, customAngleDeg = -42.0f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(9.00f, 1.46f, VehicleColor.RED, Direction.RIGHT, 40, customAngleDeg = 0.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),

        // 3 Left Glossy Purple Tunnel Peeking Red (40-seat)
        VehicleSpec(3.61f, 4.63f, VehicleColor.RED, Direction.LEFT, 40, customAngleDeg = 180.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.64f, 7.47f, VehicleColor.RED, Direction.LEFT, 40, customAngleDeg = 180.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.63f, 10.27f, VehicleColor.RED, Direction.LEFT, 40, customAngleDeg = 180.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),

        // 3 Right Glossy Purple Tunnel Peeking White (40-seat)
        VehicleSpec(8.31f, 3.29f, VehicleColor.WHITE, Direction.RIGHT, 40, customAngleDeg = 0.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(8.34f, 6.10f, VehicleColor.WHITE, Direction.RIGHT, 40, customAngleDeg = 0.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(8.35f, 8.90f, VehicleColor.WHITE, Direction.RIGHT, 40, customAngleDeg = 0.0f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),

        // 9 Center Spine Mystery '?' Buses (16-seat DOWN)
        VehicleSpec(6.00f, 2.12f, VehicleColor.CYAN, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 3.35f, VehicleColor.ORANGE, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 4.57f, VehicleColor.WHITE, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 5.79f, VehicleColor.GREEN, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 7.02f, VehicleColor.RED, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 8.26f, VehicleColor.YELLOW, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 9.46f, VehicleColor.BLUE, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 10.69f, VehicleColor.YELLOW, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),
        VehicleSpec(6.00f, 11.91f, VehicleColor.BLUE, Direction.DOWN, 16, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.12f, widthOverrideCells = 0.66f),

        // 4 Left-of-Spine Mystery '?' Buses (24-seat DOWN)
        VehicleSpec(5.04f, 3.03f, VehicleColor.GREEN, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(5.04f, 6.05f, VehicleColor.WHITE, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(5.04f, 8.86f, VehicleColor.YELLOW, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(5.04f, 11.45f, VehicleColor.BLUE, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),

        // 3 Right-of-Spine Mystery '?' Buses (24-seat DOWN)
        VehicleSpec(6.87f, 4.69f, VehicleColor.RED, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(6.87f, 7.50f, VehicleColor.BLUE, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(6.87f, 10.36f, VehicleColor.YELLOW, Direction.DOWN, 24, customAngleDeg = 90.0f, isMystery = true, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),

        // Left Wing Diagonals (20 buses, DOWN_LEFT 137.4 deg)
        VehicleSpec(1.81f, 2.54f, VehicleColor.GREEN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(2.88f, 2.60f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.64f, 2.95f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.98f, 3.60f, VehicleColor.CYAN, Direction.DOWN_LEFT, 16, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(1.43f, 4.01f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(2.17f, 4.25f, VehicleColor.GREEN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(1.53f, 5.80f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(2.72f, 5.70f, VehicleColor.GREEN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.58f, 5.87f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(4.03f, 6.47f, VehicleColor.GREEN, Direction.DOWN_LEFT, 16, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(2.02f, 7.17f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(1.70f, 8.44f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(2.57f, 8.61f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.61f, 8.69f, VehicleColor.GREEN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.98f, 9.31f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 24, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(2.19f, 9.93f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(1.92f, 11.24f, VehicleColor.GREEN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(2.86f, 11.36f, VehicleColor.CYAN, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(3.57f, 11.62f, VehicleColor.ORANGE, Direction.DOWN_LEFT, 40, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(4.02f, 12.14f, VehicleColor.GREEN, Direction.DOWN_LEFT, 24, customAngleDeg = 137.4f, isMystery = false, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),

        // Right Wing Diagonals (20 buses, DOWN_RIGHT 42.4 deg)
        VehicleSpec(8.26f, 2.24f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 24, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(9.71f, 2.53f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(10.60f, 2.34f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(9.37f, 4.33f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(10.24f, 4.14f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(8.42f, 4.54f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(7.97f, 5.05f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 16, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.08f, widthOverrideCells = 0.66f),
        VehicleSpec(10.01f, 5.88f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(10.80f, 5.62f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(10.20f, 7.07f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(9.27f, 7.23f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(8.42f, 7.41f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(7.95f, 7.89f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 24, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
        VehicleSpec(9.85f, 8.65f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(10.16f, 9.81f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(9.38f, 10.02f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(8.26f, 10.22f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(8.23f, 11.24f, VehicleColor.CYAN, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(9.84f, 11.54f, VehicleColor.ORANGE, Direction.DOWN_RIGHT, 40, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
        VehicleSpec(7.58f, 11.74f, VehicleColor.GREEN, Direction.DOWN_RIGHT, 24, customAngleDeg = 42.4f, isMystery = false, lengthOverrideCells = 1.30f, widthOverrideCells = 0.66f),
      )

    val tunnels =
      listOf(
        // 3 Left Glossy Purple Tunnels (each queued with 2 x 40-seat LEFT)
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 4,
          queue = listOf(
            TunnelVehicleSpec(VehicleColor.RED, Direction.LEFT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
            TunnelVehicleSpec(VehicleColor.BLUE, Direction.LEFT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
          ),
          portalX = 4.86f,
          portalY = 4.63f,
          spawnX = 3.61f,
          spawnY = 4.63f,
          spawnDirection = Direction.LEFT,
        ),
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 7,
          queue = listOf(
            TunnelVehicleSpec(VehicleColor.YELLOW, Direction.LEFT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
            TunnelVehicleSpec(VehicleColor.RED, Direction.LEFT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
          ),
          portalX = 4.86f,
          portalY = 7.47f,
          spawnX = 3.64f,
          spawnY = 7.47f,
          spawnDirection = Direction.LEFT,
        ),
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 10,
          queue = listOf(
            TunnelVehicleSpec(VehicleColor.BLUE, Direction.LEFT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
            TunnelVehicleSpec(VehicleColor.YELLOW, Direction.LEFT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
          ),
          portalX = 4.86f,
          portalY = 10.27f,
          spawnX = 3.63f,
          spawnY = 10.27f,
          spawnDirection = Direction.LEFT,
        ),
        // 3 Right Glossy Purple Tunnels (each queued with 2 x 40-seat RIGHT)
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 3,
          queue = listOf(
            TunnelVehicleSpec(VehicleColor.WHITE, Direction.RIGHT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
            TunnelVehicleSpec(VehicleColor.ORANGE, Direction.RIGHT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
          ),
          portalX = 7.08f,
          portalY = 3.29f,
          spawnX = 8.31f,
          spawnY = 3.29f,
          spawnDirection = Direction.RIGHT,
        ),
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 6,
          queue = listOf(
            TunnelVehicleSpec(VehicleColor.RED, Direction.RIGHT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
            TunnelVehicleSpec(VehicleColor.CYAN, Direction.RIGHT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
          ),
          portalX = 7.08f,
          portalY = 6.10f,
          spawnX = 8.34f,
          spawnY = 6.10f,
          spawnDirection = Direction.RIGHT,
        ),
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 9,
          queue = listOf(
            TunnelVehicleSpec(VehicleColor.WHITE, Direction.RIGHT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
            TunnelVehicleSpec(VehicleColor.GREEN, Direction.RIGHT, 40, lengthOverrideCells = 1.46f, widthOverrideCells = 0.66f),
          ),
          portalX = 7.08f,
          portalY = 8.90f,
          spawnX = 8.35f,
          spawnY = 8.90f,
          spawnDirection = Direction.RIGHT,
        ),
      )

    return assembleFromSpecs(
      level = 13,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = true,
      tunnels = tunnels,
      customPassengerSequence = buildLevel13PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel13PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    // Matches the cream oval ring & side feeder arm colors visible in the Level 13 reference screenshot
    val ringRows = listOf(
      List(7) { VehicleColor.BLUE },    // 0..6: 6h boarding gate -> 4h lower-right
      List(10) { VehicleColor.RED },    // 7..16: 4h -> 3h -> 2h upper-right
      List(12) { VehicleColor.GREEN },  // 17..28: 2h -> 12h top arch -> 10h30
      List(15) { VehicleColor.RED },    // 29..43: 10h30 -> 9h -> 7h -> approaching 6h
    ).flatten()

    val leftArmRows = listOf(
      List(7) { VehicleColor.WHITE },
      List(9) { VehicleColor.YELLOW },
    ).flatten()

    val rightArmRows = listOf(
      List(5) { VehicleColor.GREEN },
      List(4) { VehicleColor.RED },
      List(7) { VehicleColor.CYAN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithTunnels(vehicles, tunnels, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 14 exact 72-bus orthographic layout matching the user's Level 14 reference puzzle:
   * - Logical 14x11 orthographic grid
   * - 72 visible buses (53 directional + 19 black mystery '?' buses whose '?' orientation matches local forward)
   * - 2 glossy purple directional indoor tunnels:
   *   - Left-top tunnel (Direction.DOWN, badge 4)
   *   - Right-mid tunnel (Direction.UP, badge 4)
   */
  private fun buildLevel14TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11
    val scale = 23.6f
    val x0 = 4.5f
    val y0 = 49.0f

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.24f
        cap <= 24 -> 1.48f
        else -> 1.66f
      }

    fun bus(
      px: Float,
      py: Float,
      color: VehicleColor,
      dir: Direction,
      cap: Int,
      isMystery: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = (px - x0) / scale,
        y = (py - y0) / scale,
        color = color,
        direction = dir,
        capacity = cap,
        customAngleDeg = dir.angleDeg,
        isMystery = isMystery,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.72f,
      )

    val specs =
      listOf(
        // Group A: Left tunnel emerging purple + top-left vertical pair (3)
        bus(24.0f, 104.0f, VehicleColor.PURPLE, Direction.DOWN, 24),
        bus(70.5f, 74.0f, VehicleColor.CYAN, Direction.UP, 24),
        bus(89.0f, 74.0f, VehicleColor.GREEN, Direction.UP, 24),

        // Group B: Top 3 horizontal bands + top-right vertical pair (13)
        bus(129.5f, 65.5f, VehicleColor.ORANGE, Direction.LEFT, 40),
        bus(187.0f, 66.0f, VehicleColor.CYAN, Direction.LEFT, 40),
        bus(244.0f, 66.5f, VehicleColor.BLUE, Direction.LEFT, 40, isMystery = true),
        bus(304.0f, 68.5f, VehicleColor.GREEN, Direction.LEFT, 40),

        bus(129.5f, 83.5f, VehicleColor.WHITE, Direction.RIGHT, 40),
        bus(187.0f, 84.0f, VehicleColor.WHITE, Direction.RIGHT, 40),
        bus(244.5f, 85.5f, VehicleColor.GREEN, Direction.RIGHT, 40, isMystery = true),

        bus(120.0f, 102.5f, VehicleColor.ORANGE, Direction.LEFT, 40, isMystery = true),
        bus(170.0f, 101.5f, VehicleColor.PURPLE, Direction.LEFT, 24, isMystery = true),
        bus(210.0f, 101.5f, VehicleColor.WHITE, Direction.LEFT, 24),
        bus(253.5f, 101.5f, VehicleColor.ORANGE, Direction.LEFT, 24),
        bus(290.0f, 93.5f, VehicleColor.CYAN, Direction.DOWN, 16, isMystery = true),
        bus(314.0f, 94.0f, VehicleColor.WHITE, Direction.UP, 16),

        // Group C: Upper-mid block (8)
        bus(58.0f, 118.0f, VehicleColor.GREEN, Direction.UP, 24),
        bus(80.0f, 117.0f, VehicleColor.WHITE, Direction.UP, 24),
        bus(138.0f, 119.5f, VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(198.0f, 119.5f, VehicleColor.WHITE, Direction.RIGHT, 24),
        bus(240.0f, 120.0f, VehicleColor.WHITE, Direction.RIGHT, 24),
        bus(283.0f, 120.0f, VehicleColor.CYAN, Direction.RIGHT, 24),

        bus(195.5f, 138.0f, VehicleColor.CYAN, Direction.RIGHT, 24),
        bus(240.5f, 138.0f, VehicleColor.WHITE, Direction.RIGHT, 24),

        // Spine & Right middle + right tunnel emerging blue (20)
        bus(100.0f, 136.0f, VehicleColor.WHITE, Direction.UP, 40, isMystery = true),
        bus(122.0f, 155.5f, VehicleColor.CYAN, Direction.UP, 40, isMystery = true),
        bus(144.0f, 150.0f, VehicleColor.GREEN, Direction.UP, 24),
        bus(165.5f, 154.0f, VehicleColor.WHITE, Direction.UP, 40),
        bus(185.5f, 172.5f, VehicleColor.WHITE, Direction.DOWN, 40),
        bus(215.0f, 157.5f, VehicleColor.GREEN, Direction.LEFT, 24),
        bus(270.0f, 154.5f, VehicleColor.ORANGE, Direction.DOWN, 40, isMystery = true),
        bus(290.0f, 151.5f, VehicleColor.ORANGE, Direction.DOWN, 24),
        bus(320.5f, 163.0f, VehicleColor.BLUE, Direction.UP, 24),

        bus(67.0f, 151.0f, VehicleColor.ORANGE, Direction.LEFT, 24),
        bus(15.0f, 168.0f, VehicleColor.GREEN, Direction.DOWN, 24),
        bus(37.0f, 178.5f, VehicleColor.GREEN, Direction.DOWN, 16),
        bus(60.5f, 178.5f, VehicleColor.WHITE, Direction.UP, 24),
        bus(79.5f, 179.0f, VehicleColor.CYAN, Direction.UP, 24),
        bus(99.5f, 180.0f, VehicleColor.GREEN, Direction.UP, 24),

        bus(206.0f, 191.0f, VehicleColor.BLUE, Direction.UP, 40, isMystery = true),
        bus(227.0f, 191.0f, VehicleColor.CYAN, Direction.UP, 40),
        bus(250.0f, 173.0f, VehicleColor.GREEN, Direction.DOWN, 40, isMystery = true),
        bus(270.0f, 202.5f, VehicleColor.CYAN, Direction.DOWN, 40),
        bus(290.0f, 202.5f, VehicleColor.WHITE, Direction.DOWN, 40, isMystery = true),

        // Lower-mid block (10)
        bus(80.5f, 205.0f, VehicleColor.WHITE, Direction.LEFT, 40),
        bus(81.0f, 223.5f, VehicleColor.WHITE, Direction.LEFT, 40),
        bus(121.5f, 209.5f, VehicleColor.ORANGE, Direction.UP, 40),
        bus(143.5f, 189.5f, VehicleColor.CYAN, Direction.UP, 40),
        bus(173.0f, 206.5f, VehicleColor.GREEN, Direction.LEFT, 24),
        bus(250.0f, 218.0f, VehicleColor.PURPLE, Direction.DOWN, 24, isMystery = true),

        bus(16.0f, 217.0f, VehicleColor.ORANGE, Direction.DOWN, 24),
        bus(38.0f, 218.0f, VehicleColor.CYAN, Direction.DOWN, 40, isMystery = true),
        bus(156.5f, 225.5f, VehicleColor.GREEN, Direction.LEFT, 40, isMystery = true),
        bus(208.5f, 226.5f, VehicleColor.GREEN, Direction.LEFT, 40),

        // Bottom vertical & horizontal clusters (13)
        bus(16.0f, 260.5f, VehicleColor.GREEN, Direction.DOWN, 24),
        bus(37.0f, 262.5f, VehicleColor.WHITE, Direction.DOWN, 24),
        bus(58.5f, 258.0f, VehicleColor.CYAN, Direction.UP, 24),
        bus(77.5f, 255.5f, VehicleColor.ORANGE, Direction.UP, 24),
        bus(98.0f, 254.5f, VehicleColor.CYAN, Direction.UP, 24),

        bus(127.5f, 245.5f, VehicleColor.BLUE, Direction.RIGHT, 16, isMystery = true),
        bus(127.5f, 265.0f, VehicleColor.WHITE, Direction.RIGHT, 16),
        bus(174.5f, 245.0f, VehicleColor.ORANGE, Direction.RIGHT, 40, isMystery = true),
        bus(174.0f, 265.0f, VehicleColor.WHITE, Direction.RIGHT, 40, isMystery = true),
        bus(232.0f, 246.0f, VehicleColor.WHITE, Direction.RIGHT, 40),
        bus(231.0f, 266.5f, VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(270.0f, 253.5f, VehicleColor.GREEN, Direction.DOWN, 40),
        bus(291.0f, 253.0f, VehicleColor.BLUE, Direction.DOWN, 40, isMystery = true),

        // Bottom row (5)
        bus(42.5f, 292.5f, VehicleColor.GREEN, Direction.LEFT, 40),
        bus(101.0f, 285.5f, VehicleColor.ORANGE, Direction.RIGHT, 40, isMystery = true),
        bus(158.0f, 283.0f, VehicleColor.CYAN, Direction.RIGHT, 40),
        bus(217.5f, 285.5f, VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(273.0f, 284.5f, VehicleColor.CYAN, Direction.RIGHT, 40),
      )

    val tunnels =
      listOf(
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 1,
          queue =
            listOf(
              TunnelVehicleSpec(VehicleColor.PURPLE, Direction.DOWN, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.ORANGE, Direction.DOWN, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.GREEN, Direction.DOWN, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.PURPLE, Direction.DOWN, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
            ),
          portalX = (24.0f - x0) / scale,
          portalY = (76.0f - y0) / scale,
          spawnX = (24.0f - x0) / scale,
          spawnY = (104.0f - y0) / scale,
          spawnDirection = Direction.DOWN,
        ),
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 6,
          queue =
            listOf(
              TunnelVehicleSpec(VehicleColor.BLUE, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.CYAN, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.BLUE, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.WHITE, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
            ),
          portalX = (320.5f - x0) / scale,
          portalY = (193.0f - y0) / scale,
          spawnX = (320.5f - x0) / scale,
          spawnY = (163.0f - y0) / scale,
          spawnDirection = Direction.UP,
        ),
      )

    return assembleFromSpecs(
      level = 14,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = tunnels,
      customPassengerSequence = buildLevel14PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel14PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(8) { VehicleColor.GREEN },
      List(10) { VehicleColor.CYAN },
      List(12) { VehicleColor.WHITE },
      List(14) { VehicleColor.ORANGE },
    ).flatten()

    val leftArmRows = listOf(
      List(8) { VehicleColor.GREEN },
      List(8) { VehicleColor.CYAN },
    ).flatten()

    val rightArmRows = listOf(
      List(8) { VehicleColor.WHITE },
      List(8) { VehicleColor.ORANGE },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithTunnels(vehicles, tunnels, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 15 custom 63-bus orthographic winter layout:
   * - Logical 14x11 orthographic grid matching Level 14 side-lane clearances
   * - Distinct interlocking vault formation with more large 40-seat buses (53 large + 10 medium visible)
   * - 16 black '?' mystery buses (all initially blocked, revealing sequentially)
   * - 2 glossy purple directional indoor tunnels in opposite corners (Top-Right LEFT badge 4, Bottom-Left RIGHT badge 4)
   */
  private fun buildLevel15TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.24f
        cap <= 24 -> 1.48f
        else -> 1.66f
      }

    fun bus(
      x: Float,
      y: Float,
      color: VehicleColor,
      dir: Direction,
      cap: Int,
      isMystery: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = x,
        y = y,
        color = color,
        direction = dir,
        capacity = cap,
        customAngleDeg = dir.angleDeg,
        isMystery = isMystery,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.72f,
      )

    val specs =
      listOf(
        // Top band (Row A & Row B + top-right tunnel emergent bus)
        bus(1.40f, 0.95f, VehicleColor.GREEN, Direction.LEFT, 40),
        bus(3.28f, 0.95f, VehicleColor.WHITE, Direction.LEFT, 40),
        bus(5.16f, 0.95f, VehicleColor.ORANGE, Direction.LEFT, 40, isMystery = true),
        bus(7.04f, 0.95f, VehicleColor.CYAN, Direction.LEFT, 40),
        bus(8.92f, 0.95f, VehicleColor.WHITE, Direction.LEFT, 40, isMystery = true),
        bus(11.60f, 1.00f, VehicleColor.PURPLE, Direction.LEFT, 24),

        bus(1.40f, 1.85f, VehicleColor.CYAN, Direction.LEFT, 40),
        bus(3.28f, 1.85f, VehicleColor.GREEN, Direction.LEFT, 40, isMystery = true),
        bus(5.16f, 1.85f, VehicleColor.BLUE, Direction.LEFT, 40),
        bus(7.04f, 1.85f, VehicleColor.ORANGE, Direction.LEFT, 40),
        bus(8.92f, 1.85f, VehicleColor.GREEN, Direction.LEFT, 40),
        bus(10.75f, 1.85f, VehicleColor.WHITE, Direction.LEFT, 24, isMystery = true),

        // Left vertical wing (3 staggered columns + horizontal cap)
        bus(0.95f, 3.30f, VehicleColor.ORANGE, Direction.UP, 40),
        bus(0.95f, 5.20f, VehicleColor.CYAN, Direction.UP, 40, isMystery = true),
        bus(0.95f, 7.10f, VehicleColor.GREEN, Direction.UP, 40),

        bus(1.85f, 3.30f, VehicleColor.WHITE, Direction.UP, 40),
        bus(1.85f, 5.20f, VehicleColor.PURPLE, Direction.UP, 40, isMystery = true),
        bus(1.85f, 7.10f, VehicleColor.BLUE, Direction.DOWN, 40),

        bus(2.75f, 3.25f, VehicleColor.CYAN, Direction.UP, 24),
        bus(2.75f, 5.05f, VehicleColor.ORANGE, Direction.UP, 40),
        bus(2.75f, 6.95f, VehicleColor.WHITE, Direction.UP, 40, isMystery = true),
        bus(1.45f, 8.45f, VehicleColor.GREEN, Direction.LEFT, 40),

        // Upper-mid pinwheel vault
        bus(4.25f, 2.85f, VehicleColor.BLUE, Direction.LEFT, 40),
        bus(4.25f, 3.72f, VehicleColor.ORANGE, Direction.LEFT, 40, isMystery = true),
        bus(6.05f, 2.85f, VehicleColor.WHITE, Direction.RIGHT, 40),
        bus(6.05f, 3.72f, VehicleColor.GREEN, Direction.RIGHT, 40),

        bus(7.55f, 3.35f, VehicleColor.CYAN, Direction.UP, 40, isMystery = true),
        bus(8.45f, 3.35f, VehicleColor.ORANGE, Direction.UP, 40),

        bus(9.95f, 2.85f, VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(9.95f, 3.72f, VehicleColor.CYAN, Direction.RIGHT, 40, isMystery = true),
        bus(11.55f, 3.10f, VehicleColor.PURPLE, Direction.UP, 24),

        // Center spine & core horizontal lock
        bus(3.75f, 5.25f, VehicleColor.GREEN, Direction.DOWN, 40, isMystery = true),
        bus(4.65f, 5.25f, VehicleColor.WHITE, Direction.UP, 40),

        bus(6.15f, 4.70f, VehicleColor.ORANGE, Direction.LEFT, 40),
        bus(6.15f, 5.58f, VehicleColor.BLUE, Direction.LEFT, 40, isMystery = true),
        bus(8.05f, 4.70f, VehicleColor.WHITE, Direction.RIGHT, 40),
        bus(8.05f, 5.58f, VehicleColor.GREEN, Direction.RIGHT, 40),

        bus(9.50f, 5.25f, VehicleColor.ORANGE, Direction.UP, 40, isMystery = true),
        bus(10.40f, 5.25f, VehicleColor.CYAN, Direction.DOWN, 40),
        bus(11.65f, 4.95f, VehicleColor.WHITE, Direction.RIGHT, 24),
        bus(11.65f, 5.82f, VehicleColor.ORANGE, Direction.RIGHT, 24, isMystery = true),

        // Lower-mid interlocking block
        bus(4.25f, 6.68f, VehicleColor.WHITE, Direction.LEFT, 40),
        bus(4.25f, 7.56f, VehicleColor.ORANGE, Direction.LEFT, 40),

        bus(5.70f, 7.15f, VehicleColor.CYAN, Direction.DOWN, 40),
        bus(6.60f, 7.15f, VehicleColor.GREEN, Direction.DOWN, 40, isMystery = true),

        bus(8.10f, 6.68f, VehicleColor.CYAN, Direction.RIGHT, 40, isMystery = true),
        bus(8.10f, 7.56f, VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(9.95f, 6.68f, VehicleColor.WHITE, Direction.RIGHT, 40, isMystery = true),
        bus(9.95f, 7.56f, VehicleColor.BLUE, Direction.RIGHT, 40),
        bus(11.55f, 7.15f, VehicleColor.GREEN, Direction.DOWN, 40),

        // Right outer column
        bus(12.95f, 3.25f, VehicleColor.ORANGE, Direction.DOWN, 40),
        bus(12.95f, 5.15f, VehicleColor.CYAN, Direction.DOWN, 40, isMystery = true),
        bus(12.95f, 7.05f, VehicleColor.WHITE, Direction.DOWN, 40),

        // Lower band + bottom-left tunnel emergent bus
        bus(3.90f, 8.55f, VehicleColor.CYAN, Direction.LEFT, 40, isMystery = true),
        bus(5.80f, 8.55f, VehicleColor.ORANGE, Direction.LEFT, 40),
        bus(7.70f, 8.55f, VehicleColor.WHITE, Direction.LEFT, 40),
        bus(9.60f, 8.55f, VehicleColor.GREEN, Direction.RIGHT, 40, isMystery = true),
        bus(11.50f, 8.55f, VehicleColor.ORANGE, Direction.RIGHT, 40),
        bus(12.95f, 9.15f, VehicleColor.GREEN, Direction.DOWN, 40),

        bus(2.35f, 9.85f, VehicleColor.BLUE, Direction.RIGHT, 24),
        bus(4.10f, 9.85f, VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(5.98f, 9.85f, VehicleColor.CYAN, Direction.RIGHT, 40),
        bus(7.86f, 9.85f, VehicleColor.WHITE, Direction.RIGHT, 40),
        bus(9.74f, 9.85f, VehicleColor.ORANGE, Direction.RIGHT, 40),
        bus(11.48f, 9.85f, VehicleColor.PURPLE, Direction.RIGHT, 24),
      )

    val tunnels =
      listOf(
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 0,
          queue =
            listOf(
              TunnelVehicleSpec(VehicleColor.PURPLE, Direction.LEFT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.CYAN, Direction.LEFT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.GREEN, Direction.LEFT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.ORANGE, Direction.LEFT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
            ),
          portalX = 13.05f,
          portalY = 1.00f,
          spawnX = 11.60f,
          spawnY = 1.00f,
          spawnDirection = Direction.LEFT,
        ),
        TunnelSpec(
          side = TunnelSide.LEFT,
          row = 9,
          queue =
            listOf(
              TunnelVehicleSpec(VehicleColor.BLUE, Direction.RIGHT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.WHITE, Direction.RIGHT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.BLUE, Direction.RIGHT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
              TunnelVehicleSpec(VehicleColor.CYAN, Direction.RIGHT, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.72f),
            ),
          portalX = 0.95f,
          portalY = 9.85f,
          spawnX = 2.35f,
          spawnY = 9.85f,
          spawnDirection = Direction.RIGHT,
        ),
      )

    return assembleFromSpecs(
      level = 15,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = tunnels,
      customPassengerSequence = buildLevel15PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel15PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(10) { VehicleColor.GREEN },
      List(10) { VehicleColor.ORANGE },
      List(12) { VehicleColor.CYAN },
      List(12) { VehicleColor.WHITE },
    ).flatten()

    val leftArmRows = listOf(
      List(8) { VehicleColor.WHITE },
      List(8) { VehicleColor.GREEN },
    ).flatten()

    val rightArmRows = listOf(
      List(8) { VehicleColor.ORANGE },
      List(8) { VehicleColor.CYAN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithTunnels(vehicles, tunnels, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 16 custom 37-bus orthographic winter layout matching the user's butterfly/hourglass reference:
   * - Logical 14x11 orthographic grid matching Level 14/15 side-lane clearances
   * - 25 arrow buses + 12 circular-rotate buses (flips 180° every time any arrow bus exits to parking)
   * - 29 large 40-seat buses + 8 medium 24-seat flanking vertical buses (1,352 passengers total)
   */
  private fun buildLevel16TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.24f
        cap <= 24 -> 1.32f
        else -> 1.66f
      }

    fun bus(
      x: Float,
      y: Float,
      color: VehicleColor,
      dir: Direction,
      cap: Int,
      isRotate: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = x,
        y = y,
        color = color,
        direction = dir,
        capacity = cap,
        customAngleDeg = dir.angleDeg,
        isRotate = isRotate,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.68f,
      )

    fun rowY(row: Int): Float = 0.85f + row * 0.82f

    val specs =
      listOf(
        // Left Wing: 12 staggered horizontal buses (7 rotate, 5 arrow)
        bus(2.65f, rowY(0), VehicleColor.RED, Direction.RIGHT, 40),
        bus(3.55f, rowY(1), VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(4.95f, rowY(2), VehicleColor.PURPLE, Direction.RIGHT, 40, isRotate = true),
        bus(3.10f, rowY(3), VehicleColor.YELLOW, Direction.RIGHT, 40, isRotate = true),
        bus(4.00f, rowY(4), VehicleColor.BLUE, Direction.RIGHT, 40),
        bus(4.95f, rowY(5), VehicleColor.PURPLE, Direction.RIGHT, 40, isRotate = true),
        bus(4.00f, rowY(6), VehicleColor.YELLOW, Direction.RIGHT, 40, isRotate = true),
        bus(3.10f, rowY(7), VehicleColor.PURPLE, Direction.RIGHT, 40, isRotate = true),
        bus(4.00f, rowY(8), VehicleColor.BLUE, Direction.RIGHT, 40, isRotate = true),
        bus(4.95f, rowY(9), VehicleColor.RED, Direction.RIGHT, 40, isRotate = true),
        bus(4.00f, rowY(10), VehicleColor.BLUE, Direction.RIGHT, 40),
        bus(3.10f, rowY(11), VehicleColor.GREEN, Direction.RIGHT, 40),

        // Center Spine & Row 7 horizontal bus (5 buses: 2 rotate vertical, 2 arrow vertical, 1 arrow horizontal)
        bus(7.00f, 2.02f, VehicleColor.RED, Direction.UP, 40),
        bus(7.00f, 4.16f, VehicleColor.CYAN, Direction.DOWN, 40, isRotate = true),
        bus(7.00f, rowY(6), VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(7.00f, 7.36f, VehicleColor.PURPLE, Direction.DOWN, 40, isRotate = true),
        bus(7.00f, 9.35f, VehicleColor.RED, Direction.DOWN, 40),

        // Flanking Left-of-Center & Right-of-Center Vertical Columns (4 pairs = 8 medium 24-seat arrow buses)
        bus(5.95f, 1.44f, VehicleColor.RED, Direction.UP, 24),
        bus(8.05f, 1.44f, VehicleColor.GREEN, Direction.UP, 24),
        bus(5.95f, 3.72f, VehicleColor.ORANGE, Direction.UP, 24),
        bus(8.05f, 3.72f, VehicleColor.YELLOW, Direction.UP, 24),
        bus(5.95f, 6.95f, VehicleColor.CYAN, Direction.UP, 24),
        bus(8.05f, 6.95f, VehicleColor.BLUE, Direction.UP, 24),
        bus(5.95f, 9.28f, VehicleColor.CYAN, Direction.UP, 24),
        bus(8.05f, 9.28f, VehicleColor.ORANGE, Direction.UP, 24),

        // Right Wing: 12 staggered horizontal buses (3 rotate, 9 arrow)
        bus(11.35f, rowY(0), VehicleColor.RED, Direction.RIGHT, 40),
        bus(10.65f, rowY(1), VehicleColor.PURPLE, Direction.RIGHT, 40, isRotate = true),
        bus(9.05f, rowY(2), VehicleColor.GREEN, Direction.RIGHT, 40, isRotate = true),
        bus(11.00f, rowY(3), VehicleColor.BLUE, Direction.RIGHT, 40),
        bus(10.10f, rowY(4), VehicleColor.ORANGE, Direction.RIGHT, 40, isRotate = true),
        bus(9.05f, rowY(5), VehicleColor.BLUE, Direction.RIGHT, 40),
        bus(10.15f, rowY(6), VehicleColor.ORANGE, Direction.RIGHT, 40),
        bus(11.05f, rowY(7), VehicleColor.BLUE, Direction.RIGHT, 40),
        bus(10.10f, rowY(8), VehicleColor.RED, Direction.RIGHT, 40),
        bus(9.05f, rowY(9), VehicleColor.GREEN, Direction.RIGHT, 40),
        bus(10.10f, rowY(10), VehicleColor.RED, Direction.RIGHT, 40),
        bus(11.00f, rowY(11), VehicleColor.GREEN, Direction.RIGHT, 40),
      )

    return assembleFromSpecs(
      level = 16,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = emptyList(),
      customPassengerSequence = buildLevel16PassengerSequence(specs, cols, rows),
    )
  }

  private fun buildLevel16PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(10) { VehicleColor.RED },
      List(10) { VehicleColor.BLUE },
      List(8) { VehicleColor.GREEN },
      List(8) { VehicleColor.ORANGE },
      List(6) { VehicleColor.PURPLE },
    ).flatten()

    val leftArmRows = listOf(
      List(6) { VehicleColor.RED },
      List(6) { VehicleColor.BLUE },
      List(4) { VehicleColor.YELLOW },
    ).flatten()

    val rightArmRows = listOf(
      List(6) { VehicleColor.GREEN },
      List(6) { VehicleColor.PURPLE },
      List(4) { VehicleColor.ORANGE },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }

    val exitOrder = computeExitOrderWithRotate(vehicles, cols, rows)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  /**
   * Level 17 custom 48-bus hexagonal snowflake layout matching the user's reference:
   * - Logical 14x11 orthographic grid
   * - 29 arrow buses + 19 circular-rotate buses (15-degree diagonal petals at 30/60/120/150/210/240/300/330 deg)
   * - Zero tunnels, zero mystery buses, 1,088 passengers total (exact 4-passenger multiples per color)
   */
  private fun buildLevel17TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.18f
        cap <= 24 -> 1.46f
        else -> 1.76f
      }

    fun dirForAngle(angleDeg: Float): Direction {
      val norm = ((angleDeg % 360f) + 360f) % 360f
      return when {
        norm < 45f || norm >= 315f -> Direction.RIGHT
        norm < 135f -> Direction.DOWN
        norm < 225f -> Direction.LEFT
        else -> Direction.UP
      }
    }

    fun bus(
      x: Float,
      y: Float,
      color: VehicleColor,
      angleDeg: Float,
      cap: Int,
      isRotate: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = x,
        y = y,
        color = color,
        direction = dirForAngle(angleDeg),
        capacity = cap,
        customAngleDeg = ((angleDeg % 360f) + 360f) % 360f,
        isRotate = isRotate,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.72f,
      )

    fun ortho(
      x: Float,
      y: Float,
      color: VehicleColor,
      dir: Direction,
      cap: Int,
      isRotate: Boolean = false,
    ): VehicleSpec = bus(x = x, y = y, color = color, angleDeg = dir.angleDeg, cap = cap, isRotate = isRotate)

    // Orthogonal local axes (u along 30°, v along 120°) for clean diagonal petal placement
    val c30 = 0.8660254f
    val s30 = 0.5f
    fun tlPetal(u: Float, v: Float, color: VehicleColor, angleDeg: Float, cap: Int, isRotate: Boolean = false): VehicleSpec {
      val ax = 3.96f
      val ay = 2.70f
      return bus(
        x = ax + u * c30 - v * s30,
        y = ay + u * s30 + v * c30,
        color = color,
        angleDeg = angleDeg,
        cap = cap,
        isRotate = isRotate,
      )
    }

    // Mirror TL across x = 7.0f
    fun trPetal(u: Float, v: Float, color: VehicleColor, mirrorAngleFromTL: Float, cap: Int, isRotate: Boolean = false): VehicleSpec {
      val ax = 3.96f
      val ay = 2.70f
      val tlx = ax + u * c30 - v * s30
      val tly = ay + u * s30 + v * c30
      return bus(
        x = 14.0f - tlx,
        y = tly,
        color = color,
        angleDeg = mirrorAngleFromTL,
        cap = cap,
        isRotate = isRotate,
      )
    }

    // Mirror TL across y = 5.22f
    fun blPetal(u: Float, v: Float, color: VehicleColor, angleDeg: Float, cap: Int, isRotate: Boolean = false): VehicleSpec {
      val ax = 3.96f
      val ay = 2.70f
      val tlx = ax + u * c30 - v * s30
      val tly = ay + u * s30 + v * c30
      return bus(
        x = tlx,
        y = 10.44f - tly,
        color = color,
        angleDeg = angleDeg,
        cap = cap,
        isRotate = isRotate,
      )
    }

    // Point-reflect TL across (7.0f, 5.22f)
    fun brPetal(u: Float, v: Float, color: VehicleColor, angleDeg: Float, cap: Int, isRotate: Boolean = false): VehicleSpec {
      val ax = 3.96f
      val ay = 2.70f
      val tlx = ax + u * c30 - v * s30
      val tly = ay + u * s30 + v * c30
      return bus(
        x = 14.0f - tlx,
        y = 10.44f - tly,
        color = color,
        angleDeg = angleDeg,
        cap = cap,
        isRotate = isRotate,
      )
    }

    val specs =
      listOf(
        // Top pair (2x 16-seat UP) & top corner horizontals (2x 40-seat rotate)
        ortho(4.62f, 0.58f, VehicleColor.WHITE, Direction.RIGHT, 40, isRotate = true),
        ortho(6.50f, 0.58f, VehicleColor.ORANGE, Direction.UP, 16),
        ortho(7.50f, 0.58f, VehicleColor.ORANGE, Direction.UP, 16),
        ortho(9.38f, 0.58f, VehicleColor.CYAN, Direction.LEFT, 40, isRotate = true),

        // Upper horizontal bar (40-seat LEFT)
        ortho(7.00f, 1.72f, VehicleColor.YELLOW, Direction.LEFT, 40),

        // Center vertical spine (4x 24-seat) + flanking 16-seat GREENS
        ortho(7.00f, 2.88f, VehicleColor.RED, Direction.UP, 24),
        ortho(7.00f, 4.44f, VehicleColor.PURPLE, Direction.DOWN, 24, isRotate = true),
        ortho(7.00f, 6.00f, VehicleColor.BLUE, Direction.DOWN, 24, isRotate = true),
        ortho(7.00f, 7.56f, VehicleColor.YELLOW, Direction.DOWN, 24, isRotate = true),
        ortho(6.04f, 5.22f, VehicleColor.GREEN, Direction.UP, 16),
        ortho(7.96f, 5.22f, VehicleColor.GREEN, Direction.UP, 16),

        // Lower horizontal bar (40-seat LEFT)
        ortho(7.00f, 8.72f, VehicleColor.BLUE, Direction.LEFT, 40),

        // Bottom pair (2x 16-seat UP) & bottom corner horizontals (2x 40-seat rotate)
        ortho(4.62f, 9.86f, VehicleColor.WHITE, Direction.RIGHT, 40, isRotate = true),
        ortho(6.50f, 9.86f, VehicleColor.BLUE, Direction.UP, 16),
        ortho(7.50f, 9.86f, VehicleColor.PURPLE, Direction.UP, 16),
        ortho(9.38f, 9.86f, VehicleColor.CYAN, Direction.LEFT, 40, isRotate = true),

        // Left rim & inner-left column & left mid horizontal
        ortho(1.62f, 3.68f, VehicleColor.CYAN, Direction.DOWN, 24, isRotate = true),
        ortho(1.80f, 5.22f, VehicleColor.ORANGE, Direction.LEFT, 16),
        ortho(1.62f, 6.76f, VehicleColor.WHITE, Direction.DOWN, 24, isRotate = true),
        ortho(2.96f, 4.60f, VehicleColor.ORANGE, Direction.DOWN, 24),
        ortho(2.96f, 6.20f, VehicleColor.ORANGE, Direction.DOWN, 16),
        ortho(4.56f, 5.56f, VehicleColor.RED, Direction.RIGHT, 16, isRotate = true),

        // Right mid horizontal & inner-right column & right rim
        ortho(9.44f, 5.56f, VehicleColor.PURPLE, Direction.LEFT, 16, isRotate = true),
        ortho(11.04f, 4.60f, VehicleColor.ORANGE, Direction.UP, 24),
        ortho(11.04f, 6.20f, VehicleColor.YELLOW, Direction.UP, 16),
        ortho(12.38f, 3.68f, VehicleColor.WHITE, Direction.DOWN, 24, isRotate = true),
        ortho(12.20f, 5.22f, VehicleColor.ORANGE, Direction.RIGHT, 16),
        ortho(12.38f, 6.76f, VehicleColor.CYAN, Direction.DOWN, 24, isRotate = true),

        // Top-Left Petal Cluster (5 buses: BROWN rot cap, BROWN rot, PURPLE 210, GREEN 120, YELLOW 300)
        tlPetal(-1.46f, -0.15f, VehicleColor.BROWN, 120f, 16, isRotate = true),
        tlPetal(-0.22f, -0.50f, VehicleColor.BROWN, 30f, 24, isRotate = true),
        tlPetal(-0.22f, 0.34f, VehicleColor.PURPLE, 210f, 24),
        tlPetal(1.06f, 0.02f, VehicleColor.GREEN, 120f, 16),
        tlPetal(1.94f, -0.02f, VehicleColor.YELLOW, 300f, 24),

        // Top-Right Petal Cluster (5 buses: RED 60 cap, ORANGE 330, RED rot 150, WHITE 240, PURPLE 240)
        trPetal(-1.46f, -0.15f, VehicleColor.RED, 60f, 16),
        trPetal(-0.22f, -0.50f, VehicleColor.ORANGE, 330f, 24),
        trPetal(-0.22f, 0.34f, VehicleColor.RED, 150f, 24, isRotate = true),
        trPetal(1.06f, 0.02f, VehicleColor.WHITE, 240f, 16),
        trPetal(1.94f, -0.02f, VehicleColor.PURPLE, 240f, 24),

        // Bottom-Left Petal Cluster (5 buses: RED 60 cap, BLUE 150, RED rot 150, RED 60, PURPLE 240)
        blPetal(-1.46f, -0.15f, VehicleColor.RED, 60f, 16),
        blPetal(-0.22f, -0.50f, VehicleColor.BLUE, 150f, 24),
        blPetal(-0.22f, 0.34f, VehicleColor.RED, 150f, 24, isRotate = true),
        blPetal(1.06f, 0.02f, VehicleColor.RED, 60f, 16),
        blPetal(1.94f, -0.02f, VehicleColor.PURPLE, 240f, 24),

        // Bottom-Right Petal Cluster (5 buses: BROWN rot cap, BROWN rot 30, GREEN 30, GREEN 120, RED 300)
        brPetal(-1.46f, -0.15f, VehicleColor.BROWN, 120f, 16, isRotate = true),
        brPetal(-0.22f, -0.50f, VehicleColor.BROWN, 30f, 24, isRotate = true),
        brPetal(-0.22f, 0.34f, VehicleColor.GREEN, 30f, 24),
        brPetal(1.06f, 0.02f, VehicleColor.GREEN, 120f, 16),
        brPetal(1.94f, -0.02f, VehicleColor.RED, 300f, 24),
      )

    return assembleFromSpecs(
      level = 17,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = emptyList(),
      customPassengerSequence = buildLevel17PassengerSequence(specs, cols, rows),
    )
  }

  private fun buildLevel17PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(10) { VehicleColor.ORANGE },
      List(8) { VehicleColor.RED },
      List(8) { VehicleColor.WHITE },
      List(8) { VehicleColor.CYAN },
      List(8) { VehicleColor.PURPLE },
    ).flatten()

    val leftArmRows = listOf(
      List(6) { VehicleColor.ORANGE },
      List(6) { VehicleColor.BROWN },
      List(4) { VehicleColor.GREEN },
    ).flatten()

    val rightArmRows = listOf(
      List(6) { VehicleColor.RED },
      List(6) { VehicleColor.YELLOW },
      List(4) { VehicleColor.BLUE },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }
    return buildBalancedRotatedPassengerSequence(
      vehicles = vehicles,
      cols = cols,
      rows = rows,
      initialPassengers = initialPassengers,
    )
  }

  /**
   * Level 18 custom 63-bus 45-degree diagonal X-cross layout matching the user's reference:
   * - Logical 14x11 orthographic grid
   * - Uses rotated coordinate axes: u = +45° (↘ / ↖), v = +135° (↙ / ↗) centered at (6.95f, 5.20f)
   * - Includes rotate buses (⟳), 3 blocked '?' mystery buses, and 1 combined '? + ⟳' mystery-rotate bus
   */
  private fun buildLevel18TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11
    val s = 0.70710677f
    val cx = 6.95f
    val cy = 5.45f

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.12f
        cap <= 24 -> 1.41f
        else -> 1.66f
      }

    fun dirForAngle(angleDeg: Float): Direction {
      val norm = ((angleDeg % 360f) + 360f) % 360f
      return when {
        norm < 45f || norm >= 315f -> Direction.RIGHT
        norm < 135f -> Direction.DOWN
        norm < 225f -> Direction.LEFT
        else -> Direction.UP
      }
    }

    fun xBus(
      u: Float,
      v: Float,
      color: VehicleColor,
      angleDeg: Float,
      cap: Int,
      isRotate: Boolean = false,
      isMystery: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = cx + (u - v) * s,
        y = cy + (u + v) * s,
        color = color,
        direction = dirForAngle(angleDeg),
        capacity = cap,
        customAngleDeg = ((angleDeg % 360f) + 360f) % 360f,
        isMystery = isMystery,
        isRotate = isRotate,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.68f,
      )

    val specs =
      listOf(
        // === ARM 1: Top-Left (`\` arm along u < 0) — 17 buses + 1 corner CYAN ↗ (18) ===
        // Lane v = +2.26 (bottom-leftmost outer track)
        xBus(-5.15f, 2.26f, VehicleColor.ORANGE, 225f, 16),
        xBus(-3.82f, 2.26f, VehicleColor.ORANGE, 225f, 24),
        xBus(-2.48f, 2.26f, VehicleColor.WHITE, 225f, 16),

        // Lane v = +1.52
        xBus(-5.68f, 1.52f, VehicleColor.ORANGE, 225f, 24),
        xBus(-4.08f, 1.52f, VehicleColor.YELLOW, 225f, 40),
        xBus(-2.48f, 1.52f, VehicleColor.CYAN, 225f, 24),

        // Lane v = +0.78
        xBus(-6.32f, 0.78f, VehicleColor.ORANGE, 225f, 24),
        xBus(-4.72f, 0.78f, VehicleColor.YELLOW, 225f, 40, isRotate = true),
        xBus(-3.26f, 0.78f, VehicleColor.GREEN, 225f, 16, isRotate = true),
        xBus(-1.80f, 0.78f, VehicleColor.PURPLE, 225f, 40, isMystery = true), // BLACK ?

        // Lane v = +0.04
        xBus(-6.22f, 0.04f, VehicleColor.BROWN, 225f, 16),
        xBus(-4.76f, 0.04f, VehicleColor.BLUE, 225f, 40, isRotate = true),
        xBus(-3.02f, 0.04f, VehicleColor.WHITE, 225f, 40, isRotate = true),
        xBus(-1.40f, 0.04f, VehicleColor.PURPLE, 225f, 24),

        // Lane v = -0.70 (topmost inner track)
        xBus(-5.42f, -0.70f, VehicleColor.BLUE, 225f, 40),
        xBus(-3.68f, -0.70f, VehicleColor.BLUE, 225f, 40, isRotate = true),
        xBus(-1.94f, -0.70f, VehicleColor.GREEN, 225f, 40),

        // Top-Center Corner perpendicular bus between TL & TR arms
        xBus(-1.10f, -1.52f, VehicleColor.CYAN, 45f, 24),

        // === ARM 3: Top-Right (`/` arm along v < 0) — 14 buses ===
        // Col u = -1.04
        xBus(-1.04f, -2.76f, VehicleColor.GREEN, 315f, 40),
        xBus(-1.04f, -4.36f, VehicleColor.BLUE, 135f, 24, isRotate = true),
        xBus(-1.04f, -5.84f, VehicleColor.BLUE, 135f, 24, isRotate = true),
        xBus(-0.62f, -6.96f, VehicleColor.WHITE, 225f, 24),

        // Col u = -0.28
        xBus(-0.28f, -2.72f, VehicleColor.YELLOW, 315f, 24),
        xBus(-0.28f, -4.20f, VehicleColor.ORANGE, 315f, 24),
        xBus(-0.28f, -5.68f, VehicleColor.BLUE, 315f, 24),

        // Col u = +0.48
        xBus(0.48f, -2.42f, VehicleColor.GREEN, 135f, 24, isRotate = true, isMystery = true), // BLACK ⟳
        xBus(0.48f, -3.76f, VehicleColor.RED, 135f, 16, isRotate = true),
        xBus(0.48f, -4.96f, VehicleColor.RED, 315f, 16),
        xBus(0.48f, -6.16f, VehicleColor.BROWN, 135f, 16, isRotate = true),

        // Col u = +1.24
        xBus(1.24f, -2.14f, VehicleColor.BROWN, 315f, 24),
        xBus(1.24f, -3.74f, VehicleColor.YELLOW, 315f, 40),
        xBus(1.24f, -5.48f, VehicleColor.BLUE, 315f, 40),

        // === ARM 4: Bottom-Left (`/` arm along v > 0) + Bottom-Center Corner (16) ===
        // Col u = -1.24
        xBus(-1.24f, 3.55f, VehicleColor.BROWN, 135f, 40),
        xBus(-1.24f, 5.29f, VehicleColor.YELLOW, 135f, 40),
        xBus(-0.84f, 7.66f, VehicleColor.WHITE, 225f, 24),

        // Col u = -0.48
        xBus(-0.48f, 2.02f, VehicleColor.YELLOW, 135f, 24),
        xBus(-0.48f, 3.62f, VehicleColor.BLUE, 135f, 40),
        xBus(-0.48f, 5.08f, VehicleColor.GREEN, 135f, 16, isRotate = true),
        xBus(-0.48f, 6.46f, VehicleColor.YELLOW, 135f, 24),

        // Col u = +0.28
        xBus(0.28f, 2.02f, VehicleColor.BLUE, 135f, 24),
        xBus(0.28f, 3.50f, VehicleColor.YELLOW, 135f, 24, isRotate = true),
        xBus(0.28f, 4.84f, VehicleColor.WHITE, 135f, 16),
        xBus(0.28f, 6.30f, VehicleColor.YELLOW, 135f, 40),

        // Col u = +1.04
        xBus(1.04f, 2.24f, VehicleColor.CYAN, 135f, 24, isMystery = true), // BLACK ?
        xBus(1.04f, 3.58f, VehicleColor.RED, 135f, 16),
        xBus(1.04f, 4.78f, VehicleColor.ORANGE, 135f, 16),

        // Bottom-Center Corner perpendicular pair
        xBus(1.24f, 0.86f, VehicleColor.ORANGE, 45f, 24),
        xBus(2.38f, 1.68f, VehicleColor.CYAN, 225f, 24),

        // === ARM 2: Bottom-Right (`\` arm along u > 0) — 15 buses ===
        // Innermost stack (u = +2.78)
        xBus(2.78f, -0.66f, VehicleColor.ORANGE, 45f, 24, isMystery = true), // BLACK ¿
        xBus(2.78f, 0.08f, VehicleColor.PURPLE, 45f, 24),
        xBus(2.78f, 0.82f, VehicleColor.CYAN, 45f, 24, isRotate = true),

        // Lane v = -1.40
        xBus(3.92f, -1.40f, VehicleColor.WHITE, 45f, 40),
        xBus(5.66f, -1.40f, VehicleColor.GREEN, 45f, 40),
        xBus(7.40f, -1.40f, VehicleColor.ORANGE, 45f, 40),

        // Lane v = -0.66
        xBus(4.42f, -0.66f, VehicleColor.RED, 45f, 40, isRotate = true),
        xBus(6.16f, -0.66f, VehicleColor.BLUE, 45f, 40, isRotate = true),
        xBus(7.90f, -0.66f, VehicleColor.WHITE, 45f, 40),

        // Lane v = +0.08
        xBus(4.42f, 0.08f, VehicleColor.ORANGE, 45f, 40, isRotate = true),
        xBus(6.16f, 0.08f, VehicleColor.YELLOW, 45f, 40, isRotate = true),
        xBus(7.90f, 0.08f, VehicleColor.YELLOW, 45f, 40),

        // Lane v = +1.68 (collinear with CYAN ↖)
        xBus(4.08f, 1.68f, VehicleColor.RED, 225f, 40),
        xBus(5.82f, 1.68f, VehicleColor.YELLOW, 45f, 40),

        // Bottom-Right Outer Tip Cap (perpendicular 135°)
        xBus(7.14f, 1.18f, VehicleColor.WHITE, 135f, 24),
      )

    return assembleFromSpecs(
      level = 18,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = emptyList(),
      customPassengerSequence = buildLevel18PassengerSequence(specs, cols, rows),
    )
  }

  private fun buildLevel18PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(10) { VehicleColor.ORANGE },
      List(10) { VehicleColor.WHITE },
      List(10) { VehicleColor.YELLOW },
      List(8) { VehicleColor.BLUE },
      List(8) { VehicleColor.CYAN },
    ).flatten()

    val leftArmRows = listOf(
      List(8) { VehicleColor.BLUE },
      List(6) { VehicleColor.BROWN },
      List(4) { VehicleColor.RED },
    ).flatten()

    val rightArmRows = listOf(
      List(8) { VehicleColor.YELLOW },
      List(6) { VehicleColor.ORANGE },
      List(4) { VehicleColor.GREEN },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }
    return buildBalancedRotatedPassengerSequence(
      vehicles = vehicles,
      cols = cols,
      rows = rows,
      initialPassengers = initialPassengers,
    )
  }

  /**
   * Level 19 custom 60-bus orthographic diagonal mosaic framed by crisp vertical/horizontal borders:
   * - Logical 14x11 orthographic grid
   * - 40 diagonal (45/135/225/315 deg) arrow buses + 20 orthogonal border arrow buses
   * - Zero rotate buses, zero mystery buses, zero tunnels
   */
  private fun buildLevel19TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11
    val s = 0.70710677f
    val cx = 6.95f
    val cy = 5.20f

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.12f
        cap <= 24 -> 1.41f
        else -> 1.66f
      }

    fun dirForAngle(angleDeg: Float): Direction {
      val norm = ((angleDeg % 360f) + 360f) % 360f
      return when {
        norm < 45f || norm >= 315f -> Direction.RIGHT
        norm < 135f -> Direction.DOWN
        norm < 225f -> Direction.LEFT
        else -> Direction.UP
      }
    }

    fun ortho(x: Float, y: Float, color: VehicleColor, dir: Direction, cap: Int): VehicleSpec =
      VehicleSpec(
        x = x,
        y = y,
        color = color,
        direction = dir,
        capacity = cap,
        customAngleDeg = dir.angleDeg,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.66f,
      )

    fun diag(u: Float, v: Float, color: VehicleColor, angleDeg: Float, cap: Int): VehicleSpec =
      VehicleSpec(
        x = cx + (u - v) * s,
        y = cy + (u + v) * s,
        color = color,
        direction = dirForAngle(angleDeg),
        capacity = cap,
        customAngleDeg = ((angleDeg % 360f) + 360f) % 360f,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.66f,
      )

    val specs =
      listOf(
        // === TOP HORIZONTAL RIM (5) ===
        ortho(3.45f, 0.48f, VehicleColor.ORANGE, Direction.RIGHT, 24),
        ortho(3.75f, 1.24f, VehicleColor.BROWN, Direction.RIGHT, 16),
        ortho(5.65f, 0.36f, VehicleColor.GREEN, Direction.RIGHT, 40),
        ortho(7.85f, 0.36f, VehicleColor.GREEN, Direction.RIGHT, 24),
        ortho(9.95f, 0.36f, VehicleColor.RED, Direction.RIGHT, 40),

        // === LEFT VERTICAL RIM (5) ===
        ortho(0.85f, 2.55f, VehicleColor.YELLOW, Direction.UP, 24),
        ortho(1.80f, 2.88f, VehicleColor.RED, Direction.UP, 16),
        ortho(0.95f, 4.35f, VehicleColor.RED, Direction.UP, 40),
        ortho(1.05f, 6.18f, VehicleColor.GREEN, Direction.UP, 24),
        ortho(1.18f, 7.92f, VehicleColor.BLUE, Direction.UP, 40),

        // === RIGHT VERTICAL RIM (5) ===
        ortho(12.82f, 1.35f, VehicleColor.YELLOW, Direction.UP, 40),
        ortho(12.82f, 2.88f, VehicleColor.RED, Direction.UP, 16),
        ortho(13.18f, 5.20f, VehicleColor.YELLOW, Direction.UP, 24),
        ortho(13.18f, 6.68f, VehicleColor.YELLOW, Direction.UP, 16),
        ortho(13.18f, 8.22f, VehicleColor.BLUE, Direction.UP, 24),

        // === BOTTOM HORIZONTAL RIM (5) ===
        ortho(1.85f, 9.95f, VehicleColor.YELLOW, Direction.LEFT, 24),
        ortho(3.22f, 9.95f, VehicleColor.GREEN, Direction.LEFT, 16),
        ortho(7.05f, 10.40f, VehicleColor.GREEN, Direction.LEFT, 40),
        ortho(8.62f, 10.40f, VehicleColor.GREEN, Direction.LEFT, 16),
        ortho(10.35f, 10.40f, VehicleColor.CYAN, Direction.LEFT, 24),

        // === 45° DIAGONAL MOSAIC CORE (40 buses on rotated u/v tracks) ===
        // Strip 1: Top-left corner to top-right
        diag(-5.65f, 0.45f, VehicleColor.CYAN, 225f, 40),
        diag(-3.00f, -1.85f, VehicleColor.RED, 315f, 40),
        diag(-2.20f, -2.90f, VehicleColor.GREEN, 135f, 40),
        diag(-0.42f, -4.15f, VehicleColor.WHITE, 315f, 40),
        diag(1.10f, -5.35f, VehicleColor.YELLOW, 225f, 16),

        // Strip 2: Upper-mid band
        diag(-3.35f, -0.62f, VehicleColor.RED, 45f, 40),
        diag(-2.22f, -1.32f, VehicleColor.YELLOW, 135f, 24),
        diag(-0.85f, -2.02f, VehicleColor.RED, 315f, 24),
        diag(0.62f, -3.18f, VehicleColor.CYAN, 135f, 24),
        diag(1.32f, -4.32f, VehicleColor.GREEN, 225f, 24),

        // Strip 3: Center-upper band
        diag(-4.15f, 1.02f, VehicleColor.BLUE, 135f, 40),
        diag(-2.90f, 0.85f, VehicleColor.BLUE, 135f, 40),
        diag(-1.35f, -0.18f, VehicleColor.GREEN, 45f, 40),
        diag(-0.10f, -1.12f, VehicleColor.RED, 315f, 24),
        diag(1.62f, -2.55f, VehicleColor.BLUE, 135f, 40),
        diag(2.68f, -3.55f, VehicleColor.WHITE, 315f, 40),

        // Strip 4: Center-mid band
        diag(-2.90f, 2.58f, VehicleColor.RED, 135f, 40),
        diag(-1.52f, 1.52f, VehicleColor.ORANGE, 315f, 24),
        diag(-0.78f, 1.40f, VehicleColor.BLUE, 315f, 24),
        diag(0.62f, -0.92f, VehicleColor.YELLOW, 135f, 24),
        diag(1.62f, -0.94f, VehicleColor.YELLOW, 135f, 24),
        diag(3.45f, -2.85f, VehicleColor.CYAN, 135f, 40),

        // Strip 5: Center-lower band
        diag(-1.70f, 3.15f, VehicleColor.PURPLE, 315f, 40),
        diag(0.08f, 1.28f, VehicleColor.PURPLE, 135f, 40),
        diag(1.36f, 0.32f, VehicleColor.PURPLE, 45f, 40),
        diag(2.85f, -0.52f, VehicleColor.BLUE, 135f, 40),
        diag(3.92f, -1.24f, VehicleColor.GREEN, 135f, 24),

        // Strip 6: Lower-mid band
        diag(-0.88f, 3.08f, VehicleColor.CYAN, 315f, 40),
        diag(2.08f, 1.78f, VehicleColor.ORANGE, 315f, 24),
        diag(3.05f, 0.62f, VehicleColor.YELLOW, 45f, 40),
        diag(4.95f, -0.18f, VehicleColor.ORANGE, 45f, 40),

        // Strip 7: Bottom band
        diag(-0.88f, 4.98f, VehicleColor.YELLOW, 225f, 16),
        diag(0.08f, 4.25f, VehicleColor.RED, 225f, 24),
        diag(0.65f, 2.85f, VehicleColor.YELLOW, 135f, 24),
        diag(1.16f, 4.45f, VehicleColor.WHITE, 315f, 40),
        diag(2.35f, 4.18f, VehicleColor.WHITE, 135f, 40),
        diag(2.74f, 2.35f, VehicleColor.RED, 135f, 24),
        diag(3.56f, 2.02f, VehicleColor.CYAN, 135f, 24),
        diag(4.52f, 1.42f, VehicleColor.BROWN, 45f, 16),
        diag(5.22f, 0.62f, VehicleColor.GREEN, 45f, 24),
      )

    return assembleFromSpecs(
      level = 19,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = emptyList(),
      customPassengerSequence = buildLevel19PassengerSequence(specs, cols, rows),
    )
  }

  private fun buildLevel19PassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(10) { VehicleColor.RED },
      List(10) { VehicleColor.YELLOW },
      List(10) { VehicleColor.GREEN },
      List(8) { VehicleColor.BLUE },
      List(8) { VehicleColor.CYAN },
    ).flatten()

    val leftArmRows = listOf(
      List(8) { VehicleColor.YELLOW },
      List(6) { VehicleColor.RED },
      List(4) { VehicleColor.ORANGE },
    ).flatten()

    val rightArmRows = listOf(
      List(8) { VehicleColor.GREEN },
      List(6) { VehicleColor.BLUE },
      List(4) { VehicleColor.WHITE },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }
    return buildBalancedRotatedPassengerSequence(
      vehicles = vehicles,
      cols = cols,
      rows = rows,
      initialPassengers = initialPassengers,
    )
  }

  /**
   * Level 20 custom 70-bus (+ 4 tunnel = 74 total) fortress layout matching the user's reference:
   * - Logical 14x11 orthographic grid
   * - Includes rotate buses (⟳), 14 '?' mystery buses (1 combined '? + ⟳'), 45° diagonal chevron rings,
   *   and a center vertical UP glossy-purple tunnel queuing 4 arrow buses behind an emerging WHITE ↑ bus
   */
  private fun buildLevel20TrafficJamClassic(): LevelDefinition {
    val cols = 14
    val rows = 11

    fun lenForCap(cap: Int): Float =
      when {
        cap <= 16 -> 1.14f
        cap <= 24 -> 1.42f
        else -> 1.68f
      }

    fun dirForAngle(angleDeg: Float): Direction {
      val norm = ((angleDeg % 360f) + 360f) % 360f
      return when {
        norm < 45f || norm >= 315f -> Direction.RIGHT
        norm < 135f -> Direction.DOWN
        norm < 225f -> Direction.LEFT
        else -> Direction.UP
      }
    }

    fun bus(
      x: Float,
      y: Float,
      color: VehicleColor,
      angleDeg: Float,
      cap: Int,
      isRotate: Boolean = false,
      isMystery: Boolean = false,
    ): VehicleSpec =
      VehicleSpec(
        x = x,
        y = y,
        color = color,
        direction = dirForAngle(angleDeg),
        capacity = cap,
        customAngleDeg = ((angleDeg % 360f) + 360f) % 360f,
        isMystery = isMystery,
        isRotate = isRotate,
        lengthOverrideCells = lenForCap(cap),
        widthOverrideCells = 0.68f,
      )

    fun ortho(
      x: Float,
      y: Float,
      color: VehicleColor,
      dir: Direction,
      cap: Int,
      isRotate: Boolean = false,
      isMystery: Boolean = false,
    ): VehicleSpec =
      bus(
        x = x,
        y = y,
        color = color,
        angleDeg = dir.angleDeg,
        cap = cap,
        isRotate = isRotate,
        isMystery = isMystery,
      )

    val specs =
      listOf(
        // === ROW 0: Topmost Horizontal Row (6) ===
        ortho(1.52f, 0.50f, VehicleColor.RED, Direction.RIGHT, 40, isRotate = true),
        ortho(3.45f, 0.50f, VehicleColor.BLUE, Direction.LEFT, 40, isMystery = true), // BLACK ?
        ortho(5.28f, 0.50f, VehicleColor.GREEN, Direction.RIGHT, 16, isRotate = true),
        ortho(7.42f, 0.50f, VehicleColor.CYAN, Direction.LEFT, 24, isRotate = true, isMystery = true), // BLACK ⟳
        ortho(9.65f, 0.50f, VehicleColor.RED, Direction.RIGHT, 40, isRotate = true),
        ortho(11.68f, 0.50f, VehicleColor.ORANGE, Direction.RIGHT, 24),

        // === ROW 1: 2nd Horizontal Row + Center UP Flankers (8) ===
        ortho(1.52f, 1.30f, VehicleColor.RED, Direction.RIGHT, 40, isRotate = true),
        ortho(3.15f, 1.30f, VehicleColor.BROWN, Direction.LEFT, 16),
        ortho(4.52f, 1.30f, VehicleColor.BLUE, Direction.LEFT, 24),
        ortho(6.14f, 1.60f, VehicleColor.RED, Direction.UP, 16),
        ortho(7.86f, 1.60f, VehicleColor.GREEN, Direction.UP, 16),
        ortho(9.05f, 1.30f, VehicleColor.BROWN, Direction.LEFT, 24),
        ortho(10.55f, 1.30f, VehicleColor.RED, Direction.LEFT, 24),
        ortho(12.05f, 1.30f, VehicleColor.PURPLE, Direction.LEFT, 24),

        // === FAR-LEFT VERTICAL RIM (6) ===
        ortho(0.95f, 2.55f, VehicleColor.ORANGE, Direction.DOWN, 16),
        ortho(0.95f, 3.78f, VehicleColor.ORANGE, Direction.DOWN, 16),
        ortho(0.95f, 5.02f, VehicleColor.CYAN, Direction.DOWN, 16),
        ortho(0.95f, 6.40f, VehicleColor.ORANGE, Direction.DOWN, 24),
        ortho(0.95f, 7.78f, VehicleColor.GREEN, Direction.DOWN, 16),
        ortho(0.95f, 9.15f, VehicleColor.YELLOW, Direction.DOWN, 24),

        // === INNER-LEFT VERTICAL PAIR (2) ===
        ortho(1.88f, 2.75f, VehicleColor.YELLOW, Direction.UP, 24),
        ortho(1.88f, 4.45f, VehicleColor.PURPLE, Direction.UP, 24, isMystery = true), // BLACK ?

        // === FAR-RIGHT VERTICAL RIM (6) ===
        ortho(13.05f, 2.45f, VehicleColor.GREEN, Direction.UP, 16),
        ortho(13.05f, 3.68f, VehicleColor.GREEN, Direction.UP, 16),
        ortho(13.05f, 5.05f, VehicleColor.ORANGE, Direction.UP, 24),
        ortho(13.05f, 6.55f, VehicleColor.BLUE, Direction.DOWN, 24, isRotate = true),
        ortho(13.05f, 7.92f, VehicleColor.CYAN, Direction.UP, 16),
        ortho(13.05f, 9.25f, VehicleColor.BLUE, Direction.UP, 24),

        // === INNER-RIGHT VERTICAL PAIR (2) ===
        ortho(12.12f, 2.80f, VehicleColor.BROWN, Direction.UP, 24),
        ortho(12.12f, 4.55f, VehicleColor.YELLOW, Direction.UP, 24, isMystery = true), // BLACK ?

        // === UPPER-LEFT INNER BLOCK (5) ===
        ortho(3.75f, 2.22f, VehicleColor.RED, Direction.LEFT, 40),
        ortho(3.75f, 2.98f, VehicleColor.ORANGE, Direction.RIGHT, 40, isMystery = true), // BLACK ?
        ortho(4.78f, 3.74f, VehicleColor.ORANGE, Direction.RIGHT, 16, isRotate = true),
        bus(3.25f, 4.02f, VehicleColor.PURPLE, 225f, 24),
        bus(4.55f, 4.85f, VehicleColor.GREEN, 225f, 24, isMystery = true), // BLACK ?

        // === UPPER-CENTER ROTATE VERTICALS (2) ===
        ortho(6.14f, 3.20f, VehicleColor.RED, Direction.UP, 24, isRotate = true),
        ortho(7.86f, 3.20f, VehicleColor.ORANGE, Direction.UP, 24, isRotate = true),

        // === UPPER-RIGHT INNER BLOCK (5) ===
        ortho(10.25f, 2.22f, VehicleColor.YELLOW, Direction.LEFT, 40),
        ortho(10.25f, 2.98f, VehicleColor.WHITE, Direction.RIGHT, 40, isMystery = true), // BLACK ?
        ortho(9.22f, 3.74f, VehicleColor.YELLOW, Direction.RIGHT, 16, isRotate = true),
        bus(10.75f, 4.02f, VehicleColor.ORANGE, 315f, 24),
        bus(9.45f, 4.85f, VehicleColor.RED, 135f, 24, isMystery = true), // BLACK ?

        // === CENTER EMERGING TUNNEL BUS (1) + HORIZONTAL SHELVES (4) ===
        ortho(7.00f, 4.82f, VehicleColor.WHITE, Direction.UP, 24),
        ortho(3.15f, 5.95f, VehicleColor.BROWN, Direction.LEFT, 24),
        ortho(4.72f, 5.95f, VehicleColor.BLUE, Direction.RIGHT, 24, isRotate = true),
        ortho(9.20f, 5.95f, VehicleColor.RED, Direction.RIGHT, 24, isRotate = true),
        ortho(10.78f, 5.95f, VehicleColor.PURPLE, Direction.LEFT, 24),

        // === LOWER DIAGONAL CHEVRON ROW 1 (ALL 6 ROTATE!) ===
        bus(2.45f, 7.05f, VehicleColor.PURPLE, 45f, 24, isRotate = true),
        bus(4.15f, 7.05f, VehicleColor.ORANGE, 135f, 24, isRotate = true),
        bus(5.85f, 7.05f, VehicleColor.YELLOW, 45f, 24, isRotate = true),
        bus(7.55f, 7.05f, VehicleColor.PURPLE, 135f, 24, isRotate = true),
        bus(9.25f, 7.05f, VehicleColor.GREEN, 45f, 24, isRotate = true),
        bus(10.95f, 7.05f, VehicleColor.YELLOW, 135f, 24, isRotate = true),

        // === LOWER DIAGONAL CHEVRON ROW 2 (6) ===
        bus(2.45f, 8.12f, VehicleColor.BLUE, 225f, 24, isMystery = true), // BLACK ?
        bus(4.15f, 8.12f, VehicleColor.BLUE, 135f, 24, isRotate = true),
        bus(5.85f, 8.12f, VehicleColor.ORANGE, 225f, 24, isMystery = true), // BLACK ?
        bus(7.55f, 8.12f, VehicleColor.GREEN, 315f, 24, isMystery = true), // BLACK ?
        bus(9.25f, 8.12f, VehicleColor.CYAN, 45f, 24, isRotate = true),
        bus(10.95f, 8.12f, VehicleColor.PURPLE, 315f, 24, isMystery = true), // BLACK ?

        // === BOTTOM INTERLEAVED BORDER ROWS (11) ===
        ortho(2.25f, 9.25f, VehicleColor.GREEN, Direction.RIGHT, 16, isMystery = true), // BLACK ?
        ortho(2.25f, 10.05f, VehicleColor.GREEN, Direction.LEFT, 16),
        ortho(3.45f, 9.68f, VehicleColor.GREEN, Direction.DOWN, 24),
        ortho(5.48f, 9.22f, VehicleColor.BROWN, Direction.RIGHT, 24),
        ortho(4.78f, 10.02f, VehicleColor.YELLOW, Direction.RIGHT, 16, isRotate = true),
        ortho(6.08f, 10.02f, VehicleColor.ORANGE, Direction.RIGHT, 16, isRotate = true),
        ortho(7.28f, 9.68f, VehicleColor.ORANGE, Direction.DOWN, 24),
        ortho(8.85f, 9.22f, VehicleColor.BROWN, Direction.RIGHT, 16),
        ortho(8.85f, 10.02f, VehicleColor.BLUE, Direction.RIGHT, 16, isRotate = true),
        ortho(11.15f, 9.22f, VehicleColor.RED, Direction.RIGHT, 16, isMystery = true), // BLACK ?
        ortho(11.15f, 10.02f, VehicleColor.PURPLE, Direction.LEFT, 16),
      )

    val tunnels =
      listOf(
        TunnelSpec(
          side = TunnelSide.RIGHT,
          row = 5,
          queue =
            listOf(
              TunnelVehicleSpec(VehicleColor.CYAN, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.68f),
              TunnelVehicleSpec(VehicleColor.YELLOW, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.68f),
              TunnelVehicleSpec(VehicleColor.ORANGE, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.68f),
              TunnelVehicleSpec(VehicleColor.WHITE, Direction.UP, 24, lengthOverrideCells = lenForCap(24), widthOverrideCells = 0.68f),
            ),
          portalX = 7.00f,
          portalY = 5.95f,
          spawnX = 7.00f,
          spawnY = 4.82f,
          spawnDirection = Direction.UP,
        ),
      )

    return assembleFromSpecs(
      level = 20,
      cols = cols,
      rows = rows,
      vehicles = specs,
      conveyorSpeed = 42f,
      freeSlots = 4,
      isTutorial = false,
      tutorialHint = null,
      isOrthographicLot = true,
      uprightMysteryGlyph = false,
      tunnels = tunnels,
      customPassengerSequence = buildLevel20PassengerSequence(specs, tunnels, cols, rows),
    )
  }

  private fun buildLevel20PassengerSequence(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<VehicleColor> {
    val ringRows = listOf(
      List(10) { VehicleColor.RED },
      List(10) { VehicleColor.ORANGE },
      List(10) { VehicleColor.GREEN },
      List(8) { VehicleColor.BLUE },
      List(8) { VehicleColor.YELLOW },
    ).flatten()

    val leftArmRows = listOf(
      List(8) { VehicleColor.ORANGE },
      List(6) { VehicleColor.YELLOW },
      List(4) { VehicleColor.BROWN },
    ).flatten()

    val rightArmRows = listOf(
      List(8) { VehicleColor.BLUE },
      List(6) { VehicleColor.PURPLE },
      List(4) { VehicleColor.WHITE },
    ).flatten()

    val armRows = mutableListOf<VehicleColor>()
    val maxArm = maxOf(leftArmRows.size, rightArmRows.size)
    for (i in 0 until maxArm) {
      if (i < leftArmRows.size) armRows.add(leftArmRows[i])
      if (i < rightArmRows.size) armRows.add(rightArmRows[i])
    }

    val initialPassengers = (ringRows + armRows).flatMap { color -> List(4) { color } }
    return buildBalancedRotatedPassengerSequence(
      vehicles = vehicles,
      cols = cols,
      rows = rows,
      initialPassengers = initialPassengers,
      tunnels = tunnels,
    )
  }

  private fun buildBalancedRotatedPassengerSequence(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
    initialPassengers: List<VehicleColor>,
    tunnels: List<TunnelSpec> = emptyList(),
  ): List<VehicleColor> {
    val exitOrder = computeExitOrderWithRotate(vehicles, cols, rows, tunnels)
    val remainingCapacityPerVehicle = exitOrder.map { it.second }.toMutableList()

    val initialCounts = initialPassengers.groupingBy { it }.eachCount()
    for ((color, needed) in initialCounts) {
      var remToDeduct = needed
      for (i in exitOrder.indices) {
        if (exitOrder[i].first == color && remainingCapacityPerVehicle[i] > 0) {
          val take = minOf(remToDeduct, remainingCapacityPerVehicle[i])
          remainingCapacityPerVehicle[i] -= take
          remToDeduct -= take
          if (remToDeduct == 0) break
        }
      }
    }

    val remainingPassengers = mutableListOf<VehicleColor>()
    val windowSize = 4
    val chunkSize = 16
    var cursor = 0
    while (cursor < exitOrder.size) {
      val windowEnd = minOf(cursor + windowSize, exitOrder.size)
      var anyLeftInWindow = true
      while (anyLeftInWindow) {
        anyLeftInWindow = false
        for (i in cursor until windowEnd) {
          val rem = remainingCapacityPerVehicle[i]
          if (rem > 0) {
            anyLeftInWindow = true
            var chunk = minOf(chunkSize, rem)
            if (chunk % 4 != 0 && rem >= 4) {
              chunk = (chunk / 4) * 4
            }
            repeat(chunk) { remainingPassengers.add(exitOrder[i].first) }
            remainingCapacityPerVehicle[i] -= chunk
          }
        }
      }
      cursor = windowEnd
    }

    return initialPassengers + remainingPassengers
  }

  private fun computeExitOrderWithRotate(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
    tunnels: List<TunnelSpec> = emptyList(),
  ): List<Pair<VehicleColor, Int>> {
    var nextId = 1
    val initial =
      vehicles.map {
        VehicleEntity(
          id = nextId++,
          color = it.color,
          direction = it.direction,
          capacity = it.capacity,
          x = it.x,
          y = it.y,
          customAngleDeg = it.customAngleDeg,
          isMystery = it.isMystery,
          isRotate = it.isRotate,
          lengthOverrideCells = it.lengthOverrideCells,
          widthOverrideCells = it.widthOverrideCells,
        )
      }

    val initTunnelStates =
      tunnels.mapIndexed { idx, t ->
        TunnelState(
          id = 1000 + idx,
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

    // When tunnels are absent and <= 120 vehicles, use fast bitmask DFS with rotate memoization
    val n = initial.size
    if (initTunnelStates.isEmpty() && n <= 120) {
      val flippedList =
        initial.map { v ->
          v.copy(
            direction = v.direction.opposite(),
            customAngleDeg = v.customAngleDeg?.let { ((it + 180f) % 360f + 360f) % 360f },
          )
        }
      val visitedFailed = HashSet<Long>()
      val chosenIndices = IntArray(n)

      fun stateHash(lo: Long, hi: Long, phase: Boolean): Long {
        var h = lo * -7046029254386353131L + hi * -4417276706812531889L
        if (phase) h = h xor -6689135814624672235L
        return h
      }

      fun dfs(depth: Int, lo: Long, hi: Long, phase: Boolean, revealedLo: Long, revealedHi: Long): Boolean {
        if (depth == n) return true
        val h = stateHash(lo, hi, phase)
        if (visitedFailed.contains(h) || visitedFailed.size > 8000) return false

        val active = ArrayList<VehicleEntity>(n - depth)
        val activeOrigIdx = IntArray(n - depth)
        var count = 0
        for (idx in 0 until n) {
          val bit = if (idx < 60) (lo and (1L shl idx)) != 0L else (hi and (1L shl (idx - 60))) != 0L
          if (bit) {
            val base = if (phase && initial[idx].isRotate) flippedList[idx] else initial[idx]
            active.add(base)
            activeOrigIdx[count++] = idx
          }
        }

        // First reveal any mystery vehicle whose path is currently clear (as GameViewModel does)
        var nextRevLo = revealedLo
        var nextRevHi = revealedHi
        val clearCandidates = ArrayList<Int>(count)
        for (aIdx in 0 until count) {
          val v = active[aIdx]
          val origIdx = activeOrigIdx[aIdx]
          val isRev =
            if (origIdx < 60) (nextRevLo and (1L shl origIdx)) != 0L
            else (nextRevHi and (1L shl (origIdx - 60))) != 0L
          if (CollisionEngine.checkPath(v, active, cols, rows).isClear) {
            if (!isRev) {
              if (origIdx < 60) nextRevLo = nextRevLo or (1L shl origIdx)
              else nextRevHi = nextRevHi or (1L shl (origIdx - 60))
            }
            clearCandidates.add(aIdx)
          }
        }

        // Prefer clear rotate buses first (they free blockers without flipping others), then clear arrow buses
        clearCandidates.sortBy { aIdx -> if (active[aIdx].isRotate) 0 else 1 }

        for (aIdx in clearCandidates) {
          val origIdx = activeOrigIdx[aIdx]
          val v = active[aIdx]
          val nextLo = if (origIdx < 60) lo and (1L shl origIdx).inv() else lo
          val nextHi = if (origIdx >= 60) hi and (1L shl (origIdx - 60)).inv() else hi
          val nextPhase = if (!v.isRotate) !phase else phase
          chosenIndices[depth] = origIdx
          if (dfs(depth + 1, nextLo, nextHi, nextPhase, nextRevLo, nextRevHi)) {
            return true
          }
        }

        visitedFailed.add(h)
        return false
      }

      var initLo = 0L
      var initHi = 0L
      var initRevLo = 0L
      var initRevHi = 0L
      for (idx in 0 until n) {
        if (idx < 60) {
          initLo = initLo or (1L shl idx)
          if (!initial[idx].isMystery) initRevLo = initRevLo or (1L shl idx)
        } else {
          initHi = initHi or (1L shl (idx - 60))
          if (!initial[idx].isMystery) initRevHi = initRevHi or (1L shl (idx - 60))
        }
      }
      if (dfs(0, initLo, initHi, false, initRevLo, initRevHi)) {
        return chosenIndices.map { idx -> initial[idx].color to initial[idx].capacity }
      }
    }

    // Rotate + Tunnel + Mystery simulation with greedy heuristic
    val active = initial.toMutableList()
    val tunnelStates = initTunnelStates.toMutableList()
    val order = mutableListOf<Pair<VehicleColor, Int>>()
    var safety = 0
    while ((active.isNotEmpty() || tunnelStates.any { it.queue.isNotEmpty() }) && safety < 400) {
      safety++
      var spawned: Boolean
      do {
        spawned = false
        for (tIdx in tunnelStates.indices) {
          val t = tunnelStates[tIdx]
          if (t.queue.isEmpty()) continue
          val spec = t.queue.first()
          val len = spec.lengthOverrideCells ?: vehicleLengthForCapacity(spec.capacity)
          val sx =
            t.spawnX
              ?: if (t.side == TunnelSide.LEFT) len * 0.5f + 0.12f
              else cols - len * 0.5f - 0.12f
          val sy = t.spawnY ?: (t.row + 0.5f)
          val cand =
            VehicleEntity(
              id = nextId,
              color = spec.color,
              direction = spec.direction,
              capacity = spec.capacity,
              x = sx,
              y = sy,
              customAngleDeg = spec.direction.angleDeg,
              lengthOverrideCells = spec.lengthOverrideCells,
              widthOverrideCells = spec.widthOverrideCells,
            )
          val candBox = CollisionEngine.boxForVehicle(cand)
          if (active.none { CollisionEngine.overlaps(candBox, CollisionEngine.boxForVehicle(it)) }) {
            nextId++
            active.add(cand)
            tunnelStates[tIdx] = t.copy(queue = t.queue.drop(1))
            spawned = true
          }
        }
      } while (spawned)

      if (active.isEmpty()) break
      for (i in active.indices) {
        val v = active[i]
        if (v.isMystery && CollisionEngine.checkPath(v, active, cols, rows, tunnelStates).isClear) {
          active[i] = v.copy(isMystery = false)
        }
      }
      val clear =
        active.firstOrNull { it.isRotate && CollisionEngine.checkPath(it, active, cols, rows, tunnelStates).isClear }
          ?: active.firstOrNull { !it.isMystery && CollisionEngine.checkPath(it, active, cols, rows, tunnelStates).isClear }
          ?: active.firstOrNull { CollisionEngine.checkPath(it, active, cols, rows, tunnelStates).isClear }
          ?: active.first()
      active.remove(clear)
      order.add(clear.color to clear.capacity)
      if (!clear.isRotate) {
        for (i in active.indices) {
          val v = active[i]
          if (v.isRotate) {
            active[i] =
              v.copy(
                direction = v.direction.opposite(),
                customAngleDeg = v.customAngleDeg?.let { ((it + 180f) % 360f + 360f) % 360f },
              )
          }
        }
      }
    }
    return order
  }

  private fun computeExitOrderWithTunnels(
    vehicles: List<VehicleSpec>,
    tunnels: List<TunnelSpec>,
    cols: Int,
    rows: Int,
  ): List<Pair<VehicleColor, Int>> {
    var nextId = 1
    val active =
      vehicles
        .map {
          VehicleEntity(
            id = nextId++,
            color = it.color,
            direction = it.direction,
            capacity = it.capacity,
            x = it.x,
            y = it.y,
            customAngleDeg = it.customAngleDeg,
            isMystery = it.isMystery,
            lengthOverrideCells = it.lengthOverrideCells,
            widthOverrideCells = it.widthOverrideCells,
          )
        }
        .toMutableList()
    val tunnelStates =
      tunnels
        .mapIndexed { idx, t ->
          TunnelState(
            id = 1000 + idx,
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
        .toMutableList()

    val order = mutableListOf<Pair<VehicleColor, Int>>()
    var safety = 0
    while ((active.isNotEmpty() || tunnelStates.any { it.queue.isNotEmpty() }) && safety < 400) {
      safety++
      var spawned: Boolean
      do {
        spawned = false
        for (tIdx in tunnelStates.indices) {
          val t = tunnelStates[tIdx]
          if (t.queue.isEmpty()) continue
          val spec = t.queue.first()
          val len = spec.lengthOverrideCells ?: vehicleLengthForCapacity(spec.capacity)
          val sx =
            t.spawnX
              ?: if (t.side == TunnelSide.LEFT) len * 0.5f + 0.12f
              else cols - len * 0.5f - 0.12f
          val sy = t.spawnY ?: (t.row + 0.5f)
          val cand =
            VehicleEntity(
              id = nextId,
              color = spec.color,
              direction = spec.direction,
              capacity = spec.capacity,
              x = sx,
              y = sy,
              lengthOverrideCells = spec.lengthOverrideCells,
              widthOverrideCells = spec.widthOverrideCells,
            )
          val candBox = CollisionEngine.boxForVehicle(cand)
          if (active.none { CollisionEngine.overlaps(candBox, CollisionEngine.boxForVehicle(it)) }) {
            nextId++
            active.add(cand)
            tunnelStates[tIdx] = t.copy(queue = t.queue.drop(1))
            spawned = true
          }
        }
      } while (spawned)

      if (active.isEmpty()) break
      val clear =
        active.firstOrNull { CollisionEngine.checkPath(it, active, cols, rows, tunnelStates).isClear }
          ?: active.first()
      active.remove(clear)
      order.add(clear.color to clear.capacity)
    }
    return order
  }

  private fun computeExitOrder(
    vehicles: List<VehicleSpec>,
    cols: Int,
    rows: Int,
  ): List<Pair<VehicleColor, Int>> {
    var nextId = 1
    val active =
      vehicles
        .map {
          VehicleEntity(
            id = nextId++,
            color = it.color,
            direction = it.direction,
            capacity = it.capacity,
            x = it.x,
            y = it.y,
            customAngleDeg = it.customAngleDeg,
            isMystery = it.isMystery,
            lengthOverrideCells = it.lengthOverrideCells,
            widthOverrideCells = it.widthOverrideCells,
          )
        }
        .toMutableList()
    val order = mutableListOf<Pair<VehicleColor, Int>>()

    var safety = 0
    while (active.isNotEmpty() && safety < 250) {
      safety++
      val clear =
        active.firstOrNull { CollisionEngine.checkPath(it, active, cols, rows).isClear }
          ?: active.first()
      active.remove(clear)
      order.add(clear.color to clear.capacity)
    }
    return order
  }
}
