package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Light
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEngine
import com.example.data.AppStrings
import com.example.data.LevelCatalog
import com.example.game.GameCanvas
import com.example.game.InputSnapshot
import com.example.game.PlatformerEngine
import com.example.model.AppLanguage
import com.example.model.GameProgress
import com.example.model.GameSettings
import com.example.model.GameplayOverlay
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelButtonStyle
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelIconButton
import com.example.ui.theme.ErrorContainerRed
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MossLeaf
import com.example.ui.theme.OnSurfaceForest
import com.example.ui.theme.OnSurfaceVariantForest
import com.example.ui.theme.OutlineForest
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.ScrimForest
import com.example.ui.theme.SecondaryContainerGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow

@Composable
fun GameplayScreen(
    levelId: Int,
    strings: AppStrings,
    settings: GameSettings,
    progress: GameProgress,
    soundEngine: SoundEngine,
    onLevelCompleted: (levelId: Int, collectedOrb: Boolean) -> Unit,
    onNextLevel: (Int) -> Unit,
    onOpenWorldMap: () -> Unit,
    onReturnMainMenu: () -> Unit,
) {
    val levelSpec = remember(levelId) { LevelCatalog.byId(levelId) }
    val engine = remember(levelId) { PlatformerEngine(levelSpec) }
    var worldState by remember(levelId) { mutableStateOf(engine.state) }
    var overlay by remember(levelId) { mutableStateOf(GameplayOverlay.NONE) }
    var runKey by remember(levelId) { mutableIntStateOf(0) }

    // Real-time touch input states (supporting simultaneous multi-touch)
    var leftPressed by remember(levelId) { mutableStateOf(false) }
    var rightPressed by remember(levelId) { mutableStateOf(false) }
    var jumpPressed by remember(levelId) { mutableStateOf(false) }

    val haptics = LocalHapticFeedback.current

    BackHandler {
        overlay = when (overlay) {
            GameplayOverlay.NONE -> GameplayOverlay.PAUSED
            GameplayOverlay.PAUSED -> GameplayOverlay.NONE
            GameplayOverlay.LEVEL_COMPLETE, GameplayOverlay.GAME_OVER -> {
                onOpenWorldMap()
                GameplayOverlay.NONE
            }
        }
    }

    // 60fps Game Loop
    LaunchedEffect(levelId, runKey, overlay) {
        if (overlay != GameplayOverlay.NONE) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (overlay == GameplayOverlay.NONE) {
            withFrameNanos { now ->
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                lastNanos = now
                val events = engine.step(
                    dtRaw = dt,
                    input = InputSnapshot(
                        left = leftPressed,
                        right = rightPressed,
                        jumpHeld = jumpPressed,
                    ),
                )
                worldState = engine.state

                if (events.jumped) {
                    soundEngine.playJump()
                    if (settings.touchHaptics) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
                if (events.collectedOrb) {
                    soundEngine.playOrbCollected()
                }
                if (events.completed) {
                    soundEngine.playLevelComplete()
                    onLevelCompleted(levelSpec.id, worldState.orbCollected)
                    overlay = GameplayOverlay.LEVEL_COMPLETE
                } else if (events.died) {
                    soundEngine.playGameOver()
                    if (settings.touchHaptics) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    overlay = GameplayOverlay.GAME_OVER
                }
            }
        }
    }

    val restartLevel: () -> Unit = {
        leftPressed = false
        rightPressed = false
        jumpPressed = false
        engine.reset()
        worldState = engine.state
        overlay = GameplayOverlay.NONE
        runKey++
    }

    val buttonSize: Dp = when (settings.touchButtonSize) {
        1 -> 64.dp
        2 -> 76.dp
        else -> 88.dp
    }

    val regionName = strings.regionName(levelSpec.region)
    val levelHint = if (settings.language == AppLanguage.FA) levelSpec.hintFa else levelSpec.hintEn
    val displayedSources = if (overlay == GameplayOverlay.LEVEL_COMPLETE && levelSpec.isLightSourceMilestone) {
        maxOf(progress.restoredLightSources, when (levelSpec.id) {
            5 -> 1
            10 -> 2
            15 -> 3
            else -> progress.restoredLightSources
        })
    } else {
        progress.restoredLightSources
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // LAYER 1: Live 2D Pixel-Art Platformer Scene
        GameCanvas(
            world = worldState,
            modifier = Modifier.fillMaxSize(),
        )

        // LAYER 2 & 3: HUD + Virtual Touch Controls (visible during play)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Safe-Area HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = SurfaceContainerLowest.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, OutlineVariantForest),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (idx in 0 until 3) {
                                val lit = idx < displayedSources
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (lit) SecondaryContainerGold.copy(alpha = 0.25f) else SurfaceContainer,
                                        )
                                        .border(
                                            1.5.dp,
                                            if (lit) LanternGold else OutlineVariantForest,
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Flare,
                                        contentDescription = null,
                                        tint = if (lit) LanternGold else OutlineForest,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(20.dp)
                                    .background(OutlineVariantForest),
                            )

                            Text(
                                text = strings.lightSourcesShort(displayedSources),
                                style = MaterialTheme.typography.labelMedium,
                                color = OnSurfaceForest,
                            )
                        }
                    }

                    // Compact Level + Lantern status pill
                    Surface(
                        color = SurfaceContainerLowest.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (worldState.lanternLit) LanternGold else OutlineVariantForest,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${levelSpec.id}/15",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGlow,
                            )
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = OutlineForest,
                            )
                            Text(
                                text = if (worldState.lanternLit) strings.lanternLitBadge else strings.lanternDimBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (worldState.lanternLit) LanternGold else OnSurfaceVariantForest,
                            )
                        }
                    }
                }

                PixelIconButton(
                    icon = Icons.Filled.Pause,
                    contentDescription = strings.gamePaused,
                    onClick = {
                        leftPressed = false
                        rightPressed = false
                        jumpPressed = false
                        soundEngine.playTap()
                        overlay = GameplayOverlay.PAUSED
                    },
                    testTag = "gameplay_pause_button",
                )
            }

            // Subtle intro hint pill for the first 5 seconds
            if (overlay == GameplayOverlay.NONE && worldState.elapsedTime < 5.2f) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        color = SurfaceContainerLowest.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, OutlineVariantForest),
                    ) {
                        Text(
                            text = levelHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceForest,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Bottom Safe-Area 4 Virtual Touch Controls (Always LTR physical layout)
            if (overlay == GameplayOverlay.NONE) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        // Lower-Left: Move Left & Move Right
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            HoldTouchButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Move Left",
                                size = buttonSize,
                                isActive = leftPressed,
                                isLantern = false,
                                testTag = "touch_left_button",
                                onPressedChange = { leftPressed = it },
                            )
                            HoldTouchButton(
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Move Right",
                                size = buttonSize,
                                isActive = rightPressed,
                                isLantern = false,
                                testTag = "touch_right_button",
                                onPressedChange = { rightPressed = it },
                            )
                        }

                        // Lower-Right: Jump & Activate Lantern
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            HoldTouchButton(
                                icon = Icons.Filled.ArrowUpward,
                                contentDescription = "Jump",
                                size = buttonSize,
                                isActive = jumpPressed,
                                isLantern = false,
                                testTag = "touch_jump_button",
                                onPressedChange = { pressed ->
                                    jumpPressed = pressed
                                    if (pressed) engine.requestJump()
                                },
                            )
                            TapLanternButton(
                                size = buttonSize,
                                isLit = worldState.lanternLit,
                                testTag = "touch_lantern_button",
                                onTrigger = {
                                    val lit = engine.toggleLantern()
                                    worldState = engine.state
                                    soundEngine.playLantern(lit)
                                    if (settings.touchHaptics) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        // OVERLAY SCREENS (Stitch Designs 5, 7, 8)
        when (overlay) {
            GameplayOverlay.NONE -> Unit

            GameplayOverlay.PAUSED -> {
                PauseModalOverlay(
                    strings = strings,
                    regionName = regionName,
                    levelId = levelSpec.id,
                    restoredSources = displayedSources,
                    onResume = {
                        soundEngine.playTap()
                        overlay = GameplayOverlay.NONE
                    },
                    onRestart = {
                        soundEngine.playTap()
                        restartLevel()
                    },
                    onMainMenu = {
                        soundEngine.playTap()
                        onReturnMainMenu()
                    },
                )
            }

            GameplayOverlay.LEVEL_COMPLETE -> {
                LevelCompleteModalOverlay(
                    strings = strings,
                    regionName = regionName,
                    levelId = levelSpec.id,
                    isLightSourceMilestone = levelSpec.isLightSourceMilestone,
                    restoredSources = displayedSources,
                    onContinue = {
                        soundEngine.playTap()
                        if (levelSpec.id < 15) {
                            onNextLevel(levelSpec.id + 1)
                        } else {
                            onOpenWorldMap()
                        }
                    },
                    onReplay = {
                        soundEngine.playTap()
                        restartLevel()
                    },
                    onWorldMap = {
                        soundEngine.playTap()
                        onOpenWorldMap()
                    },
                )
            }

            GameplayOverlay.GAME_OVER -> {
                GameOverModalOverlay(
                    strings = strings,
                    regionName = regionName,
                    levelId = levelSpec.id,
                    onRetry = {
                        soundEngine.playTap()
                        restartLevel()
                    },
                    onWorldMap = {
                        soundEngine.playTap()
                        onOpenWorldMap()
                    },
                    onMainMenu = {
                        soundEngine.playTap()
                        onReturnMainMenu()
                    },
                )
            }
        }
    }
}

