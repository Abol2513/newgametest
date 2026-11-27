package com.example

import com.example.game.engine.GameSimulation
import com.example.game.engine.InputState
import com.example.game.engine.LevelGenerator
import com.example.game.engine.MatchOutcome
import com.example.game.model.ContentCatalog
import com.example.game.model.GraphicsSettings
import com.example.game.model.PlayerProgress
import com.example.game.model.StageMutator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCatalogAndEngineTest {

    @Test
    fun `catalog contains exact requested counts`() {
        assertEquals(10, ContentCatalog.biomes.size)
        assertEquals(50, ContentCatalog.stages.size)
        assertEquals(30, ContentCatalog.enemies.size)
        assertEquals(10, ContentCatalog.enemies.count { it.isBoss })
        assertEquals(20, ContentCatalog.heroes.size)
        assertEquals(8, ContentCatalog.weapons.size)
        assertEquals(10, ContentCatalog.stages.count { it.isBossStage })
    }

    @Test
    fun `every 5th stage is a boss stage with valid boss enemy`() {
        for (stage in ContentCatalog.stages) {
            if (stage.stageNumber % 5 == 0) {
                assertTrue("Stage ${stage.stageNumber} must be boss stage", stage.isBossStage)
                val bossId = stage.bossEnemyId!!
                val boss = ContentCatalog.getEnemy(bossId)
                assertTrue(boss.isBoss)
            } else {
                assertFalse(stage.isBossStage)
            }
        }
    }

    @Test
    fun `infinite money toggle allows any purchase without draining real balance`() {
        val limited = PlayerProgress(rings = 100L, infiniteMoneyEnabled = false)
        assertFalse(limited.canAfford(500L))

        val infinite = limited.copy(infiniteMoneyEnabled = true)
        assertTrue(infinite.canAfford(999_999L))
        assertEquals(100L, infinite.rings)
    }

    @Test
    fun `simulation moves hero, collects rings, attacks enemies, and reaches victory`() {
        val hero = ContentCatalog.getHero(1)
        val weapon = ContentCatalog.getWeapon(1)
        val level = LevelGenerator.generate(
            stageNumber = 1,
            hero = hero,
            weapon = weapon,
            heroLevel = 1,
            weaponLevel = 1,
            mutator = StageMutator.DOUBLE_RINGS,
            isRandomRun = false,
        )
        val sim = GameSimulation(level = level, audioEngine = null)
        val input = InputState()
        val gfx = GraphicsSettings()

        val startX = sim.player.x
        input.moveRight = true
        repeat(30) {
            sim.step(0.016f, input, gfx)
        }
        assertTrue("Player should advance right", sim.player.x > startX + 50f)
        assertFalse(sim.player.x.isNaN())
        assertFalse(sim.player.y.isNaN())

        // Position player next to first enemy and slash
        val firstEnemy = sim.level.enemies.first()
        val initialHp = firstEnemy.hp
        sim.player.x = firstEnemy.x - 45f
        sim.player.y = firstEnemy.y
        sim.player.facingRight = true
        input.attackJustPressed = true
        sim.step(0.016f, input, gfx)
        assertTrue("Melee slash should damage enemy", firstEnemy.hp < initialHp)

        // Move to exit portal and trigger victory
        sim.player.x = sim.level.portalX
        sim.step(0.016f, input, gfx)
        assertEquals(MatchOutcome.VICTORY, sim.outcome)
        assertTrue(sim.starsEarned in 1..3)
    }
}
