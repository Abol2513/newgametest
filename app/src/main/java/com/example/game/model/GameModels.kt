package com.example.game.model

enum class FpsTarget(val hz: Int, val labelFa: String) {
    FPS_30(30, "۳۰ فریم (صرفه‌جویی)"),
    FPS_60(60, "۶۰ فریم (استاندارد)"),
    FPS_120(120, "۱۲۰ فریم (حداکثر روانی)"),
}

enum class ParticleQuality(val multiplier: Float, val labelFa: String) {
    LOW(0.35f, "پایین"),
    MEDIUM(0.75f, "متوسط"),
    HIGH(1.25f, "فوق‌العاده"),
}

data class GraphicsSettings(
    val fpsTarget: FpsTarget = FpsTarget.FPS_60,
    val particleQuality: ParticleQuality = ParticleQuality.HIGH,
    val neonGlowEnabled: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val screenShakeEnabled: Boolean = true,
)

data class AudioSettings(
    val masterVolume: Float = 0.85f,
    val sfxVolume: Float = 0.90f,
    val bgmVolume: Float = 0.55f,
    val isMuted: Boolean = false,
    val sfxEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
)

enum class WeatherType {
    WATERFALL_MIST,
    SPORE_DRIFT,
    EMBER_ASH,
    SNOW_STORM,
    SAND_SPARKS,
    NEON_RAIN,
    ACID_DRIZZLE,
    LAVA_CINDERS,
    ZERO_G_ORBS,
    VOID_LIGHTNING,
}

data class BiomeDefinition(
    val id: Int,
    val nameFa: String,
    val subtitleFa: String,
    val skyTopColor: Long,
    val skyBottomColor: Long,
    val ruinStoneColor: Long,
    val groundTopColor: Long,
    val neonPrimaryColor: Long,
    val neonSecondaryColor: Long,
    val ambientAccentColor: Long,
    val weatherType: WeatherType,
)

enum class HeroTrait(val titleFa: String, val descFa: String) {
    PLASMA_SURGE("موج پلاسما", "+۱۵٪ سرعت حرکت و داش سریع‌تر"),
    IRON_CORE("هسته فولادی", "+۳۵ جان پایه و مقاومت بیشتر"),
    RING_MAGNET("آهنربای حلقه", "جذب خودکار حلقه‌های نزدیک"),
    CRIT_EDGE("لبه بحرانی", "+۱۸٪ شانس ضربه دو برابر"),
    SKY_DANCER("رقصنده آسمان", "پرش سه‌گانه در هوا"),
    ENERGY_VAMP("جذب انرژی", "بازیابی ۳ جان با هر ۳ دشمن"),
    OVERDRIVE_GEN("شارژ سریع", "+۳۵٪ سرعت پر شدن مهارت ویژه"),
    BOUNTY_HUNTER("شکارچی حلقه", "+۲۵٪ حلقه بیشتر از هر دشمن"),
}

data class HeroDefinition(
    val id: Int,
    val nameFa: String,
    val roleFa: String,
    val armorPrimary: Long,
    val armorSecondary: Long,
    val visorColor: Long,
    val trailColor: Long,
    val maxHp: Int,
    val moveSpeed: Float,
    val attackPower: Float,
    val critChance: Float,
    val maxJumps: Int,
    val trait: HeroTrait,
    val unlockCost: Long,
    val crestStyle: Int,
)

enum class WeaponKind(val labelFa: String) {
    PLASMA_BLADE("شمشیر پلاسما"),
    TWIN_SABERS("جفت تیغه پالس"),
    RAIL_HAMMER("پتک ریلی"),
    LASER_WHIP("شلاق لیزری"),
    PHOTON_CANNON("توپ فوتونی"),
    NOVA_CHAKRAM("چاکرام نوا"),
    VOLT_SPEAR("نیزه ولت"),
    VOID_SCYTHE("داس خلاء"),
}

