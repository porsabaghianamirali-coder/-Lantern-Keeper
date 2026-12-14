package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.stringsFor
import com.example.model.AppLanguage
import com.example.model.AppScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.theme.LanternKeeperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val viewModel: GameViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val progress by viewModel.progress.collectAsStateWithLifecycle()
            val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
            val selectedWorldMapLevel by viewModel.selectedWorldMapLevel.collectAsStateWithLifecycle()

            val strings = stringsFor(settings.language)
            val layoutDirection = if (settings.language == AppLanguage.FA) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            LanternKeeperTheme {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    when (val screen = currentScreen) {
                        is AppScreen.Title -> TitleScreen(
                            strings = strings,
                            isMuted = settings.muteAll,
                            onToggleMute = viewModel::toggleMuteAll,
                            onStartClick = viewModel::openMainMenu,
                        )

                        is AppScreen.MainMenu -> MainMenuScreen(
                            strings = strings,
                            language = settings.language,
                            progress = progress,
                            onPlayClick = viewModel::startLevel,
                            onWorldMapClick = viewModel::openWorldMap,
                            onSettingsClick = viewModel::openSettings,
                            onBack = viewModel::navigateBack,
                        )

                        is AppScreen.WorldMap -> WorldMapScreen(
                            strings = strings,
                            language = settings.language,
                            progress = progress,
                            selectedLevelId = selectedWorldMapLevel,
                            onSelectLevel = viewModel::selectWorldMapLevel,
                            onEnterLevel = viewModel::startLevel,
                            onBack = viewModel::navigateBack,
                        )

                        is AppScreen.Settings -> SettingsScreen(
                            strings = strings,
                            currentSettings = settings,
                            onSaveSettings = viewModel::saveSettings,
                            onResetDefaults = viewModel::resetDefaultSettings,
                            onBack = viewModel::navigateBack,
                        )

                        is AppScreen.Gameplay -> GameplayScreen(
                            levelId = screen.levelId,
                            strings = strings,
                            settings = settings,
                            progress = progress,
                            soundEngine = viewModel.soundEngine,
                            onLevelCompleted = viewModel::recordLevelCompleted,
                            onNextLevel = viewModel::startLevel,
                            onOpenWorldMap = viewModel::openWorldMap,
                            onReturnMainMenu = viewModel::openMainMenu,
                        )
                    }
                }
            }
        }
    }
}
