package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Light
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AppStrings
import com.example.data.LevelCatalog
import com.example.model.AppLanguage
import com.example.model.GameProgress
import com.example.ui.components.LightSourcesPill
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelButtonStyle
import com.example.ui.components.PixelCard
import com.example.ui.theme.BackgroundForest
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MossLeaf
import com.example.ui.theme.OnSurfaceForest
import com.example.ui.theme.OnSurfaceVariantForest
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.SecondaryContainerGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow

@Composable
fun MainMenuScreen(
    strings: AppStrings,
    language: AppLanguage,
    progress: GameProgress,
    onPlayClick: (Int) -> Unit,
    onWorldMapClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var showControlsDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

    val currentLevel = LevelCatalog.byId(progress.highestUnlockedLevel)
    val currentRegionName = strings.regionName(currentLevel.region)
    val currentHint = if (language == AppLanguage.FA) currentLevel.hintFa else currentLevel.hintEn

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Forest Canopy Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_menu_forest_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            BackgroundForest.copy(alpha = 0.90f),
                            BackgroundForest.copy(alpha = 0.72f),
                            BackgroundForest.copy(alpha = 0.48f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Layer 2: Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SecondaryContainerGold.copy(alpha = 0.2f))
                            .border(2.dp, LanternGold, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Light,
                            contentDescription = null,
                            tint = LanternGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.gameTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmGlow,
                        )
                        Text(
                            text = strings.mainMenu,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariantForest,
                        )
                    }
                }

                LightSourcesPill(
                    restoredCount = progress.restoredLightSources,
                    labelText = strings.lightSourcesFormat(progress.restoredLightSources),
                )
            }

            // Layer 3: Two-Column Menu & Hero Showcase
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                val isWide = maxWidth >= 560.dp
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 980.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MenuNavigationColumn(
                            strings = strings,
                            currentLevelId = currentLevel.id,
                            currentRegionName = currentRegionName,
                            onPlayClick = { onPlayClick(currentLevel.id) },
                            onWorldMapClick = onWorldMapClick,
                            onSettingsClick = onSettingsClick,
                            onControlsClick = { showControlsDialog = true },
                            onCreditsClick = { showCreditsDialog = true },
                            modifier = Modifier.weight(1.1f),
                        )

                        Box(
                            modifier = Modifier.weight(0.9f),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            HeroChapterCard(
                                strings = strings,
                                currentRegionName = currentRegionName,
                                currentHint = currentHint,
                                modifier = Modifier.widthIn(max = 340.dp),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MenuNavigationColumn(
                            strings = strings,
                            currentLevelId = currentLevel.id,
                            currentRegionName = currentRegionName,
                            onPlayClick = { onPlayClick(currentLevel.id) },
                            onWorldMapClick = onWorldMapClick,
                            onSettingsClick = onSettingsClick,
                            onControlsClick = { showControlsDialog = true },
                            onCreditsClick = { showCreditsDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HeroChapterCard(
                            strings = strings,
                            currentRegionName = currentRegionName,
                            currentHint = currentHint,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Layer 4: Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.singlePlayerOffline,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantForest,
                )
                Text(
                    text = "v1.0",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantForest,
                )
            }
        }

        if (showControlsDialog) {
            InfoDialog(
                title = strings.controlsModalTitle,
                lines = listOf(
                    strings.controlsMoveDesc,
                    strings.controlsJumpDesc,
                    strings.controlsLanternDesc,
                    strings.controlsGoalDesc,
                ),
                closeLabel = strings.close,
                onDismiss = { showControlsDialog = false },
            )
        }

        if (showCreditsDialog) {
            InfoDialog(
                title = strings.creditsModalTitle,
                lines = listOf(strings.creditsBody),
                closeLabel = strings.close,
                onDismiss = { showCreditsDialog = false },
            )
        }
    }
}

@Composable
private fun MenuNavigationColumn(
    strings: AppStrings,
    currentLevelId: Int,
    currentRegionName: String,
    onPlayClick: () -> Unit,
    onWorldMapClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onControlsClick: () -> Unit,
    onCreditsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PixelButton(
            onClick = onPlayClick,
            style = PixelButtonStyle.PRIMARY,
            testTag = "menu_play_button",
            shadowDepth = 5.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(strings.play, style = MaterialTheme.typography.headlineMedium)
                }
                Text(
                    text = "${strings.currentLevelLabel(currentLevelId)} • $currentRegionName",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        PixelButton(
            onClick = onWorldMapClick,
            style = PixelButtonStyle.SECONDARY,
            testTag = "menu_world_map_button",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = null,
                        tint = SpiritCyan,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(strings.worldMap, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = strings.regionsCount,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantForest,
                )
            }
        }

        PixelButton(
            onClick = onSettingsClick,
            style = PixelButtonStyle.TERTIARY,
            testTag = "menu_settings_button",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = OnSurfaceVariantForest,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(strings.settings, style = MaterialTheme.typography.titleLarge)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = OnSurfaceVariantForest,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PixelButton(
                onClick = onControlsClick,
                style = PixelButtonStyle.TERTIARY,
                testTag = "menu_controls_button",
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = null,
                    tint = SpiritCyan,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.controls, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            PixelButton(
                onClick = onCreditsClick,
                style = PixelButtonStyle.TERTIARY,
                testTag = "menu_credits_button",
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = OnSurfaceVariantForest,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.credits, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HeroChapterCard(
    strings: AppStrings,
    currentRegionName: String,
    currentHint: String,
    modifier: Modifier = Modifier,
) {
    PixelCard(
        modifier = modifier,
        containerColor = SurfaceContainer.copy(alpha = 0.92f),
        borderColor = MossLeaf,
        shadowDepth = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceContainerLowest)
                    .border(2.dp, OutlineVariantForest, RoundedCornerShape(8.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_portrait),
                    contentDescription = strings.currentChapter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.currentChapter,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmGlow,
                )
                Text(
                    text = "$currentRegionName — $currentHint",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariantForest,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun InfoDialog(
    title: String,
    lines: List<String>,
    closeLabel: String,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MossLeaf),
            modifier = Modifier.widthIn(max = 460.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmGlow,
                )
                lines.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceForest,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                PixelButton(
                    onClick = onDismiss,
                    style = PixelButtonStyle.PRIMARY,
                    testTag = "dialog_close_button",
                ) {
                    Text(closeLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
