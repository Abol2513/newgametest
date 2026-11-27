package com.example.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.model.AudioSettings
import com.example.game.model.ContentCatalog
import com.example.game.model.FpsTarget
import com.example.game.model.GraphicsSettings
import com.example.game.model.ParticleQuality
import com.example.game.model.PlayerProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "infinite_realms_prefs")

data class GameSettingsSnapshot(
    val progress: PlayerProgress = PlayerProgress(),
    val graphics: GraphicsSettings = GraphicsSettings(),
    val audio: AudioSettings = AudioSettings(),
)

class GameRepository(private val context: Context) {

    private object Keys {
        val RINGS = longPreferencesKey("rings")
        val INFINITE_MONEY = booleanPreferencesKey("infinite_money")
        val HIGHEST_STAGE = intPreferencesKey("highest_stage")
        val STAGE_STARS = stringPreferencesKey("stage_stars")
        val STAGE_SCORES = stringPreferencesKey("stage_scores")
        val UNLOCKED_HEROES = stringPreferencesKey("unlocked_heroes")
        val SELECTED_HERO = intPreferencesKey("selected_hero")
        val HERO_LEVELS = stringPreferencesKey("hero_levels")
        val UNLOCKED_WEAPONS = stringPreferencesKey("unlocked_weapons")
        val SELECTED_WEAPON = intPreferencesKey("selected_weapon")
        val WEAPON_LEVELS = stringPreferencesKey("weapon_levels")
        val DISCOVERED_ENEMIES = stringPreferencesKey("discovered_enemies")
        val TOTAL_KILLS = intPreferencesKey("total_kills")
        val TOTAL_RINGS = longPreferencesKey("total_rings")
        val RANDOM_RUNS = intPreferencesKey("random_runs")

        val FPS_TARGET = intPreferencesKey("fps_target")
        val PARTICLE_QUALITY = intPreferencesKey("particle_quality")
        val NEON_GLOW = booleanPreferencesKey("neon_glow")
        val PARALLAX = booleanPreferencesKey("parallax")
        val SCREEN_SHAKE = booleanPreferencesKey("screen_shake")

        val MASTER_VOL = floatPreferencesKey("master_vol")
        val SFX_VOL = floatPreferencesKey("sfx_vol")
        val BGM_VOL = floatPreferencesKey("bgm_vol")
        val AUDIO_MUTED = booleanPreferencesKey("audio_muted")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val BGM_ENABLED = booleanPreferencesKey("bgm_enabled")
    }

    val snapshotFlow: Flow<GameSettingsSnapshot> = context.gameDataStore.data.map { prefs ->
        val progress = PlayerProgress(
            rings = prefs[Keys.RINGS] ?: 250L,
            infiniteMoneyEnabled = prefs[Keys.INFINITE_MONEY] ?: false,
            highestUnlockedStage = (prefs[Keys.HIGHEST_STAGE] ?: 1).coerceIn(1, 50),
            stageStars = decodeIntMap(prefs[Keys.STAGE_STARS]),
            stageBestScores = decodeLongMap(prefs[Keys.STAGE_SCORES]),
            unlockedHeroIds = decodeIntSet(prefs[Keys.UNLOCKED_HEROES], default = setOf(1)),
            selectedHeroId = prefs[Keys.SELECTED_HERO] ?: 1,
            heroLevels = decodeIntMap(prefs[Keys.HERO_LEVELS]).ifEmpty { mapOf(1 to 1) },
            unlockedWeaponIds = decodeIntSet(prefs[Keys.UNLOCKED_WEAPONS], default = setOf(1)),
            selectedWeaponId = prefs[Keys.SELECTED_WEAPON] ?: 1,
            weaponLevels = decodeIntMap(prefs[Keys.WEAPON_LEVELS]).ifEmpty { mapOf(1 to 1) },
            discoveredEnemyIds = decodeIntSet(prefs[Keys.DISCOVERED_ENEMIES], default = setOf(1, 2, 21)),
            totalKills = prefs[Keys.TOTAL_KILLS] ?: 0,
            totalRingsCollected = prefs[Keys.TOTAL_RINGS] ?: 0L,
            randomRunsCompleted = prefs[Keys.RANDOM_RUNS] ?: 0,
        )

        val fpsHz = prefs[Keys.FPS_TARGET] ?: 60
        val particleIdx = (prefs[Keys.PARTICLE_QUALITY] ?: 2).coerceIn(0, ParticleQuality.entries.lastIndex)
        val graphics = GraphicsSettings(
            fpsTarget = FpsTarget.entries.firstOrNull { it.hz == fpsHz } ?: FpsTarget.FPS_60,
            particleQuality = ParticleQuality.entries[particleIdx],
            neonGlowEnabled = prefs[Keys.NEON_GLOW] ?: true,
            parallaxEnabled = prefs[Keys.PARALLAX] ?: true,
            screenShakeEnabled = prefs[Keys.SCREEN_SHAKE] ?: true,
        )

        val audio = AudioSettings(
            masterVolume = prefs[Keys.MASTER_VOL] ?: 0.85f,
            sfxVolume = prefs[Keys.SFX_VOL] ?: 0.90f,
            bgmVolume = prefs[Keys.BGM_VOL] ?: 0.55f,
            isMuted = prefs[Keys.AUDIO_MUTED] ?: false,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            bgmEnabled = prefs[Keys.BGM_ENABLED] ?: true,
        )

        GameSettingsSnapshot(progress, graphics, audio)
    }

