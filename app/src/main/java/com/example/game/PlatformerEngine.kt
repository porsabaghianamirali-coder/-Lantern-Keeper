package com.example.game

import com.example.model.LevelSpec
import com.example.model.PlatformDef
import com.example.model.PlatformType
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class InputSnapshot(
    val left: Boolean = false,
    val right: Boolean = false,
    val jumpHeld: Boolean = false,
)

data class RuntimePlatform(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: PlatformType,
    val dx: Float,
    val dy: Float,
    val solid: Boolean,
)

data class RuntimeWisp(
    val x: Float,
    val y: Float,
    val banishedScale: Float,
)

data class GameWorldState(
    val level: LevelSpec,
    val playerX: Float,
    val playerY: Float,
    val playerVx: Float = 0f,
    val playerVy: Float = 0f,
    val facingRight: Boolean = true,
    val onGround: Boolean = false,
    val lanternLit: Boolean = false,
    val orbCollected: Boolean = false,
    val elapsedTime: Float = 0f,
    val cameraX: Float = 0f,
    val platforms: List<RuntimePlatform> = emptyList(),
    val wisps: List<RuntimeWisp> = emptyList(),
    val isFinished: Boolean = false,
    val isGameOver: Boolean = false,
    val lanternJustPulseTime: Float = 0f,
)

class PlatformerEngine(private val level: LevelSpec) {

    companion object {
        const val PLAYER_WIDTH = 28f
        const val PLAYER_HEIGHT = 36f
        const val GRAVITY = 1450f
        const val JUMP_VELOCITY = -590f
        const val MOVE_SPEED = 250f
        const val LANTERN_RADIUS = 165f
        const val COYOTE_TIME = 0.11f
        const val JUMP_BUFFER_TIME = 0.12f
    }

    var state: GameWorldState = createInitialState(level)
        private set

    private var coyoteTimer = 0f
    private var jumpBufferTimer = 0f
    private var prevJumpHeld = false

    fun reset() {
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        prevJumpHeld = false
        state = createInitialState(level)
    }

    fun toggleLantern(): Boolean {
        val nextLit = !state.lanternLit
        state = state.copy(
            lanternLit = nextLit,
            lanternJustPulseTime = if (nextLit) state.elapsedTime else state.lanternJustPulseTime,
        )
        return nextLit
    }

    fun requestJump() {
        jumpBufferTimer = JUMP_BUFFER_TIME
    }

    data class StepEvents(
        val jumped: Boolean = false,
        val collectedOrb: Boolean = false,
        val completed: Boolean = false,
        val died: Boolean = false,
    )

