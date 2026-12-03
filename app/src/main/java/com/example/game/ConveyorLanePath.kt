package com.example.game

import kotlin.math.abs
import kotlin.math.hypot

enum class ConveyorSegment {
  LEFT_ARM,
  RIGHT_ARM,
  RING,
}

enum class TrackLoopShape {
  LEVEL1_OVAL,
  LEVEL2_ROUNDED_OVAL,
  LEVEL4_HEART_LOOP,
  LEVEL5_BOOT_LOOP,
  LEVEL7_EYE_LOOP,
  LEVEL8_TRIANGLE_LOOP,
  LEVEL11_CREAM_OVAL,
  LEVEL12_CREAM_EYE,
  LEVEL13_CREAM_BOOT,
  LEVEL14_CREAM_TRIANGLE,
}

fun trackShapeForLevel(levelNumber: Int): TrackLoopShape =
  when {
    levelNumber <= 1 -> TrackLoopShape.LEVEL1_OVAL
    levelNumber == 4 || levelNumber == 10 -> TrackLoopShape.LEVEL4_HEART_LOOP
    levelNumber == 5 -> TrackLoopShape.LEVEL5_BOOT_LOOP
    levelNumber == 7 -> TrackLoopShape.LEVEL7_EYE_LOOP
    levelNumber == 8 || levelNumber == 9 -> TrackLoopShape.LEVEL8_TRIANGLE_LOOP
    levelNumber == 11 -> TrackLoopShape.LEVEL11_CREAM_OVAL
    levelNumber == 12 -> TrackLoopShape.LEVEL12_CREAM_EYE
    levelNumber == 13 -> TrackLoopShape.LEVEL13_CREAM_BOOT
    levelNumber >= 14 -> TrackLoopShape.LEVEL14_CREAM_TRIANGLE
    else -> TrackLoopShape.LEVEL2_ROUNDED_OVAL
  }

data class LaneSample(
  val x: Float,
  val y: Float,
  val tx: Float,
  val ty: Float,
  val nx: Float,
  val ny: Float,
)

private data class ArcPoint(
  val dist: Float,
  val x: Float,
  val y: Float,
  val tx: Float,
  val ty: Float,
)

/**
 * Continuous Catmull-Rom arc-length lane geometry matching the top U-shaped road & oval loop:
 * - Left arm enters from top-left down into the oval ring at left junction (ringDist = 0)
 * - Right arm enters from top-right down into the oval ring at right junction (ringDist = rightEntryRingDistDp)
 * - Closed oval ring circulates smoothly around bottom boarding zone -> right -> top -> left
 */
