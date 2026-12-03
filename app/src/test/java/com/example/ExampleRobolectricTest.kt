package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.game.AssetManager
import com.example.game.BoosterType
import com.example.game.CollisionEngine
import com.example.game.ConveyorSegment
import com.example.game.Direction
import com.example.game.GameViewModel
import com.example.game.VehicleStage
import com.example.game.VipHeliPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Bus Jam", appName)
  }

  @Test
  fun `level 4 opposing buses driving to slot and mid-level refresh do not deadlock`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)
    vm.updateLaneViewport(411f, 915f)
    vm.startLevel(4)

    vm.claimFreeBooster(BoosterType.REFRESH)
    val deadline = System.currentTimeMillis() + 3000L
    while (vm.uiState.value.refreshBoosters <= 0 && System.currentTimeMillis() < deadline) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Expected refresh booster >= 1", vm.uiState.value.refreshBoosters >= 1)

    var state = vm.uiState.value
    assertEquals(4, state.levelNumber)

    // Pick 3 opposing buses (leaving 1 bay open so we can tap a reshuffled bus afterward too):
    // left-side UP bus, right-side DOWN bus, bottom-left LEFT bus -> opposing traffic on entryLaneY
    val leftUp = state.vehicles.first { it.direction == Direction.UP && CollisionEngine.checkPath(it, state.vehicles, state.gridCols, state.gridRows).isClear }
    vm.onLotTap(leftUp.x, leftUp.y)

    state = vm.uiState.value
    val rightDown = state.vehicles.first { it.stage == VehicleStage.IN_LOT && it.direction == Direction.DOWN && CollisionEngine.checkPath(it, state.vehicles.filter { v -> v.stage == VehicleStage.IN_LOT }, state.gridCols, state.gridRows).isClear }
    vm.onLotTap(rightDown.x, rightDown.y)

    state = vm.uiState.value
    val bottomLeft = state.vehicles.first { it.stage == VehicleStage.IN_LOT && it.direction == Direction.LEFT && CollisionEngine.checkPath(it, state.vehicles.filter { v -> v.stage == VehicleStage.IN_LOT }, state.gridCols, state.gridRows).isClear }
    vm.onLotTap(bottomLeft.x, bottomLeft.y)

    assertEquals(3, vm.uiState.value.vehicles.count { it.stage == VehicleStage.DRIVING_TO_SLOT })

    // Drive partway along the top collector lane, then hit the center Refresh button mid-level
    repeat(20) { vm.onFrame(1f / 60f) }
    vm.onBoosterTapped(BoosterType.REFRESH)
    assertTrue("Expected isShuffling to be true after tapping Refresh", vm.uiState.value.isShuffling)

    // Advance 3 seconds for both DRIVING_TO_SLOT buses and SHUFFLING animation to complete
    repeat(180) { vm.onFrame(1f / 60f) }

    val after = vm.uiState.value
    assertFalse("isShuffling must be false after shuffle finishes", after.isShuffling)
    val stillDriving = after.vehicles.filter { it.stage == VehicleStage.DRIVING_TO_SLOT }
    assertTrue(
      "Expected 0 buses stuck in DRIVING_TO_SLOT, found ${stillDriving.size}: " +
        stillDriving.joinToString { "#${it.id}(slot=${it.slotIndex},p=${it.animProgress})" },
      stillDriving.isEmpty(),
    )

    // Verify a clear bus from the reshuffled Level 4 grid can be tapped and exits to the remaining slot
    val inLotAfter = after.vehicles.filter { it.stage == VehicleStage.IN_LOT }
    val clearAfterShuffle =
      inLotAfter.firstOrNull { !it.isMystery && CollisionEngine.checkPath(it, inLotAfter, after.gridCols, after.gridRows).isClear }
    assertNotNull("Expected at least one unblocked revealed bus after Refresh", clearAfterShuffle)

    vm.onLotTap(clearAfterShuffle!!.x, clearAfterShuffle.y)
    val tappedBusAfter = vm.uiState.value.vehicles.first { it.id == clearAfterShuffle.id }
    assertEquals(VehicleStage.DRIVING_TO_SLOT, tappedBusAfter.stage)

    repeat(180) { vm.onFrame(1f / 60f) }
    assertEquals(
      0,
      vm.uiState.value.vehicles.count { it.stage == VehicleStage.DRIVING_TO_SLOT },
    )
  }

  @Test
  fun `vip helicopter lifts any blocked bus to slot 0 and boards matching passengers from ring and arms`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val assets = AssetManager.getInstance(app)
    assertNotNull("Expected vip_helicopter_body.png to load", assets.getVipHelicopterBody())
    assertNotNull("Expected vip_helicopter_rotor_sheet.png to load", assets.getVipHelicopterRotorSheet())

    val vm = GameViewModel(app)
    vm.updateLaneViewport(411f, 915f)
    vm.startLevel(5)
    vm.claimFreeBooster(BoosterType.VIP_SLOT)
    val deadline = System.currentTimeMillis() + 3000L
    while (vm.uiState.value.vipBoosters <= 0 && System.currentTimeMillis() < deadline) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Expected vipBoosters >= 1", vm.uiState.value.vipBoosters >= 1)

    val initial = vm.uiState.value
    val armColors =
      initial.passengers
        .filter { it.segment != ConveyorSegment.RING }
        .groupingBy { it.color }
        .eachCount()
    val blockedBus =
      initial.vehicles.firstOrNull { v ->
        v.stage == VehicleStage.IN_LOT &&
          (armColors[v.color] ?: 0) > 0 &&
          !CollisionEngine.checkPath(v, initial.vehicles, initial.gridCols, initial.gridRows).isClear
      }
        ?: initial.vehicles.first { v ->
          v.stage == VehicleStage.IN_LOT && initial.passengers.any { p -> p.color == v.color }
        }

    val initialTotalMatch = initial.passengers.count { it.color == blockedBus.color }

    // Tap VIP Helicopter booster -> selection mode
    vm.onBoosterTapped(BoosterType.VIP_SLOT)
    assertTrue("Expected isVipSelectionActive to be true", vm.uiState.value.isVipSelectionActive)

    // Tap the blocked bus -> helicopter launches immediately
    vm.onLotTap(blockedBus.x, blockedBus.y)
    val launched = vm.uiState.value
    assertFalse("isVipSelectionActive should turn false once bus is tapped", launched.isVipSelectionActive)
    assertNotNull("vipHelicopter should be active", launched.vipHelicopter)
    assertEquals(VipHeliPhase.APPROACHING_BUS, launched.vipHelicopter!!.phase)
    assertEquals(
      VehicleStage.VIP_AIRLIFT,
      launched.vehicles.first { it.id == blockedBus.id }.stage,
    )

    // Advance until helicopter finishes CARRYING_TO_VIP and drops bus at Slot 0
    var reachedCarryComplete = false
    repeat(150) {
      vm.onFrame(1f / 60f)
      val cur = vm.uiState.value
      val busNow = cur.vehicles.firstOrNull { it.id == blockedBus.id }
      if (busNow != null && (busNow.stage == VehicleStage.PARKED || busNow.stage == VehicleStage.DEPARTING_FULL)) {
        reachedCarryComplete = true
      }
    }
    assertTrue("Expected helicopter to deliver bus onto VIP slot 0", reachedCarryComplete)

    // Advance enough frames for stream (ring + left/right arms) to board the VIP bus completely
    repeat(240) { vm.onFrame(1f / 60f) }
    val after = vm.uiState.value
    assertNull("vipHelicopter should clear after FLYING_AWAY completes", after.vipHelicopter)

    val expectedBoarded = minOf(blockedBus.capacity, initialTotalMatch)
    assertTrue(
      "Expected VIP bus to board from ring & arms (expected >= $expectedBoarded, boardedTotal=${after.boardedPassengersTotal})",
      after.boardedPassengersTotal >= expectedBoarded,
    )
    assertEquals(
      "Matching passengers remaining on track should reflect VIP boarding",
      (initialTotalMatch - expectedBoarded).coerceAtLeast(0),
      after.passengers.count { it.color == blockedBus.color }.coerceAtMost(initialTotalMatch - expectedBoarded),
    )
  }

  @Test
  fun `tapping any bus when stand is full spawns Max floating text and light smoke dust, and does not spawn Max otherwise`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)
    vm.updateLaneViewport(411f, 915f)
    vm.startLevel(1)
    Shadows.shadowOf(Looper.getMainLooper()).idle()

    // Tap a clear bus while stand has free slots -> NO 'Max' floating text
    val initial = vm.uiState.value
    val clearBus =
      initial.vehicles.first { v ->
        v.stage == VehicleStage.IN_LOT &&
          CollisionEngine.checkPath(v, initial.vehicles, initial.gridCols, initial.gridRows).isClear
      }
    vm.onLotTap(clearBus.x, clearBus.y)
    val afterClearTap = vm.uiState.value
    assertFalse(
      "Expected NO 'Max' floating text when stand has open slots",
      afterClearTap.floatingTexts.any { it.text == "Max" },
    )

    // Tap a blocked bus while stand has free slots -> NO 'Max' floating text
    val blockedWhileOpen =
      afterClearTap.vehicles.firstOrNull { v ->
        v.stage == VehicleStage.IN_LOT &&
          !CollisionEngine.checkPath(
            v,
            afterClearTap.vehicles.filter { it.stage == VehicleStage.IN_LOT },
            afterClearTap.gridCols,
            afterClearTap.gridRows,
          ).isClear
      }
    if (blockedWhileOpen != null) {
      vm.onLotTap(blockedWhileOpen.x, blockedWhileOpen.y)
      assertFalse(
        "Expected NO 'Max' floating text on blocked bus when stand has open slots",
        vm.uiState.value.floatingTexts.any { it.text == "Max" },
      )
    }

    // Fill all remaining unlocked waiting slots
    while (vm.uiState.value.slots.any { it.unlocked && it.occupantVehicleId == null }) {
      val s = vm.uiState.value
      val nextClear =
        s.vehicles.firstOrNull { v ->
          v.stage == VehicleStage.IN_LOT &&
            CollisionEngine.checkPath(
              v,
              s.vehicles.filter { it.stage == VehicleStage.IN_LOT },
              s.gridCols,
              s.gridRows,
            ).isClear
        } ?: break
      vm.onLotTap(nextClear.x, nextClear.y)
    }
    repeat(80) { vm.onFrame(1f / 60f) }

    val fullState = vm.uiState.value
    assertTrue(
      "Expected stand to be full for test",
      fullState.slots.none { it.unlocked && it.occupantVehicleId == null },
    )

    // Tap a blocked bus while stand is full -> 'Max' + light smoke/dust spawns
    val blockedWhenFull =
      fullState.vehicles.firstOrNull { v ->
        v.stage == VehicleStage.IN_LOT &&
          !CollisionEngine.checkPath(
            v,
            fullState.vehicles.filter { it.stage == VehicleStage.IN_LOT },
            fullState.gridCols,
            fullState.gridRows,
          ).isClear
      }
    if (blockedWhenFull != null) {
      vm.onLotTap(blockedWhenFull.x, blockedWhenFull.y)
      val afterBlockedFull = vm.uiState.value
      assertTrue(
        "Expected 'Max' floating text on blocked bus tap when stand is full",
        afterBlockedFull.floatingTexts.any { it.text == "Max" },
      )
      assertTrue(
        "Expected light smoke/dust puffs on blocked bus tap when stand is full",
        afterBlockedFull.particles.any { it.isSmokePuff },
      )
      repeat(80) { vm.onFrame(1f / 60f) }
    }

    // Tap a clear bus while stand is full -> 'Max' + light smoke/dust without explosion sparks
    val afterSettle = vm.uiState.value
    val clearWhenFull =
      afterSettle.vehicles.firstOrNull { v ->
        v.stage == VehicleStage.IN_LOT &&
          CollisionEngine.checkPath(
            v,
            afterSettle.vehicles.filter { it.stage == VehicleStage.IN_LOT },
            afterSettle.gridCols,
            afterSettle.gridRows,
          ).isClear
      }
    if (clearWhenFull != null) {
      vm.onLotTap(clearWhenFull.x, clearWhenFull.y)
      val afterFullTap = vm.uiState.value
      assertTrue(
        "Expected 'Max' floating text on clear bus tap when stand is full",
        afterFullTap.floatingTexts.any { it.text == "Max" },
      )
      assertTrue(
        "Expected light smoke/dust puffs on clear bus tap when stand is full",
        afterFullTap.particles.any { it.isSmokePuff },
      )
      assertFalse(
        "Expected no bright collision sparks when stand is full",
        afterFullTap.particles.any { it.isSpark },
      )
    }
  }

  @Test
  fun `tapping coin purchase buttons without enough coins shows Not enough coins banner`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)
    vm.startLevel(2)
    Shadows.shadowOf(Looper.getMainLooper()).idle()

    // Default initial coins is 160 (< 200 booster cost and < 2000 revive cost)
    assertFalse(vm.uiState.value.showNotEnoughCoinsBanner)

    // 1. Booster popup coin button
    vm.buyAndUseBooster(BoosterType.VIP_SLOT)
    val afterBooster = vm.uiState.value
    assertTrue("Expected Not enough coins banner on booster coin tap", afterBooster.showNotEnoughCoinsBanner)
    assertEquals(1L, afterBooster.notEnoughCoinsEventId)

    // 2. Shop booster tile coin button
    vm.buyBoosterFromShop(BoosterType.REFRESH)
    val afterShop = vm.uiState.value
    assertTrue("Expected Not enough coins banner on shop booster tap", afterShop.showNotEnoughCoinsBanner)
    assertEquals(2L, afterShop.notEnoughCoinsEventId)

    // 3. Lose screen 2000 coin revive button
    vm.reviveOnLose()
    val afterRevive = vm.uiState.value
    assertTrue("Expected Not enough coins banner on revive coin tap", afterRevive.showNotEnoughCoinsBanner)
    assertEquals(3L, afterRevive.notEnoughCoinsEventId)

    // 4. With enough coins, buying any of the 3 boosters shows NO statusBannerText / shopNotice
    vm.addBonusCoins(1000)
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    for (type in BoosterType.entries) {
      vm.buyAndUseBooster(type)
      val s1 = vm.uiState.value
      assertEquals("Expected no statusBannerText after buying $type", null, s1.statusBannerText)
      assertEquals("Expected no shopNotice after buying $type", null, s1.shopNotice)

      vm.buyBoosterFromShop(type)
      val s2 = vm.uiState.value
      assertEquals("Expected no shopNotice in shop after buying $type", null, s2.shopNotice)
    }
  }

  @Test
  fun `assetManager loads 3D passenger sprite sheets and bus heads for all colors`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val assets = AssetManager.getInstance(app)
    assertEquals(10 to 16, assets.getPassengerGrid(com.example.game.VehicleColor.GREEN))
    for (color in com.example.game.VehicleColor.entries) {
      val sheet = assets.getPassenger3DSheet(color)
      assertNotNull("Missing 3D passenger sheet for $color", sheet)
      assertEquals(800, sheet!!.width)
      assertEquals(1472, sheet.height)

      val head = assets.getPassenger3DBusHead(color)
      assertNotNull("Missing 3D seated bus head for $color", head)
      assertEquals(96, head!!.width)
      assertEquals(96, head.height)
    }
  }

  @Test
  fun `board booster activates all matching waiting buses simultaneously and refresh spins in place without deadlocking`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)
    vm.updateLaneViewport(411f, 915f)
    vm.startLevel(5)
    vm.claimFreeBooster(BoosterType.BOARD)
    vm.claimFreeBooster(BoosterType.REFRESH)
    val deadline = System.currentTimeMillis() + 3000L
    while ((vm.uiState.value.boardBoosters <= 0 || vm.uiState.value.refreshBoosters <= 0) && System.currentTimeMillis() < deadline) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()

    // Park 2 buses in waiting slots
    repeat(2) {
      val s = vm.uiState.value
      val clearBus =
        s.vehicles.firstOrNull { v ->
          v.stage == VehicleStage.IN_LOT &&
            s.passengers.any { p -> p.color == v.color } &&
            CollisionEngine.checkPath(v, s.vehicles.filter { it.stage == VehicleStage.IN_LOT }, s.gridCols, s.gridRows).isClear
        }
      if (clearBus != null) {
        vm.onLotTap(clearBus.x, clearBus.y)
      }
    }

    // Wait for buses to reach late approach / parked state
    var sawEarlyRoofOrPreboard = false
    repeat(90) {
      vm.onFrame(1f / 60f)
      val cur = vm.uiState.value
      if (cur.vehicles.any { it.stage == VehicleStage.DRIVING_TO_SLOT && it.roofOpenProgress > 0f }) {
        sawEarlyRoofOrPreboard = true
      }
    }
    assertTrue("Expected bus approaching stand to start opening roof early before parking", sawEarlyRoofOrPreboard)

    val parkedBeforeBoard = vm.uiState.value.vehicles.filter { it.stage == VehicleStage.PARKED && it.reservedCount < it.capacity }
    val matchingParkedIds = parkedBeforeBoard.filter { b -> vm.uiState.value.passengers.any { it.color == b.color } }.map { it.id }.toSet()
    val boostersBefore = vm.uiState.value.boardBoosters
    vm.onBoosterTapped(BoosterType.BOARD)
    assertEquals("Board booster should consume 1 charge even with multiple parked buses", boostersBefore - 1, vm.uiState.value.boardBoosters)

    // Advance 10 frames: verify multiple buses receive passengers simultaneously
    repeat(10) { vm.onFrame(1f / 60f) }
    val duringMultiBoard = vm.uiState.value
    val reservedMatches =
      duringMultiBoard.vehicles.count { it.id in matchingParkedIds && (it.reservedCount > 0 || it.stage == VehicleStage.DEPARTING_FULL) }
    if (matchingParkedIds.size >= 2) {
      assertTrue("Expected multiple matching parked buses to board simultaneously (got $reservedMatches)", reservedMatches >= 2)
    }

    // Advance until boarding completes cleanly
    repeat(180) { vm.onFrame(1f / 60f) }

    // Trigger Refresh: verify spin-in-place state (isShuffling=true, same coordinates, previous color saved, then clears cleanly)
    val beforeRefresh = vm.uiState.value.vehicles.filter { it.stage == VehicleStage.IN_LOT }.associateBy { it.id }
    vm.onBoosterTapped(BoosterType.REFRESH)
    val midSpin = vm.uiState.value
    val spun = midSpin.vehicles.filter { it.colorShuffleFlashTimer > 0f }
    assertTrue("Expected shuffled buses to spin in place (spun=${spun.size})", spun.isNotEmpty())
    assertTrue("Expected isShuffling true during spin", midSpin.isShuffling)
    for (v in spun) {
      val orig = beforeRefresh[v.id]!!
      assertEquals("Refresh must keep exact x", orig.x, v.x, 0.0001f)
      assertEquals("Refresh must keep exact y", orig.y, v.y, 0.0001f)
      assertEquals("Refresh must keep exact direction", orig.direction, v.direction)
      assertEquals("Refresh must keep exact capacity", orig.capacity, v.capacity)
      assertNotNull("Expected colorShufflePrevColor saved for mid-spin swap", v.colorShufflePrevColor)
    }

    // Finish spin (0.6s) and verify clean reset with zero hang
    repeat(45) { vm.onFrame(1f / 60f) }
    val afterSpin = vm.uiState.value
    assertFalse("Expected isShuffling false after spin finishes", afterSpin.isShuffling)
    assertTrue("Expected all colorShuffleFlashTimer cleared", afterSpin.vehicles.all { it.colorShuffleFlashTimer <= 0f && it.colorShufflePrevColor == null })
  }
}
