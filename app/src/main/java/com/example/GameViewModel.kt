package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.SettingsAndProgressRepository
import com.example.model.AppScreen
import com.example.model.GameProgress
import com.example.model.GameSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsAndProgressRepository(application.applicationContext)
    val soundEngine = SoundEngine()

    val settings: StateFlow<GameSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameSettings())

    val progress: StateFlow<GameProgress> = repository.progressFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameProgress())

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Title)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedWorldMapLevel = MutableStateFlow(1)
    val selectedWorldMapLevel: StateFlow<Int> = _selectedWorldMapLevel.asStateFlow()

    init {
        viewModelScope.launch {
            settings.collect { current ->
                soundEngine.updateSettings(current)
            }
        }
        viewModelScope.launch {
            progress.collect { currentProgress ->
                if (_selectedWorldMapLevel.value > currentProgress.highestUnlockedLevel) {
                    _selectedWorldMapLevel.value = currentProgress.highestUnlockedLevel
                }
            }
        }
    }

    fun openMainMenu() {
        soundEngine.playTap()
        _currentScreen.value = AppScreen.MainMenu
    }

    fun openWorldMap() {
        soundEngine.playTap()
        _selectedWorldMapLevel.value = progress.value.highestUnlockedLevel.coerceIn(1, 15)
        _currentScreen.value = AppScreen.WorldMap
    }

    fun openSettings() {
        soundEngine.playTap()
        _currentScreen.value = AppScreen.Settings
    }

    fun selectWorldMapLevel(levelId: Int) {
        if (levelId <= progress.value.highestUnlockedLevel) {
            soundEngine.playTap()
            _selectedWorldMapLevel.value = levelId
        }
    }

    fun startLevel(levelId: Int) {
        val targetLevel = levelId.coerceIn(1, progress.value.highestUnlockedLevel)
        soundEngine.playTap()
        _currentScreen.value = AppScreen.Gameplay(targetLevel)
    }

    fun toggleMuteAll() {
        viewModelScope.launch {
            repository.toggleMuteAll()
        }
    }

    fun saveSettings(newSettings: GameSettings) {
        soundEngine.updateSettings(newSettings)
        soundEngine.playTap()
        viewModelScope.launch {
            repository.saveSettings(newSettings)
        }
    }

    fun resetDefaultSettings() {
        val defaults = GameSettings()
        soundEngine.updateSettings(defaults)
        soundEngine.playTap()
        viewModelScope.launch {
            repository.resetDefaultSettings()
        }
    }

    fun recordLevelCompleted(levelId: Int, collectedOrb: Boolean) {
        viewModelScope.launch {
            repository.recordLevelCompleted(levelId, collectedOrb)
        }
    }

    fun navigateBack() {
        soundEngine.playTap()
        when (_currentScreen.value) {
            is AppScreen.Title -> Unit
            is AppScreen.MainMenu -> _currentScreen.value = AppScreen.Title
            is AppScreen.WorldMap -> _currentScreen.value = AppScreen.MainMenu
            is AppScreen.Settings -> _currentScreen.value = AppScreen.MainMenu
            is AppScreen.Gameplay -> _currentScreen.value = AppScreen.MainMenu
        }
    }
}
