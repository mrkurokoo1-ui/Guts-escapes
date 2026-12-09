package com.example

import com.example.game.BerserkEngine
import com.example.game.EngineSoundEvent
import com.example.game.GutsAction
import com.example.game.ProjectileEntity
import com.example.game.ProjectileKind
import com.example.game.PursuerType
import com.example.game.ShotLane
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BerserkEngineTest {

    @Test
    fun `jump and double jump move Guts upward and land cleanly`() {
        val engine = BerserkEngine(Random(42))
        var state = engine.createNewRun(
            startingPursuer = PursuerType.APOSTLE_HOUND,
            isWideScreen = true,
            recordsHighScore = 0,
            recordsBestDist = 0,
            recordsTotalParries = 0,
            soundEnabled = false,
        )

        val (afterJump1, evt1) = engine.onJumpPressed(state)
        assertEquals(EngineSoundEvent.JUMP, evt1)
        assertEquals(1, afterJump1.jumpsUsed)

        state = engine.step(afterJump1, 0.05f).state
        assertTrue(state.gutsY < BerserkEngine.GROUND_Y)

        val (afterJump2, evt2) = engine.onJumpPressed(state)
        assertEquals(EngineSoundEvent.JUMP, evt2)
        assertEquals(2, afterJump2.jumpsUsed)
    }

    @Test
    fun `block reflects projectile during parry window and staggers pursuer`() {
        val engine = BerserkEngine(Random(7))
        var state = engine.createNewRun(
            startingPursuer = PursuerType.APOSTLE_HOUND,
            isWideScreen = true,
            recordsHighScore = 0,
            recordsBestDist = 0,
            recordsTotalParries = 0,
            soundEnabled = false,
        )

        val incoming = ProjectileEntity(
            id = 99L,
            kind = ProjectileKind.SHADOW_FANG,
            lane = ShotLane.MID,
            x = state.gutsX - 0.02f,
            y = BerserkEngine.GROUND_Y - 0.11f,
            baseY = BerserkEngine.GROUND_Y - 0.11f,
            vx = 0.25f,
            radius = 0.022f,
        )
        state = state.copy(projectiles = listOf(incoming))
        state = engine.onBlockChanged(state, true)
        assertTrue(state.isBlocking)
        assertEquals(GutsAction.BLOCKING, state.gutsAction)

        val result = engine.step(state, 0.016f)
        assertEquals(1, result.state.parriesCount)
        assertTrue(result.events.contains(EngineSoundEvent.PARRY))
        assertTrue(result.state.projectiles.first().reflected)
        assertTrue(result.state.projectiles.first().vx < 0f)
    }

    @Test
    fun `griffith is the highest difficulty tier pursuer`() {
        val all = PursuerType.entries
        val griffith = PursuerType.GRIFFITH_FEMTO
        assertEquals(all.maxOf { it.difficultyRank }, griffith.difficultyRank)
        assertEquals(all.minOf { it.baseShotIntervalSec }, griffith.baseShotIntervalSec, 0.001f)
        assertEquals(all.maxOf { it.burstChance }, griffith.burstChance, 0.001f)
    }

    @Test
    fun `dash activates dashing state, spawns afterimages, and grants obstacle vault`() {
        val engine = BerserkEngine(Random(11))
        var state = engine.createNewRun(
            startingPursuer = PursuerType.APOSTLE_HOUND,
            isWideScreen = true,
            recordsHighScore = 0,
            recordsBestDist = 0,
            recordsTotalParries = 0,
            soundEnabled = false,
        )

        val obs = com.example.game.ObstacleEntity(
            id = 55L,
            kind = com.example.game.ObstacleKind.IRON_SPIKES,
            x = state.gutsX + 0.015f,
            width = 0.048f,
            bottomY = BerserkEngine.GROUND_Y,
            height = 0.086f,
        )
        state = state.copy(obstacles = listOf(obs))

        val (dashed, evt) = engine.onDashPressed(state)
        assertEquals(EngineSoundEvent.DASH, evt)
        assertEquals(GutsAction.DASHING, dashed.gutsAction)

        val stepped = engine.step(dashed, 0.04f).state
        assertEquals(1, stepped.vaultsCount)
        assertTrue(stepped.afterimages.isNotEmpty())
        assertEquals(3, stepped.health)
    }

    @Test
    fun `guts lands on elevated parkour platform and drops through on slide`() {
        val engine = BerserkEngine(Random(19))
        var state = engine.createNewRun(
            startingPursuer = PursuerType.QLIPHOTH_TROLL,
            isWideScreen = true,
            recordsHighScore = 0,
            recordsBestDist = 0,
            recordsTotalParries = 0,
            soundEnabled = false,
        )

        val platY = BerserkEngine.GROUND_Y - 0.145f
        val plat = com.example.game.PlatformEntity(
            id = 88L,
            kind = com.example.game.PlatformKind.RUIN_LEDGE,
            x = state.gutsX - 0.05f,
            y = platY,
            width = 0.25f,
        )
        state = state.copy(
            platforms = listOf(plat),
            gutsY = platY - 0.01f,
            gutsVy = 0.6f,
            isGrounded = false,
        )

        val landed = engine.step(state, 0.03f).state
        assertTrue(landed.onPlatform)
        assertTrue(landed.isGrounded)
        assertEquals(platY, landed.gutsY, 0.001f)

        val (dropped, slideEvt) = engine.onSlideChanged(landed, true)
        assertEquals(EngineSoundEvent.SLIDE, slideEvt)
        val falling = engine.step(dropped, 0.03f).state
        assertTrue(!falling.onPlatform)
        assertTrue(falling.gutsY > platY)
    }

    @Test
    fun `surroundings evolve to next biome after traveling past biome distance threshold`() {
        val engine = BerserkEngine(Random(23))
        var state = engine.createNewRun(
            startingPursuer = PursuerType.APOSTLE_HOUND,
            isWideScreen = true,
            recordsHighScore = 0,
            recordsBestDist = 0,
            recordsTotalParries = 0,
            soundEnabled = false,
        )
        val initialBiome = state.currentBiome

        state = state.copy(distanceMeters = BerserkEngine.BIOME_DISTANCE_STEP + 5)
        val stepped = engine.step(state, 0.03f).state
        assertEquals(initialBiome.nextBiome(), stepped.currentBiome)
        assertEquals(initialBiome, stepped.previousBiome)
    }
}