data class WeaponDefinition(
    val id: Int,
    val nameFa: String,
    val kind: WeaponKind,
    val descriptionFa: String,
    val baseDamage: Float,
    val reach: Float,
    val cooldownSec: Float,
    val slashColor: Long,
    val projectileSpeed: Float,
    val vampiricRatio: Float,
    val unlockCost: Long,
)

enum class EnemyArchetype {
    SPIDER_MECH,
    HOVER_DRONE,
    LASER_TURRET,
    SHIELD_TROOPER,
    NINJA_DROID,
    BULL_CHARGER,
    BOMB_CRAB,
    PLASMA_EYE,
    HEAVY_WALKER,
    BIOME_BOSS,
}

data class EnemyDefinition(
    val id: Int,
    val nameFa: String,
    val categoryFa: String,
    val archetype: EnemyArchetype,
    val isBoss: Boolean,
    val maxHp: Float,
    val damage: Int,
    val speed: Float,
    val radius: Float,
    val bodyColor: Long,
    val accentColor: Long,
    val eyeColor: Long,
    val rewardRings: Int,
    val loreFa: String,
)

data class StageDefinition(
    val stageNumber: Int,
    val biomeId: Int,
    val nameFa: String,
    val isBossStage: Boolean,
    val bossEnemyId: Int?,
    val worldLength: Float,
    val enemyCount: Int,
    val ringCount: Int,
    val difficultyMultiplier: Float,
    val parTimeSec: Int,
    val completionBonusRings: Int,
)

enum class StageMutator(
    val id: String,
    val titleFa: String,
    val descFa: String,
    val badgeColor: Long,
) {
    NONE("none", "حالت استاندارد", "بدون تغییر محیطی اضافی", 0xFF00E5FF),
    LOW_GRAVITY("low_grav", "گرانش ماه", "پرش‌های بلندتر و فرود آرام‌تر", 0xFF7C4DFF),
    DOUBLE_RINGS("double_rings", "باران طلایی", "تمام حلقه‌ها و جوایز ۲ برابر می‌شوند", 0xFFFFD54F),
    TURBO_SPEED("turbo", "سرعت توربو", "+۳۵٪ سرعت بازیکن و دشمنان", 0xFF00E676),
    VAMPIRIC_BLADE("vamp", "تیغه خون‌آشام", "هر ضربه ۵٪ از جان شما را پر می‌کند", 0xFFFF2E93),
    METEOR_SHOWER("meteor", "باران شهاب‌سنگ", "سقوط گاه‌به‌گاه شهاب‌های نئونی", 0xFFFF6D00),
    OVERDRIVE_FURY("fury", "خشم نئونی", "قدرت حمله ۲ برابر برای همه!", 0xFFFF3D5A),
}

enum class PowerUpType(val titleFa: String, val color: Long, val durationSec: Float) {
    RING_MAGNET("آهنربای حلقه", 0xFFFFD54F, 12f),
    ENERGY_SHIELD("سپر پلاسما", 0xFF00E5FF, 10f),
    TIME_MATRIX("آهسته‌ساز زمان", 0xFF9D4EDD, 8f),
    HYPER_PLASMA("حمله مافوق", 0xFFFF2E93, 9f),
}

data class PlayerProgress(
    val rings: Long = 250L,
    val infiniteMoneyEnabled: Boolean = false,
    val highestUnlockedStage: Int = 1,
    val stageStars: Map<Int, Int> = emptyMap(),
    val stageBestScores: Map<Int, Long> = emptyMap(),
    val unlockedHeroIds: Set<Int> = setOf(1),
    val selectedHeroId: Int = 1,
    val heroLevels: Map<Int, Int> = mapOf(1 to 1),
    val unlockedWeaponIds: Set<Int> = setOf(1),
    val selectedWeaponId: Int = 1,
    val weaponLevels: Map<Int, Int> = mapOf(1 to 1),
    val discoveredEnemyIds: Set<Int> = setOf(1, 2, 21),
    val totalKills: Int = 0,
    val totalRingsCollected: Long = 0L,
    val randomRunsCompleted: Int = 0,
) {
    fun canAfford(cost: Long): Boolean = infiniteMoneyEnabled || rings >= cost
}
