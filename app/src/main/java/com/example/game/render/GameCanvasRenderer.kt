package com.example.game.render

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.engine.EnemyEntity
import com.example.game.engine.GameSimulation
import com.example.game.engine.LevelGenerator
import com.example.game.model.EnemyArchetype
import com.example.game.model.GraphicsSettings
import com.example.game.model.HeroDefinition
import com.example.game.model.PowerUpType
import com.example.game.model.WeatherType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvasView(
    simulation: GameSimulation,
    graphics: GraphicsSettings,
    modifier: Modifier = Modifier,
) {
    // Reusable scratch Path and Paint to avoid GC allocations inside the 60/120 FPS draw loop
    val slashPath = remember { Path() }
    val spiderLegPath = remember { Path() }
    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            textSize = 20f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Read frameTick so Compose invalidates ONLY this Canvas draw phase
        val tick = simulation.frameTick
        val level = simulation.level
        val biome = level.biome

        val scale = size.height / LevelGenerator.VIRTUAL_HEIGHT
        val viewWidth = size.width / scale

        val shakeX = if (simulation.shakeTimer > 0f && graphics.screenShakeEnabled) {
            sin(tick * 1.9f) * simulation.shakeMagnitude
        } else 0f
        val shakeY = if (simulation.shakeTimer > 0f && graphics.screenShakeEnabled) {
            cos(tick * 2.3f) * simulation.shakeMagnitude * 0.7f
        } else 0f

        val skyTop = Color(biome.skyTopColor)
        val skyBottom = Color(biome.skyBottomColor)
        val neon1 = Color(biome.neonPrimaryColor)
        val neon2 = Color(biome.neonSecondaryColor)
        val stoneCol = Color(biome.ruinStoneColor)
        val groundCol = Color(biome.groundTopColor)

        // 1. Sky Backdrop
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
            size = size,
        )

        withTransform({
            scale(scale, scale, pivot = Offset.Zero)
            translate(left = shakeX, top = shakeY)
        }) {
            val camX = simulation.cameraX

            // 2. Parallax Distant Ruins & Waterfalls (inspired by the attached image)
            if (graphics.parallaxEnabled) {
                drawParallaxBackground(
                    camX = camX,
                    viewWidth = viewWidth,
                    elapsed = simulation.elapsedTime,
                    stoneCol = stoneCol,
                    neon1 = neon1,
                    neon2 = neon2,
                    accent = Color(biome.ambientAccentColor),
                    weather = biome.weatherType,
                    neonGlow = graphics.neonGlowEnabled,
                )
            }

            // 3. Weather Atmosphere Particles
            drawWeatherEffect(
                weather = biome.weatherType,
                elapsed = simulation.elapsedTime,
                viewWidth = viewWidth,
                qualityMult = graphics.particleQuality.multiplier,
                accent = Color(biome.ambientAccentColor),
                neon1 = neon1,
            )

            // 4. World Space Layer
            withTransform({
                translate(left = -camX, top = 0f)
            }) {
                // Platforms & Neon Rails (Spatially Culled)
                for (plat in level.platforms) {
                    if (plat.x + plat.width < camX - 60f || plat.x > camX + viewWidth + 60f) continue
                    drawPlatform(plat.x, plat.y, plat.width, plat.height, plat.isNeonRail, stoneCol, groundCol, neon1, neon2, graphics.neonGlowEnabled)
                }

                // Exit Cyber Portal
                if (level.portalX > camX - 100f && level.portalX < camX + viewWidth + 100f) {
                    drawExitPortal(level.portalX, level.portalY, simulation.elapsedTime, neon1, neon2)
                }

                // Golden Rings (Spatially Culled)
                for (ring in level.rings) {
                    if (ring.collected) continue
                    if (ring.x < camX - 40f || ring.x > camX + viewWidth + 40f) continue
                    drawGoldenRing(ring.x, ring.y, ring.phase, ring.value > 1, graphics.neonGlowEnabled)
                }

                // Random Supply Pods
                for (pod in level.supplyPods) {
                    if (pod.collected) continue
                    if (pod.x < camX - 50f || pod.x > camX + viewWidth + 50f) continue
                    drawSupplyPod(pod.x, pod.y, pod.bobPhase, Color(pod.type.color), graphics.neonGlowEnabled)
                }

                // Dash Ghosts
                for (ghost in simulation.dashGhosts) {
                    if (!ghost.active) continue
                    drawHero(
                        x = ghost.x,
                        y = ghost.y,
                        facingRight = ghost.facingRight,
                        hero = level.hero,
                        runPhase = 0f,
                        alpha = ghost.alpha * 0.45f,
                        hasShield = false,
                        isGhost = true,
                    )
                }

                // Enemies & Bosses (Spatially Culled)
                for (enemy in level.enemies) {
                    if (!enemy.alive) continue
                    if (enemy.x + enemy.definition.radius < camX - 100f || enemy.x - enemy.definition.radius > camX + viewWidth + 100f) continue
                    drawEnemy(enemy, simulation.elapsedTime, spiderLegPath, graphics.neonGlowEnabled)
                }

                // Player Hero
                val p = simulation.player
                val blinkAlpha = if (p.invulnTimer > 0f && ((p.invulnTimer * 18).toInt() % 2 == 0)) 0.45f else 1f
                drawHero(
                    x = p.x,
                    y = p.y,
                    facingRight = p.facingRight,
                    hero = level.hero,
                    runPhase = p.runAnimPhase,
                    alpha = blinkAlpha,
                    hasShield = p.activePowerUp == PowerUpType.ENERGY_SHIELD,
                    isGhost = false,
                )

                // Sweeping Crescent Plasma Slash Arcs (like the attached image!)
                for (arc in simulation.slashArcs) {
                    if (!arc.active) continue
                    drawSlashArc(
                        x = arc.x,
                        y = arc.y,
                        facingRight = arc.facingRight,
                        reach = arc.reach,
                        color = Color(arc.color),
                        progress = (arc.timer / arc.duration).coerceIn(0f, 1f),
                        isHeavy = arc.isHeavy,
                        path = slashPath,
                    )
                }

                // Projectiles (Player & Enemy)
                for (proj in simulation.projectiles) {
                    if (!proj.active) continue
                    if (proj.x < camX - 40f || proj.x > camX + viewWidth + 40f) continue
                    val col = Color(proj.color)
                    if (graphics.neonGlowEnabled) {
                        drawCircle(col.copy(alpha = 0.28f), proj.radius * 2.1f, Offset(proj.x, proj.y))
                    }
                    if (proj.isBoomerang) {
                        drawCircle(col, proj.radius, Offset(proj.x, proj.y), style = Stroke(width = 4.5f))
                        drawCircle(Color.White, proj.radius * 0.45f, Offset(proj.x, proj.y))
                    } else {
                        drawCircle(col, proj.radius, Offset(proj.x, proj.y))
                        drawCircle(Color.White, proj.radius * 0.48f, Offset(proj.x, proj.y))
                    }
                }

                // Meteor Shower Hazard
                for (m in simulation.meteors) {
                    if (!m.active) continue
                    drawLine(
                        color = Color(0xFFFFAB40).copy(alpha = 0.7f),
                        start = Offset(m.x, m.y),
                        end = Offset(m.x + 28f, m.y - 68f),
                        strokeWidth = 9f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(Color(0xFFFF3D5A), m.radius, Offset(m.x, m.y))
                    drawCircle(Color(0xFFFFD54F), m.radius * 0.55f, Offset(m.x, m.y))
                }

                // Pooled Sparks & Particles
                for (pt in simulation.particles) {
                    if (!pt.active) continue
                    if (pt.x < camX - 30f || pt.x > camX + viewWidth + 30f) continue
                    drawCircle(
                        color = Color(pt.color).copy(alpha = pt.alpha),
                        radius = pt.size,
                        center = Offset(pt.x, pt.y),
                    )
                }

                // Damage & Pickup Floating Texts
                for (ft in simulation.floatingTexts) {
                    if (!ft.active) continue
                    val alpha = (ft.lifeSec / 0.75f).coerceIn(0f, 1f)
                    textPaint.color = ((alpha * 255).toInt() shl 24) or (ft.color.toInt() and 0x00FFFFFF)
                    drawContext.canvas.nativeCanvas.drawText(ft.text, ft.x, ft.y, textPaint)
                }
            }
        }
    }
}

