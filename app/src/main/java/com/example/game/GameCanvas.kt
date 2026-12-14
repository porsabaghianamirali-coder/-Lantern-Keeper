package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.HazardKind
import com.example.model.PlatformType
import com.example.model.RegionId
import com.example.ui.theme.BackgroundForest
import com.example.ui.theme.DeepForest
import com.example.ui.theme.EarthyBark
import com.example.ui.theme.EmeraldCanopy
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LanternGold
import com.example.ui.theme.MossLeaf
import com.example.ui.theme.OutlineVariantForest
import com.example.ui.theme.SageFern
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.WarmGlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvas(
    world: GameWorldState,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val scale = size.height / world.level.worldHeight
        val camX = world.cameraX
        val t = world.elapsedTime

        // 1. Region-tinted dark forest sky gradient
        val topSky = when (world.level.region) {
            RegionId.FOREST_EDGE -> Color(0xFF04140D)
            RegionId.HEART_OF_FOREST -> Color(0xFF031012)
            RegionId.ANCIENT_RUINS -> Color(0xFF070F14)
        }
        val midSky = when (world.level.region) {
            RegionId.FOREST_EDGE -> Color(0xFF0D251A)
            RegionId.HEART_OF_FOREST -> Color(0xFF0B2220)
            RegionId.ANCIENT_RUINS -> Color(0xFF121E24)
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(topSky, midSky, BackgroundForest),
            ),
        )

        // 2. Moon & atmospheric shafts
        val moonX = size.width * 0.78f - camX * 0.04f
        val moonY = size.height * 0.18f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(WarmGlow.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(moonX, moonY),
                radius = 120f * scale,
            ),
            radius = 120f * scale,
            center = Offset(moonX, moonY),
        )
        drawCircle(
            color = Color(0xFFDCEEE2).copy(alpha = 0.85f),
            radius = 22f * scale,
            center = Offset(moonX, moonY),
        )

        // 3. Parallax distant trees & ruins silhouettes
        drawParallaxTrees(camX, scale, world.level.region)

        // 4. Ambient floating fireflies
        for (i in 0 until 24) {
            val baseX = ((i * 173 + 60) % world.level.worldWidth.toInt()).toFloat()
            val baseY = (70f + (i * 59) % 270)
            val fx = (baseX - camX * 0.7f + sin(t * 0.9f + i) * 18f) * scale
            val fy = (baseY + cos(t * 1.1f + i * 0.7f) * 12f) * scale
            if (fx in -20f..(size.width + 20f)) {
                val pulse = 0.35f + 0.55f * (0.5f + 0.5f * sin(t * 2.5f + i))
                drawCircle(
                    color = LanternGold.copy(alpha = pulse * 0.35f),
                    radius = 7f * scale,
                    center = Offset(fx, fy),
                )
                drawRect(
                    color = WarmGlow.copy(alpha = pulse),
                    topLeft = Offset(fx - 1.5f * scale, fy - 1.5f * scale),
                    size = Size(3f * scale, 3f * scale),
                )
            }
        }

        // 5. Platforms (Solid, Moss Bridges, Moving Stones, and Lantern-Revealed Hidden Runes)
        for (plat in world.platforms) {
            val sx = (plat.x - camX) * scale
            val sy = plat.y * scale
            val sw = plat.width * scale
            val sh = plat.height * scale
            if (sx + sw < -20f || sx > size.width + 20f) continue

            when (plat.type) {
                PlatformType.SOLID -> {
                    // Earthy bark / ancient stone body
                    drawRoundRect(
                        color = if (world.level.region == RegionId.ANCIENT_RUINS) Color(0xFF1F2D2E) else SurfaceContainerLowest,
                        topLeft = Offset(sx, sy),
                        size = Size(sw, sh),
                        cornerRadius = CornerRadius(4f * scale, 4f * scale),
                    )
                    drawRect(
                        color = if (world.level.region == RegionId.ANCIENT_RUINS) Color(0xFF2B3E3F) else EarthyBark.copy(alpha = 0.75f),
                        topLeft = Offset(sx + 2f * scale, sy + 6f * scale),
                        size = Size((sw - 4f * scale).coerceAtLeast(1f), (sh - 8f * scale).coerceAtLeast(1f)),
                    )
                    // Lush moss cap
                    drawRect(
                        color = EmeraldCanopy,
                        topLeft = Offset(sx, sy),
                        size = Size(sw, 9f * scale),
                    )
                    drawRect(
                        color = MossLeaf,
                        topLeft = Offset(sx, sy),
                        size = Size(sw, 4f * scale),
                    )
                }

                PlatformType.MOSS_BRIDGE -> {
                    drawRoundRect(
                        color = EarthyBark,
                        topLeft = Offset(sx, sy + 4f * scale),
                        size = Size(sw, sh - 4f * scale),
                        cornerRadius = CornerRadius(3f * scale, 3f * scale),
                    )
                    drawRect(
                        color = MossLeaf,
                        topLeft = Offset(sx, sy),
                        size = Size(sw, 7f * scale),
                    )
                    drawRect(
                        color = SageFern,
                        topLeft = Offset(sx + 4f * scale, sy),
                        size = Size((sw - 8f * scale).coerceAtLeast(1f), 3f * scale),
                    )
                }

                PlatformType.MOVING_STONE -> {
                    drawRoundRect(
                        color = Color(0xFF243B3A),
                        topLeft = Offset(sx, sy),
                        size = Size(sw, sh),
                        cornerRadius = CornerRadius(5f * scale, 5f * scale),
                    )
                    drawRect(
                        color = SpiritCyan.copy(alpha = 0.7f),
                        topLeft = Offset(sx + 6f * scale, sy + 6f * scale),
                        size = Size((sw - 12f * scale).coerceAtLeast(2f), 4f * scale),
                    )
                    drawRect(
                        color = SpiritCyan,
                        topLeft = Offset(sx, sy),
                        size = Size(sw, 3f * scale),
                    )
                }

                PlatformType.HIDDEN_RUNE -> {
                    if (plat.solid) {
                        // Lit & Solid Golden Rune Bridge
                        drawRect(
                            color = LanternGold.copy(alpha = 0.22f),
                            topLeft = Offset(sx - 4f * scale, sy - 4f * scale),
                            size = Size(sw + 8f * scale, sh + 8f * scale),
                        )
                        drawRoundRect(
                            color = Color(0xFF5A3D0C),
                            topLeft = Offset(sx, sy),
                            size = Size(sw, sh),
                            cornerRadius = CornerRadius(4f * scale, 4f * scale),
                        )
                        drawRect(
                            color = LanternGold,
                            topLeft = Offset(sx, sy),
                            size = Size(sw, 6f * scale),
                        )
                        drawRect(
                            color = WarmGlow,
                            topLeft = Offset(sx + 6f * scale, sy + 1f * scale),
                            size = Size((sw - 12f * scale).coerceAtLeast(1f), 2f * scale),
                        )
                    } else {
                        // Faint dotted outline hinting hidden path
                        drawRoundRect(
                            color = LanternGold.copy(alpha = 0.35f + 0.15f * sin(t * 3f)),
                            topLeft = Offset(sx, sy),
                            size = Size(sw, sh),
                            cornerRadius = CornerRadius(4f * scale, 4f * scale),
                            style = Stroke(
                                width = 2f * scale,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f * scale, 6f * scale), t * 14f),
                            ),
                        )
                    }
                }
            }
        }

        // 6. Hazards (Thorns & Shadow Miasma)
        for (hazard in world.level.hazards) {
            val hx = (hazard.x - camX) * scale
            val hy = hazard.y * scale
            val hw = hazard.width * scale
            val hh = hazard.height * scale
            if (hx + hw < -10f || hx > size.width + 10f) continue

            if (hazard.kind == HazardKind.THORNS) {
                val spikeCount = (hazard.width / 14f).toInt().coerceAtLeast(2)
                val spikeW = hw / spikeCount
                val path = Path()
                for (i in 0 until spikeCount) {
                    val left = hx + i * spikeW
                    path.moveTo(left, hy + hh)
                    path.lineTo(left + spikeW * 0.5f, hy)
                    path.lineTo(left + spikeW, hy + hh)
                }
                path.close()
                drawPath(path = path, color = Color(0xFF8E2430))
                drawPath(path = path, color = ErrorRed.copy(alpha = 0.75f), style = Stroke(width = 1.5f * scale))
            } else {
                drawRect(
                    color = Color(0xFF0A0510).copy(alpha = 0.7f),
                    topLeft = Offset(hx, hy),
                    size = Size(hw, hh),
                )
            }
        }

        // 7. Collectible Light-Source Firefly Orb
        if (!world.orbCollected) {
            val ox = (world.level.orb.x - camX) * scale
            val oy = (world.level.orb.y + sin(t * 3.2f) * 6f) * scale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LanternGold.copy(alpha = 0.5f), Color.Transparent),
                    center = Offset(ox, oy),
                    radius = 28f * scale,
                ),
                radius = 28f * scale,
                center = Offset(ox, oy),
            )
            drawCircle(
                color = WarmGlow,
                radius = 9f * scale,
                center = Offset(ox, oy),
            )
            drawCircle(
                color = Color.White,
                radius = 4f * scale,
                center = Offset(ox - 1.5f * scale, oy - 1.5f * scale),
            )
        }

        // 8. Goal Shrine / Forest Guardian Portal
        val gx = (world.level.goalX - camX) * scale
        val gy = world.level.goalY * scale
        drawGoalShrine(gx, gy, scale, t, world.level.isLightSourceMilestone)

        // 9. Shadow Wisps
        for ((idx, wisp) in world.wisps.withIndex()) {
            val wx = (wisp.x - camX) * scale
            val wy = wisp.y * scale
            val r = 16f * scale * wisp.banishedScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6B2D5C).copy(alpha = 0.7f), Color.Transparent),
                    center = Offset(wx, wy),
                    radius = r * 1.9f,
                ),
                radius = r * 1.9f,
                center = Offset(wx, wy),
            )
            drawCircle(
                color = Color(0xFF1A0E24),
                radius = r,
                center = Offset(wx, wy),
            )
            // Glowing crimson/magenta wisp eyes
            val eyeSize = 2.6f * scale * wisp.banishedScale
            val blink = if (sin(t * 2f + idx) > 0.95f) 0.3f else 1f
            drawRect(
                color = ErrorRed,
                topLeft = Offset(wx - 5f * scale * wisp.banishedScale, wy - 2f * scale),
                size = Size(eyeSize, eyeSize * blink),
            )
            drawRect(
                color = ErrorRed,
                topLeft = Offset(wx + 2.5f * scale * wisp.banishedScale, wy - 2f * scale),
                size = Size(eyeSize, eyeSize * blink),
            )
        }

        // 10. Player Forest Spirit + Glowing Lantern Aura
        val px = (world.playerX - camX) * scale
        val py = world.playerY * scale
        val pw = PlatformerEngine.PLAYER_WIDTH * scale
        val ph = PlatformerEngine.PLAYER_HEIGHT * scale
        val centerX = px + pw * 0.5f
        val centerY = py + ph * 0.5f

        val lanternOffsetX = if (world.facingRight) px + pw + 6f * scale else px - 6f * scale
        val lanternOffsetY = py + ph * 0.45f

        val auraRadius = if (world.lanternLit) {
            PlatformerEngine.LANTERN_RADIUS * scale
        } else {
            62f * scale
        }
        val auraAlpha = if (world.lanternLit) 0.36f else 0.14f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LanternGold.copy(alpha = auraAlpha),
                    WarmGlow.copy(alpha = auraAlpha * 0.4f),
                    Color.Transparent,
                ),
                center = Offset(lanternOffsetX, lanternOffsetY),
                radius = auraRadius,
            ),
            radius = auraRadius,
            center = Offset(lanternOffsetX, lanternOffsetY),
        )

        // Spirit Cloak & Glow Body (Pixel-styled)
        val walkBob = if (world.onGround && abs(world.playerVx) > 5f) abs(sin(t * 14f)) * 2.5f * scale else 0f
        // Soft spirit cyan glow behind sprite
        drawCircle(
            color = SpiritCyan.copy(alpha = 0.25f),
            radius = 22f * scale,
            center = Offset(centerX, centerY - walkBob),
        )
        // Cloak / body
        drawRoundRect(
            color = Color(0xFF9DF2EE),
            topLeft = Offset(px + 3f * scale, py + 8f * scale - walkBob),
            size = Size(pw - 6f * scale, ph - 10f * scale),
            cornerRadius = CornerRadius(8f * scale, 8f * scale),
        )
        // Mossy forest hood
        drawRoundRect(
            color = EmeraldCanopy,
            topLeft = Offset(px + 1f * scale, py + 2f * scale - walkBob),
            size = Size(pw - 2f * scale, 16f * scale),
            cornerRadius = CornerRadius(7f * scale, 7f * scale),
        )
        // Little sprout leaf on top of hood
        drawRect(
            color = MossLeaf,
            topLeft = Offset(centerX - 2f * scale, py - 4f * scale - walkBob),
            size = Size(5f * scale, 6f * scale),
        )
        // Glowing Cyan Eyes
        val eyeShift = if (world.facingRight) 3f * scale else -3f * scale
        drawRect(
            color = Color(0xFFE0FFFF),
            topLeft = Offset(centerX + eyeShift - 4f * scale, py + 12f * scale - walkBob),
            size = Size(3f * scale, 4f * scale),
        )
        drawRect(
            color = Color(0xFFE0FFFF),
            topLeft = Offset(centerX + eyeShift + 2f * scale, py + 12f * scale - walkBob),
            size = Size(3f * scale, 4f * scale),
        )

        // Held Golden Lantern
        drawLine(
            color = EarthyBark,
            start = Offset(centerX + (if (world.facingRight) 6f else -6f) * scale, py + 20f * scale - walkBob),
            end = Offset(lanternOffsetX, lanternOffsetY - 4f * scale),
            strokeWidth = 2f * scale,
        )
        drawRect(
            color = Color(0xFF422C12),
            topLeft = Offset(lanternOffsetX - 5f * scale, lanternOffsetY - 4f * scale),
            size = Size(10f * scale, 12f * scale),
        )
        drawRect(
            color = if (world.lanternLit) WarmGlow else LanternGold.copy(alpha = 0.65f),
            topLeft = Offset(lanternOffsetX - 3f * scale, lanternOffsetY - 2f * scale),
            size = Size(6f * scale, 8f * scale),
        )
    }
}