    fun step(dtRaw: Float, input: InputSnapshot, viewportWorldWidth: Float = 780f): StepEvents {
        if (state.isFinished || state.isGameOver) return StepEvents()

        val dt = dtRaw.coerceIn(0.001f, 0.033f)
        val newTime = state.elapsedTime + dt

        if (input.jumpHeld && !prevJumpHeld) {
            jumpBufferTimer = JUMP_BUFFER_TIME
        }
        prevJumpHeld = input.jumpHeld

        if (jumpBufferTimer > 0f) {
            jumpBufferTimer = max(0f, jumpBufferTimer - dt)
        }

        val runtimePlatforms = level.platforms.map { def ->
            val offsetX = if (def.moveRangeX != 0f) sin(newTime * def.moveSpeed) * def.moveRangeX else 0f
            val offsetY = if (def.moveRangeY != 0f) sin(newTime * def.moveSpeed) * def.moveRangeY else 0f
            val prevOffsetX = if (def.moveRangeX != 0f) sin(state.elapsedTime * def.moveSpeed) * def.moveRangeX else 0f
            val prevOffsetY = if (def.moveRangeY != 0f) sin(state.elapsedTime * def.moveSpeed) * def.moveRangeY else 0f
            val isSolid = when (def.type) {
                PlatformType.HIDDEN_RUNE -> state.lanternLit
                else -> true
            }
            RuntimePlatform(
                x = def.x + offsetX,
                y = def.y + offsetY,
                width = def.width,
                height = def.height,
                type = def.type,
                dx = offsetX - prevOffsetX,
                dy = offsetY - prevOffsetY,
                solid = isSolid,
            )
        }

        // Horizontal movement
        var vx = 0f
        if (input.left) vx -= MOVE_SPEED
        if (input.right) vx += MOVE_SPEED
        val facingRight = when {
            vx > 1f -> true
            vx < -1f -> false
            else -> state.facingRight
        }

        // Coyote & Jump
        var vy = state.playerVy
        var jumped = false
        if (state.onGround) {
            coyoteTimer = COYOTE_TIME
        } else {
            coyoteTimer = max(0f, coyoteTimer - dt)
        }

        if (jumpBufferTimer > 0f && coyoteTimer > 0f) {
            vy = JUMP_VELOCITY
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            jumped = true
        }

        vy = min(vy + GRAVITY * dt, 900f)

        var px = state.playerX
        var py = state.playerY

        // Carry by moving platform if standing on one
        if (state.onGround) {
            val standingPlat = runtimePlatforms.firstOrNull { plat ->
                plat.solid &&
                    px + PLAYER_WIDTH > plat.x + 2f &&
                    px < plat.x + plat.width - 2f &&
                    abs((py + PLAYER_HEIGHT) - (plat.y - plat.dy)) <= 6f
            }
            if (standingPlat != null) {
                px += standingPlat.dx
                py += standingPlat.dy
            }
        }

        // Move X & resolve solid X collisions
        px = (px + vx * dt).coerceIn(0f, level.worldWidth - PLAYER_WIDTH)
        for (plat in runtimePlatforms) {
            if (!plat.solid || plat.type == PlatformType.MOSS_BRIDGE || plat.type == PlatformType.HIDDEN_RUNE) continue
            if (overlaps(px, py, PLAYER_WIDTH, PLAYER_HEIGHT, plat.x, plat.y, plat.width, plat.height)) {
                if (vx > 0f) {
                    px = plat.x - PLAYER_WIDTH
                } else if (vx < 0f) {
                    px = plat.x + plat.width
                }
            }
        }

        // Move Y & resolve Y collisions
        val prevBottom = py + PLAYER_HEIGHT
        py += vy * dt
        var onGround = false

        for (plat in runtimePlatforms) {
            if (!plat.solid) continue
            val isOneWay = plat.type == PlatformType.MOSS_BRIDGE || plat.type == PlatformType.HIDDEN_RUNE || plat.type == PlatformType.MOVING_STONE
            if (overlaps(px, py, PLAYER_WIDTH, PLAYER_HEIGHT, plat.x, plat.y, plat.width, plat.height)) {
                if (vy >= 0f && (!isOneWay || prevBottom <= plat.y + 12f)) {
                    py = plat.y - PLAYER_HEIGHT
                    vy = 0f
                    onGround = true
                } else if (vy < 0f && !isOneWay) {
                    py = plat.y + plat.height
                    vy = 0f
                }
            }
        }

        val playerCenterX = px + PLAYER_WIDTH * 0.5f
        val playerCenterY = py + PLAYER_HEIGHT * 0.5f

        // Update Shadow Wisps
        val runtimeWisps = level.wisps.mapIndexed { index, wisp ->
            val wx = wisp.x + sin(newTime * (wisp.speed / max(40f, wisp.patrolRange)) + index) * wisp.patrolRange
            val wy = wisp.y + sin(newTime * 2.5f + index) * 8f
            val dist = hypot(wx - playerCenterX, wy - playerCenterY)
            val banished = if (state.lanternLit && dist < LANTERN_RADIUS) {
                0.35f
            } else {
                1f
            }
            RuntimeWisp(x = wx, y = wy, banishedScale = banished)
        }

        // Orb pickup
        var orbCollected = state.orbCollected
        var collectedOrbNow = false
        if (!orbCollected) {
            val orbDist = hypot(level.orb.x - playerCenterX, level.orb.y - playerCenterY)
            if (orbDist < 32f) {
                orbCollected = true
                collectedOrbNow = true
            }
        }

        // Check hazards / falls / wisps
        var died = py > level.worldHeight + 48f
        if (!died) {
            for (hazard in level.hazards) {
                if (overlaps(
                        px + 5f,
                        py + 6f,
                        PLAYER_WIDTH - 10f,
                        PLAYER_HEIGHT - 8f,
                        hazard.x + 2f,
                        hazard.y + 4f,
                        hazard.width - 4f,
                        hazard.height - 4f,
                    )
                ) {
                    died = true
                    break
                }
            }
        }
        if (!died) {
            for (wisp in runtimeWisps) {
                val wispRadius = if (wisp.banishedScale < 0.5f) 8f else 18f
                val dist = hypot(wisp.x - playerCenterX, wisp.y - playerCenterY)
                if (dist < wispRadius + 10f && wisp.banishedScale > 0.6f) {
                    died = true
                    break
                }
            }
        }

        // Check Goal Shrine
        var completed = false
        if (!died) {
            val goalDist = hypot(level.goalX - playerCenterX, (level.goalY + 12f) - playerCenterY)
            if (goalDist < 42f) {
                completed = true
            }
        }

        val targetCameraX = (playerCenterX - viewportWorldWidth * 0.38f)
            .coerceIn(0f, max(0f, level.worldWidth - viewportWorldWidth))
        val smoothCameraX = state.cameraX + (targetCameraX - state.cameraX) * min(1f, dt * 8f)

        state = state.copy(
            playerX = px,
            playerY = py,
            playerVx = vx,
            playerVy = vy,
            facingRight = facingRight,
            onGround = onGround,
            orbCollected = orbCollected,
            elapsedTime = newTime,
            cameraX = smoothCameraX,
            platforms = runtimePlatforms,
            wisps = runtimeWisps,
            isFinished = completed,
            isGameOver = died,
        )

        return StepEvents(
            jumped = jumped,
            collectedOrb = collectedOrbNow,
            completed = completed,
            died = died,
        )
    }

    private fun overlaps(
        ax: Float,
        ay: Float,
        aw: Float,
        ah: Float,
        bx: Float,
        by: Float,
        bw: Float,
        bh: Float,
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }

    private fun createInitialState(spec: LevelSpec): GameWorldState {
        val initialPlatforms = spec.platforms.map { def ->
            RuntimePlatform(
                x = def.x,
                y = def.y,
                width = def.width,
                height = def.height,
                type = def.type,
                dx = 0f,
                dy = 0f,
                solid = def.type != PlatformType.HIDDEN_RUNE,
            )
        }
        val initialWisps = spec.wisps.map { w ->
            RuntimeWisp(x = w.x, y = w.y, banishedScale = 1f)
        }
        return GameWorldState(
            level = spec,
            playerX = spec.spawnX,
            playerY = spec.spawnY,
            platforms = initialPlatforms,
            wisps = initialWisps,
        )
    }
}
