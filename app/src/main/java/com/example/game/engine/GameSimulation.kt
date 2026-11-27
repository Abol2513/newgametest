package com.example.game.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import com.example.game.audio.SoundEffect
import com.example.game.audio.SynthAudioEngine
import com.example.game.model.EnemyArchetype
import com.example.game.model.GraphicsSettings
import com.example.game.model.HeroTrait
import com.example.game.model.PowerUpType
import com.example.game.model.StageMutator
import com.example.game.model.WeaponDefinition
import com.example.game.model.WeaponKind
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class GameSimulation(
    val level: LevelData,
    private val audioEngine: SynthAudioEngine? = null,
) {
    val player = PlayerRuntimeState(
        x = 140f,
        y = level.groundY - 36f,
        hp = (level.hero.maxHp + (level.heroLevel - 1) * 12 + if (level.hero.trait == HeroTrait.IRON_CORE) 35 else 0).toFloat(),
        maxHp = (level.hero.maxHp + (level.heroLevel - 1) * 12 + if (level.hero.trait == HeroTrait.IRON_CORE) 35 else 0).toFloat(),
        jumpsRemaining = level.hero.maxJumps,
    )

    var activeWeapon: WeaponDefinition = level.weapon
        private set
    var activeWeaponLevel: Int = level.weaponLevel
        private set

    var cameraX: Float = 0f
    var shakeTimer: Float = 0f
    var shakeMagnitude: Float = 0f
    var elapsedTime: Float = 0f
    var score: Long = 0L
    var ringsCollected: Int = 0
    var kills: Int = 0
    var outcome: MatchOutcome = MatchOutcome.PLAYING
    var bossAlertTriggered: Boolean = false
    var starsEarned: Int = 0
    var bonusRingsEarned: Int = 0
    val discoveredEnemyIds = mutableSetOf<Int>()

    // Pre-allocated pools to prevent GC lag during gameplay
    val projectiles = Array(80) { ProjectileEntity() }
    val particles = Array(280) { ParticleEntity() }
    val floatingTexts = Array(40) { FloatingTextEntity() }
    val meteors = Array(18) { MeteorEntity() }
    val slashArcs = Array(6) { SlashArcVisual() }
    val dashGhosts = Array(12) { DashGhostVisual() }

    // Observable solely by the Canvas draw pass for ultra-fast redraws
    var frameTick by mutableLongStateOf(0L)

    private var meteorSpawnTimer = 2.5f
    private var ghostSpawnTimer = 0f
    private var hudFpsEstimate = 60
    private var fpsAccumTime = 0f
    private var fpsFrameCounter = 0
    private val rng = Random(level.stage.stageNumber * 31 + 17)

    fun switchWeapon(weapon: WeaponDefinition, weaponLevel: Int) {
        activeWeapon = weapon
        activeWeaponLevel = weaponLevel
        spawnFloatingText(player.x, player.y - 54f, weapon.nameFa, weapon.slashColor)
        audioEngine?.playSfx(SoundEffect.POWER_UP)
    }

    fun step(dtRaw: Float, input: InputState, graphics: GraphicsSettings, viewportWidth: Float = 1066f) {
        if (outcome != MatchOutcome.PLAYING) return

        // Clamp delta time to avoid physics tunneling on lag spikes
        val dt = dtRaw.coerceIn(0.001f, 0.033f)
        elapsedTime += dt

        fpsAccumTime += dtRaw
        fpsFrameCounter++
        if (fpsAccumTime >= 0.4f) {
            hudFpsEstimate = (fpsFrameCounter / fpsAccumTime).toInt().coerceIn(15, 144)
            fpsAccumTime = 0f
            fpsFrameCounter = 0
        }

        if (shakeTimer > 0f) {
            shakeTimer = max(0f, shakeTimer - dt)
        }

        val enemyTimeScale = if (player.activePowerUp == PowerUpType.TIME_MATRIX) 0.42f else 1f
        val turboMult = if (level.mutator == StageMutator.TURBO_SPEED) 1.35f else 1f

        updatePlayer(dt, input, turboMult, graphics)
        updatePowerUpTimer(dt)
        updateRings(dt)
        updateSupplyPods(dt)
        updateEnemies(dt * enemyTimeScale, turboMult, graphics)
        updateProjectiles(dt, enemyTimeScale, graphics)
        updateMeteors(dt, graphics)
        updateVisualPools(dt)
        checkBossTriggerAndVictory()

        // Smooth camera tracking with look-ahead
        val lookAhead = if (player.facingRight) viewportWidth * 0.30f else viewportWidth * 0.22f
        val targetCamX = (player.x - lookAhead).coerceIn(0f, max(0f, level.stage.worldLength - viewportWidth + 120f))
        cameraX += (targetCamX - cameraX) * min(1f, dt * 8.5f)

        frameTick++
    }

    private fun updatePlayer(dt: Float, input: InputState, turboMult: Float, graphics: GraphicsSettings) {
        if (player.invulnTimer > 0f) player.invulnTimer = max(0f, player.invulnTimer - dt)
        if (player.dashCooldown > 0f) player.dashCooldown = max(0f, player.dashCooldown - dt)
        if (player.attackCooldown > 0f) player.attackCooldown = max(0f, player.attackCooldown - dt)

        // Overdrive passive charge
        val chargeMult = if (level.hero.trait == HeroTrait.OVERDRIVE_GEN) 1.35f else 1f
        player.overdriveCharge = min(100f, player.overdriveCharge + dt * 2.2f * chargeMult)

        // Jump buffer & coyote time
        if (input.jumpJustPressed) {
            player.jumpBufferTimer = 0.12f
            input.jumpJustPressed = false
        } else if (player.jumpBufferTimer > 0f) {
            player.jumpBufferTimer = max(0f, player.jumpBufferTimer - dt)
        }

        if (player.onGround) {
            player.coyoteTimer = 0.10f
            player.jumpsRemaining = level.hero.maxJumps
        } else if (player.coyoteTimer > 0f) {
            player.coyoteTimer = max(0f, player.coyoteTimer - dt)
        }

        // Dash trigger
        if (input.dashJustPressed) {
            input.dashJustPressed = false
            if (player.dashCooldown <= 0f) {
                player.dashTimer = 0.20f
                player.dashCooldown = if (level.hero.trait == HeroTrait.PLASMA_SURGE) 0.55f else 0.72f
                player.invulnTimer = max(player.invulnTimer, 0.24f)
                val dir = if (input.moveLeft && !input.moveRight) -1f else if (input.moveRight && !input.moveLeft) 1f else if (player.facingRight) 1f else -1f
                player.facingRight = dir > 0f
                player.vx = dir * 920f * turboMult
                player.vy = 0f
                audioEngine?.playSfx(SoundEffect.DASH)
                spawnParticleBurst(player.x, player.y, level.hero.trailColor, 10, graphics)
            }
        }

        // Special Overdrive trigger
        if (input.specialJustPressed) {
            input.specialJustPressed = false
            if (player.overdriveCharge >= 100f) {
                triggerOverdrive(graphics)
            }
        }

        // Attack trigger
        if (input.attackJustPressed || input.attackHeld) {
            input.attackJustPressed = false
            if (player.attackCooldown <= 0f) {
                performAttack(graphics)
            }
        }

        val speedBonus = if (level.hero.trait == HeroTrait.PLASMA_SURGE) 1.15f else 1f
        val maxSpeed = level.hero.moveSpeed * speedBonus * turboMult

        if (player.dashTimer > 0f) {
            player.dashTimer = max(0f, player.dashTimer - dt)
            ghostSpawnTimer -= dt
            if (ghostSpawnTimer <= 0f) {
                ghostSpawnTimer = 0.035f
                spawnDashGhost(player.x, player.y, player.facingRight, level.hero.trailColor)
            }
        } else {
            val moveDir = when {
                input.moveRight && !input.moveLeft -> 1f
                input.moveLeft && !input.moveRight -> -1f
                else -> 0f
            }
            if (moveDir != 0f) {
                player.facingRight = moveDir > 0f
                val accel = if (player.onGround) 2900f else 2100f
                player.vx += moveDir * accel * dt
                player.vx = player.vx.coerceIn(-maxSpeed, maxSpeed)
                player.runAnimPhase += dt * (abs(player.vx) / 38f)
            } else {
                val decel = if (player.onGround) 3200f else 1200f
                if (abs(player.vx) <= decel * dt) {
                    player.vx = 0f
                } else {
                    player.vx -= kotlin.math.sign(player.vx) * decel * dt
                }
            }

            // Gravity (affected by Low Gravity mutator)
            val gravity = if (level.mutator == StageMutator.LOW_GRAVITY) 1050f else 1680f
            player.vy = min(980f, player.vy + gravity * dt)
        }

        // Execute buffered jump
        if (player.jumpBufferTimer > 0f && (player.coyoteTimer > 0f || player.jumpsRemaining > 0)) {
            val jumpPower = if (level.mutator == StageMutator.LOW_GRAVITY) -590f else -670f
            player.vy = jumpPower
            player.onGround = false
            if (player.coyoteTimer <= 0f) {
                player.jumpsRemaining = max(0, player.jumpsRemaining - 1)
            } else {
                player.jumpsRemaining = max(0, level.hero.maxJumps - 1)
                player.coyoteTimer = 0f
            }
            player.jumpBufferTimer = 0f
            audioEngine?.playSfx(SoundEffect.JUMP)
            spawnParticleBurst(player.x, player.y + 26f, level.biome.neonPrimaryColor, 6, graphics)
        }

        // Horizontal integration
        player.x = (player.x + player.vx * dt).coerceIn(28f, level.stage.worldLength - 28f)

        // Vertical integration & one-way / ground platform collision
        val prevBottom = player.y + 28f
        player.y += player.vy * dt
        player.onGround = false

        if (player.vy >= 0f) {
            val newBottom = player.y + 28f
            for (plat in level.platforms) {
                if (player.x + 16f >= plat.x && player.x - 16f <= plat.x + plat.width) {
                    if (prevBottom <= plat.y + 14f && newBottom >= plat.y) {
                        player.y = plat.y - 28f
                        player.vy = 0f
                        player.onGround = true
                        break
                    }
                }
            }
        }

        // Safety fall recovery (if player drops into a cyber chasm)
        if (player.y > LevelGenerator.VIRTUAL_HEIGHT + 90f) {
            damagePlayer(22, graphics)
            if (outcome == MatchOutcome.PLAYING) {
                // Respawn on nearest safe platform behind or ahead
                val safePlat = level.platforms.minByOrNull { abs((it.x + it.width * 0.5f) - player.x) }
                player.x = safePlat?.let { it.x + it.width * 0.35f } ?: 140f
                player.y = (safePlat?.y ?: level.groundY) - 60f
                player.vx = 0f
                player.vy = 0f
            }
        }
    }

    private fun performAttack(graphics: GraphicsSettings) {
        val hyperMult = if (player.activePowerUp == PowerUpType.HYPER_PLASMA) 1.75f else 1f
        val furyMult = if (level.mutator == StageMutator.OVERDRIVE_FURY) 2.0f else 1f
        val heroLevelBonus = 1f + (level.heroLevel - 1) * 0.08f
        val weaponLevelBonus = 1f + (activeWeaponLevel - 1) * 0.12f

        val isCrit = rng.nextFloat() < (level.hero.critChance + if (level.hero.trait == HeroTrait.CRIT_EDGE) 0.18f else 0f)
        val critMult = if (isCrit) 1.9f else 1.0f

        val finalDamage = activeWeapon.baseDamage *
            level.hero.attackPower *
            heroLevelBonus *
            weaponLevelBonus *
            hyperMult *
            furyMult *
            critMult

        val cooldownScale = if (player.activePowerUp == PowerUpType.HYPER_PLASMA) 0.72f else 1f
        player.attackCooldown = activeWeapon.cooldownSec * cooldownScale

        val dir = if (player.facingRight) 1f else -1f
        audioEngine?.playSfx(SoundEffect.SLASH)

        // Ranged projectiles for Photon Cannon & Nova Chakram
        if (activeWeapon.kind == WeaponKind.PHOTON_CANNON || activeWeapon.kind == WeaponKind.NOVA_CHAKRAM) {
            spawnProjectile(
                fromPlayer = true,
                x = player.x + dir * 28f,
                y = player.y - 4f,
                vx = dir * activeWeapon.projectileSpeed,
                vy = 0f,
                radius = if (activeWeapon.kind == WeaponKind.NOVA_CHAKRAM) 16f else 10f,
                damage = finalDamage,
                color = activeWeapon.slashColor,
                lifeSec = if (activeWeapon.kind == WeaponKind.NOVA_CHAKRAM) 1.1f else 0.9f,
                isBoomerang = activeWeapon.kind == WeaponKind.NOVA_CHAKRAM,
                pierce = if (activeWeapon.kind == WeaponKind.NOVA_CHAKRAM) 5 else 1,
            )
            spawnSlashArc(player.x, player.y, player.facingRight, 58f, activeWeapon.slashColor, false)
            return
        }

        // Melee / Whip / Hammer / Scythe sweeping crescent arc
        val reach = activeWeapon.reach * (if (player.activePowerUp == PowerUpType.HYPER_PLASMA) 1.25f else 1f)
        val isHeavy = activeWeapon.kind == WeaponKind.RAIL_HAMMER || activeWeapon.kind == WeaponKind.VOID_SCYTHE
        spawnSlashArc(player.x, player.y, player.facingRight, reach, activeWeapon.slashColor, isHeavy)

        var hitAny = false
        for (enemy in level.enemies) {
            if (!enemy.alive) continue
            val dx = enemy.x - player.x
            val dy = abs(enemy.y - player.y)
            val inFront = if (player.facingRight) dx >= -22f && dx <= reach + enemy.definition.radius
            else dx <= 22f && dx >= -(reach + enemy.definition.radius)
            if (inFront && dy <= 76f + enemy.definition.radius) {
                val ignoreShield = activeWeapon.kind == WeaponKind.RAIL_HAMMER || activeWeapon.kind == WeaponKind.VOLT_SPEAR
                applyDamageToEnemy(enemy, finalDamage, isCrit, ignoreShield, graphics)
                hitAny = true
            }
        }

        // Melee can also deflect enemy projectiles!
        for (proj in projectiles) {
            if (!proj.active || proj.fromPlayer) continue
            val dx = proj.x - player.x
            val dy = abs(proj.y - player.y)
            val inFront = if (player.facingRight) dx >= -16f && dx <= reach else dx <= 16f && dx >= -reach
            if (inFront && dy <= 66f) {
                proj.fromPlayer = true
                proj.vx = -proj.vx * 1.35f
                proj.damage = finalDamage * 0.7f
                proj.color = activeWeapon.slashColor
                spawnParticleBurst(proj.x, proj.y, activeWeapon.slashColor, 6, graphics)
            }
        }

        if (hitAny && isHeavy && graphics.screenShakeEnabled) {
            triggerShake(0.14f, 7f)
        }
    }

    private fun triggerOverdrive(graphics: GraphicsSettings) {
        player.overdriveCharge = 0f
        player.invulnTimer = max(player.invulnTimer, 0.8f)
        audioEngine?.playSfx(SoundEffect.POWER_UP)
        triggerShake(0.28f, 12f)
        spawnParticleBurst(player.x, player.y, 0xFF00E5FF, 32, graphics)
        spawnParticleBurst(player.x, player.y, 0xFFFF2E93, 24, graphics)
        spawnFloatingText(player.x, player.y - 60f, "انفجار نُوا!", 0xFF00E5FF)

        val novaDamage = 135f * level.hero.attackPower * (1f + (activeWeaponLevel - 1) * 0.14f)
        for (enemy in level.enemies) {
            if (!enemy.alive) continue
            val dist = hypot(enemy.x - player.x, enemy.y - player.y)
            if (dist <= 320f + enemy.definition.radius) {
                applyDamageToEnemy(enemy, novaDamage, isCrit = true, ignoreShield = true, graphics = graphics)
            }
        }
        // Vaporize nearby enemy projectiles
        for (proj in projectiles) {
            if (proj.active && !proj.fromPlayer && hypot(proj.x - player.x, proj.y - player.y) <= 340f) {
                proj.active = false
            }
        }
    }

    private fun applyDamageToEnemy(
        enemy: EnemyEntity,
        rawDamage: Float,
        isCrit: Boolean,
        ignoreShield: Boolean,
        graphics: GraphicsSettings,
    ) {
        var damage = rawDamage
        // Shield Trooper blocks 65% frontal hits
        if (!ignoreShield && enemy.definition.archetype == EnemyArchetype.SHIELD_TROOPER) {
            val playerInFrontOfEnemy = (enemy.facingRight && player.x > enemy.x) || (!enemy.facingRight && player.x < enemy.x)
            if (playerInFrontOfEnemy) {
                damage *= 0.35f
            }
        }

        enemy.hp -= damage
        enemy.hitFlashTimer = 0.12f
        discoveredEnemyIds.add(enemy.definition.id)
        player.overdriveCharge = min(100f, player.overdriveCharge + 6f)

        // Vampiric heal from weapon or mutator
        val vampRatio = activeWeapon.vampiricRatio + if (level.mutator == StageMutator.VAMPIRIC_BLADE) 0.05f else 0f
        if (vampRatio > 0f) {
            player.hp = min(player.maxHp, player.hp + damage * vampRatio)
        }

        val dmgInt = damage.toInt().coerceAtLeast(1)
        val txtColor = if (isCrit) 0xFFFFD54F else 0xFFFFFFFF
        spawnFloatingText(enemy.x, enemy.y - enemy.definition.radius - 12f, if (isCrit) "$dmgInt!" else "$dmgInt", txtColor)
        spawnParticleBurst(enemy.x, enemy.y, 0xFFFFAB40, 8, graphics)

        if (enemy.hp <= 0f) {
            enemy.alive = false
            kills++
            val ringMult = (if (level.mutator == StageMutator.DOUBLE_RINGS) 2 else 1) *
                (if (enemy.isElite) 3 else 1) *
                (if (level.hero.trait == HeroTrait.BOUNTY_HUNTER) 1.25f else 1f)
            val gainedRings = (enemy.definition.rewardRings * ringMult).toInt().coerceAtLeast(5)
            ringsCollected += gainedRings
            score += gainedRings * 25L + if (enemy.definition.isBoss) 5000L else 250L

            if (level.hero.trait == HeroTrait.ENERGY_VAMP) {
                player.killCounterForVamp++
                if (player.killCounterForVamp >= 3) {
                    player.killCounterForVamp = 0
                    player.hp = min(player.maxHp, player.hp + 8f)
                }
            }

            audioEngine?.playSfx(SoundEffect.ENEMY_EXPLODE)
            if (graphics.screenShakeEnabled) {
                triggerShake(if (enemy.definition.isBoss) 0.4f else 0.12f, if (enemy.definition.isBoss) 14f else 5f)
            }
            spawnParticleBurst(enemy.x, enemy.y, enemy.definition.accentColor, if (enemy.definition.isBoss) 45 else 18, graphics)
            spawnFloatingText(enemy.x, enemy.y - 36f, "+$gainedRings حلقه", 0xFFFFD54F)
        } else {
            audioEngine?.playSfx(SoundEffect.ENEMY_HIT)
        }
    }

    private fun updateRings(dt: Float) {
        val hasMagnet = player.activePowerUp == PowerUpType.RING_MAGNET || level.hero.trait == HeroTrait.RING_MAGNET
        val magnetRadius = if (player.activePowerUp == PowerUpType.RING_MAGNET) 260f else 145f

        for (ring in level.rings) {
            if (ring.collected) continue
            ring.phase += dt * 4.5f
            val dx = player.x - ring.x
            val dy = player.y - ring.y
            val dist = sqrt(dx * dx + dy * dy)
            if (hasMagnet && dist < magnetRadius && dist > 1f) {
                val pullSpeed = 580f * dt
                ring.x += (dx / dist) * pullSpeed
                ring.y += (dy / dist) * pullSpeed
            }
            if (dist < 36f) {
                ring.collected = true
                val gain = ring.value
                ringsCollected += gain
                score += gain * 100L
                audioEngine?.playSfx(SoundEffect.RING)
            }
        }
    }

    private fun updateSupplyPods(dt: Float) {
        for (pod in level.supplyPods) {
            if (pod.collected) continue
            pod.bobPhase += dt * 3.2f
            if (hypot(player.x - pod.x, player.y - pod.y) < 44f) {
                pod.collected = true
                player.activePowerUp = pod.type
                player.powerUpTimer = pod.type.durationSec
                score += 450L
                audioEngine?.playSfx(SoundEffect.POWER_UP)
                spawnFloatingText(pod.x, pod.y - 34f, pod.type.titleFa, pod.type.color)
            }
        }
    }

    private fun updatePowerUpTimer(dt: Float) {
        if (player.activePowerUp != null) {
            player.powerUpTimer -= dt
            if (player.powerUpTimer <= 0f) {
                player.activePowerUp = null
                player.powerUpTimer = 0f
            }
        }
    }

    private fun updateEnemies(dt: Float, turboMult: Float, graphics: GraphicsSettings) {
        for (enemy in level.enemies) {
            if (!enemy.alive) continue
            if (enemy.hitFlashTimer > 0f) enemy.hitFlashTimer = max(0f, enemy.hitFlashTimer - dt)

            val dx = player.x - enemy.x
            val dy = player.y - enemy.y
            val dist = sqrt(dx * dx + dy * dy)
            if (dist > 1100f) continue // Spatial AI culling when far offscreen

            discoveredEnemyIds.add(enemy.definition.id)
            enemy.aiTimer += dt
            enemy.attackCooldown -= dt
            enemy.facingRight = dx >= 0f

            val speed = enemy.definition.speed * turboMult
            when (enemy.definition.archetype) {
                EnemyArchetype.SPIDER_MECH -> {
                    val dir = if (dx >= 0f) 1f else -1f
                    if (dist < 480f) {
                        enemy.vx = dir * speed
                        if (enemy.onGround && enemy.attackCooldown <= 0f && dist < 290f) {
                            enemy.vy = -440f
                            enemy.onGround = false
                            enemy.attackCooldown = 1.9f
                        }
                    } else {
                        patrolHorizontal(enemy, speed * 0.6f)
                    }
                    applyEnemyGravity(enemy, dt)
                }

                EnemyArchetype.HOVER_DRONE, EnemyArchetype.PLASMA_EYE -> {
                    val hoverY = enemy.anchorY + sin(enemy.aiTimer * 3f) * 24f
                    enemy.y += (hoverY - enemy.y) * min(1f, dt * 5f)
                    patrolHorizontal(enemy, speed * 0.75f)
                    if (dist < 520f && enemy.attackCooldown <= 0f) {
                        enemy.attackCooldown = if (enemy.definition.archetype == EnemyArchetype.PLASMA_EYE) 1.5f else 2.0f
                        fireEnemyProjectile(enemy, dx, dy, dist, 380f)
                    }
                }

                EnemyArchetype.LASER_TURRET -> {
                    if (dist < 560f && enemy.attackCooldown <= 0f) {
                        enemy.attackCooldown = 1.45f
                        fireEnemyProjectile(enemy, dx, dy, dist, 460f)
                    }
                }

                EnemyArchetype.NINJA_DROID, EnemyArchetype.BULL_CHARGER -> {
                    if (dist < 460f) {
                        val mult = if (enemy.definition.archetype == EnemyArchetype.BULL_CHARGER && dist < 260f) 1.55f else 1.0f
                        enemy.vx = (if (dx >= 0f) 1f else -1f) * speed * mult
                    } else {
                        patrolHorizontal(enemy, speed * 0.5f)
                    }
                    applyEnemyGravity(enemy, dt)
                }

                EnemyArchetype.SHIELD_TROOPER, EnemyArchetype.BOMB_CRAB, EnemyArchetype.HEAVY_WALKER -> {
                    if (dist < 440f) {
                        enemy.vx = (if (dx >= 0f) 1f else -1f) * speed
                    } else {
                        patrolHorizontal(enemy, speed * 0.6f)
                    }
                    applyEnemyGravity(enemy, dt)
                }

                EnemyArchetype.BIOME_BOSS -> {
                    updateBossAI(enemy, dt, dx, dy, dist, speed)
                }
            }

            enemy.x = (enemy.x + enemy.vx * dt).coerceIn(enemy.patrolMinX, enemy.patrolMaxX)

            // Contact damage check
            if (dist < enemy.definition.radius + 20f && player.invulnTimer <= 0f) {
                val furyDmg = if (level.mutator == StageMutator.OVERDRIVE_FURY) 2 else 1
                damagePlayer(enemy.definition.damage * furyDmg, graphics)
            }
        }
    }

    private fun updateBossAI(enemy: EnemyEntity, dt: Float, dx: Float, dy: Float, dist: Float, speed: Float) {
        if (!enemy.phase2Triggered && enemy.hp <= enemy.maxHp * 0.5f) {
            enemy.phase2Triggered = true
            spawnFloatingText(enemy.x, enemy.y - 78f, "فاز خشم باس!", 0xFFFF3D5A)
        }
        val rageMult = if (enemy.phase2Triggered) 1.38f else 1f
        val dir = if (dx >= 0f) 1f else -1f

        if (dist > 130f) {
            enemy.vx = dir * speed * rageMult
        } else {
            enemy.vx *= 0.8f
        }

        if (enemy.attackCooldown <= 0f && dist < 760f) {
            enemy.attackCooldown = if (enemy.phase2Triggered) 1.15f else 1.65f
            val roll = rng.nextInt(3)
            when (roll) {
                0 -> {
                    // Leap Slam (like the Spider Mech boss!)
                    if (enemy.onGround) {
                        enemy.vy = -520f
                        enemy.vx = dir * speed * 2.1f
                        enemy.onGround = false
                    }
                }
                1 -> {
                    // 3-Way Crimson Plasma Fan
                    val baseAngle = kotlin.math.atan2(dy.toDouble(), dx.toDouble())
                    for (offset in listOf(-0.24, 0.0, 0.24)) {
                        val a = baseAngle + offset
                        spawnProjectile(
                            fromPlayer = false,
                            x = enemy.x,
                            y = enemy.y - 10f,
                            vx = (cos(a) * 430.0).toFloat(),
                            vy = (sin(a) * 430.0).toFloat(),
                            radius = 11f,
                            damage = enemy.definition.damage.toFloat(),
                            color = enemy.definition.eyeColor,
                            lifeSec = 2.2f,
                        )
                    }
                }
                else -> {
                    fireEnemyProjectile(enemy, dx, dy, dist, 500f)
                }
            }
        }
        applyEnemyGravity(enemy, dt)
    }

    private fun patrolHorizontal(enemy: EnemyEntity, speed: Float) {
        if (enemy.vx == 0f) enemy.vx = -speed
        if (enemy.x <= enemy.patrolMinX + 4f) enemy.vx = speed
        if (enemy.x >= enemy.patrolMaxX - 4f) enemy.vx = -speed
        enemy.facingRight = enemy.vx > 0f
    }

    private fun applyEnemyGravity(enemy: EnemyEntity, dt: Float) {
        enemy.vy = min(900f, enemy.vy + 1550f * dt)
        enemy.y += enemy.vy * dt
        val floorY = level.groundY - enemy.definition.radius
        if (enemy.y >= floorY) {
            enemy.y = floorY
            enemy.vy = 0f
            enemy.onGround = true
        }
    }

    private fun fireEnemyProjectile(enemy: EnemyEntity, dx: Float, dy: Float, dist: Float, speed: Float) {
        val d = max(1f, dist)
        spawnProjectile(
            fromPlayer = false,
            x = enemy.x,
            y = enemy.y - 6f,
            vx = (dx / d) * speed,
            vy = (dy / d) * speed,
            radius = 8f,
            damage = enemy.definition.damage.toFloat(),
            color = enemy.definition.eyeColor,
            lifeSec = 2.0f,
        )
    }

    private fun updateProjectiles(dt: Float, enemyTimeScale: Float, graphics: GraphicsSettings) {
        for (p in projectiles) {
            if (!p.active) continue
            val scale = if (p.fromPlayer) 1f else enemyTimeScale
            p.lifeSec -= dt * scale
            if (p.lifeSec <= 0f) {
                p.active = false
                continue
            }

            if (p.isBoomerang && !p.returning && p.lifeSec < 0.62f) {
                p.returning = true
                p.vx = -p.vx
            }
            if (p.returning) {
                val dx = player.x - p.x
                val dy = player.y - p.y
                val dist = max(1f, sqrt(dx * dx + dy * dy))
                p.vx = (dx / dist) * 680f
                p.vy = (dy / dist) * 680f
                if (dist < 26f) {
                    p.active = false
                    continue
                }
            }

            p.x += p.vx * dt * scale
            p.y += p.vy * dt * scale

            if (p.fromPlayer) {
                for (enemy in level.enemies) {
                    if (!enemy.alive) continue
                    if (hypot(p.x - enemy.x, p.y - enemy.y) <= p.radius + enemy.definition.radius) {
                        applyDamageToEnemy(enemy, p.damage, isCrit = false, ignoreShield = false, graphics = graphics)
                        p.pierceCount--
                        if (p.pierceCount <= 0) {
                            p.active = false
                            break
                        }
                    }
                }
            } else {
                if (player.invulnTimer <= 0f && hypot(p.x - player.x, p.y - player.y) <= p.radius + 20f) {
                    p.active = false
                    damagePlayer(p.damage.toInt(), graphics)
                }
            }
        }
    }

    private fun updateMeteors(dt: Float, graphics: GraphicsSettings) {
        if (level.mutator != StageMutator.METEOR_SHOWER) return
        meteorSpawnTimer -= dt
        if (meteorSpawnTimer <= 0f) {
            meteorSpawnTimer = rng.nextFloat() * 1.4f + 1.1f
            val slot = meteors.firstOrNull { !it.active }
            if (slot != null) {
                slot.active = true
                slot.x = player.x + rng.nextInt(-180, 420)
                slot.y = -40f
                slot.vx = -150f
                slot.vy = 540f
            }
        }
        for (m in meteors) {
            if (!m.active) continue
            m.x += m.vx * dt
            m.y += m.vy * dt
            if (hypot(m.x - player.x, m.y - player.y) < m.radius + 22f && player.invulnTimer <= 0f) {
                m.active = false
                damagePlayer(16, graphics)
            } else if (m.y >= level.groundY) {
                m.active = false
                spawnParticleBurst(m.x, level.groundY, 0xFFFF6D00, 10, graphics)
            }
        }
    }

    private fun updateVisualPools(dt: Float) {
        for (pt in particles) {
            if (!pt.active) continue
            pt.lifeSec -= dt
            if (pt.lifeSec <= 0f) {
                pt.active = false
            } else {
                pt.vy += pt.gravity * dt
                pt.x += pt.vx * dt
                pt.y += pt.vy * dt
                pt.alpha = (pt.lifeSec / pt.maxLifeSec).coerceIn(0f, 1f)
            }
        }
        for (ft in floatingTexts) {
            if (!ft.active) continue
            ft.lifeSec -= dt
            if (ft.lifeSec <= 0f) {
                ft.active = false
            } else {
                ft.y += ft.vy * dt
            }
        }
        for (arc in slashArcs) {
            if (!arc.active) continue
            arc.timer += dt
            if (arc.timer >= arc.duration) {
                arc.active = false
            }
        }
        for (ghost in dashGhosts) {
            if (!ghost.active) continue
            ghost.alpha -= dt * 3.4f
            if (ghost.alpha <= 0f) ghost.active = false
        }
    }

    private fun damagePlayer(amount: Int, graphics: GraphicsSettings) {
        if (player.invulnTimer > 0f || outcome != MatchOutcome.PLAYING) return

        // Energy shield absorbs the hit!
        if (player.activePowerUp == PowerUpType.ENERGY_SHIELD) {
            player.activePowerUp = null
            player.powerUpTimer = 0f
            player.invulnTimer = 0.9f
            spawnFloatingText(player.x, player.y - 44f, "سپر شکست!", 0xFF00E5FF)
            spawnParticleBurst(player.x, player.y, 0xFF00E5FF, 18, graphics)
            return
        }

        player.hp -= amount
        player.invulnTimer = 1.0f
        audioEngine?.playSfx(SoundEffect.PLAYER_HIT)
        if (graphics.screenShakeEnabled) triggerShake(0.22f, 9f)
        spawnParticleBurst(player.x, player.y, 0xFFFF3D5A, 14, graphics)
        spawnFloatingText(player.x, player.y - 42f, "-$amount", 0xFFFF3D5A)

        if (player.hp <= 0f) {
            player.lives--
            if (player.lives > 0) {
                player.hp = player.maxHp
                player.invulnTimer = 1.8f
                spawnFloatingText(player.x, player.y - 60f, "بازگشت!", 0xFF00E676)
            } else {
                player.hp = 0f
                outcome = MatchOutcome.GAME_OVER
            }
        }
    }

    private fun checkBossTriggerAndVictory() {
        val boss = level.enemies.firstOrNull { it.definition.isBoss }
        if (boss != null && boss.alive && !bossAlertTriggered && abs(player.x - boss.x) < 620f) {
            bossAlertTriggered = true
            audioEngine?.playSfx(SoundEffect.BOSS_WARNING)
            spawnFloatingText(boss.x, boss.y - 84f, boss.definition.nameFa, 0xFFFF2E93)
        }

        val bossDeadOrAbsent = boss == null || !boss.alive
        if (bossDeadOrAbsent && player.x >= level.portalX - 52f) {
            completeStageVictory()
        }
    }

    private fun completeStageVictory() {
        if (outcome != MatchOutcome.PLAYING) return
        outcome = MatchOutcome.VICTORY
        val timeRatio = elapsedTime / level.stage.parTimeSec.toFloat()
        starsEarned = when {
            player.lives == 3 && timeRatio <= 1.05f -> 3
            player.lives >= 2 -> 2
            else -> 1
        }
        val ringMult = if (level.mutator == StageMutator.DOUBLE_RINGS) 2 else 1
        bonusRingsEarned = level.stage.completionBonusRings * ringMult
        ringsCollected += bonusRingsEarned
        score += starsEarned * 1500L + bonusRingsEarned * 20L
        audioEngine?.playSfx(SoundEffect.VICTORY)
    }

    fun buildHudSnapshot(): HudSnapshot {
        val boss = level.enemies.firstOrNull { it.definition.isBoss && it.alive && abs(player.x - it.x) < 900f }
        return HudSnapshot(
            hp = player.hp.toInt().coerceAtLeast(0),
            maxHp = player.maxHp.toInt().coerceAtLeast(1),
            score = score,
            ringsCollected = ringsCollected,
            elapsedSeconds = elapsedTime.toInt(),
            lives = player.lives.coerceAtLeast(0),
            overdrivePercent = player.overdriveCharge.toInt().coerceIn(0, 100),
            activePowerUp = player.activePowerUp,
            powerUpRemainingSec = player.powerUpTimer.toInt().coerceAtLeast(0),
            activeMutator = level.mutator,
            bossName = boss?.definition?.nameFa,
            bossHp = boss?.hp?.toInt()?.coerceAtLeast(0) ?: 0,
            bossMaxHp = boss?.maxHp?.toInt()?.coerceAtLeast(1) ?: 1,
            stageProgress = (player.x / level.stage.worldLength).coerceIn(0f, 1f),
            kills = kills,
            fpsMeasured = hudFpsEstimate,
            outcome = outcome,
            starsEarned = starsEarned,
            bonusRingsEarned = bonusRingsEarned,
        )
    }

    private fun triggerShake(duration: Float, mag: Float) {
        shakeTimer = max(shakeTimer, duration)
        shakeMagnitude = max(shakeMagnitude, mag)
    }

    private fun spawnProjectile(
        fromPlayer: Boolean,
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        radius: Float,
        damage: Float,
        color: Long,
        lifeSec: Float,
        isBoomerang: Boolean = false,
        pierce: Int = 1,
    ) {
        val slot = projectiles.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.fromPlayer = fromPlayer
        slot.x = x
        slot.y = y
        slot.vx = vx
        slot.vy = vy
        slot.radius = radius
        slot.damage = damage
        slot.color = color
        slot.lifeSec = lifeSec
        slot.isBoomerang = isBoomerang
        slot.returning = false
        slot.pierceCount = pierce
    }

    private fun spawnParticleBurst(x: Float, y: Float, color: Long, count: Int, graphics: GraphicsSettings) {
        val scaledCount = (count * graphics.particleQuality.multiplier).toInt().coerceAtLeast(1)
        var spawned = 0
        for (p in particles) {
            if (p.active) continue
            val angle = rng.nextFloat() * 6.28318f
            val speed = rng.nextFloat() * 260f + 70f
            p.active = true
            p.x = x
            p.y = y
            p.vx = cos(angle) * speed
            p.vy = sin(angle) * speed - 80f
            p.size = rng.nextFloat() * 4.5f + 2.5f
            p.color = color
            p.alpha = 1f
            p.maxLifeSec = rng.nextFloat() * 0.25f + 0.22f
            p.lifeSec = p.maxLifeSec
            spawned++
            if (spawned >= scaledCount) break
        }
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, color: Long) {
        val slot = floatingTexts.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = x
        slot.y = y
        slot.vy = -52f
        slot.text = text
        slot.color = color
        slot.lifeSec = 0.75f
    }

    private fun spawnSlashArc(x: Float, y: Float, facingRight: Boolean, reach: Float, color: Long, isHeavy: Boolean) {
        val slot = slashArcs.firstOrNull { !it.active } ?: slashArcs[0]
        slot.active = true
        slot.x = x
        slot.y = y
        slot.facingRight = facingRight
        slot.reach = reach
        slot.color = color
        slot.timer = 0f
        slot.duration = if (isHeavy) 0.24f else 0.17f
        slot.isHeavy = isHeavy
    }

    private fun spawnDashGhost(x: Float, y: Float, facingRight: Boolean, color: Long) {
        val slot = dashGhosts.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = x
        slot.y = y
        slot.facingRight = facingRight
        slot.alpha = 0.6f
        slot.color = color
    }

    private fun hypot(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)
}
