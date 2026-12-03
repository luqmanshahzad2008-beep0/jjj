package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameViewModel
import com.example.ui.components.LocalPlayButtonClick
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BusJamTheme
import kotlin.math.hypot
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  private fun hideSystemStatusBar() {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.statusBars())
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) {
      hideSystemStatusBar()
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    hideSystemStatusBar()
    setContent {
      BusJamTheme {
        val gameViewModel: GameViewModel = viewModel()
        val progress by gameViewModel.progress.collectAsStateWithLifecycle()
        var inGame by rememberSaveable { mutableStateOf(false) }
        var didLaunchSavedLevel by rememberSaveable { mutableStateOf(false) }
        var pendingTransitionTarget by remember { mutableStateOf<Pair<Boolean, Int?>?>(null) }
        var pendingIsJump by remember { mutableStateOf(false) }
        var pendingIsFreshStart by remember { mutableStateOf(false) }
        val irisOpenFraction = remember { Animatable(1f) }

        LaunchedEffect(Unit) {
          if (!didLaunchSavedLevel) {
            val resumedMidLevel = gameViewModel.startSavedLevelIfNeeded()
            inGame = resumedMidLevel
            didLaunchSavedLevel = true
          }
        }

        LaunchedEffect(pendingTransitionTarget) {
          val target = pendingTransitionTarget ?: return@LaunchedEffect
          irisOpenFraction.snapTo(1f)
          irisOpenFraction.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
          )
          val (goToGame, levelNum) = target
          if (goToGame && levelNum != null) {
            when {
              pendingIsJump -> gameViewModel.jumpToLevel(levelNum, playClickSound = false)
              pendingIsFreshStart -> gameViewModel.startLevel(levelNum)
              else -> gameViewModel.startOrResumeLevel(levelNum)
            }
          }
          pendingIsJump = false
          pendingIsFreshStart = false
          inGame = goToGame
          delay(110L)
          irisOpenFraction.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
          )
          pendingTransitionTarget = null
        }

        CompositionLocalProvider(
          LocalPlayButtonClick provides { gameViewModel.soundEngine.playClick() },
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
          if (!didLaunchSavedLevel) {
            Box(modifier = Modifier.fillMaxSize())
          } else if (!inGame) {
            val homeUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
            HomeScreen(
              progress = progress,
              shopNotice = homeUiState.shopNotice,
              showNotEnoughCoins = homeUiState.showNotEnoughCoinsBanner,
              notEnoughCoinsEventId = homeUiState.notEnoughCoinsEventId,
              onPlayLevel = { level ->
                if (pendingTransitionTarget == null) {
                  gameViewModel.soundEngine.playClick()
                  pendingIsJump = false
                  pendingIsFreshStart = false
                  pendingTransitionTarget = true to level
                }
              },
              onSelectLevel = { level ->
                if (pendingTransitionTarget == null) {
                  gameViewModel.soundEngine.playClick()
                  gameViewModel.jumpToLevel(level, playClickSound = false)
                  pendingIsJump = false
                  pendingIsFreshStart = false
                  pendingTransitionTarget = true to level
                }
              },
              onToggleSound = { gameViewModel.toggleSound(it) },
              onToggleVibration = { gameViewModel.toggleVibration(it) },
              onToggleCloudSave = { gameViewModel.toggleCloudSave(it) },
              onCycleLanguage = { gameViewModel.cycleLanguage() },
              onChangePassengerSize = { gameViewModel.setPassengerSizeScale(it) },
              onBuyBooster = { gameViewModel.buyBoosterFromShop(it) },
              onClaimFreeCoins = { gameViewModel.addBonusCoins(100) },
              onClaimStarterPack = { gameViewModel.claimStarterPack() },
              onUnlockNoAds = { gameViewModel.unlockNoAds() },
              onResetToLevel1 = {
                if (pendingTransitionTarget == null) {
                  gameViewModel.resetProgressToLevel1()
                  pendingIsJump = false
                  pendingIsFreshStart = true
                  pendingTransitionTarget = true to 1
                }
              },
              onButtonClick = { gameViewModel.soundEngine.playClick() },
              onSettingsClick = { gameViewModel.soundEngine.playPauseClick() },
            )
          } else {
            GameScreen(
              viewModel = gameViewModel,
              onNavigateHome = {
                if (pendingTransitionTarget == null) {
                  gameViewModel.onNavigateHomeFromGame()
                  gameViewModel.soundEngine.playClick()
                  pendingIsJump = false
                  pendingIsFreshStart = false
                  pendingTransitionTarget = false to null
                }
              },
            )
          }

          val irisFrac = irisOpenFraction.value
          if (pendingTransitionTarget != null || irisFrac < 0.999f) {
            val blockInteraction = remember { MutableInteractionSource() }
            Canvas(
              modifier =
                Modifier
                  .fillMaxSize()
                  .zIndex(100f)
                  .clickable(
                    interactionSource = blockInteraction,
                    indication = null,
                    onClick = {},
                  ),
            ) {
              val maxR = hypot(size.width, size.height) * 0.56f
              val r = maxR * irisFrac.coerceIn(0f, 1f)
              val cx = size.width * 0.5f
              val cy = size.height * 0.5f
              val maskPath =
                Path().apply {
                  fillType = PathFillType.EvenOdd
                  addRect(Rect(0f, 0f, size.width, size.height))
                  if (r > 0.5f) {
                    addOval(Rect(cx - r, cy - r, cx + r, cy + r))
                  }
                }
              drawPath(path = maskPath, color = Color.Black)
            }
          }
        }
        }
      }
    }
  }
}