private fun DrawScope.drawParallaxBackground(
    camX: Float,
    viewWidth: Float,
    elapsed: Float,
    stoneCol: Color,
    neon1: Color,
    neon2: Color,
    accent: Color,
    weather: WeatherType,
    neonGlow: Boolean,
) {
    // Layer 1: Distant Ancient Cyber Monoliths & Waterfalls (0.2x scroll)
    val spacing1 = 320f
    val startIdx1 = ((camX * 0.22f) / spacing1).toInt() - 1
    val count1 = (viewWidth / spacing1).toInt() + 3

    for (i in startIdx1..startIdx1 + count1) {
        val sx = i * spacing1 - camX * 0.22f
        val pillarH = 260f + ((abs(i * 37) % 5) * 38f)
        val topY = LevelGenerator.GROUND_Y - pillarH
        drawRect(
            color = stoneCol.copy(alpha = 0.50f),
            topLeft = Offset(sx, topY),
            size = Size(115f, pillarH + 60f),
        )
        // Neon temple circuit strip
        drawRect(
            color = (if (i % 2 == 0) neon1 else neon2).copy(alpha = 0.45f),
            topLeft = Offset(sx + 18f, topY + 28f),
            size = Size(6f, pillarH * 0.6f),
        )
        // Waterfall stream for waterfall/rain biomes
        if ((weather == WeatherType.WATERFALL_MIST || weather == WeatherType.NEON_RAIN) && abs(i) % 2 == 1) {
            val fallAlpha = 0.24f + 0.06f * sin(elapsed * 4f + i)
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(accent.copy(alpha = fallAlpha), neon1.copy(alpha = 0.05f)),
                ),
                topLeft = Offset(sx + 58f, topY + 40f),
                size = Size(32f, pillarH + 40f),
            )
        }
    }

    // Layer 2: Mid-ground Ruin Pillars & Neon Arches (0.48x scroll)
    val spacing2 = 420f
    val startIdx2 = ((camX * 0.48f) / spacing2).toInt() - 1
    val count2 = (viewWidth / spacing2).toInt() + 3
    for (i in startIdx2..startIdx2 + count2) {
        val sx = i * spacing2 - camX * 0.48f
        drawRect(
            color = stoneCol.copy(alpha = 0.72f),
            topLeft = Offset(sx, 140f),
            size = Size(72f, 340f),
        )
        if (neonGlow) {
            drawLine(
                color = neon2.copy(alpha = 0.55f),
                start = Offset(sx + 10f, 175f),
                end = Offset(sx + 62f, 175f),
                strokeWidth = 4f,
            )
            drawLine(
                color = neon1.copy(alpha = 0.55f),
                start = Offset(sx + 36f, 175f),
                end = Offset(sx + 36f, 390f),
                strokeWidth = 3f,
            )
        }
    }
}

