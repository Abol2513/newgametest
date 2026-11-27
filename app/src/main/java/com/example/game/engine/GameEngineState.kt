package com.example.game.engine

import com.example.game.model.BiomeDefinition
import com.example.game.model.EnemyArchetype
import com.example.game.model.EnemyDefinition
import com.example.game.model.HeroDefinition
import com.example.game.model.PowerUpType
import com.example.game.model.StageDefinition
import com.example.game.model.StageMutator
import com.example.game.model.WeaponDefinition

class PlatformEntity(
    var x: Float = 0f,
    var y: Float = 0f,
    var width: Float = 200f,
    var height: Float = 26f,
    var isNeonRail: Boolean = false,
)

class RingEntity(
    var x: Float = 0f,
    var y: Float = 0f,
    var collected: Boolean = false,
    var phase: Float = 0f,
    var value: Int = 1,
)

class SupplyPodEntity(
    var x: Float = 0f,
    var y: Float = 0f,
    var type: PowerUpType = PowerUpType.RING_MAGNET,
    var collected: Boolean = false,
    var bobPhase: Float = 0f,
)

class EnemyEntity(
    var id: Int = 0,
    var definition: EnemyDefinition,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var hp: Float = 50f,
    var maxHp: Float = 50f,
    var facingRight: Boolean = false,
    var isElite: Boolean = false,
    var alive: Boolean = true,
    var hitFlashTimer: Float = 0f,
    var attackCooldown: Float = 1.2f,
    var aiTimer: Float = 0f,
    var patrolMinX: Float = 0f,
    var patrolMaxX: Float = 0f,
    var anchorY: Float = 0f,
    var onGround: Boolean = true,
    var phase2Triggered: Boolean = false,
)

class ProjectileEntity(
    var active: Boolean = false,
    var fromPlayer: Boolean = true,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var radius: Float = 8f,
    var damage: Float = 20f,
    var color: Long = 0xFF00E5FF,
    var lifeSec: Float = 1.5f,
    var isBoomerang: Boolean = false,
    var returning: Boolean = false,
    var pierceCount: Int = 1,
)

class ParticleEntity(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var size: Float = 4f,
    var color: Long = 0xFF00E5FF,
    var alpha: Float = 1f,
    var lifeSec: Float = 0.4f,
    var maxLifeSec: Float = 0.4f,
    var gravity: Float = 380f,
)

class FloatingTextEntity(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var vy: Float = -55f,
    var text: String = "",
    var color: Long = 0xFFFFD54F,
    var lifeSec: Float = 0.7f,
)

class MeteorEntity(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = -140f,
    var vy: Float = 520f,
    var radius: Float = 16f,
)

class SlashArcVisual(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var facingRight: Boolean = true,
    var reach: Float = 110f,
    var color: Long = 0xFF00E5FF,
    var timer: Float = 0f,
    var duration: Float = 0.18f,
    var isHeavy: Boolean = false,
)

class DashGhostVisual(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var facingRight: Boolean = true,
    var alpha: Float = 0.6f,
    var color: Long = 0xFF00E5FF,
)

data class PlayerRuntimeState(
    var x: Float = 160f,
    var y: Float = 380f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var hp: Float = 110f,
    var maxHp: Float = 110f,
    var lives: Int = 3,
    var onGround: Boolean = false,
    var jumpsRemaining: Int = 2,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var attackCooldown: Float = 0f,
    var invulnTimer: Float = 0f,
    var overdriveCharge: Float = 40f, // 0..100
    var runAnimPhase: Float = 0f,
    var activePowerUp: PowerUpType? = null,
    var powerUpTimer: Float = 0f,
    var killCounterForVamp: Int = 0,
)

class InputState {
    @Volatile var moveLeft: Boolean = false
    @Volatile var moveRight: Boolean = false
    @Volatile var jumpJustPressed: Boolean = false
    @Volatile var jumpHeld: Boolean = false
    @Volatile var dashJustPressed: Boolean = false
    @Volatile var attackJustPressed: Boolean = false
    @Volatile var attackHeld: Boolean = false
    @Volatile var specialJustPressed: Boolean = false
}

enum class MatchOutcome {
    PLAYING,
    PAUSED,
    VICTORY,
    GAME_OVER,
}

data class HudSnapshot(
    val hp: Int = 100,
    val maxHp: Int = 100,
    val score: Long = 0L,
    val ringsCollected: Int = 0,
    val elapsedSeconds: Int = 0,
    val lives: Int = 3,
    val overdrivePercent: Int = 40,
    val activePowerUp: PowerUpType? = null,
    val powerUpRemainingSec: Int = 0,
    val activeMutator: StageMutator = StageMutator.NONE,
    val bossName: String? = null,
    val bossHp: Int = 0,
    val bossMaxHp: Int = 1,
    val stageProgress: Float = 0f,
    val kills: Int = 0,
    val fpsMeasured: Int = 60,
    val outcome: MatchOutcome = MatchOutcome.PLAYING,
    val starsEarned: Int = 0,
    val bonusRingsEarned: Int = 0,
)

class LevelData(
    val stage: StageDefinition,
    val biome: BiomeDefinition,
    val mutator: StageMutator,
    val hero: HeroDefinition,
    val weapon: WeaponDefinition,
    val heroLevel: Int,
    val weaponLevel: Int,
    val isRandomRun: Boolean,
    val platforms: List<PlatformEntity>,
    val rings: List<RingEntity>,
    val supplyPods: List<SupplyPodEntity>,
    val enemies: MutableList<EnemyEntity>,
    val portalX: Float,
    val portalY: Float,
    val groundY: Float,
)
