package com.example.game.engine

import com.example.game.model.ContentCatalog
import com.example.game.model.HeroDefinition
import com.example.game.model.PowerUpType
import com.example.game.model.StageMutator
import com.example.game.model.WeaponDefinition
import kotlin.math.sin
import kotlin.random.Random

object LevelGenerator {

    const val VIRTUAL_HEIGHT = 600f
    const val GROUND_Y = 470f

    fun generate(
        stageNumber: Int,
        hero: HeroDefinition,
        weapon: WeaponDefinition,
        heroLevel: Int,
        weaponLevel: Int,
        mutator: StageMutator,
        isRandomRun: Boolean,
        seed: Int = stageNumber * 7919,
    ): LevelData {
        val stage = ContentCatalog.getStage(stageNumber)
        val biome = ContentCatalog.getBiome(stage.biomeId)
        val rng = Random(seed)

        val platforms = ArrayList<PlatformEntity>(48)
        val rings = ArrayList<RingEntity>(stage.ringCount + 24)
        val supplyPods = ArrayList<SupplyPodEntity>(8)
        val enemies = ArrayList<EnemyEntity>(stage.enemyCount + 4)

        // Base bridge segments with occasional tactical cyber gaps (never unfair!)
        var cursorX = 0f
        while (cursorX < stage.worldLength + 400f) {
            val segWidth = if (cursorX == 0f || cursorX > stage.worldLength - 850f) {
                900f
            } else {
                rng.nextInt(440, 780).toFloat()
            }
            platforms.add(PlatformEntity(x = cursorX, y = GROUND_Y, width = segWidth, height = 130f, isNeonRail = false))
            cursorX += segWidth
            if (cursorX < stage.worldLength - 950f && rng.nextFloat() < 0.48f) {
                val gap = rng.nextInt(85, 130).toFloat()
                // Elevated neon rail bridging the gap just like the reference image!
                platforms.add(
                    PlatformEntity(
                        x = cursorX - 40f,
                        y = GROUND_Y - 125f,
                        width = gap + 160f,
                        height = 20f,
                        isNeonRail = true,
                    ),
                )
                cursorX += gap
            }
        }

        // Multi-tier glowing neon rails & ruin ledges throughout the stage
        var railX = 280f
        while (railX < stage.worldLength - 550f) {
            val tier = if (rng.nextFloat() < 0.65f) 1 else 2
            val railY = if (tier == 1) GROUND_Y - 135f else GROUND_Y - 245f
            val railW = rng.nextInt(220, 380).toFloat()
            platforms.add(
                PlatformEntity(
                    x = railX,
                    y = railY,
                    width = railW,
                    height = 20f,
                    isNeonRail = true,
                ),
            )
            // Arc of golden rings along the neon rail
            val ringSteps = (railW / 58f).toInt().coerceIn(3, 7)
            for (i in 0 until ringSteps) {
                val rx = railX + 34f + i * 52f
                val arcOffset = sin((i.toFloat() / ringSteps) * Math.PI).toFloat() * 34f
                rings.add(
                    RingEntity(
                        x = rx,
                        y = railY - 42f - arcOffset,
                        phase = i * 0.55f,
                        value = if (mutator == StageMutator.DOUBLE_RINGS) 2 else 1,
                    ),
                )
            }
            railX += railW + rng.nextInt(150, 290).toFloat()
        }

        // Ground rings
        var groundRingX = 220f
        while (groundRingX < stage.worldLength - 400f && rings.size < stage.ringCount + 20) {
            for (k in 0 until 3) {
                rings.add(
                    RingEntity(
                        x = groundRingX + k * 46f,
                        y = GROUND_Y - 36f,
                        phase = k * 0.6f,
                        value = if (mutator == StageMutator.DOUBLE_RINGS) 2 else 1,
                    ),
                )
            }
            groundRingX += rng.nextInt(320, 540).toFloat()
        }

        // Random Supply Pods (Power-ups)
        val podCount = if (stage.isBossStage) 3 else 4
        val podTypes = PowerUpType.entries
        for (p in 0 until podCount) {
            val px = 550f + p * ((stage.worldLength - 900f) / podCount) + rng.nextInt(-80, 80)
            val py = if (p % 2 == 0) GROUND_Y - 48f else GROUND_Y - 185f
            supplyPods.add(
                SupplyPodEntity(
                    x = px,
                    y = py,
                    type = podTypes[rng.nextInt(podTypes.size)],
                    bobPhase = p * 1.1f,
                ),
            )
        }

        // Enemies from biome pool
        val biomePool = ContentCatalog.enemiesForBiome(stage.biomeId)
        val enemySpacing = (stage.worldLength - 950f) / stage.enemyCount.coerceAtLeast(1)
        for (i in 0 until stage.enemyCount) {
            val def = biomePool[rng.nextInt(biomePool.size)]
            val ex = 520f + i * enemySpacing + rng.nextInt(-45, 45)
            val isFlying = def.maxHp > 0f && (def.archetype.name.contains("DRONE") || def.archetype.name.contains("EYE"))
            val ey = if (isFlying) GROUND_Y - rng.nextInt(135, 220).toFloat() else GROUND_Y - def.radius
            val isElite = (i > 1 && rng.nextFloat() < (if (isRandomRun) 0.25f else 0.14f))
            val hpScale = stage.difficultyMultiplier * (if (isElite) 1.55f else 1f)
            val scaledHp = def.maxHp * hpScale
            enemies.add(
                EnemyEntity(
                    id = i + 1,
                    definition = def,
                    x = ex,
                    y = ey,
                    hp = scaledHp,
                    maxHp = scaledHp,
                    isElite = isElite,
                    patrolMinX = (ex - 200f).coerceAtLeast(180f),
                    patrolMaxX = (ex + 200f).coerceAtMost(stage.worldLength - 120f),
                    anchorY = ey,
                    attackCooldown = rng.nextFloat() * 1.2f + 0.5f,
                ),
            )
        }

        // Boss spawn at the Boss Arena near stage end
        if (stage.isBossStage && stage.bossEnemyId != null) {
            val bossDef = ContentCatalog.getEnemy(stage.bossEnemyId)
            val bossHp = bossDef.maxHp * (1f + (stageNumber / 5 - 1) * 0.12f)
            val bossX = stage.worldLength - 260f
            enemies.add(
                EnemyEntity(
                    id = 999,
                    definition = bossDef,
                    x = bossX,
                    y = GROUND_Y - bossDef.radius,
                    hp = bossHp,
                    maxHp = bossHp,
                    facingRight = false,
                    isElite = false,
                    patrolMinX = stage.worldLength - 760f,
                    patrolMaxX = stage.worldLength - 80f,
                    anchorY = GROUND_Y - bossDef.radius,
                    attackCooldown = 1.1f,
                ),
            )
        }

        return LevelData(
            stage = stage,
            biome = biome,
            mutator = mutator,
            hero = hero,
            weapon = weapon,
            heroLevel = heroLevel,
            weaponLevel = weaponLevel,
            isRandomRun = isRandomRun,
            platforms = platforms,
            rings = rings,
            supplyPods = supplyPods,
            enemies = enemies,
            portalX = stage.worldLength - 90f,
            portalY = GROUND_Y - 72f,
            groundY = GROUND_Y,
        )
    }
}