private fun DrawScope.drawParallaxTrees(camX: Float, scale: Float, region: RegionId) {
    val treeColorFar = when (region) {
        RegionId.FOREST_EDGE -> Color(0xFF0B1C14)
        RegionId.HEART_OF_FOREST -> Color(0xFF081A19)
        RegionId.ANCIENT_RUINS -> Color(0xFF10191E)
    }
    val treeColorMid = when (region) {
        RegionId.FOREST_EDGE -> DeepForest
        RegionId.HEART_OF_FOREST -> Color(0xFF112925)
        RegionId.ANCIENT_RUINS -> Color(0xFF1A2429)
    }

    // Far layer
    val farSpacing = 140f
    for (i in -1..16) {
        val x = ((i * farSpacing - (camX * 0.18f) % farSpacing)) * scale
        val w = (46f + (i * 17) % 24) * scale
        drawRect(
            color = treeColorFar,
            topLeft = Offset(x, 0f),
            size = Size(w, size.height),
        )
    }

    // Mid layer with canopy branches
    val midSpacing = 220f
    for (i in -1..12) {
        val x = ((i * midSpacing - (camX * 0.35f) % midSpacing)) * scale
        val trunkW = 34f * scale
        drawRect(
            color = treeColorMid.copy(alpha = 0.85f),
            topLeft = Offset(x, 28f * scale),
            size = Size(trunkW, size.height),
        )
        drawCircle(
            color = treeColorMid.copy(alpha = 0.7f),
            radius = 52f * scale,
            center = Offset(x + trunkW * 0.5f, 44f * scale),
        )
        if (region == RegionId.ANCIENT_RUINS && i % 2 == 0) {
            drawRect(
                color = OutlineVariantForest.copy(alpha = 0.5f),
                topLeft = Offset(x - 10f * scale, size.height - 95f * scale),
                size = Size(54f * scale, 95f * scale),
            )
        }
    }
}