class LaneGeometry(
  val widthDp: Float,
  val heightDp: Float,
  val passengerSizeScale: Float = 1.0f,
  val trackShape: TrackLoopShape = TrackLoopShape.LEVEL1_OVAL,
) {
  private val sizeScale: Float = passengerSizeScale.coerceIn(0.65f, 1.50f)
  private val spriteScaleBase: Float = minOf(widthDp / 360f, heightDp / 800f).coerceAtLeast(0.75f)
  // Taller plump upright chibi proportions for Level 1 matching original game; other levels preserved
  val passengerSpriteWidthDp: Float =
    when (trackShape) {
      TrackLoopShape.LEVEL1_OVAL -> 18.4f
      TrackLoopShape.LEVEL11_CREAM_OVAL, TrackLoopShape.LEVEL12_CREAM_EYE, TrackLoopShape.LEVEL13_CREAM_BOOT, TrackLoopShape.LEVEL14_CREAM_TRIANGLE -> 15.6f
      else -> 15.4f
    } * spriteScaleBase * sizeScale
  val passengerSpriteHeightDp: Float =
    passengerSpriteWidthDp * (216f / 180f) *
      (if (trackShape == TrackLoopShape.LEVEL1_OVAL) 0.95f else 0.92f)
  val safeHalfRoadWidthDp: Float =
    when (trackShape) {
      TrackLoopShape.LEVEL14_CREAM_TRIANGLE -> minOf(widthDp * 0.0615f, heightDp * 0.0232f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL13_CREAM_BOOT -> minOf(widthDp * 0.0615f, heightDp * 0.0228f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL12_CREAM_EYE -> minOf(widthDp * 0.0615f, heightDp * 0.0226f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL11_CREAM_OVAL -> minOf(widthDp * 0.0700f, heightDp * 0.0202f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL8_TRIANGLE_LOOP -> minOf(widthDp * 0.0618f, heightDp * 0.0211f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL7_EYE_LOOP -> minOf(widthDp * 0.0620f, heightDp * 0.0213f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL5_BOOT_LOOP -> minOf(widthDp * 0.0625f, heightDp * 0.0212f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL4_HEART_LOOP -> minOf(widthDp * 0.0640f, heightDp * 0.0210f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL2_ROUNDED_OVAL -> minOf(widthDp * 0.0650f, heightDp * 0.0207f).coerceAtLeast(15.2f)
      TrackLoopShape.LEVEL1_OVAL -> minOf(widthDp * 0.0542f, heightDp * 0.0207f).coerceAtLeast(15.2f)
    }
  val colStepDp: Float = passengerSpriteWidthDp * 0.58f
  val passengerSlotWidthDp: Float = colStepDp
  val passengerWidthDp: Float = passengerSpriteWidthDp * 0.78f
  val rowSpacingDp: Float
  val armHoldStopOffsetDp: Float =
    when (trackShape) {
      TrackLoopShape.LEVEL14_CREAM_TRIANGLE -> 0.058f * widthDp + passengerSpriteWidthDp * 0.50f
      TrackLoopShape.LEVEL13_CREAM_BOOT -> 0.058f * widthDp + passengerSpriteWidthDp * 0.50f
      TrackLoopShape.LEVEL12_CREAM_EYE -> 0.058f * widthDp + passengerSpriteWidthDp * 0.50f
      TrackLoopShape.LEVEL11_CREAM_OVAL -> 0.052f * widthDp + passengerSpriteWidthDp * 0.46f
      TrackLoopShape.LEVEL8_TRIANGLE_LOOP -> 0.066f * widthDp + passengerSpriteWidthDp * 0.55f
      TrackLoopShape.LEVEL7_EYE_LOOP -> 0.066f * widthDp + passengerSpriteWidthDp * 0.55f
      TrackLoopShape.LEVEL5_BOOT_LOOP -> 0.066f * widthDp + passengerSpriteWidthDp * 0.55f
      TrackLoopShape.LEVEL4_HEART_LOOP -> 0.066f * widthDp + passengerSpriteWidthDp * 0.55f
      TrackLoopShape.LEVEL2_ROUNDED_OVAL -> 0.070f * widthDp + passengerSpriteWidthDp * 0.55f
      TrackLoopShape.LEVEL1_OVAL -> 0.049f * widthDp + passengerSpriteWidthDp * 0.35f
    }

  private val ringPoints: List<ArcPoint>
  private val leftArmPoints: List<ArcPoint>
  private val rightArmPoints: List<ArcPoint>

  val ringLenDp: Float
  val leftArmLenDp: Float
  val rightArmLenDp: Float
  val leftEntryRingDistDp: Float
  val rightEntryRingDistDp: Float
  val boardingGateCenterDp: Float
  val boardingGateHalfWindowDp: Float
  val boardingStartDp: Float
  val boardingEndDp: Float

  init {
    if (trackShape == TrackLoopShape.LEVEL14_CREAM_TRIANGLE) {
      // Exact cream-bordered triangular-dome loop & feeder arms extracted from game_road_loop_level14.png scaled into top 0.355f box (CLOCKWISE)
      val rH = 0.355f
      val ringControl = listOf(
        pt(0.2505f, 0.7302f * rH), // 0: 9 o'clock left arm junction
        pt(0.2769f, 0.6566f * rH), // 1: 10 o'clock upper-left curve
        pt(0.3124f, 0.5880f * rH), // 2: left slope lower
        pt(0.3574f, 0.5230f * rH), // 3: left slope mid
        pt(0.4098f, 0.4676f * rH), // 4: left slope upper
        pt(0.4560f, 0.4360f * rH), // 5: top-left apex lead
        pt(0.5000f, 0.4220f * rH), // 6: 12 o'clock top apex
        pt(0.5478f, 0.4385f * rH), // 7: top-right apex descent
        pt(0.6071f, 0.4833f * rH), // 8: right slope upper
        pt(0.6556f, 0.5406f * rH), // 9: right slope mid
        pt(0.6977f, 0.6068f * rH), // 10: right slope lower
        pt(0.7316f, 0.6781f * rH), // 11: 2 o'clock upper-right curve (right arm joins shortly after)
        pt(0.7533f, 0.7547f * rH), // 12: 3 o'clock lower-right curve
        pt(0.7336f, 0.8299f * rH), // 13: 4 o'clock bottom-right bend
        pt(0.6716f, 0.8724f * rH), // 14: 5 o'clock bottom-right lead-in
        pt(0.6015f, 0.8917f * rH), // 15: bottom-right gate approach
        pt(0.5000f, 0.8985f * rH), // 16: 6 o'clock boarding gate center
        pt(0.3805f, 0.8880f * rH), // 17: bottom-left gate approach
        pt(0.3102f, 0.8641f * rH), // 18: 7 o'clock bottom-left bend
        pt(0.2551f, 0.8128f * rH), // 19: 8 o'clock lower-left curve
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 44f)

      val leftEntryIdx = 2
      val rightEntryIdx = 11 * stepsPerSeg + 8
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[16 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.0223f, 0.0000f * rH),
        pt(0.0182f, 0.0424f * rH),
        pt(0.0108f, 0.1221f * rH),
        pt(0.0062f, 0.2018f * rH),
        pt(0.0061f, 0.2821f * rH),
        pt(0.0099f, 0.3622f * rH),
        pt(0.0191f, 0.4405f * rH),
        pt(0.0355f, 0.5194f * rH),
        pt(0.0630f, 0.5943f * rH),
        pt(0.1086f, 0.6542f * rH),
        pt(0.1758f, 0.6896f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.9660f, 0.0000f * rH),
        pt(0.9681f, 0.0168f * rH),
        pt(0.9745f, 0.0957f * rH),
        pt(0.9785f, 0.1755f * rH),
        pt(0.9795f, 0.2556f * rH),
        pt(0.9765f, 0.3353f * rH),
        pt(0.9690f, 0.4146f * rH),
        pt(0.9555f, 0.4944f * rH),
        pt(0.9323f, 0.5732f * rH),
        pt(0.8937f, 0.6389f * rH),
        pt(0.8322f, 0.6808f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL13_CREAM_BOOT) {
      // Exact cream-bordered winding boot loop & feeder arms extracted from game_road_loop_level13.png scaled into top 0.358f box (CLOCKWISE)
      val rH = 0.358f
      val ringControl = listOf(
        pt(0.2542f, 0.5135f * rH), // 0: 9 o'clock left arm junction
        pt(0.2612f, 0.4389f * rH), // 1: upper-left corner rise
        pt(0.3076f, 0.3869f * rH), // 2: top-left arch
        pt(0.3714f, 0.3685f * rH), // 3: top straight left
        pt(0.4380f, 0.3663f * rH), // 4: top straight mid
        pt(0.5048f, 0.3786f * rH), // 5: top-right curve entry
        pt(0.5569f, 0.4260f * rH), // 6: upper-right bend
        pt(0.5658f, 0.4948f * rH), // 7: neck upper vertical
        pt(0.5742f, 0.5681f * rH), // 8: neck lower vertical
        pt(0.6169f, 0.6248f * rH), // 9: inner bend into lobe
        pt(0.6802f, 0.6560f * rH), // 10: lobe top slope
        pt(0.7371f, 0.6990f * rH), // 11: lobe upper-right corner
        pt(0.7561f, 0.7704f * rH), // 12: lobe far-right
        pt(0.7344f, 0.8374f * rH), // 13: lobe lower-right corner
        pt(0.6779f, 0.8723f * rH), // 14: bottom straight right
        pt(0.6123f, 0.8819f * rH), // 15: bottom straight mid-right
        pt(0.5444f, 0.8853f * rH), // 16: bottom straight right of gate
        pt(0.4761f, 0.8863f * rH), // 17: 6 o'clock bottom center (boarding gate)
        pt(0.4080f, 0.8862f * rH), // 18: bottom straight left of gate
        pt(0.3406f, 0.8782f * rH), // 19: bottom straight left
        pt(0.2767f, 0.8256f * rH), // 20: bottom-left corner
        pt(0.2575f, 0.7388f * rH), // 21: left vertical lower
        pt(0.2553f, 0.6650f * rH), // 22: left vertical mid
        pt(0.2546f, 0.5891f * rH), // 23: left vertical upper
      )
      val stepsPerSeg = 12
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 44f)

      val leftEntryIdx = 2
      val rightEntryIdx = 6 * stepsPerSeg + 6
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[16 * stepsPerSeg + 10].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.0169f, 0.0000f * rH),
        pt(0.0158f, 0.0717f * rH),
        pt(0.0155f, 0.1469f * rH),
        pt(0.0167f, 0.2229f * rH),
        pt(0.0211f, 0.2976f * rH),
        pt(0.0307f, 0.3706f * rH),
        pt(0.0507f, 0.4379f * rH),
        pt(0.0931f, 0.4934f * rH),
        pt(0.1568f, 0.5161f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.8585f, 0.0000f * rH),
        pt(0.8583f, 0.0435f * rH),
        pt(0.8574f, 0.1194f * rH),
        pt(0.8537f, 0.1960f * rH),
        pt(0.8467f, 0.2718f * rH),
        pt(0.8313f, 0.3459f * rH),
        pt(0.7955f, 0.4087f * rH),
        pt(0.7410f, 0.4444f * rH),
        pt(0.6776f, 0.4609f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL12_CREAM_EYE) {
      // Exact cream-rimmed pointed-eye loop & symmetrical curved arms extracted from game_road_loop_level12.png scaled into top 0.3607f box (CLOCKWISE)
      val rH = 0.3607f
      val ringControl = listOf(
        pt(0.2535f, 0.6780f * rH), // 0: 9 o'clock left curve mid
        pt(0.2685f, 0.6100f * rH), // 1: 10 o'clock upper-left curve
        pt(0.3120f, 0.5580f * rH), // 2: top-left arm junction
        pt(0.3735f, 0.5218f * rH), // 3: top-left arch
        pt(0.4350f, 0.4840f * rH), // 4: top-left peak approach
        pt(0.5000f, 0.4641f * rH), // 5: 12 o'clock top center tip
        pt(0.5650f, 0.4840f * rH), // 6: top-right peak descent
        pt(0.6262f, 0.5223f * rH), // 7: top-right arch
        pt(0.6880f, 0.5580f * rH), // 8: top-right arm junction
        pt(0.7315f, 0.6100f * rH), // 9: 2 o'clock upper-right curve
        pt(0.7455f, 0.6780f * rH), // 10: 3 o'clock right curve mid
        pt(0.7190f, 0.7520f * rH), // 11: 4 o'clock lower-right curve
        pt(0.6500f, 0.8220f * rH), // 12: bottom-right slope
        pt(0.5720f, 0.8730f * rH), // 13: bottom-right gate approach
        pt(0.5000f, 0.8953f * rH), // 14: 6 o'clock bottom tip (boarding gate)
        pt(0.4280f, 0.8730f * rH), // 15: bottom-left gate approach
        pt(0.3500f, 0.8220f * rH), // 16: bottom-left slope
        pt(0.2810f, 0.7520f * rH), // 17: 8 o'clock lower-left curve
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 46f)

      val leftEntryIdx = 2 * stepsPerSeg
      val rightEntryIdx = 8 * stepsPerSeg
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[14 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.2475f, 0.0000f * rH),
        pt(0.2287f, 0.0500f * rH),
        pt(0.2093f, 0.1000f * rH),
        pt(0.1870f, 0.1600f * rH),
        pt(0.1667f, 0.2200f * rH),
        pt(0.1488f, 0.2800f * rH),
        pt(0.1364f, 0.3400f * rH),
        pt(0.1364f, 0.4000f * rH),
        pt(0.1498f, 0.4400f * rH),
        pt(0.1756f, 0.4800f * rH),
        pt(0.2320f, 0.5280f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.7525f, 0.0000f * rH),
        pt(0.7693f, 0.0500f * rH),
        pt(0.7886f, 0.1000f * rH),
        pt(0.8102f, 0.1600f * rH),
        pt(0.8307f, 0.2200f * rH),
        pt(0.8494f, 0.2800f * rH),
        pt(0.8602f, 0.3400f * rH),
        pt(0.8602f, 0.4000f * rH),
        pt(0.8477f, 0.4400f * rH),
        pt(0.8219f, 0.4800f * rH),
        pt(0.7680f, 0.5280f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL11_CREAM_OVAL) {
      // Exact cream-rimmed oval loop & feeder arms extracted from game_road_loop_level11.png scaled into top 0.3607f box (CLOCKWISE)
      val rH = 0.3607f
      val ringControl = listOf(
        pt(0.1995f, 0.7280f * rH), // 0: 9 o'clock left junction
        pt(0.2400f, 0.6380f * rH), // 1: 10 o'clock upper-left lead
        pt(0.3150f, 0.6000f * rH), // 2: 11 o'clock upper-left arch
        pt(0.4100f, 0.5855f * rH), // 3: top-left straight
        pt(0.5000f, 0.5830f * rH), // 4: 12 o'clock top center
        pt(0.5900f, 0.5855f * rH), // 5: top-right straight
        pt(0.6850f, 0.6000f * rH), // 6: 1 o'clock upper-right arch
        pt(0.7640f, 0.6380f * rH), // 7: 2 o'clock upper-right lead
        pt(0.8115f, 0.7280f * rH), // 8: 3 o'clock right junction
        pt(0.7660f, 0.8190f * rH), // 9: 4 o'clock lower-right curve
        pt(0.6860f, 0.8640f * rH), // 10: 5 o'clock bottom-right lead
        pt(0.5900f, 0.8825f * rH), // 11: bottom-right gate approach
        pt(0.5000f, 0.8844f * rH), // 12: 6 o'clock boarding gate center
        pt(0.4100f, 0.8825f * rH), // 13: bottom-left gate approach
        pt(0.3190f, 0.8635f * rH), // 14: 7 o'clock bottom-left lead
        pt(0.2420f, 0.8185f * rH), // 15: 8 o'clock lower-left curve
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.6f * spriteScaleBase, ringLenDp / 44f)

      val leftEntryIdx = 8
      val rightEntryIdx = 8 * stepsPerSeg - 8
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[12 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(-0.0620f, 0.0000f * rH),
        pt(-0.0880f, 0.1400f * rH),
        pt(-0.0950f, 0.2800f * rH),
        pt(-0.0700f, 0.4250f * rH),
        pt(-0.0320f, 0.5050f * rH),
        pt( 0.0200f, 0.5675f * rH),
        pt( 0.0680f, 0.6250f * rH),
        pt( 0.1160f, 0.6620f * rH),
        pt( 0.1620f, 0.6760f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(1.0620f, 0.0000f * rH),
        pt(1.0880f, 0.1400f * rH),
        pt(1.0950f, 0.2800f * rH),
        pt(1.0700f, 0.4250f * rH),
        pt(1.0320f, 0.5050f * rH),
        pt(0.9800f, 0.5780f * rH),
        pt(0.9320f, 0.6340f * rH),
        pt(0.8840f, 0.6680f * rH),
        pt(0.8420f, 0.6800f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL8_TRIANGLE_LOOP) {
      // Exact rounded-triangle loop & wide outer feeder arms extracted from game_road_loop_level8.png scaled into top 0.326f box (CLOCKWISE)
      val rH = 0.326f
      val ringControl = listOf(
        pt(0.2506f, 0.7300f * rH), // 0: 9 o'clock left arm junction
        pt(0.2768f, 0.6569f * rH), // 1: 10 o'clock upper-left curve
        pt(0.3125f, 0.5881f * rH), // 2: left slope lower
        pt(0.3573f, 0.5230f * rH), // 3: left slope mid
        pt(0.4094f, 0.4678f * rH), // 4: left slope upper
        pt(0.4560f, 0.4360f * rH), // 5: top-left apex lead
        pt(0.5000f, 0.4240f * rH), // 6: 12 o'clock top apex
        pt(0.5475f, 0.4384f * rH), // 7: top-right apex descent
        pt(0.6072f, 0.4833f * rH), // 8: right slope upper
        pt(0.6557f, 0.5408f * rH), // 9: right slope mid
        pt(0.6978f, 0.6071f * rH), // 10: right slope lower
        pt(0.7316f, 0.6778f * rH), // 11: 2 o'clock upper-right curve
        pt(0.7510f, 0.7360f * rH), // 12: 3 o'clock right arm junction
        pt(0.7450f, 0.7940f * rH), // 13: 4 o'clock lower-right curve
        pt(0.7120f, 0.8480f * rH), // 14: bottom-right bend
        pt(0.6520f, 0.8800f * rH), // 15: bottom-right lead-in
        pt(0.5760f, 0.8950f * rH), // 16: bottom-right gate approach
        pt(0.5000f, 0.8970f * rH), // 17: 6 o'clock boarding gate
        pt(0.4240f, 0.8950f * rH), // 18: bottom-left gate approach
        pt(0.3480f, 0.8780f * rH), // 19: bottom-left bend
        pt(0.2850f, 0.8440f * rH), // 20: 8 o'clock lower-left curve
        pt(0.2540f, 0.7940f * rH), // 21: lower-left lead-up
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 46f)

      val leftEntryIdx = 0
      val rightEntryIdx = 12 * stepsPerSeg
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[17 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.0223f, 0.0000f * rH),
        pt(0.0183f, 0.0425f * rH),
        pt(0.0108f, 0.1219f * rH),
        pt(0.0063f, 0.2019f * rH),
        pt(0.0060f, 0.2822f * rH),
        pt(0.0098f, 0.3616f * rH),
        pt(0.0192f, 0.4410f * rH),
        pt(0.0355f, 0.5192f * rH),
        pt(0.0629f, 0.5942f * rH),
        pt(0.1082f, 0.6539f * rH),
        pt(0.1755f, 0.6895f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.9660f, 0.0000f * rH),
        pt(0.9680f, 0.0165f * rH),
        pt(0.9744f, 0.0955f * rH),
        pt(0.9784f, 0.1755f * rH),
        pt(0.9793f, 0.2557f * rH),
        pt(0.9764f, 0.3353f * rH),
        pt(0.9690f, 0.4152f * rH),
        pt(0.9553f, 0.4950f * rH),
        pt(0.9322f, 0.5729f * rH),
        pt(0.8935f, 0.6391f * rH),
        pt(0.8324f, 0.6807f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL7_EYE_LOOP) {
      // Exact eye/almond-shaped loop & symmetric feeder arms extracted from game_road_loop_level7.png scaled into top 0.326f box (CLOCKWISE)
      val rH = 0.326f
      val ringControl = listOf(
        pt(0.2535f, 0.6800f * rH), // 0: 9 o'clock left curve mid
        pt(0.2685f, 0.6120f * rH), // 1: 10 o'clock upper-left curve
        pt(0.3120f, 0.5580f * rH), // 2: top-left arm junction
        pt(0.3735f, 0.5218f * rH), // 3: top-left arch
        pt(0.4350f, 0.4840f * rH), // 4: top-left peak approach
        pt(0.5000f, 0.4641f * rH), // 5: 12 o'clock top center tip
        pt(0.5650f, 0.4840f * rH), // 6: top-right peak descent
        pt(0.6262f, 0.5223f * rH), // 7: top-right arch
        pt(0.6880f, 0.5580f * rH), // 8: top-right arm junction
        pt(0.7315f, 0.6120f * rH), // 9: 2 o'clock upper-right curve
        pt(0.7455f, 0.6800f * rH), // 10: 3 o'clock right curve mid
        pt(0.7190f, 0.7533f * rH), // 11: 4 o'clock lower-right curve
        pt(0.6500f, 0.8220f * rH), // 12: bottom-right slope
        pt(0.5720f, 0.8730f * rH), // 13: bottom-right gate approach
        pt(0.5000f, 0.8956f * rH), // 14: 6 o'clock bottom tip (boarding gate)
        pt(0.4280f, 0.8730f * rH), // 15: bottom-left gate approach
        pt(0.3500f, 0.8220f * rH), // 16: bottom-left slope
        pt(0.2810f, 0.7533f * rH), // 17: 8 o'clock lower-left curve
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 46f)

      val leftEntryIdx = 2 * stepsPerSeg
      val rightEntryIdx = 8 * stepsPerSeg
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[14 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.2463f, 0.0000f * rH),
        pt(0.2287f, 0.0500f * rH),
        pt(0.2097f, 0.1000f * rH),
        pt(0.1875f, 0.1600f * rH),
        pt(0.1670f, 0.2200f * rH),
        pt(0.1491f, 0.2800f * rH),
        pt(0.1369f, 0.3400f * rH),
        pt(0.1375f, 0.4000f * rH),
        pt(0.1523f, 0.4400f * rH),
        pt(0.1793f, 0.4800f * rH),
        pt(0.2320f, 0.5280f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.7534f, 0.0000f * rH),
        pt(0.7705f, 0.0500f * rH),
        pt(0.7901f, 0.1000f * rH),
        pt(0.8119f, 0.1600f * rH),
        pt(0.8324f, 0.2200f * rH),
        pt(0.8503f, 0.2800f * rH),
        pt(0.8611f, 0.3400f * rH),
        pt(0.8605f, 0.4000f * rH),
        pt(0.8477f, 0.4400f * rH),
        pt(0.8219f, 0.4800f * rH),
        pt(0.7680f, 0.5280f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL5_BOOT_LOOP) {
      // Exact asymmetric boot-shaped loop & arms extracted from game_road_loop_level5.png scaled into top 0.324f box (CLOCKWISE)
      val rH = 0.324f
      val ringControl = listOf(
        pt(0.2555f, 0.5208f * rH), // 0: 9 o'clock left arm junction
        pt(0.2632f, 0.4448f * rH), // 1: upper-left corner
        pt(0.3095f, 0.3920f * rH), // 2: top-left arch
        pt(0.3743f, 0.3754f * rH), // 3: top straight left
        pt(0.4409f, 0.3735f * rH), // 4: top straight mid
        pt(0.5071f, 0.3852f * rH), // 5: top-right curve entry
        pt(0.5610f, 0.4319f * rH), // 6: top-right corner (right arm merges right after)
        pt(0.5688f, 0.5025f * rH), // 7: neck upper vertical
        pt(0.5754f, 0.5753f * rH), // 8: neck lower vertical
        pt(0.6153f, 0.6333f * rH), // 9: inner bend into lobe
        pt(0.6789f, 0.6669f * rH), // 10: lobe top slope
        pt(0.7350f, 0.7094f * rH), // 11: lobe upper-right corner
        pt(0.7542f, 0.7812f * rH), // 12: lobe far-right
        pt(0.7340f, 0.8509f * rH), // 13: lobe lower-right corner
        pt(0.6769f, 0.8864f * rH), // 14: bottom straight right
        pt(0.6112f, 0.8947f * rH), // 15: bottom straight mid-right
        pt(0.5431f, 0.8975f * rH), // 16: bottom straight near gate
        pt(0.4754f, 0.8981f * rH), // 17: 6 o'clock bottom center (boarding gate)
        pt(0.4070f, 0.8980f * rH), // 18: bottom straight left of gate
        pt(0.3400f, 0.8914f * rH), // 19: bottom straight left
        pt(0.2755f, 0.8400f * rH), // 20: bottom-left corner
        pt(0.2559f, 0.7478f * rH), // 21: left vertical lower
        pt(0.2552f, 0.6739f * rH), // 22: left vertical mid
        pt(0.2555f, 0.5976f * rH), // 23: left vertical upper
      )
      val stepsPerSeg = 12
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 46f)

      val leftEntryIdx = 2
      val rightEntryIdx = 6 * stepsPerSeg + 6
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[16 * stepsPerSeg + 8].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.0360f, 0.0000f * rH),
        pt(0.0360f, 0.0725f * rH),
        pt(0.0365f, 0.1481f * rH),
        pt(0.0375f, 0.2237f * rH),
        pt(0.0405f, 0.2987f * rH),
        pt(0.0460f, 0.3738f * rH),
        pt(0.0560f, 0.4447f * rH),
        pt(0.0920f, 0.5030f * rH),
        pt(0.1570f, 0.5255f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.8737f, 0.0000f * rH),
        pt(0.8737f, 0.0444f * rH),
        pt(0.8700f, 0.1206f * rH),
        pt(0.8645f, 0.1967f * rH),
        pt(0.8548f, 0.2715f * rH),
        pt(0.8367f, 0.3462f * rH),
        pt(0.8020f, 0.4100f * rH),
        pt(0.7461f, 0.4472f * rH),
        pt(0.6813f, 0.4648f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL4_HEART_LOOP) {
      // Exact heart/M-shaped loop & arms extracted from game_road_loop_level4.png scaled into top 0.324f box (CLOCKWISE)
      val rH = 0.324f
      val ringControl = listOf(
        pt(0.2785f, 0.7000f * rH), // 0: 9 o'clock left curve mid
        pt(0.2980f, 0.5950f * rH), // 1: 10 o'clock upper-left rise
        pt(0.3600f, 0.5270f * rH), // 2: top-left lobe peak
        pt(0.4250f, 0.5650f * rH), // 3: top-left inner descent
        pt(0.5000f, 0.6034f * rH), // 4: 12 o'clock center dip
        pt(0.5750f, 0.5650f * rH), // 5: top-right inner ascent
        pt(0.6400f, 0.5270f * rH), // 6: top-right lobe peak
        pt(0.7020f, 0.5950f * rH), // 7: 2 o'clock upper-right descent
        pt(0.7215f, 0.7000f * rH), // 8: 3 o'clock right curve mid
        pt(0.7050f, 0.8050f * rH), // 9: 4 o'clock lower-right curve
        pt(0.6450f, 0.8760f * rH), // 10: bottom-right corner
        pt(0.5750f, 0.9000f * rH), // 11: bottom straight right
        pt(0.5000f, 0.9025f * rH), // 12: 6 o'clock bottom center (boarding gate)
        pt(0.4250f, 0.9000f * rH), // 13: bottom straight left
        pt(0.3550f, 0.8760f * rH), // 14: bottom-left corner
        pt(0.2950f, 0.8050f * rH), // 15: 8 o'clock lower-left curve
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 46f)

      val leftEntryIdx = 2
      val rightEntryIdx = 8 * stepsPerSeg - 2
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[12 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(0.1073f, 0.000f * rH),
        pt(0.0894f, 0.120f * rH),
        pt(0.0747f, 0.240f * rH),
        pt(0.0674f, 0.360f * rH),
        pt(0.0723f, 0.480f * rH),
        pt(0.0840f, 0.560f * rH),
        pt(0.1180f, 0.620f * rH),
        pt(0.1600f, 0.655f * rH),
        pt(0.2050f, 0.672f * rH),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.8927f, 0.000f * rH),
        pt(0.9106f, 0.120f * rH),
        pt(0.9253f, 0.240f * rH),
        pt(0.9326f, 0.360f * rH),
        pt(0.9277f, 0.480f * rH),
        pt(0.9160f, 0.560f * rH),
        pt(0.8820f, 0.620f * rH),
        pt(0.8400f, 0.655f * rH),
        pt(0.7950f, 0.672f * rH),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else if (trackShape == TrackLoopShape.LEVEL2_ROUNDED_OVAL) {
      // Exact rounded-oval center track extracted from game_rounded_road_loop_level2.png (CLOCKWISE)
      val ringControl = listOf(
        pt(0.2165f, 0.2350f), // 0: 9 o'clock left curve mid
        pt(0.2470f, 0.2042f), // 1: top-left corner
        pt(0.3100f, 0.1930f), // 2: top-left lead-in
        pt(0.4100f, 0.1876f), // 3: top straight left
        pt(0.5000f, 0.1868f), // 4: top center
        pt(0.5900f, 0.1876f), // 5: top straight right
        pt(0.6900f, 0.1930f), // 6: top-right lead-out
        pt(0.7530f, 0.2042f), // 7: top-right corner
        pt(0.7835f, 0.2350f), // 8: 3 o'clock right curve mid
        pt(0.7530f, 0.2645f), // 9: bottom-right corner
        pt(0.6900f, 0.2775f), // 10: bottom-right lead-in
        pt(0.5900f, 0.2836f), // 11: bottom straight right
        pt(0.5000f, 0.2844f), // 12: bottom center (boarding gate)
        pt(0.4100f, 0.2836f), // 13: bottom straight left
        pt(0.3100f, 0.2775f), // 14: bottom-left lead-in
        pt(0.2470f, 0.2645f), // 15: bottom-left corner
      )
      val stepsPerSeg = 16
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = stepsPerSeg)
      ringLenDp = ringPoints.last().dist
      rowSpacingDp = maxOf(9.4f * spriteScaleBase, ringLenDp / 46f)

      val leftEntryIdx = 5
      val rightEntryIdx = 7 * stepsPerSeg + 11
      leftEntryRingDistDp = ringPoints[leftEntryIdx].dist
      rightEntryRingDistDp = ringPoints[rightEntryIdx].dist
      boardingGateCenterDp = ringPoints[12 * stepsPerSeg].dist
      boardingGateHalfWindowDp = maxOf(rowSpacingDp * 1.05f, 11.5f * spriteScaleBase)
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[leftEntryIdx]
      val leftJoinLookAhead = ringPoints[(leftEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      // Exact dark-asphalt centerlines measured from game_rounded_road_loop_level2.png
      val leftArmControl = listOf(
        pt( 0.005f, 0.000f),
        pt(-0.008f, 0.065f),
        pt(-0.012f, 0.130f),
        pt( 0.014f, 0.174f),
        pt( 0.042f, 0.1945f),
        pt( 0.065f, 0.2008f),
        pt( 0.095f, 0.2090f),
        pt( 0.125f, 0.2148f),
        pt( 0.155f, 0.2192f),
        pt( 0.188f, 0.2230f),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinPt = ringPoints[rightEntryIdx]
      val rightJoinLookAhead = ringPoints[(rightEntryIdx + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(0.995f, 0.000f),
        pt(1.008f, 0.065f),
        pt(1.012f, 0.130f),
        pt(0.986f, 0.174f),
        pt(0.958f, 0.1945f),
        pt(0.935f, 0.2008f),
        pt(0.905f, 0.2090f),
        pt(0.875f, 0.2148f),
        pt(0.845f, 0.2192f),
        pt(0.812f, 0.2230f),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    } else {
      // Original Level 1 ~46-row dense ring so every row overlaps seamlessly with zero dark gaps
      rowSpacingDp = 10.1f * spriteScaleBase

      // Control points measured directly from game_oval_road_loop_v3.png asphalt centerlines
      // Ordered CLOCKWISE (9h -> 12h -> 3h -> 6h boarding gate -> 9h)
      val ringControl = listOf(
        pt(0.2680f, 0.2041f), // 0: left junction (9 o'clock)
        pt(0.3222f, 0.1520f), // 1: top-left curve (10 o'clock)
        pt(0.4153f, 0.1297f), // 2: top-left arch (11 o'clock)
        pt(0.5000f, 0.1243f), // 3: top-center (12 o'clock)
        pt(0.5847f, 0.1297f), // 4: top-right arch (1 o'clock)
        pt(0.6773f, 0.1520f), // 5: top-right curve (2 o'clock)
        pt(0.7320f, 0.2041f), // 6: right junction (3 o'clock)
        pt(0.6792f, 0.2564f), // 7: bottom-right curve (4 o'clock)
        pt(0.5838f, 0.2780f), // 8: bottom-right exit arch (5 o'clock)
        pt(0.5000f, 0.2831f), // 9: bottom-center boarding gate (6 o'clock)
        pt(0.4162f, 0.2780f), // 10: bottom-left approach arch (7 o'clock)
        pt(0.3204f, 0.2566f), // 11: bottom-left curve (8 o'clock)
      )
      ringPoints = buildClosedCatmullRom(ringControl, stepsPerSeg = 22)
      ringLenDp = ringPoints.last().dist

      // Find arc distances at key ring landmarks
      val entryArcOffsetSteps = 8
      leftEntryRingDistDp = ringPoints[entryArcOffsetSteps].dist
      rightEntryRingDistDp = ringPoints[6 * 22 + entryArcOffsetSteps].dist
      boardingGateCenterDp = ringPoints[9 * 22].dist
      // Boarding gate covers a clean row-capture window at bottom center so matching rows board crisply
      boardingGateHalfWindowDp = rowSpacingDp * 0.95f
      boardingStartDp = wrapRing(boardingGateCenterDp - boardingGateHalfWindowDp)
      boardingEndDp = wrapRing(boardingGateCenterDp + boardingGateHalfWindowDp)

      val leftJoinPt = ringPoints[entryArcOffsetSteps]
      val leftJoinLookAhead = ringPoints[(entryArcOffsetSteps + 6).coerceAtMost(ringPoints.lastIndex)]
      val leftArmControl = listOf(
        pt(-0.0400f, 0.0060f),
        pt(-0.0330f, 0.0380f),
        pt(-0.0170f, 0.0780f),
        pt( 0.0080f, 0.1160f),
        pt( 0.0460f, 0.1500f),
        pt( 0.0960f, 0.1730f),
        pt( 0.1540f, 0.1855f),
        pt( 0.2120f, 0.1920f),
        pt( 0.2540f, 0.1925f),
        leftJoinPt.x to leftJoinPt.y,
      )
      leftArmPoints =
        buildOpenCatmullRom(
          control = leftArmControl,
          stepsPerSeg = 20,
          endLookAhead = leftJoinLookAhead.x to leftJoinLookAhead.y,
        )
      leftArmLenDp = leftArmPoints.last().dist

      val rightJoinIndex = 6 * 22 + entryArcOffsetSteps
      val rightJoinPt = ringPoints[rightJoinIndex]
      val rightJoinLookAhead = ringPoints[(rightJoinIndex + 6).coerceAtMost(ringPoints.lastIndex)]
      val rightArmControl = listOf(
        pt(1.0400f, 0.0060f),
        pt(1.0330f, 0.0380f),
        pt(1.0170f, 0.0780f),
        pt(0.9920f, 0.1160f),
        pt(0.9540f, 0.1500f),
        pt(0.9040f, 0.1730f),
        pt(0.8460f, 0.1855f),
        pt(0.7880f, 0.1920f),
        pt(0.7460f, 0.1925f),
        rightJoinPt.x to rightJoinPt.y,
      )
      rightArmPoints =
        buildOpenCatmullRom(
          control = rightArmControl,
          stepsPerSeg = 20,
          endLookAhead = rightJoinLookAhead.x to rightJoinLookAhead.y,
        )
      rightArmLenDp = rightArmPoints.last().dist
    }
  }

  private fun pt(nx: Float, ny: Float): Pair<Float, Float> = (nx * widthDp) to (ny * heightDp)

  /**
   * Returns signed offset along the ring relative to [boardingGateCenterDp] if inside the short
   * [+- boardingGateHalfWindowDp] gate window; otherwise null.
   */
  fun signedGateOffsetDp(segment: ConveyorSegment, distDp: Float): Float? {
    if (segment != ConveyorSegment.RING || ringLenDp <= 0.001f) return null
    val wrapped = wrapRing(distDp)
    var delta = wrapped - boardingGateCenterDp
    val halfRing = ringLenDp * 0.5f
    if (delta > halfRing) delta -= ringLenDp
    if (delta < -halfRing) delta += ringLenDp
    return if (abs(delta) <= boardingGateHalfWindowDp) delta else null
  }

  fun isInBoardingZone(segment: ConveyorSegment, distDp: Float): Boolean {
    return signedGateOffsetDp(segment, distDp) != null
  }

  fun wrapRing(distDp: Float): Float {
    if (ringLenDp <= 0.001f) return 0f
    var m = distDp % ringLenDp
    if (m < 0f) m += ringLenDp
    return m
  }

  fun forwardRingDistance(fromDp: Float, toDp: Float): Float {
    val a = wrapRing(fromDp)
    val b = wrapRing(toDp)
    val d = b - a
    return if (d >= 0f) d else d + ringLenDp
  }

  /**
   * Strictly uniform 1:1 passenger scale across every row and column around the entire loop.
   */
  fun passengerScale(
    @Suppress("UNUSED_PARAMETER") segment: ConveyorSegment,
    @Suppress("UNUSED_PARAMETER") distDp: Float,
  ): Float = 1.0f

  private fun localAsphaltHalfWidthDp(segment: ConveyorSegment, s: LaneSample, distDp: Float = 0f): Float {
    if (trackShape == TrackLoopShape.LEVEL14_CREAM_TRIANGLE) {
      val ringVerticalHalf = 0.0232f * heightDp
      val ringHorizontalHalf = 0.0615f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0232f * heightDp
      val armHorizontalHalf = 0.0600f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL13_CREAM_BOOT) {
      val ringVerticalHalf = 0.0228f * heightDp
      val ringHorizontalHalf = 0.0615f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0228f * heightDp
      val armHorizontalHalf = 0.0615f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL12_CREAM_EYE) {
      val ringVerticalHalf = 0.0226f * heightDp
      val ringHorizontalHalf = 0.0615f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0226f * heightDp
      val armHorizontalHalf = 0.0630f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL11_CREAM_OVAL) {
      val ringVerticalHalf = 0.0202f * heightDp
      val ringHorizontalHalf = 0.0700f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0200f * heightDp
      val armHorizontalHalf = 0.0560f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL8_TRIANGLE_LOOP) {
      val ringVerticalHalf = 0.0211f * heightDp
      val ringHorizontalHalf = 0.0618f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0216f * heightDp
      val armHorizontalHalf = 0.0634f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL7_EYE_LOOP) {
      val ringVerticalHalf = 0.0213f * heightDp
      val ringHorizontalHalf = 0.0620f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0218f * heightDp
      val armHorizontalHalf = 0.0640f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL5_BOOT_LOOP) {
      val ringVerticalHalf = 0.0212f * heightDp
      val ringHorizontalHalf = 0.0625f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0215f * heightDp
      val armHorizontalHalf =
        if (segment == ConveyorSegment.LEFT_ARM) 0.0450f * widthDp else 0.0625f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL4_HEART_LOOP) {
      val ringVerticalHalf = 0.0210f * heightDp
      val ringHorizontalHalf = 0.0640f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0214f * heightDp
      val armHorizontalHalf = 0.0620f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    if (trackShape == TrackLoopShape.LEVEL2_ROUNDED_OVAL) {
      val ringVerticalHalf = 0.0206f * heightDp
      val ringHorizontalHalf = 0.0650f * widthDp
      if (segment == ConveyorSegment.RING) {
        return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
      }
      val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
      val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
      val joinBlend =
        if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
          ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
        } else {
          0f
        }
      val armVerticalHalf = 0.0226f * heightDp
      val armHorizontalHalf = 0.0560f * widthDp
      val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
      val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
      return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
    }
    val ringVerticalHalf = if (s.y < 0.2041f * heightDp) 0.0207f * heightDp else 0.0203f * heightDp
    val ringHorizontalHalf = 0.0542f * widthDp
    if (segment == ConveyorSegment.RING) {
      return s.nx * s.nx * ringHorizontalHalf + s.ny * s.ny * ringVerticalHalf
    }
    val armLen = if (segment == ConveyorSegment.LEFT_ARM) leftArmLenDp else rightArmLenDp
    val blendStart = (armLen - armHoldStopOffsetDp).coerceAtLeast(0f)
    val joinBlend =
      if (distDp > blendStart && armHoldStopOffsetDp > 0.01f) {
        ((distDp - blendStart) / armHoldStopOffsetDp).coerceIn(0f, 1f)
      } else {
        0f
      }
    val armVerticalHalf = 0.0266f * heightDp
    val armHorizontalHalf = 0.0492f * widthDp
    val verticalHalf = armVerticalHalf + (ringVerticalHalf - armVerticalHalf) * joinBlend
    val horizontalHalf = armHorizontalHalf + (ringHorizontalHalf - armHorizontalHalf) * joinBlend
    return s.nx * s.nx * horizontalHalf + s.ny * s.ny * verticalHalf
  }

  fun localSafeHalfRoadWidthDp(segment: ConveyorSegment, distDp: Float): Float {
    return localAsphaltHalfWidthDp(segment, sample(segment, distDp), distDp)
  }

  fun sample(segment: ConveyorSegment, distDp: Float): LaneSample {
    return when (segment) {
      ConveyorSegment.RING -> samplePolyline(ringPoints, wrapRing(distDp), closed = true)
      ConveyorSegment.LEFT_ARM -> sampleArmWithJoinBlend(leftArmPoints, distDp, leftEntryRingDistDp)
      ConveyorSegment.RIGHT_ARM -> sampleArmWithJoinBlend(rightArmPoints, distDp, rightEntryRingDistDp)
    }
  }

  fun passengerCoords(
    segment: ConveyorSegment,
    distDp: Float,
    colInRow: Int,
    widthScale: Float = 1.0f,
    heightScale: Float = 1.0f,
  ): Pair<LaneSample, Pair<Float, Float>> {
    val s = sample(segment, distDp)
    val localHalf = localAsphaltHalfWidthDp(segment, s, distDp)
    val effectiveWidthScale = widthScale.coerceIn(0.65f, 1.65f)
    val effectiveHeightScale = heightScale.coerceIn(0.65f, 1.65f)

    // Asymmetric curb-safe 4-column packing: never climbs onto white curbs (inner or outer), fills dark asphalt cleanly
    val effectiveW = passengerSpriteWidthDp * effectiveWidthScale
    val botHeightFactor = minOf(1.0f, effectiveHeightScale)
    val topHeightFactor =
      if (effectiveHeightScale > 1.0f) 1.0f + (effectiveHeightScale - 1.0f) * 0.25f
      else effectiveHeightScale
    val effectiveTopH = passengerSpriteHeightDp * topHeightFactor
    val effectiveBotH = passengerSpriteHeightDp * botHeightFactor
    val isFullPlumpTrack = trackShape == TrackLoopShape.LEVEL1_OVAL
    val curbMargin = (if (isFullPlumpTrack) 0.58f else 1.10f) * spriteScaleBase
    val horizHalf = effectiveW * (if (isFullPlumpTrack) 0.370f else 0.34f)
    val topVertHalf = effectiveTopH * (if (isFullPlumpTrack) 0.398f else 0.52f)
    val botVertHalf = effectiveBotH * (if (isFullPlumpTrack) 0.448f else 0.43f)
    val posVertHalf = if (s.ny >= 0f) botVertHalf else topVertHalf
    val negVertHalf = if (s.ny >= 0f) topVertHalf else botVertHalf
    val extentPos = hypot(horizHalf * abs(s.nx), posVertHalf * abs(s.ny))
    val extentNeg = hypot(horizHalf * abs(s.nx), negVertHalf * abs(s.ny))
    val maxPosOffset = (localHalf - curbMargin - extentPos).coerceAtLeast(3.0f * spriteScaleBase)
    val minNegOffset = -(localHalf - curbMargin - extentNeg).coerceAtLeast(3.0f * spriteScaleBase)
    val spanOffset = (maxPosOffset - minNegOffset).coerceAtLeast(0f)
    val centerBias = (maxPosOffset + minNegOffset) * 0.5f
    val maxHeadTouchStep = effectiveW * 0.66f
    val localColStep = minOf(maxHeadTouchStep, spanOffset / 3.0f)
    val offset = centerBias + (colInRow - 1.5f) * localColStep
    return s to ((s.x + s.nx * offset) to (s.y + s.ny * offset))
  }

  /**
   * Zero-allocation passenger coordinate & tangent lookup for 60fps canvas rendering.
   * Writes [0]=xDp, [1]=yDp, [2]=tx, [3]=ty into [out4].
   */
  fun writePassengerCoords(
    segment: ConveyorSegment,
    distDp: Float,
    colInRow: Int,
    widthScale: Float,
    heightScale: Float,
    out4: FloatArray,
  ) {
    val s = sample(segment, distDp)
    val localHalf = localAsphaltHalfWidthDp(segment, s, distDp)
    val effectiveWidthScale = widthScale.coerceIn(0.65f, 1.65f)
    val effectiveHeightScale = heightScale.coerceIn(0.65f, 1.65f)

    val effectiveW = passengerSpriteWidthDp * effectiveWidthScale
    val botHeightFactor = minOf(1.0f, effectiveHeightScale)
    val topHeightFactor =
      if (effectiveHeightScale > 1.0f) 1.0f + (effectiveHeightScale - 1.0f) * 0.25f
      else effectiveHeightScale
    val effectiveTopH = passengerSpriteHeightDp * topHeightFactor
    val effectiveBotH = passengerSpriteHeightDp * botHeightFactor
    val isFullPlumpTrack = trackShape == TrackLoopShape.LEVEL1_OVAL
    val curbMargin = (if (isFullPlumpTrack) 0.58f else 1.10f) * spriteScaleBase
    val horizHalf = effectiveW * (if (isFullPlumpTrack) 0.370f else 0.34f)
    val topVertHalf = effectiveTopH * (if (isFullPlumpTrack) 0.398f else 0.52f)
    val botVertHalf = effectiveBotH * (if (isFullPlumpTrack) 0.448f else 0.43f)
    val posVertHalf = if (s.ny >= 0f) botVertHalf else topVertHalf
    val negVertHalf = if (s.ny >= 0f) topVertHalf else botVertHalf
    val extentPos = hypot(horizHalf * abs(s.nx), posVertHalf * abs(s.ny))
    val extentNeg = hypot(horizHalf * abs(s.nx), negVertHalf * abs(s.ny))
    val maxPosOffset = (localHalf - curbMargin - extentPos).coerceAtLeast(3.0f * spriteScaleBase)
    val minNegOffset = -(localHalf - curbMargin - extentNeg).coerceAtLeast(3.0f * spriteScaleBase)
    val spanOffset = (maxPosOffset - minNegOffset).coerceAtLeast(0f)
    val centerBias = (maxPosOffset + minNegOffset) * 0.5f
    val maxHeadTouchStep = effectiveW * 0.66f
    val localColStep = minOf(maxHeadTouchStep, spanOffset / 3.0f)
    val offset = centerBias + (colInRow - 1.5f) * localColStep
    out4[0] = s.x + s.nx * offset
    out4[1] = s.y + s.ny * offset
    out4[2] = s.tx
    out4[3] = s.ty
  }

  fun roadCenterlinePoints(
    segment: ConveyorSegment,
    steps: Int = 128,
    endFraction: Float = 1f,
  ): List<Pair<Float, Float>> {
    val maxDist = when (segment) {
      ConveyorSegment.RING -> ringLenDp
      ConveyorSegment.LEFT_ARM -> leftArmLenDp
      ConveyorSegment.RIGHT_ARM -> rightArmLenDp
    } * endFraction.coerceIn(0.1f, 1f)
    val count = steps.coerceAtLeast(8)
    val pts = ArrayList<Pair<Float, Float>>(count + 1)
    for (i in 0..count) {
      val d = (i.toFloat() / count) * maxDist
      val s = sample(segment, d)
      pts.add(s.x to s.y)
    }
    return pts
  }

  fun debugPaths(): List<List<Pair<Float, Float>>> {
    val result = mutableListOf<List<Pair<Float, Float>>>()
    val offsets = listOf(
      -safeHalfRoadWidthDp,
      -1.5f * colStepDp,
      -0.5f * colStepDp,
      0f,
      0.5f * colStepDp,
      1.5f * colStepDp,
      safeHalfRoadWidthDp,
    )
    for (seg in listOf(ConveyorSegment.LEFT_ARM, ConveyorSegment.RING, ConveyorSegment.RIGHT_ARM)) {
      val maxDist = when (seg) {
        ConveyorSegment.LEFT_ARM -> leftArmLenDp
        ConveyorSegment.RIGHT_ARM -> rightArmLenDp
        ConveyorSegment.RING -> ringLenDp
      }
      val steps = if (seg == ConveyorSegment.RING) 96 else 36
      for (off in offsets) {
        val pts = ArrayList<Pair<Float, Float>>(steps + 1)
        for (i in 0..steps) {
          val d = (i.toFloat() / steps) * maxDist
          val s = sample(seg, d)
          pts.add((s.x + s.nx * off) to (s.y + s.ny * off))
        }
        result.add(pts)
      }
    }
    return result
  }

  private fun sampleArmWithJoinBlend(
    pts: List<ArcPoint>,
    distDp: Float,
    entryRingDistDp: Float,
  ): LaneSample {
    val raw = sampleOpenArm(pts, distDp)
    val armLen = pts.last().dist
    val blendSpan = (armHoldStopOffsetDp * 0.55f).coerceAtLeast(1f)
    val blendStart = (armLen - blendSpan).coerceAtLeast(0f)
    if (distDp <= blendStart) return raw
    val t = ((distDp - blendStart) / blendSpan).coerceIn(0f, 1f)
    val smooth = t * t * (3f - 2f * t)
    val ringEntry = samplePolyline(ringPoints, wrapRing(entryRingDistDp), closed = true)
    val bx = raw.tx + (ringEntry.tx - raw.tx) * smooth
    val by = raw.ty + (ringEntry.ty - raw.ty) * smooth
    val bLen = hypot(bx, by).coerceAtLeast(0.0001f)
    val tx = bx / bLen
    val ty = by / bLen
    return LaneSample(x = raw.x, y = raw.y, tx = tx, ty = ty, nx = -ty, ny = tx)
  }

  private fun sampleOpenArm(pts: List<ArcPoint>, distDp: Float): LaneSample {
    if (distDp <= 0f) {
      // Extrapolate smoothly upward above top edge of screen along initial entry tangent
      val s0 = samplePolyline(pts, 0f, closed = false)
      return LaneSample(
        x = s0.x + s0.tx * distDp,
        y = s0.y + s0.ty * distDp,
        tx = s0.tx,
        ty = s0.ty,
        nx = s0.nx,
        ny = s0.ny,
      )
    }
    return samplePolyline(pts, distDp.coerceAtMost(pts.last().dist), closed = false)
  }

  private fun samplePolyline(pts: List<ArcPoint>, targetDist: Float, @Suppress("UNUSED_PARAMETER") closed: Boolean): LaneSample {
    val n = pts.size
    if (n < 2) return LaneSample(0f, 0f, 1f, 0f, 0f, 1f)

    var lo = 0
    var hi = n - 2
    while (lo < hi) {
      val mid = (lo + hi + 1) / 2
      if (pts[mid].dist <= targetDist) lo = mid else hi = mid - 1
    }

    val p0 = pts[lo]
    val p1 = pts[(lo + 1).coerceAtMost(n - 1)]
    val segLen = (p1.dist - p0.dist).coerceAtLeast(0.0001f)
    val frac = ((targetDist - p0.dist) / segLen).coerceIn(0f, 1f)
    val x = p0.x + (p1.x - p0.x) * frac
    val y = p0.y + (p1.y - p0.y) * frac

    // Smoothly interpolate tangent across vertex boundaries so turning & column offsets never snap
    val bx = p0.tx + (p1.tx - p0.tx) * frac
    val by = p0.ty + (p1.ty - p0.ty) * frac
    val len = hypot(bx, by).coerceAtLeast(0.0001f)
    val tx = bx / len
    val ty = by / len
    return LaneSample(x = x, y = y, tx = tx, ty = ty, nx = -ty, ny = tx)
  }

  private fun buildClosedCatmullRom(control: List<Pair<Float, Float>>, stepsPerSeg: Int): List<ArcPoint> {
    val n = control.size
    val raw = ArrayList<Pair<Float, Float>>(n * stepsPerSeg + 1)
    for (i in 0 until n) {
      val p0 = control[(i - 1 + n) % n]
      val p1 = control[i]
      val p2 = control[(i + 1) % n]
      val p3 = control[(i + 2) % n]
      for (s in 0 until stepsPerSeg) {
        raw.add(catmullRom(p0, p1, p2, p3, s.toFloat() / stepsPerSeg))
      }
    }
    raw.add(raw.first())
    return toArcLength(raw, closed = true)
  }

  private fun buildOpenCatmullRom(
    control: List<Pair<Float, Float>>,
    stepsPerSeg: Int,
    endLookAhead: Pair<Float, Float>? = null,
  ): List<ArcPoint> {
    val n = control.size
    val raw = ArrayList<Pair<Float, Float>>((n - 1) * stepsPerSeg + 1)
    for (i in 0 until n - 1) {
      val p0 = if (i == 0) control[0] else control[i - 1]
      val p1 = control[i]
      val p2 = control[i + 1]
      val p3 =
        when {
          i + 2 < n -> control[i + 2]
          endLookAhead != null -> endLookAhead
          else -> control[n - 1]
        }
      for (s in 0 until stepsPerSeg) {
        raw.add(catmullRom(p0, p1, p2, p3, s.toFloat() / stepsPerSeg))
      }
    }
    raw.add(control.last())
    return toArcLength(raw, closed = false)
  }

  private fun catmullRom(
    p0: Pair<Float, Float>,
    p1: Pair<Float, Float>,
    p2: Pair<Float, Float>,
    p3: Pair<Float, Float>,
    t: Float,
  ): Pair<Float, Float> {
    val t2 = t * t
    val t3 = t2 * t
    val x = 0.5f * (
      (2f * p1.first) +
        (-p0.first + p2.first) * t +
        (2f * p0.first - 5f * p1.first + 4f * p2.first - p3.first) * t2 +
        (-p0.first + 3f * p1.first - 3f * p2.first + p3.first) * t3
      )
    val y = 0.5f * (
      (2f * p1.second) +
        (-p0.second + p2.second) * t +
        (2f * p0.second - 5f * p1.second + 4f * p2.second - p3.second) * t2 +
        (-p0.second + 3f * p1.second - 3f * p2.second + p3.second) * t3
      )
    return x to y
  }

  private fun toArcLength(raw: List<Pair<Float, Float>>, closed: Boolean): List<ArcPoint> {
    val n = raw.size
    val out = ArrayList<ArcPoint>(n)
    val uniqueCount = if (closed && n > 1) n - 1 else n
    var acc = 0f
    for (i in 0 until n) {
      if (i > 0) {
        acc += hypot(raw[i].first - raw[i - 1].first, raw[i].second - raw[i - 1].second)
      }
      val prevIdx =
        if (closed && uniqueCount > 1) {
          val base = i % uniqueCount
          (base - 1 + uniqueCount) % uniqueCount
        } else {
          (i - 1).coerceAtLeast(0)
        }
      val nextIdx =
        if (closed && uniqueCount > 1) {
          val base = i % uniqueCount
          (base + 1) % uniqueCount
        } else {
          (i + 1).coerceAtMost(n - 1)
        }
      val dx = raw[nextIdx].first - raw[prevIdx].first
      val dy = raw[nextIdx].second - raw[prevIdx].second
      val len = hypot(dx, dy).coerceAtLeast(0.0001f)
      out.add(ArcPoint(acc, raw[i].first, raw[i].second, dx / len, dy / len))
    }
    return out
  }
}