    suspend fun setInfiniteMoney(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.INFINITE_MONEY] = enabled }
    }

    suspend fun updateGraphics(settings: GraphicsSettings) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.FPS_TARGET] = settings.fpsTarget.hz
            prefs[Keys.PARTICLE_QUALITY] = settings.particleQuality.ordinal
            prefs[Keys.NEON_GLOW] = settings.neonGlowEnabled
            prefs[Keys.PARALLAX] = settings.parallaxEnabled
            prefs[Keys.SCREEN_SHAKE] = settings.screenShakeEnabled
        }
    }

    suspend fun updateAudio(settings: AudioSettings) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.MASTER_VOL] = settings.masterVolume
            prefs[Keys.SFX_VOL] = settings.sfxVolume
            prefs[Keys.BGM_VOL] = settings.bgmVolume
            prefs[Keys.AUDIO_MUTED] = settings.isMuted
            prefs[Keys.SFX_ENABLED] = settings.sfxEnabled
            prefs[Keys.BGM_ENABLED] = settings.bgmEnabled
        }
    }

    suspend fun unlockOrSelectHero(heroId: Int): Boolean {
        val hero = ContentCatalog.getHero(heroId)
        var success = false
        context.gameDataStore.edit { prefs ->
            val unlocked = decodeIntSet(prefs[Keys.UNLOCKED_HEROES], setOf(1)).toMutableSet()
            val infinite = prefs[Keys.INFINITE_MONEY] ?: false
            val currentRings = prefs[Keys.RINGS] ?: 250L
            if (heroId in unlocked) {
                prefs[Keys.SELECTED_HERO] = heroId
                success = true
            } else if (infinite || currentRings >= hero.unlockCost) {
                if (!infinite) {
                    prefs[Keys.RINGS] = currentRings - hero.unlockCost
                }
                unlocked.add(heroId)
                val levels = decodeIntMap(prefs[Keys.HERO_LEVELS]).toMutableMap()
                levels.putIfAbsent(heroId, 1)
                prefs[Keys.UNLOCKED_HEROES] = encodeIntSet(unlocked)
                prefs[Keys.HERO_LEVELS] = encodeIntMap(levels)
                prefs[Keys.SELECTED_HERO] = heroId
                success = true
            }
        }
        return success
    }

    suspend fun upgradeHero(heroId: Int): Boolean {
        var upgraded = false
        context.gameDataStore.edit { prefs ->
            val levels = decodeIntMap(prefs[Keys.HERO_LEVELS]).toMutableMap()
            val currentLevel = levels[heroId] ?: 1
            if (currentLevel >= 10) return@edit
            val cost = (currentLevel * 120L)
            val infinite = prefs[Keys.INFINITE_MONEY] ?: false
            val currentRings = prefs[Keys.RINGS] ?: 250L
            if (infinite || currentRings >= cost) {
                if (!infinite) prefs[Keys.RINGS] = currentRings - cost
                levels[heroId] = currentLevel + 1
                prefs[Keys.HERO_LEVELS] = encodeIntMap(levels)
                upgraded = true
            }
        }
        return upgraded
    }

    suspend fun unlockOrSelectWeapon(weaponId: Int): Boolean {
        val weapon = ContentCatalog.getWeapon(weaponId)
        var success = false
        context.gameDataStore.edit { prefs ->
            val unlocked = decodeIntSet(prefs[Keys.UNLOCKED_WEAPONS], setOf(1)).toMutableSet()
            val infinite = prefs[Keys.INFINITE_MONEY] ?: false
            val currentRings = prefs[Keys.RINGS] ?: 250L
            if (weaponId in unlocked) {
                prefs[Keys.SELECTED_WEAPON] = weaponId
                success = true
            } else if (infinite || currentRings >= weapon.unlockCost) {
                if (!infinite) {
                    prefs[Keys.RINGS] = currentRings - weapon.unlockCost
                }
                unlocked.add(weaponId)
                val levels = decodeIntMap(prefs[Keys.WEAPON_LEVELS]).toMutableMap()
                levels.putIfAbsent(weaponId, 1)
                prefs[Keys.UNLOCKED_WEAPONS] = encodeIntSet(unlocked)
                prefs[Keys.WEAPON_LEVELS] = encodeIntMap(levels)
                prefs[Keys.SELECTED_WEAPON] = weaponId
                success = true
            }
        }
        return success
    }

    suspend fun upgradeWeapon(weaponId: Int): Boolean {
        var upgraded = false
        context.gameDataStore.edit { prefs ->
            val levels = decodeIntMap(prefs[Keys.WEAPON_LEVELS]).toMutableMap()
            val currentLevel = levels[weaponId] ?: 1
            if (currentLevel >= 10) return@edit
            val cost = (currentLevel * 100L)
            val infinite = prefs[Keys.INFINITE_MONEY] ?: false
            val currentRings = prefs[Keys.RINGS] ?: 250L
            if (infinite || currentRings >= cost) {
                if (!infinite) prefs[Keys.RINGS] = currentRings - cost
                levels[weaponId] = currentLevel + 1
                prefs[Keys.WEAPON_LEVELS] = encodeIntMap(levels)
                upgraded = true
            }
        }
        return upgraded
    }

    suspend fun recordStageCompletion(
        stageNumber: Int,
        starsEarned: Int,
        score: Long,
        ringsEarned: Int,
        kills: Int,
        discoveredEnemies: Set<Int>,
        isRandomRun: Boolean,
    ) {
        context.gameDataStore.edit { prefs ->
            val curRings = prefs[Keys.RINGS] ?: 250L
            prefs[Keys.RINGS] = curRings + ringsEarned
            prefs[Keys.TOTAL_RINGS] = (prefs[Keys.TOTAL_RINGS] ?: 0L) + ringsEarned
            prefs[Keys.TOTAL_KILLS] = (prefs[Keys.TOTAL_KILLS] ?: 0) + kills
            if (isRandomRun) {
                prefs[Keys.RANDOM_RUNS] = (prefs[Keys.RANDOM_RUNS] ?: 0) + 1
            } else {
                val highest = prefs[Keys.HIGHEST_STAGE] ?: 1
                if (stageNumber >= highest && stageNumber < 50) {
                    prefs[Keys.HIGHEST_STAGE] = (stageNumber + 1).coerceAtMost(50)
                }
                val starsMap = decodeIntMap(prefs[Keys.STAGE_STARS]).toMutableMap()
                starsMap[stageNumber] = maxOf(starsMap[stageNumber] ?: 0, starsEarned)
                prefs[Keys.STAGE_STARS] = encodeIntMap(starsMap)

                val scoreMap = decodeLongMap(prefs[Keys.STAGE_SCORES]).toMutableMap()
                scoreMap[stageNumber] = maxOf(scoreMap[stageNumber] ?: 0L, score)
                prefs[Keys.STAGE_SCORES] = encodeLongMap(scoreMap)
            }

            val known = decodeIntSet(prefs[Keys.DISCOVERED_ENEMIES], setOf(1, 2, 21)).toMutableSet()
            known.addAll(discoveredEnemies)
            prefs[Keys.DISCOVERED_ENEMIES] = encodeIntSet(known)
        }
    }

    suspend fun resetProgress() {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.RINGS] = 250L
            prefs[Keys.HIGHEST_STAGE] = 1
            prefs[Keys.STAGE_STARS] = ""
            prefs[Keys.STAGE_SCORES] = ""
            prefs[Keys.UNLOCKED_HEROES] = "1"
            prefs[Keys.SELECTED_HERO] = 1
            prefs[Keys.HERO_LEVELS] = "1:1"
            prefs[Keys.UNLOCKED_WEAPONS] = "1"
            prefs[Keys.SELECTED_WEAPON] = 1
            prefs[Keys.WEAPON_LEVELS] = "1:1"
            prefs[Keys.DISCOVERED_ENEMIES] = "1,2,21"
            prefs[Keys.TOTAL_KILLS] = 0
            prefs[Keys.TOTAL_RINGS] = 0L
            prefs[Keys.RANDOM_RUNS] = 0
        }
    }

    private fun encodeIntSet(set: Set<Int>): String = set.joinToString(",")
    private fun decodeIntSet(raw: String?, default: Set<Int>): Set<Int> =
        raw?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet()?.ifEmpty { default } ?: default

    private fun encodeIntMap(map: Map<Int, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeIntMap(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val k = parts[0].toIntOrNull()
                val v = parts[1].toIntOrNull()
                if (k != null && v != null) k to v else null
            } else null
        }.toMap()
    }

    private fun encodeLongMap(map: Map<Int, Long>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeLongMap(raw: String?): Map<Int, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val k = parts[0].toIntOrNull()
                val v = parts[1].toLongOrNull()
                if (k != null && v != null) k to v else null
            } else null
        }.toMap()
    }
}
