package com.example.model

enum class AppLanguage {
    EN,
    FA,
}

enum class RegionId(val index: Int) {
    FOREST_EDGE(0),
    HEART_OF_FOREST(1),
    ANCIENT_RUINS(2),
}

enum class PlatformType {
    SOLID,
    MOSS_BRIDGE,
    HIDDEN_RUNE,
    MOVING_STONE,
}

data class PlatformDef(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float = 24f,
    val type: PlatformType = PlatformType.SOLID,
    val moveRangeX: Float = 0f,
    val moveRangeY: Float = 0f,
    val moveSpeed: Float = 1.2f,
)

enum class HazardKind {
    THORNS,
    SHADOW_MIASMA,
}

data class HazardDef(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float = 18f,
    val kind: HazardKind = HazardKind.THORNS,
)

data class WispDef(
    val x: Float,
    val y: Float,
    val patrolRange: Float,
    val speed: Float = 75f,
)

data class OrbDef(
    val x: Float,
    val y: Float,
)

data class LevelSpec(
    val id: Int,
    val region: RegionId,
    val titleEn: String,
    val titleFa: String,
    val hintEn: String,
    val hintFa: String,
    val worldWidth: Float,
    val worldHeight: Float = 450f,
    val spawnX: Float,
    val spawnY: Float,
    val goalX: Float,
    val goalY: Float,
    val isLightSourceMilestone: Boolean = false,
    val platforms: List<PlatformDef>,
    val hazards: List<HazardDef> = emptyList(),
    val wisps: List<WispDef> = emptyList(),
    val orb: OrbDef,
)

data class GameSettings(
    val musicVolume: Int = 80,
    val sfxVolume: Int = 90,
    val muteAll: Boolean = false,
    val touchHaptics: Boolean = true,
    val touchButtonSize: Int = 2, // 1 = Compact, 2 = Large, 3 = Extra Large
    val language: AppLanguage = AppLanguage.EN,
)

data class GameProgress(
    val highestUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val restoredLightSources: Int = 0,
    val collectedLevelOrbs: Set<Int> = emptySet(),
)

sealed interface AppScreen {
    data object Title : AppScreen
    data object MainMenu : AppScreen
    data object WorldMap : AppScreen
    data object Settings : AppScreen
    data class Gameplay(val levelId: Int) : AppScreen
}

enum class GameplayOverlay {
    NONE,
    PAUSED,
    LEVEL_COMPLETE,
    GAME_OVER,
}