private fun DrawScope.drawWeatherEffect(
    weather: WeatherType,
    elapsed: Float,
    viewWidth: Float,
    qualityMult: Float,
    accent: Color,
    neon1: Color,
) {
    val count = (22 * qualityMult).toInt().coerceAtLeast(4)
    for (i in 0 until count) {
        val seedX = (i * 173.3f) % viewWidth
        val speedY = when (weather) {
            WeatherType.NEON_RAIN, WeatherType.ACID_DRIZZLE -> 460f
            WeatherType.SNOW_STORM, WeatherType.SPORE_DRIFT -> 95f
            WeatherType.EMBER_ASH, WeatherType.LAVA_CINDERS -> -75f
            else -> 55f
        }
        val rawY = ((i * 89.7f + elapsed * speedY) % LevelGenerator.VIRTUAL_HEIGHT + LevelGenerator.VIRTUAL_HEIGHT) % LevelGenerator.VIRTUAL_HEIGHT
        val x = (seedX + sin(elapsed * 1.4f + i) * 24f + viewWidth) % viewWidth

        if (weather == WeatherType.NEON_RAIN || weather == WeatherType.ACID_DRIZZLE) {
            drawLine(
                color = neon1.copy(alpha = 0.35f),
                start = Offset(x, rawY),
                end = Offset(x - 6f, rawY + 18f),
                strokeWidth = 2f,
            )
        } else {
            drawCircle(
                color = accent.copy(alpha = 0.42f),
                radius = if (weather == WeatherType.ZERO_G_ORBS) 4.5f else 2.6f,
                center = Offset(x, rawY),
            )
        }
    }
}

