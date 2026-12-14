package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppStrings
import com.example.model.AppLanguage
import com.example.model.GameSettings
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelButtonStyle
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelIconButton
import com.example.ui.theme.BackgroundForest
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MossLeaf
import com.example.ui.theme.OnSecondaryContainerGold
import com.example.ui.theme.OnSurfaceForest
import com.example.ui.theme.OnSurfaceVariantForest
import com.example.ui.theme.OutlineForest
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.SecondaryContainerGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    strings: AppStrings,
    currentSettings: GameSettings,
    onSaveSettings: (GameSettings) -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var draft by remember { mutableStateOf(currentSettings) }

    LaunchedEffect(currentSettings) {
        draft = currentSettings
    }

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
                .background(BackgroundForest.copy(alpha = 0.86f)),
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
                    PixelIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.mainMenu,
                        onClick = onBack,
                        testTag = "settings_back_button",
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.settings,
                            style = MaterialTheme.typography.headlineLarge,
                            color = WarmGlow,
                        )
                        Text(
                            text = strings.settingsSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariantForest,
                        )
                    }
                }

                PixelButton(
                    onClick = {
                        draft = GameSettings()
                        onResetDefaults()
                    },
                    style = PixelButtonStyle.TERTIARY,
                    testTag = "settings_reset_button",
                    modifier = Modifier.widthIn(min = 155.dp, max = 190.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = null,
                        tint = SpiritCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.resetDefaults, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }

            // Layer 3: Two-Column Audio & Controls Cards
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                val isWide = maxWidth >= 600.dp
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 980.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        AudioSettingsCard(
                            strings = strings,
                            draft = draft,
                            onChange = { draft = it },
                            modifier = Modifier.weight(1f),
                        )
                        ControlsSettingsCard(
                            strings = strings,
                            draft = draft,
                            onChange = { draft = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AudioSettingsCard(
                            strings = strings,
                            draft = draft,
                            onChange = { draft = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ControlsSettingsCard(
                            strings = strings,
                            draft = draft,
                            onChange = { draft = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Layer 4: Save / Done Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PixelButton(
                    onClick = {
                        onSaveSettings(draft)
                        onBack()
                    },
                    style = PixelButtonStyle.PRIMARY,
                    testTag = "settings_save_button",
                    modifier = Modifier.widthIn(min = 180.dp, max = 230.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.saveSettings, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AudioSettingsCard(
    strings: AppStrings,
    draft: GameSettings,
    onChange: (GameSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    PixelCard(
        modifier = modifier,
        containerColor = SurfaceContainer.copy(alpha = 0.95f),
        borderColor = MossLeaf,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = LanternGold,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.audio,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmGlow,
                )
            }
            HorizontalDivider(color = OutlineVariantForest)

            // Music Volume Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(strings.musicVolume, style = MaterialTheme.typography.labelLarge, color = OnSurfaceForest)
                    Text("${draft.musicVolume}%", style = MaterialTheme.typography.labelSmall, color = LanternGold)
                }
                Slider(
                    value = draft.musicVolume.toFloat(),
                    onValueChange = { value ->
                        val rounded = (value / 5f).roundToInt() * 5
                        onChange(draft.copy(musicVolume = rounded))
                    },
                    valueRange = 0f..100f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = LanternGold,
                        activeTrackColor = LanternGold,
                        inactiveTrackColor = SurfaceContainerLowest,
                    ),
                    modifier = Modifier.testTag("music_volume_slider"),
                )
            }

            // Sound Effects Volume Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(strings.soundEffects, style = MaterialTheme.typography.labelLarge, color = OnSurfaceForest)
                    Text("${draft.sfxVolume}%", style = MaterialTheme.typography.labelSmall, color = LanternGold)
                }
                Slider(
                    value = draft.sfxVolume.toFloat(),
                    onValueChange = { value ->
                        val rounded = (value / 5f).roundToInt() * 5
                        onChange(draft.copy(sfxVolume = rounded))
                    },
                    valueRange = 0f..100f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = LanternGold,
                        activeTrackColor = LanternGold,
                        inactiveTrackColor = SurfaceContainerLowest,
                    ),
                    modifier = Modifier.testTag("sfx_volume_slider"),
                )
            }

            // Mute All Audio Toggle
            Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, OutlineVariantForest),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.muteAllAudio, style = MaterialTheme.typography.bodyLarge, color = OnSurfaceForest)
                        Text(strings.muteAllSubtitle, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantForest)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = draft.muteAll,
                        onCheckedChange = { onChange(draft.copy(muteAll = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnSecondaryContainerGold,
                            checkedTrackColor = SecondaryContainerGold,
                            uncheckedThumbColor = OutlineForest,
                            uncheckedTrackColor = SurfaceContainerLowest,
                        ),
                        modifier = Modifier.testTag("mute_all_switch"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlsSettingsCard(
    strings: AppStrings,
    draft: GameSettings,
    onChange: (GameSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    PixelCard(
        modifier = modifier,
        containerColor = SurfaceContainer.copy(alpha = 0.95f),
        borderColor = MossLeaf,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Gamepad,
                    contentDescription = null,
                    tint = SpiritCyan,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.controls,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmGlow,
                )
            }
            HorizontalDivider(color = OutlineVariantForest)

            // Touch Haptics Toggle
            Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, OutlineVariantForest),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.touchHaptics, style = MaterialTheme.typography.bodyLarge, color = OnSurfaceForest)
                        Text(strings.touchHapticsSubtitle, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantForest)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = draft.touchHaptics,
                        onCheckedChange = { onChange(draft.copy(touchHaptics = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnSecondaryContainerGold,
                            checkedTrackColor = SecondaryContainerGold,
                            uncheckedThumbColor = OutlineForest,
                            uncheckedTrackColor = SurfaceContainerLowest,
                        ),
                        modifier = Modifier.testTag("haptics_switch"),
                    )
                }
            }

            // Touch Button Size Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(strings.touchButtonSize, style = MaterialTheme.typography.labelLarge, color = OnSurfaceForest)
                    Text(strings.buttonSizeLabel(draft.touchButtonSize), style = MaterialTheme.typography.labelSmall, color = SpiritCyan)
                }
                Slider(
                    value = draft.touchButtonSize.toFloat(),
                    onValueChange = { onChange(draft.copy(touchButtonSize = it.roundToInt().coerceIn(1, 3))) },
                    valueRange = 1f..3f,
                    steps = 1,
                    colors = SliderDefaults.colors(
                        thumbColor = SpiritCyan,
                        activeTrackColor = SpiritCyan,
                        inactiveTrackColor = SurfaceContainerLowest,
                    ),
                    modifier = Modifier.testTag("button_size_slider"),
                )
            }

            // Language Selector (English LTR & Persian RTL)
            Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, OutlineVariantForest),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.language, style = MaterialTheme.typography.bodyLarge, color = OnSurfaceForest)
                        Text(strings.languageSubtitle, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceVariantForest)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerLowest)
                            .border(1.dp, OutlineVariantForest, RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LanguageChip(
                            label = "English",
                            selected = draft.language == AppLanguage.EN,
                            onClick = { onChange(draft.copy(language = AppLanguage.EN)) },
                            testTag = "lang_en_button",
                        )
                        LanguageChip(
                            label = "فارسی",
                            selected = draft.language == AppLanguage.FA,
                            onClick = { onChange(draft.copy(language = AppLanguage.FA)) },
                            testTag = "lang_fa_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = if (selected) SecondaryContainerGold else SurfaceContainerLowest,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(4.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) OnSecondaryContainerGold else OnSurfaceVariantForest,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