private fun DrawScope.drawGoalShrine(
    gx: Float,
    gy: Float,
    scale: Float,
    t: Float,
    isMilestone: Boolean,
) {
    val glowRadius = (if (isMilestone) 58f else 42f) * scale
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                (if (isMilestone) LanternGold else SpiritCyan).copy(alpha = 0.45f + 0.12f * sin(t * 3f)),
                Color.Transparent,
            ),
            center = Offset(gx, gy + 20f * scale),
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = Offset(gx, gy + 20f * scale),
    )

    // Stone shrine arch
    drawRoundRect(
        color = Color(0xFF2B3E36),
        topLeft = Offset(gx - 22f * scale, gy),
        size = Size(44f * scale, 54f * scale),
        cornerRadius = CornerRadius(18f * scale, 18f * scale),
    )
    drawRoundRect(
        color = if (isMilestone) LanternGold else SpiritCyan,
        topLeft = Offset(gx - 14f * scale, gy + 10f * scale),
        size = Size(28f * scale, 40f * scale),
        cornerRadius = CornerRadius(12f * scale, 12f * scale),
    )
    drawRoundRect(
        color = WarmGlow,
        topLeft = Offset(gx - 7f * scale, gy + 18f * scale),
        size = Size(14f * scale, 26f * scale),
        cornerRadius = CornerRadius(7f * scale, 7f * scale),
    )
}
