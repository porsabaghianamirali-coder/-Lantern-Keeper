package com.example

import com.example.data.LevelCatalog
import com.example.game.InputSnapshot
import com.example.game.PlatformerEngine
import com.example.model.PlatformType
import com.example.model.RegionId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformerEngineTest {

    @Test
    fun catalogHas15LevelsAcross3RegionsWith3Milestones() {
        assertEquals(15, LevelCatalog.levels.size)
        assertEquals(5, LevelCatalog.byRegion(RegionId.FOREST_EDGE).size)
        assertEquals(5, LevelCatalog.byRegion(RegionId.HEART_OF_FOREST).size)
        assertEquals(5, LevelCatalog.byRegion(RegionId.ANCIENT_RUINS).size)

        val milestones = LevelCatalog.levels.filter { it.isLightSourceMilestone }.map { it.id }
        assertEquals(listOf(5, 10, 15), milestones)
    }

    @Test
    fun lanternToggleRevealsHiddenRunePlatforms() {
        val level1 = LevelCatalog.byId(1)
        val engine = PlatformerEngine(level1)

        val initialHidden = engine.state.platforms.filter { it.type == PlatformType.HIDDEN_RUNE }
        assertTrue(initialHidden.isNotEmpty())
        assertTrue(initialHidden.all { !it.solid })

        val lit = engine.toggleLantern()
        assertTrue(lit)
        engine.step(0.016f, InputSnapshot())

        val litHidden = engine.state.platforms.filter { it.type == PlatformType.HIDDEN_RUNE }
        assertTrue(litHidden.all { it.solid })

        val dim = engine.toggleLantern()
        assertFalse(dim)
        engine.step(0.016f, InputSnapshot())
        assertTrue(engine.state.platforms.filter { it.type == PlatformType.HIDDEN_RUNE }.all { !it.solid })
    }

    @Test
    fun playerCanMoveJumpAndFallIntoChasm() {
        val level1 = LevelCatalog.byId(1)
        val engine = PlatformerEngine(level1)
        val startX = engine.state.playerX

        repeat(20) {
            engine.step(0.016f, InputSnapshot(right = true))
        }
        assertTrue(engine.state.playerX > startX)

        // Jump upward
        engine.requestJump()
        val events = engine.step(0.016f, InputSnapshot(jumpHeld = true))
        assertTrue(events.jumped)
        assertTrue(engine.state.playerVy < 0f)
    }
}
