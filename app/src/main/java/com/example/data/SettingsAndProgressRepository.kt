package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.GameProgress
import com.example.model.GameSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lantern_keeper_prefs")

class SettingsAndProgressRepository(private val context: Context) {

    private object Keys {
        val MUSIC_VOLUME = intPreferencesKey("music_volume")
        val SFX_VOLUME = intPreferencesKey("sfx_volume")
        val MUTE_ALL = booleanPreferencesKey("mute_all")
        val TOUCH_HAPTICS = booleanPreferencesKey("touch_haptics")
        val TOUCH_BUTTON_SIZE = intPreferencesKey("touch_button_size")
        val LANGUAGE = stringPreferencesKey("language")

        val HIGHEST_UNLOCKED_LEVEL = intPreferencesKey("highest_unlocked_level")
        val COMPLETED_LEVELS = stringSetPreferencesKey("completed_levels")
        val COLLECTED_LEVEL_ORBS = stringSetPreferencesKey("collected_level_orbs")
    }

    val settingsFlow: Flow<GameSettings> = context.dataStore.data.map { prefs ->
        GameSettings(
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 80,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 90,
            muteAll = prefs[Keys.MUTE_ALL] ?: false,
            touchHaptics = prefs[Keys.TOUCH_HAPTICS] ?: true,
            touchButtonSize = (prefs[Keys.TOUCH_BUTTON_SIZE] ?: 2).coerceIn(1, 3),
            language = if (prefs[Keys.LANGUAGE] == AppLanguage.FA.name) AppLanguage.FA else AppLanguage.EN,
        )
    }

    val progressFlow: Flow<GameProgress> = context.dataStore.data.map { prefs ->
        val completed = (prefs[Keys.COMPLETED_LEVELS] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()
        val orbs = (prefs[Keys.COLLECTED_LEVEL_ORBS] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()
        val highestUnlocked = (prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1).coerceIn(1, 15)
        val restoredCount = listOf(5, 10, 15).count { it in completed }
        GameProgress(
            highestUnlockedLevel = highestUnlocked,
            completedLevels = completed,
            restoredLightSources = restoredCount,
            collectedLevelOrbs = orbs,
        )
    }

    suspend fun saveSettings(settings: GameSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MUSIC_VOLUME] = settings.musicVolume.coerceIn(0, 100)
            prefs[Keys.SFX_VOLUME] = settings.sfxVolume.coerceIn(0, 100)
            prefs[Keys.MUTE_ALL] = settings.muteAll
            prefs[Keys.TOUCH_HAPTICS] = settings.touchHaptics
            prefs[Keys.TOUCH_BUTTON_SIZE] = settings.touchButtonSize.coerceIn(1, 3)
            prefs[Keys.LANGUAGE] = settings.language.name
        }
    }

    suspend fun toggleMuteAll() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MUTE_ALL] ?: false
            prefs[Keys.MUTE_ALL] = !current
        }
    }

    suspend fun resetDefaultSettings() {
        saveSettings(GameSettings())
    }

    suspend fun recordLevelCompleted(levelId: Int, collectedOrb: Boolean) {
        context.dataStore.edit { prefs ->
            val currentCompleted = (prefs[Keys.COMPLETED_LEVELS] ?: emptySet()).toMutableSet()
            currentCompleted.add(levelId.toString())
            prefs[Keys.COMPLETED_LEVELS] = currentCompleted

            val prevHighest = prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1
            val nextUnlocked = (levelId + 1).coerceAtMost(15)
            if (nextUnlocked > prevHighest) {
                prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = nextUnlocked
            }

            if (collectedOrb) {
                val currentOrbs = (prefs[Keys.COLLECTED_LEVEL_ORBS] ?: emptySet()).toMutableSet()
                currentOrbs.add(levelId.toString())
                prefs[Keys.COLLECTED_LEVEL_ORBS] = currentOrbs
            }
        }
    }
}