private fun DrawScope.drawPlatform(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    isNeonRail: Boolean,
    stoneCol: Color,
    groundCol: Color,
    neon1: Color,
    neon2: Color,
    neonGlow: Boolean,
) {
    if (isNeonRail) {
        // Elevated glowing neon rail bridge
        drawRoundRect(
            color = stoneCol,
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = CornerRadius(6f, 6f),
        )
        if (neonGlow) {
            drawRect(
                color = neon2.copy(alpha = 0.25f),
                topLeft = Offset(x - 4f, y - 4f),
                size = Size(w + 8f, 10f),
            )
        }
        // Alternating cyan & magenta neon strip like the attached image!
        val mid = w * 0.5f
        drawRect(neon1, topLeft = Offset(x, y), size = Size(mid, 5f))
        drawRect(neon2, topLeft = Offset(x + mid, y), size = Size(mid, 5f))
    } else {
        // Ancient mossy stone bridge floor
        drawRect(color = stoneCol, topLeft = Offset(x, y), size = Size(w, h))
        drawRect(color = groundCol, topLeft = Offset(x, y), size = Size(w, 16f))
        // Glowing edge trim
        if (neonGlow) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(neon1, neon2, neon1)),
                topLeft = Offset(x, y + 12f),
                size = Size(w, 5f),
            )
        } else {
            drawRect(neon1, topLeft = Offset(x, y + 12f), size = Size(w, 4f))
        }
        // Stone block seams
        var bx = x + 64f
        while (bx < x + w - 20f) {
            drawLine(
                color = Color.Black.copy(alpha = 0.28f),
                start = Offset(bx, y + 20f),
                end = Offset(bx, y + h),
                strokeWidth = 2.5f,
            )
            bx += 86f
        }
    }
}

private fun DrawScope.drawGoldenRing(
    x: Float,
    y: Float,
    phase: Float,
    isDouble: Boolean,
    neonGlow: Boolean,
) {
    val spinWidth = (abs(cos(phase)) * 11f + 3.5f)
    val ringColor = if (isDouble) Color(0xFFFFEA00) else Color(0xFFFFD54F)
    if (neonGlow) {
        drawCircle(
            color = ringColor.copy(alpha = 0.22f),
            radius = 20f,
            center = Offset(x, y),
        )
    }
    drawOval(
        color = ringColor,
        topLeft = Offset(x - spinWidth, y - 14f),
        size = Size(spinWidth * 2f, 28f),
        style = Stroke(width = 4.2f),
    )
    drawOval(
        color = Color.White.copy(alpha = 0.75f),
        topLeft = Offset(x - spinWidth * 0.6f, y - 9f),
        size = Size(spinWidth * 1.2f, 18f),
        style = Stroke(width = 1.4f),
    )
}

private fun DrawScope.drawSupplyPod(
    x: Float,
    y: Float,
    bobPhase: Float,
    color: Color,
    neonGlow: Boolean,
) {
    val cy = y + sin(bobPhase) * 6f
    if (neonGlow) {
        drawCircle(color.copy(alpha = 0.26f), 28f, Offset(x, cy))
    }
    drawRoundRect(
        color = Color(0xFF101C30),
        topLeft = Offset(x - 16f, cy - 16f),
        size = Size(32f, 32f),
        cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(x - 16f, cy - 16f),
        size = Size(32f, 32f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 3f),
    )
    drawCircle(color, 7f, Offset(x, cy))
}

private fun DrawScope.drawExitPortal(x: Float, y: Float, elapsed: Float, neon1: Color, neon2: Color) {
    val pulse = 1f + sin(elapsed * 5f) * 0.08f
    drawOval(
        color = neon2.copy(alpha = 0.28f),
        topLeft = Offset(x - 38f * pulse, y - 64f * pulse),
        size = Size(76f * pulse, 128f * pulse),
    )
    drawOval(
        color = neon1,
        topLeft = Offset(x - 28f, y - 52f),
        size = Size(56f, 104f),
        style = Stroke(width = 5f),
    )
    drawOval(
        color = Color.White.copy(alpha = 0.8f),
        topLeft = Offset(x - 16f, y - 34f),
        size = Size(32f, 68f),
    )
}