@Composable
private fun HoldTouchButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    isActive: Boolean,
    isLantern: Boolean,
    testTag: String,
    onPressedChange: (Boolean) -> Unit,
) {
    val borderColor = when {
        isActive -> WarmGlow
        isLantern -> LanternGold
        else -> OnSurfaceForest.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(size)
            .clip(CircleShape)
            .background(SurfaceContainerLowest.copy(alpha = if (isActive) 0.92f else 0.76f))
            .border(2.dp, borderColor, CircleShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyPressed = event.changes.any { it.pressed }
                        onPressedChange(anyPressed)
                        event.changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isActive) WarmGlow else OnSurfaceForest,
            modifier = Modifier.size(size * 0.44f),
        )
    }
}

@Composable
private fun TapLanternButton(
    size: Dp,
    isLit: Boolean,
    testTag: String,
    onTrigger: () -> Unit,
) {
    var wasPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(size)
            .shadow(if (isLit) 14.dp else 4.dp, CircleShape, ambientColor = LanternGold, spotColor = LanternGold)
            .clip(CircleShape)
            .background(
                if (isLit) SecondaryContainerGold.copy(alpha = 0.30f) else SurfaceContainerLowest.copy(alpha = 0.85f),
            )
            .border(
                width = if (isLit) 3.dp else 2.dp,
                color = if (isLit) WarmGlow else LanternGold,
                shape = CircleShape,
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyPressed = event.changes.any { it.pressed }
                        if (anyPressed && !wasPressed) {
                            onTrigger()
                        }
                        wasPressed = anyPressed
                        event.changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Light,
            contentDescription = "Activate Lantern",
            tint = if (isLit) LanternGold else WarmGlow,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

@Composable
private fun PauseModalOverlay(
    strings: AppStrings,
    regionName: String,
    levelId: Int,
    restoredSources: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimForest.copy(alpha = 0.80f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        PixelCard(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            containerColor = SurfaceContainer,
            borderColor = MossLeaf,
            shadowDepth = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            text = "$regionName • ${strings.currentLevelLabel(levelId).replace(":", "")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpiritCyan,
                        )
                        Text(
                            text = strings.gamePaused,
                            style = MaterialTheme.typography.headlineLarge,
                            color = WarmGlow,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerLowest)
                            .border(1.dp, OutlineVariantForest, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = null, tint = LanternGold)
                    }
                }

                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, OutlineVariantForest),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.lightSourcesRestored, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantForest)
                        Text(strings.lightSourcesShort(restoredSources), style = MaterialTheme.typography.labelLarge, color = LanternGold)
                    }
                }

                PixelButton(onClick = onResume, style = PixelButtonStyle.PRIMARY, testTag = "pause_resume_button") {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.resume, style = MaterialTheme.typography.labelLarge)
                }
                PixelButton(onClick = onRestart, style = PixelButtonStyle.SECONDARY, testTag = "pause_restart_button") {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.restart, style = MaterialTheme.typography.labelLarge)
                }
                PixelButton(onClick = onMainMenu, style = PixelButtonStyle.TERTIARY, testTag = "pause_main_menu_button") {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.mainMenuAction, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun LevelCompleteModalOverlay(
    strings: AppStrings,
    regionName: String,
    levelId: Int,
    isLightSourceMilestone: Boolean,
    restoredSources: Int,
    onContinue: () -> Unit,
    onReplay: () -> Unit,
    onWorldMap: () -> Unit,
) {
    val flavorText = when {
        levelId == 15 -> strings.guardianSavedFlavor
        isLightSourceMilestone -> strings.lightSourceFoundFlavor
        else -> strings.levelCompleteFlavor
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimForest.copy(alpha = 0.80f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        PixelCard(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            containerColor = SurfaceContainer,
            borderColor = LanternGold,
            shadowDepth = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_portrait),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(2.dp, WarmGlow, CircleShape),
                )

                Text(
                    text = "$regionName • Level $levelId",
                    style = MaterialTheme.typography.labelMedium,
                    color = SpiritCyan,
                )
                Text(
                    text = strings.levelComplete,
                    style = MaterialTheme.typography.headlineLarge,
                    color = WarmGlow,
                )
                Text(
                    text = flavorText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariantForest,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    color = SurfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OutlineVariantForest),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(strings.lostLightSourcesRestored, style = MaterialTheme.typography.labelMedium, color = OnSurfaceForest)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            for (i in 0 until 3) {
                                val lit = i < restoredSources
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (lit) SecondaryContainerGold.copy(alpha = 0.25f) else SurfaceContainer)
                                        .border(2.dp, if (lit) LanternGold else OutlineVariantForest, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Flare,
                                        contentDescription = null,
                                        tint = if (lit) LanternGold else OutlineForest,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = strings.restoredCountFormat(restoredSources),
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmGlow,
                        )
                    }
                }

                PixelButton(onClick = onContinue, style = PixelButtonStyle.PRIMARY, testTag = "complete_continue_button") {
                    Text(strings.continueAction, style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PixelButton(
                        onClick = onReplay,
                        style = PixelButtonStyle.SECONDARY,
                        testTag = "complete_replay_button",
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.replay, style = MaterialTheme.typography.labelMedium)
                    }
                    PixelButton(
                        onClick = onWorldMap,
                        style = PixelButtonStyle.TERTIARY,
                        testTag = "complete_world_map_button",
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.worldMap, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameOverModalOverlay(
    strings: AppStrings,
    regionName: String,
    levelId: Int,
    onRetry: () -> Unit,
    onWorldMap: () -> Unit,
    onMainMenu: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimForest.copy(alpha = 0.85f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        PixelCard(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            containerColor = SurfaceContainer,
            borderColor = ErrorRed.copy(alpha = 0.65f),
            shadowDepth = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(ErrorContainerRed.copy(alpha = 0.5f))
                        .border(2.dp, ErrorRed, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlashlightOff,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Text(
                    text = "$regionName • Level $levelId",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceVariantForest,
                )
                Text(
                    text = strings.lightFaded,
                    style = MaterialTheme.typography.headlineLarge,
                    color = ErrorRed,
                )
                Text(
                    text = strings.gameOverFlavor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariantForest,
                    textAlign = TextAlign.Center,
                )

                PixelButton(onClick = onRetry, style = PixelButtonStyle.PRIMARY, testTag = "gameover_retry_button") {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.retryLevel, style = MaterialTheme.typography.labelLarge)
                }
                PixelButton(onClick = onWorldMap, style = PixelButtonStyle.SECONDARY, testTag = "gameover_world_map_button") {
                    Icon(Icons.Filled.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.worldMap, style = MaterialTheme.typography.labelLarge)
                }
                PixelButton(onClick = onMainMenu, style = PixelButtonStyle.TERTIARY, testTag = "gameover_main_menu_button") {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.mainMenuAction, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
