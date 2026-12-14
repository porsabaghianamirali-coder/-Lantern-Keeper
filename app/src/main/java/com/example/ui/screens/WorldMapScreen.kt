package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppStrings
import com.example.data.LevelCatalog
import com.example.model.AppLanguage
import com.example.model.GameProgress
import com.example.model.RegionId
import com.example.ui.components.LightSourcesPill
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelButtonStyle
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelIconButton
import com.example.ui.theme.BackgroundForest
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MossLeaf
import com.example.ui.theme.OnPrimaryContainerGreen
import com.example.ui.theme.OnSecondaryContainerGold
import com.example.ui.theme.OnSurfaceForest
import com.example.ui.theme.OnSurfaceVariantForest
import com.example.ui.theme.OutlineForest
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.PrimaryContainerGreen
import com.example.ui.theme.SageFern
import com.example.ui.theme.SecondaryContainerGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow

@Composable
fun WorldMapScreen(
    strings: AppStrings,
    language: AppLanguage,
    progress: GameProgress,
    selectedLevelId: Int,
    onSelectLevel: (Int) -> Unit,
    onEnterLevel: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val selectedSpec = LevelCatalog.byId(selectedLevelId)
    val selectedTitle = if (language == AppLanguage.FA) selectedSpec.titleFa else selectedSpec.titleEn
    val selectedRegionName = strings.regionName(selectedSpec.region)

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Illustrated 3-Region World Map Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_world_map_regions),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BackgroundForest.copy(alpha = 0.82f),
                            BackgroundForest.copy(alpha = 0.35f),
                            BackgroundForest.copy(alpha = 0.90f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Layer 2: Top Safe-Area Navigation & Progress
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.mainMenu,
                        onClick = onBack,
                        testTag = "world_map_back_button",
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.worldMap,
                            style = MaterialTheme.typography.headlineLarge,
                            color = WarmGlow,
                        )
                        Text(
                            text = strings.selectRegionAndLevel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariantForest,
                        )
                    }
                }

                LightSourcesPill(
                    restoredCount = progress.restoredLightSources,
                    labelText = strings.lightSourcesFormat(progress.restoredLightSources),
                )
            }

            // Layer 3: Connected 3 Regions & 15 Level Nodes
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                val fitsThreeColumns = maxWidth >= 680.dp
                if (fitsThreeColumns) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1100.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RegionId.entries.forEach { region ->
                            RegionCard(
                                region = region,
                                strings = strings,
                                progress = progress,
                                selectedLevelId = selectedLevelId,
                                onSelectLevel = onSelectLevel,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RegionId.entries.forEach { region ->
                            RegionCard(
                                region = region,
                                strings = strings,
                                progress = progress,
                                selectedLevelId = selectedLevelId,
                                onSelectLevel = onSelectLevel,
                                modifier = Modifier.width(290.dp),
                            )
                        }
                    }
                }
            }

            // Layer 4: Selected Level Launch Bar
            Surface(
                color = SurfaceContainerLowest.copy(alpha = 0.96f),
                border = BorderStroke(2.dp, OutlineVariantForest),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = LanternGold,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.levelTitleLine(selectedSpec.id, selectedTitle),
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$selectedRegionName • ${strings.connectedTrail}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariantForest,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    PixelButton(
                        onClick = { onEnterLevel(selectedSpec.id) },
                        style = PixelButtonStyle.PRIMARY,
                        testTag = "world_map_enter_level_button",
                        modifier = Modifier.widthIn(min = 175.dp, max = 230.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.enterLevel(selectedSpec.id),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RegionCard(
    region: RegionId,
    strings: AppStrings,
    progress: GameProgress,
    selectedLevelId: Int,
    onSelectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val regionLevels = LevelCatalog.byRegion(region)
    val startLvl = regionLevels.first().id
    val endLvl = regionLevels.last().id
    val isRegionRestored = endLvl in progress.completedLevels
    val isRegionUnlocked = progress.highestUnlockedLevel >= startLvl
    val isRegionActive = isRegionUnlocked && !isRegionRestored

    val borderColor = when {
        isRegionActive -> LanternGold
        isRegionRestored -> MossLeaf
        else -> OutlineVariantForest
    }

    val regionLabelColor = when (region) {
        RegionId.FOREST_EDGE -> SageFern
        RegionId.HEART_OF_FOREST -> LanternGold
        RegionId.ANCIENT_RUINS -> SpiritCyan
    }

    PixelCard(
        modifier = modifier,
        containerColor = SurfaceContainer.copy(alpha = if (isRegionActive) 0.96f else 0.90f),
        borderColor = borderColor,
        shadowDepth = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isRegionActive) {
                            strings.regionActiveLabel(region.index + 1)
                        } else {
                            strings.regionLabel(region.index + 1)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = regionLabelColor,
                    )
                    Text(
                        text = strings.regionName(region),
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isRegionUnlocked) WarmGlow else OnSurfaceForest,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    color = when {
                        isRegionRestored -> SecondaryContainerGold.copy(alpha = 0.2f)
                        isRegionActive -> SurfaceContainerHighest
                        else -> SurfaceContainerLowest
                    },
                    shape = CircleShape,
                    border = BorderStroke(
                        1.dp,
                        if (isRegionRestored) LanternGold else OutlineVariantForest,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (!isRegionUnlocked) Icons.Filled.Lock else Icons.Filled.Flare,
                            contentDescription = null,
                            tint = when {
                                isRegionRestored -> LanternGold
                                isRegionActive -> OnSurfaceVariantForest
                                else -> OutlineForest
                            },
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                isRegionRestored -> strings.restored
                                isRegionActive -> strings.seeking
                                else -> strings.locked
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                isRegionRestored -> WarmGlow
                                isRegionActive -> OnSurfaceVariantForest
                                else -> OutlineForest
                            },
                        )
                    }
                }
            }

            // Connected 5 level nodes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                regionLevels.forEachIndexed { idx, spec ->
                    val isCompleted = spec.id in progress.completedLevels
                    val isUnlocked = spec.id <= progress.highestUnlockedLevel
                    val isSelected = spec.id == selectedLevelId

                    val nodeSize = if (isSelected) 42.dp else 36.dp
                    val nodeBg = when {
                        isSelected -> SecondaryContainerGold
                        isCompleted -> PrimaryContainerGreen
                        isUnlocked -> SurfaceContainerHighest
                        else -> SurfaceContainerLowest
                    }
                    val nodeBorder = when {
                        isSelected -> WarmGlow
                        isCompleted -> WarmGlow
                        isUnlocked -> LanternGold
                        else -> OutlineVariantForest
                    }
                    val nodeTextColor = when {
                        isSelected -> OnSecondaryContainerGold
                        isCompleted -> OnPrimaryContainerGreen
                        isUnlocked -> WarmGlow
                        else -> OutlineForest
                    }

                    Box(
                        modifier = Modifier
                            .testTag("level_node_${spec.id}")
                            .size(nodeSize)
                            .alpha(if (isUnlocked) 1f else 0.65f)
                            .clip(CircleShape)
                            .background(nodeBg)
                            .border(
                                width = if (isSelected) 3.dp else 2.dp,
                                color = nodeBorder,
                                shape = CircleShape,
                            )
                            .clickable(
                                enabled = isUnlocked,
                                role = Role.Button,
                                onClick = { onSelectLevel(spec.id) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = spec.id.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = nodeTextColor,
                        )
                    }

                    if (idx < regionLevels.lastIndex) {
                        val nextUnlocked = (spec.id + 1) <= progress.highestUnlockedLevel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(
                                    color = if (nextUnlocked) LanternGold else OutlineVariantForest,
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }

            val statusFooter = when {
                isRegionRestored -> "${strings.levelRangeLabel(startLvl, endLvl)} • ${strings.allComplete}"
                isRegionActive -> "${strings.levelRangeLabel(startLvl, endLvl)} • ${strings.currentLevelLabel(progress.highestUnlockedLevel.coerceIn(startLvl, endLvl))}"
                else -> "${strings.levelRangeLabel(startLvl, endLvl)} • ${strings.unlockPreviousRegion(region.index)}"
            }
            Text(
                text = statusFooter,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isRegionActive) OnSurfaceForest else OnSurfaceVariantForest,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