private fun DrawScope.drawHero(
    x: Float,
    y: Float,
    facingRight: Boolean,
    hero: HeroDefinition,
    runPhase: Float,
    alpha: Float,
    hasShield: Boolean,
    isGhost: Boolean,
) {
    val dir = if (facingRight) 1f else -1f
    val primary = Color(hero.armorPrimary).copy(alpha = alpha)
    val secondary = Color(hero.armorSecondary).copy(alpha = alpha)
    val visor = Color(hero.visorColor).copy(alpha = alpha)

    if (hasShield && !isGhost) {
        drawCircle(
            color = Color(0xFF00E5FF).copy(alpha = 0.20f),
            radius = 40f,
            center = Offset(x, y - 2f),
        )
        drawCircle(
            color = Color(0xFF00E5FF).copy(alpha = 0.75f),
            radius = 40f,
            center = Offset(x, y - 2f),
            style = Stroke(width = 2.8f),
        )
    }

    val legSwing = sin(runPhase) * 11f
    // Back & Front Legs
    drawLine(
        color = primary,
        start = Offset(x - dir * 3f, y + 6f),
        end = Offset(x - dir * 6f - legSwing, y + 27f),
        strokeWidth = 7f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = secondary,
        start = Offset(x + dir * 3f, y + 6f),
        end = Offset(x + dir * 6f + legSwing, y + 27f),
        strokeWidth = 7f,
        cap = StrokeCap.Round,
    )

    // Armored Torso
    drawRoundRect(
        color = primary,
        topLeft = Offset(x - 12f, y - 14f),
        size = Size(24f, 24f),
        cornerRadius = CornerRadius(6f, 6f),
    )
    // Chest core glow
    drawCircle(visor, 4.5f, Offset(x + dir * 3f, y - 4f))

    // Helmet & Crest
    drawCircle(primary, 13f, Offset(x, y - 24f))
    // Helmet Fin/Crest
    drawLine(
        color = secondary,
        start = Offset(x - dir * 2f, y - 34f),
        end = Offset(x - dir * 14f, y - 41f + hero.crestStyle * 2f),
        strokeWidth = 5f,
        cap = StrokeCap.Round,
    )
    // Glowing Visor
    drawRoundRect(
        color = visor,
        topLeft = Offset(if (facingRight) x + 1f else x - 12f, y - 28f),
        size = Size(11f, 6.5f),
        cornerRadius = CornerRadius(3f, 3f),
    )
}

