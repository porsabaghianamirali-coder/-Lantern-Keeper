package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppStrings
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelButtonStyle
import com.example.ui.components.PixelIconButton
import com.example.ui.theme.BackgroundForest
import com.example.ui.theme.LanternGold
import com.example.ui.theme.OnSurfaceForest
import com.example.ui.theme.OnSurfaceVariantForest
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow

@Composable
fun TitleScreen(
    strings: AppStrings,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onStartClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Full-Bleed Pixel-Art Forest Scene
        Image(
            painter = painterResource(id = R.drawable.img_title_forest_scene),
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
                            BackgroundForest.copy(alpha = 0.78f),
                            Color.Transparent,
                            BackgroundForest.copy(alpha = 0.86f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Layer 2: Safe-Area Top Utility Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = SurfaceContainer.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariantForest),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SpiritCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.offlineAdventure,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariantForest,
                        )
                    }
                }

                PixelIconButton(
                    icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = strings.audio,
                    onClick = onToggleMute,
                    testTag = "title_audio_toggle_button",
                )
            }

            // Layer 3: Title Emblem & Primary Start Action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    color = SurfaceContainer.copy(alpha = 0.9f),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, LanternGold.copy(alpha = 0.65f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flare,
                            contentDescription = null,
                            tint = LanternGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.subtitleLostLight,
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmGlow,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = strings.gameTitle,
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = SurfaceContainerLowest,
                            offset = Offset(0f, 8f),
                            blurRadius = 0f,
                        ),
                    ),
                    color = WarmGlow,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = SurfaceContainer.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariantForest.copy(alpha = 0.7f)),
                    modifier = Modifier.widthIn(max = 560.dp),
                ) {
                    Text(
                        text = strings.titleTagline,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceForest,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                PixelButton(
                    onClick = onStartClick,
                    style = PixelButtonStyle.PRIMARY,
                    testTag = "title_start_button",
                    shadowDepth = 6.dp,
                    modifier = Modifier.widthIn(min = 210.dp, max = 260.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.start,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }

            // Layer 4: Minimal Safe-Area Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.levelsRegionsSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantForest,
                    modifier = Modifier
                        .background(SurfaceContainer.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
                Text(
                    text = strings.tapStartToBegin,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariantForest,
                    modifier = Modifier
                        .background(SurfaceContainer.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}