private fun DrawScope.drawEnemy(
    enemy: EnemyEntity,
    elapsed: Float,
    spiderLegPath: Path,
    neonGlow: Boolean,
) {
    val def = enemy.definition
    val bodyCol = if (enemy.hitFlashTimer > 0f) Color.White else Color(def.bodyColor)
    val accentCol = Color(def.accentColor)
    val eyeCol = Color(def.eyeColor)
    val r = def.radius
    val dir = if (enemy.facingRight) 1f else -1f

    if (enemy.isElite) {
        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = 0.25f),
            radius = r * 1.35f,
            center = Offset(enemy.x, enemy.y),
        )
    }

    when (def.archetype) {
        EnemyArchetype.SPIDER_MECH, EnemyArchetype.BIOME_BOSS -> {
            // Articulated robotic spider legs inspired by the attached image!
            val legStride = sin(elapsed * 9f + enemy.id) * 8f
            for (side in listOf(-1f, 1f)) {
                for (legIdx in 0..1) {
                    val hipX = enemy.x + side * (r * 0.45f)
                    val hipY = enemy.y + 2f
                    val kneeX = enemy.x + side * (r * (0.95f + legIdx * 0.28f))
                    val kneeY = enemy.y - r * 0.45f + (if (legIdx == 0) legStride else -legStride) * 0.4f
                    val footX = enemy.x + side * (r * (1.15f + legIdx * 0.22f)) + (if (legIdx == 0) legStride else -legStride)
                    val footY = enemy.y + r
                    spiderLegPath.reset()
                    spiderLegPath.moveTo(hipX, hipY)
                    spiderLegPath.lineTo(kneeX, kneeY)
                    spiderLegPath.lineTo(footX, footY)
                    drawPath(spiderLegPath, color = accentCol, style = Stroke(width = if (def.isBoss) 7f else 4.2f, cap = StrokeCap.Round))
                    drawCircle(eyeCol, if (def.isBoss) 4.5f else 2.5f, Offset(kneeX, kneeY))
                }
            }
            // Armored Chassis
            drawOval(
                color = bodyCol,
                topLeft = Offset(enemy.x - r * 0.85f, enemy.y - r * 0.72f),
                size = Size(r * 1.7f, r * 1.25f),
            )
            drawOval(
                color = accentCol,
                topLeft = Offset(enemy.x - r * 0.85f, enemy.y - r * 0.72f),
                size = Size(r * 1.7f, r * 1.25f),
                style = Stroke(width = 3f),
            )
            // Glowing Sensor Eyes
            val eyeX = enemy.x + dir * (r * 0.35f)
            if (neonGlow) drawCircle(eyeCol.copy(alpha = 0.35f), r * 0.32f, Offset(eyeX, enemy.y - 2f))
            drawCircle(eyeCol, r * 0.16f, Offset(eyeX, enemy.y - 4f))
            drawCircle(eyeCol, r * 0.10f, Offset(eyeX - dir * 10f, enemy.y + 6f))
        }

        EnemyArchetype.HOVER_DRONE, EnemyArchetype.PLASMA_EYE -> {
            drawCircle(bodyCol, r, Offset(enemy.x, enemy.y))
            drawCircle(accentCol, r, Offset(enemy.x, enemy.y), style = Stroke(width = 3.5f))
            drawCircle(eyeCol, r * 0.38f, Offset(enemy.x + dir * 4f, enemy.y))
            // Hover thruster glow
            drawLine(accentCol, Offset(enemy.x - 10f, enemy.y + r), Offset(enemy.x + 10f, enemy.y + r), strokeWidth = 4f)
        }

        EnemyArchetype.SHIELD_TROOPER -> {
            drawRoundRect(bodyCol, Offset(enemy.x - r * 0.65f, enemy.y - r), Size(r * 1.3f, r * 2f), CornerRadius(6f, 6f))
            drawCircle(eyeCol, 5f, Offset(enemy.x + dir * 6f, enemy.y - r * 0.45f))
            // Front Energy Shield
            val shieldX = enemy.x + dir * (r * 0.85f)
            drawLine(accentCol, Offset(shieldX, enemy.y - r), Offset(shieldX, enemy.y + r), strokeWidth = 6f, cap = StrokeCap.Round)
        }

        else -> {
            drawRoundRect(bodyCol, Offset(enemy.x - r * 0.8f, enemy.y - r * 0.85f), Size(r * 1.6f, r * 1.7f), CornerRadius(8f, 8f))
            drawRoundRect(accentCol, Offset(enemy.x - r * 0.8f, enemy.y - r * 0.85f), Size(r * 1.6f, r * 1.7f), CornerRadius(8f, 8f), style = Stroke(width = 2.8f))
            drawCircle(eyeCol, r * 0.22f, Offset(enemy.x + dir * (r * 0.28f), enemy.y - r * 0.2f))
        }
    }

    // Mini HP bar above damaged regular enemies
    if (!def.isBoss && enemy.hp < enemy.maxHp) {
        val barW = r * 1.8f
        val ratio = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)
        drawRect(Color(0xAA000000), Offset(enemy.x - barW * 0.5f, enemy.y - r - 12f), Size(barW, 5f))
        drawRect(Color(0xFFFF3D5A), Offset(enemy.x - barW * 0.5f, enemy.y - r - 12f), Size(barW * ratio, 5f))
    }
}

private fun DrawScope.drawSlashArc(
    x: Float,
    y: Float,
    facingRight: Boolean,
    reach: Float,
    color: Color,
    progress: Float,
    isHeavy: Boolean,
    path: Path,
) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val dir = if (facingRight) 1f else -1f
    val r = reach * (0.78f + progress * 0.30f)

    path.reset()
    path.moveTo(x + dir * 10f, y - r * 0.72f)
    path.quadraticTo(
        x + dir * (r * 1.22f),
        y - 4f,
        x + dir * 16f,
        y + r * 0.72f,
    )
    path.quadraticTo(
        x + dir * (r * 0.78f),
        y - 2f,
        x + dir * 10f,
        y - r * 0.72f,
    )
    path.close()

    drawPath(path, color = color.copy(alpha = alpha * 0.85f))
    drawPath(
        path,
        color = Color.White.copy(alpha = alpha * 0.92f),
        style = Stroke(width = if (isHeavy) 5f else 3f),
    )
}
