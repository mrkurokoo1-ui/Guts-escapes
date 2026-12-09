package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.GoldBehelit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class EngineSoundEvent {
    JUMP,
    SLIDE,
    DASH,
    VAULT,
    ORB_PICKUP,
    BLOCK,
    PARRY,
    HURT,
    WAVE_CHANGE,
}

data class EngineStepResult(
    val state: GameUiState,
    val events: List<EngineSoundEvent>,
    val gameOverJustTriggered: Boolean = false,
)

class BerserkEngine(
    private val random: Random = Random.Default,
) {
    companion object {
        const val GROUND_Y = 0.76f
        const val PURSUER_X = 0.11f
        const val GRAVITY = 4.35f
        const val JUMP_VELOCITY = -1.58f
        const val WAVE_DURATION_SEC = 18.0f
        const val PARRY_WINDOW_SEC = 0.25f
        const val GUTS_WIDTH = 0.055f
        const val GUTS_STAND_HEIGHT = 0.175f
        const val GUTS_SLIDE_HEIGHT = 0.088f
        const val COYOTE_TIME_SEC = 0.12f
        const val JUMP_BUFFER_SEC = 0.13f
        const val DASH_DURATION_SEC = 0.24f
        const val DASH_COOLDOWN_SEC = 1.25f
        const val BIOME_DISTANCE_STEP = 180
    }

    private var nextEntityId = 1L
    private var routeCooldown = 0.9f
    private var routeIndex = 0
    private var projectileCooldown = 1.4f
    private var pendingBurstShots = 0
    private var pendingBurstTimer = 0f
    private var waveElapsedSec = 0f
    private var distanceAccumulator = 0f
    private var nextBiomeThresholdMeters = BIOME_DISTANCE_STEP
    private var slideInputHeld = false
    private var blockInputHeld = false
    private var coyoteTimer = 0f
    private var jumpBufferTimer = 0f
    private var dropThroughTimer = 0f
    private var divePending = false
    private var afterimageSpawnAccum = 0f
    private var flipSpinVelocity = 0f

    fun createNewRun(
        startingPursuer: PursuerType,
        isWideScreen: Boolean,
        recordsHighScore: Int,
        recordsBestDist: Int,
        recordsTotalParries: Int,
        cryingOrbs: Int,
        autoBlockerRemainingSec: Float,
        selectedGutsSkin: GutsSkin,
        unlockedGutsSkins: Set<GutsSkin>,
        selectedMonsterSkin: MonsterSkin,
        unlockedMonsterSkins: Set<MonsterSkin>,
        soundEnabled: Boolean,
        sfxVolume: Float = 0.85f,
        hapticsEnabled: Boolean = true,
        screenShakeEnabled: Boolean = true,
        selectedWallpaper: AppWallpaper = AppWallpaper.PIXEL_CATHEDRAL,
        uiButtonColorArgb: Long = 0xFFC9182BL,
    ): GameUiState {
        routeCooldown = 0.85f
        routeIndex = 0
        projectileCooldown = 1.3f
        pendingBurstShots = 0
        pendingBurstTimer = 0f
        waveElapsedSec = 0f
        distanceAccumulator = 0f
        nextBiomeThresholdMeters = BIOME_DISTANCE_STEP
        slideInputHeld = false
        blockInputHeld = false
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        dropThroughTimer = 0f
        divePending = false
        afterimageSpawnAccum = 0f
        flipSpinVelocity = 0f

        val gutsX = if (isWideScreen) 0.34f else 0.39f
        val initialBiome = WorldBiome.forPursuerAndWave(startingPursuer, 1)
        return GameUiState(
            screen = GameScreen.PLAYING,
            startingPursuer = startingPursuer,
            currentPursuer = startingPursuer,
            currentBiome = initialBiome,
            previousBiome = initialBiome,
            biomeTransition = 1f,
            waveNumber = 1,
            waveProgress = 0f,
            waveBannerTimer = 2.4f,
            score = 0,
            distanceMeters = 0,
            parriesCount = 0,
            blocksCount = 0,
            vaultsCount = 0,
            cryingOrbs = cryingOrbs,
            runOrbsCollected = 0,
            autoBlockerRemainingSec = autoBlockerRemainingSec,
            selectedGutsSkin = selectedGutsSkin,
            unlockedGutsSkins = unlockedGutsSkins,
            selectedMonsterSkin = selectedMonsterSkin,
            unlockedMonsterSkins = unlockedMonsterSkins,
            health = 3,
            maxHealth = 3,
            guardStamina = 1f,
            guardBrokenTimer = 0f,
            isBlocking = false,
            blockHeldTime = 0f,
            gutsAction = GutsAction.RUNNING,
            gutsX = gutsX,
            baseGutsX = gutsX,
            gutsY = GROUND_Y,
            gutsVy = 0f,
            jumpsUsed = 0,
            slideTimer = 0f,
            dashTimer = 0f,
            dashCooldown = 0f,
            vaultTimer = 0f,
            flipAngleDeg = 0f,
            isGrounded = true,
            onPlatform = false,
            invulnTimer = 0f,
            pursuerStaggerTimer = 0f,
            pursuerAttackFlash = 0f,
            screenShake = 0f,
            runCycle = 0f,
            worldScroll = 0f,
            speedMultiplier = 1f + (startingPursuer.difficultyRank - 1) * 0.07f,
            obstacles = emptyList(),
            platforms = emptyList(),
            orbs = emptyList(),
            projectiles = emptyList(),
            particles = emptyList(),
            afterimages = emptyList(),
            ambientMotes = createInitialMotes(),
            callouts = emptyList(),
            highScore = recordsHighScore,
            bestDistanceMeters = recordsBestDist,
            totalParries = recordsTotalParries,
            soundEnabled = soundEnabled,
            sfxVolume = sfxVolume,
            hapticsEnabled = hapticsEnabled,
            screenShakeEnabled = screenShakeEnabled,
            selectedWallpaper = selectedWallpaper,
            uiButtonColorArgb = uiButtonColorArgb,
        )
    }

    fun onJumpPressed(state: GameUiState): Pair<GameUiState, EngineSoundEvent?> {
        if (state.screen != GameScreen.PLAYING) return state to null

        val canGroundJump = state.isGrounded || coyoteTimer > 0f
        if (canGroundJump) {
            val vaultTarget = state.obstacles.firstOrNull { obs ->
                !obs.vaulted &&
                    obs.kind != ObstacleKind.HANGING_CHAINS &&
                    (obs.x - state.gutsX) in -0.015f..0.095f
            }
            if (vaultTarget != null) {
                slideInputHeld = false
                coyoteTimer = 0f
                jumpBufferTimer = 0f
                flipSpinVelocity = 980f
                val updatedObs = state.obstacles.map {
                    if (it.id == vaultTarget.id) it.copy(vaulted = true) else it
                }
                val newState = state.copy(
                    gutsVy = JUMP_VELOCITY * 0.96f,
                    jumpsUsed = 1,
                    slideTimer = 0f,
                    vaultTimer = 0.36f,
                    isGrounded = false,
                    onPlatform = false,
                    vaultsCount = state.vaultsCount + 1,
                    score = state.score + 50,
                    obstacles = updatedObs,
                    gutsAction = if (state.isBlocking) GutsAction.BLOCKING else GutsAction.VAULTING,
                    particles = state.particles + burstSparks(state.gutsX, state.gutsY - 0.03f, DragonSilver, 8),
                    callouts = state.callouts + FloatingCallout(
                        id = nextEntityId++,
                        text = "VAULT! +50",
                        x = state.gutsX,
                        y = state.gutsY - GUTS_STAND_HEIGHT - 0.04f,
                        life = 0.7f,
                        maxLife = 0.7f,
                        color = DragonSilver,
                    ),
                )
                return newState to EngineSoundEvent.VAULT
            }
        }

        if (state.jumpsUsed >= 2 && !canGroundJump) {
            jumpBufferTimer = JUMP_BUFFER_SEC
            return state to null
        }

        slideInputHeld = false
        divePending = false
        val isFirstJump = canGroundJump || state.jumpsUsed == 0
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        val nextJumpsUsed = if (isFirstJump) 1 else 2
        if (!isFirstJump) {
            flipSpinVelocity = 960f
        }
        val jumpSparks = if (isFirstJump) {
            burstSparks(state.gutsX, state.gutsY, AshGrey, 5)
        } else {
            burstSparks(state.gutsX, state.gutsY - 0.04f, DragonSilver, 9)
        }

        val newState = state.copy(
            gutsVy = if (isFirstJump) JUMP_VELOCITY else JUMP_VELOCITY * 0.92f,
            jumpsUsed = nextJumpsUsed,
            slideTimer = 0f,
            isGrounded = false,
            onPlatform = false,
            gutsAction = if (state.isBlocking) GutsAction.BLOCKING else GutsAction.JUMPING,
            particles = state.particles + jumpSparks,
        )
        return newState to EngineSoundEvent.JUMP
    }

    fun onSlideChanged(state: GameUiState, held: Boolean): Pair<GameUiState, EngineSoundEvent?> {
        slideInputHeld = held
        if (state.screen != GameScreen.PLAYING || !held) return state to null

        if (state.onPlatform && state.gutsY < GROUND_Y - 0.02f) {
            dropThroughTimer = 0.24f
            return state.copy(
                onPlatform = false,
                isGrounded = false,
                gutsVy = max(state.gutsVy, 0.55f),
                slideTimer = 0.35f,
                gutsAction = if (state.isBlocking) GutsAction.BLOCKING else GutsAction.SLIDING,
            ) to EngineSoundEvent.SLIDE
        }

        val wasSliding = state.slideTimer > 0f
        val isAirborne = !state.isGrounded && state.gutsY < GROUND_Y - 0.01f
        if (isAirborne) {
            divePending = true
        }
        val newVy = if (isAirborne) max(state.gutsVy, 2.05f) else state.gutsVy
        val newState = state.copy(
            slideTimer = max(state.slideTimer, 0.52f),
            gutsVy = newVy,
            gutsAction = if (state.isBlocking) GutsAction.BLOCKING else GutsAction.SLIDING,
        )
        return newState to (if (!wasSliding) EngineSoundEvent.SLIDE else null)
    }

    fun onDashPressed(state: GameUiState): Pair<GameUiState, EngineSoundEvent?> {
        if (state.screen != GameScreen.PLAYING) return state to null
        if (state.dashCooldown > 0f || state.dashTimer > 0f) return state to null

        slideInputHeld = false
        val newState = state.copy(
            dashTimer = DASH_DURATION_SEC,
            dashCooldown = DASH_COOLDOWN_SEC,
            slideTimer = 0f,
            gutsVy = min(state.gutsVy, 0.08f),
            gutsAction = GutsAction.DASHING,
            particles = state.particles + burstSparks(state.gutsX - 0.02f, state.gutsY - GUTS_STAND_HEIGHT * 0.5f, CrimsonGlow, 12),
        )
        return newState to EngineSoundEvent.DASH
    }

    fun onBlockChanged(state: GameUiState, held: Boolean): GameUiState {
        blockInputHeld = held
        if (state.screen != GameScreen.PLAYING) {
            return state.copy(isBlocking = false, blockHeldTime = 0f)
        }
        if (held) {
            if (state.guardBrokenTimer > 0f) {
                return state.copy(isBlocking = false)
            }
            if (!state.isBlocking) {
                return state.copy(
                    isBlocking = true,
                    blockHeldTime = 0f,
                    gutsAction = GutsAction.BLOCKING,
                )
            }
            return state
        } else {
            return state.copy(
                isBlocking = false,
                blockHeldTime = 0f,
            )
        }
    }

    fun updateLayoutWidth(state: GameUiState, isWideScreen: Boolean): GameUiState {
        val targetX = if (isWideScreen) 0.34f else 0.39f
        return if (abs(state.baseGutsX - targetX) > 0.001f) {
            state.copy(baseGutsX = targetX, gutsX = targetX)
        } else {
            state
        }
    }

    fun step(currentState: GameUiState, rawDt: Float): EngineStepResult {
        if (currentState.screen != GameScreen.PLAYING) {
            return EngineStepResult(currentState, emptyList())
        }

        val dt = rawDt.coerceIn(0.001f, 0.05f)
        val events = mutableListOf<EngineSoundEvent>()

        coyoteTimer = max(0f, coyoteTimer - dt)
        jumpBufferTimer = max(0f, jumpBufferTimer - dt)
        dropThroughTimer = max(0f, dropThroughTimer - dt)

        val dashTimer = max(0f, currentState.dashTimer - dt)
        val dashCooldown = max(0f, currentState.dashCooldown - dt)
        val vaultTimer = max(0f, currentState.vaultTimer - dt)
        val isDashing = dashTimer > 0f
        val autoBlockerRemainingSec = max(0f, currentState.autoBlockerRemainingSec - dt)
        val autoBlockerActive = autoBlockerRemainingSec > 0f

        val targetGutsX = if (isDashing) currentState.baseGutsX + 0.055f else currentState.baseGutsX
        val gutsX = currentState.gutsX + (targetGutsX - currentState.gutsX) * min(1f, dt * 14f)

        var gutsY = currentState.gutsY
        var gutsVy = currentState.gutsVy
        var jumpsUsed = currentState.jumpsUsed
        var isGrounded = currentState.isGrounded
        var onPlatform = currentState.onPlatform
        var slideTimer = if (slideInputHeld && isGrounded) {
            max(currentState.slideTimer, 0.16f)
        } else {
            max(0f, currentState.slideTimer - dt)
        }

        val dashSpeedBoost = if (isDashing) 1.48f else 1f
        val speedMult = (1f + (currentState.waveNumber - 1) * 0.09f + (currentState.currentPursuer.difficultyRank - 1) * 0.05f)
            .coerceAtMost(2.05f)
        val obstacleScrollSpeed = 0.44f * speedMult * dashSpeedBoost
        distanceAccumulator += dt * 16f * speedMult * dashSpeedBoost
        val addedMeters = distanceAccumulator.toInt()
        if (addedMeters > 0) distanceAccumulator -= addedMeters

        var score = currentState.score + addedMeters * 2
        val distanceMeters = currentState.distanceMeters + addedMeters

        // Scroll platforms, obstacles, and Crying Orbs together as cohesive routes!
        val platforms = currentState.platforms.mapNotNull { plat ->
            val nx = plat.x - obstacleScrollSpeed * dt
            if (nx + plat.width < -0.08f) null else plat.copy(x = nx)
        }.toMutableList()

        val obstacles = currentState.obstacles.mapNotNull { obs ->
            val nx = obs.x - obstacleScrollSpeed * dt
            if (nx + obs.width < -0.08f) null else obs.copy(x = nx)
        }.toMutableList()

        val orbs = currentState.orbs.mapNotNull { orb ->
            val nx = orb.x - obstacleScrollSpeed * dt
            if (nx < -0.08f) null else orb.copy(
                x = nx,
                phase = orb.phase + dt * 5f,
                y = orb.baseY + sin(orb.phase + dt * 5f) * 0.012f,
            )
        }.toMutableList()

        // Spawn Big Cohesive Parkour Routes instead of random scattered spikes!
        routeCooldown -= dt
        if (routeCooldown <= 0f) {
            val routeWidth = spawnParkourRoute(
                biome = currentState.currentBiome,
                platforms = platforms,
                obstacles = obstacles,
                orbs = orbs,
            )
            // Schedule next route once this route clears enough room
            val routeTravelSec = (routeWidth + 0.38f) / (0.44f * speedMult)
            routeCooldown = routeTravelSec.coerceIn(1.35f, 2.75f)
        }

        // Vertical jump/gravity & platform landing physics
        val prevY = gutsY
        val wasGrounded = isGrounded
        if (isDashing) {
            gutsVy = min(gutsVy + GRAVITY * 0.25f * dt, 0.12f)
            gutsY += gutsVy * dt
        } else if (!isGrounded || gutsY < GROUND_Y || gutsVy < 0f) {
            gutsVy += GRAVITY * dt
            gutsY += gutsVy * dt
        }

        var landedOnPlatform = false
        if (gutsVy >= 0f && dropThroughTimer <= 0f) {
            for (plat in platforms) {
                val withinX = gutsX + GUTS_WIDTH * 0.38f >= plat.x &&
                    gutsX - GUTS_WIDTH * 0.38f <= plat.x + plat.width
                if (withinX && prevY <= plat.y + 0.018f && gutsY >= plat.y) {
                    gutsY = plat.y
                    gutsVy = 0f
                    jumpsUsed = 0
                    isGrounded = true
                    onPlatform = true
                    landedOnPlatform = true
                    break
                }
            }
        }

        if (!landedOnPlatform) {
            if (gutsY >= GROUND_Y) {
                gutsY = GROUND_Y
                gutsVy = 0f
                jumpsUsed = 0
                isGrounded = true
                onPlatform = false
            } else {
                val stillOnPlat = onPlatform && dropThroughTimer <= 0f && platforms.any { plat ->
                    gutsX + GUTS_WIDTH * 0.38f >= plat.x &&
                        gutsX - GUTS_WIDTH * 0.38f <= plat.x + plat.width &&
                        abs(gutsY - plat.y) < 0.016f
                }
                if (!stillOnPlat) {
                    if (wasGrounded && gutsVy >= 0f) {
                        coyoteTimer = COYOTE_TIME_SEC
                    }
                    isGrounded = false
                    onPlatform = false
                }
            }
        }

        val particles = currentState.particles.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null
            else p.copy(
                x = p.x + p.vx * dt,
                y = p.y + p.vy * dt,
                vy = p.vy + 0.9f * dt,
                life = nl,
            )
        }.toMutableList()

        val callouts = currentState.callouts.mapNotNull { c ->
            val nl = c.life - dt
            if (nl <= 0f) null
            else c.copy(
                y = c.y - 0.08f * dt,
                life = nl,
            )
        }.toMutableList()

        if (!wasGrounded && isGrounded) {
            flipSpinVelocity = 0f
            if (divePending) {
                divePending = false
                slideTimer = max(slideTimer, 0.56f)
                particles += burstSparks(gutsX, gutsY, DragonSilver, 10)
            } else {
                particles += burstSparks(gutsX, gutsY, AshGrey, 5)
            }
            if (jumpBufferTimer > 0f) {
                jumpBufferTimer = 0f
                gutsVy = JUMP_VELOCITY
                jumpsUsed = 1
                isGrounded = false
                onPlatform = false
                slideTimer = 0f
                events += EngineSoundEvent.JUMP
            }
        }

        var flipAngleDeg = if (isGrounded) {
            flipSpinVelocity = 0f
            0f
        } else if (flipSpinVelocity > 0f) {
            val nextDeg = currentState.flipAngleDeg + flipSpinVelocity * dt
            if (nextDeg >= 360f) {
                flipSpinVelocity = 0f
                0f
            } else {
                nextDeg
            }
        } else {
            0f
        }

        var guardBrokenTimer = max(0f, currentState.guardBrokenTimer - dt)
        var isBlocking = currentState.isBlocking && blockInputHeld && guardBrokenTimer <= 0f
        var blockHeldTime = if (isBlocking) currentState.blockHeldTime + dt else 0f
        var guardStamina = currentState.guardStamina

        if (isBlocking) {
            guardStamina = max(0f, guardStamina - 0.22f * dt)
            if (guardStamina <= 0f) {
                isBlocking = false
                blockHeldTime = 0f
                guardBrokenTimer = 1.1f
            }
        } else {
            val regenRate = if (guardBrokenTimer > 0f) 0.28f else 0.44f
            guardStamina = min(1f, guardStamina + regenRate * dt)
            if (blockInputHeld && guardBrokenTimer <= 0f && guardStamina >= 0.25f) {
                isBlocking = true
                blockHeldTime = 0f
            }
        }

        val invulnTimer = max(0f, currentState.invulnTimer - dt)
        var pursuerStaggerTimer = max(0f, currentState.pursuerStaggerTimer - dt)
        var pursuerAttackFlash = max(0f, currentState.pursuerAttackFlash - dt)
        var screenShake = max(0f, currentState.screenShake - dt * 2.5f)
        var waveBannerTimer = max(0f, currentState.waveBannerTimer - dt)

        var currentPursuer = currentState.currentPursuer
        var waveNumber = currentState.waveNumber
        val waveDur = if (currentPursuer == PursuerType.GRIFFITH_FEMTO) WAVE_DURATION_SEC * 1.35f else WAVE_DURATION_SEC
        waveElapsedSec += dt
        val waveProgress = (waveElapsedSec / waveDur).coerceIn(0f, 1f)

        var currentBiome = currentState.currentBiome
        var previousBiome = currentState.previousBiome
        var biomeTransition = min(1f, currentState.biomeTransition + dt * 0.42f)

        if (distanceMeters >= nextBiomeThresholdMeters) {
            nextBiomeThresholdMeters += BIOME_DISTANCE_STEP
            val nextRealm = currentBiome.nextBiome()
            if (nextRealm != currentBiome) {
                previousBiome = currentBiome
                currentBiome = nextRealm
                biomeTransition = 0f
                callouts += FloatingCallout(
                    id = nextEntityId++,
                    text = nextRealm.title.uppercase(),
                    x = 0.5f,
                    y = 0.26f,
                    life = 2.0f,
                    maxLife = 2.0f,
                    color = nextRealm.rimColor,
                )
            }
        }

        // Pursuer fires projectiles from behind Guts
        val projectiles = currentState.projectiles.toMutableList()
        if (pursuerStaggerTimer <= 0f) {
            if (pendingBurstShots > 0) {
                pendingBurstTimer -= dt
                if (pendingBurstTimer <= 0f) {
                    projectiles += spawnProjectile(currentPursuer, gutsX, speedMult, forceAltLane = true)
                    pendingBurstShots--
                    pendingBurstTimer = if (currentPursuer == PursuerType.GRIFFITH_FEMTO) 0.34f else 0.44f
                    pursuerAttackFlash = 0.25f
                }
            } else {
                projectileCooldown -= dt
                if (projectileCooldown <= 0f) {
                    projectiles += spawnProjectile(currentPursuer, gutsX, speedMult, forceAltLane = false)
                    pursuerAttackFlash = 0.30f
                    if (random.nextFloat() < currentPursuer.burstChance) {
                        pendingBurstShots = if (currentPursuer == PursuerType.GRIFFITH_FEMTO && random.nextFloat() < 0.45f) 2 else 1
                        pendingBurstTimer = if (currentPursuer == PursuerType.GRIFFITH_FEMTO) 0.36f else 0.48f
                    }
                    val interval = (currentPursuer.baseShotIntervalSec / (0.85f + speedMult * 0.2f))
                        .coerceAtLeast(0.82f)
                    projectileCooldown = interval + random.nextFloat() * 0.45f
                }
            }
        }

        // Guts hitbox
        val isSliding = slideTimer > 0f && isGrounded
        val gutsHeight = if (isSliding) GUTS_SLIDE_HEIGHT else GUTS_STAND_HEIGHT
        val gutsLeft = gutsX - GUTS_WIDTH * 0.45f
        val gutsRight = gutsX + GUTS_WIDTH * 0.45f
        val gutsTop = gutsY - gutsHeight
        val gutsBottom = gutsY

        // Crying Orb pickup check!
        var cryingOrbs = currentState.cryingOrbs
        var runOrbsCollected = currentState.runOrbsCollected
        val remainingOrbs = mutableListOf<OrbEntity>()
        for (orb in orbs) {
            val orbHit = abs(orb.x - gutsX) <= GUTS_WIDTH * 0.95f &&
                orb.y >= gutsTop - 0.04f &&
                orb.y <= gutsBottom + 0.03f
            if (orbHit) {
                cryingOrbs += orb.value
                runOrbsCollected += orb.value
                score += 25 * orb.value
                events += EngineSoundEvent.ORB_PICKUP
                particles += burstSparks(orb.x, orb.y, CrimsonGlow, 8)
                particles += burstSparks(orb.x, orb.y, GoldBehelit, 4)
                callouts += FloatingCallout(
                    id = nextEntityId++,
                    text = "+${orb.value} CRYING ORB",
                    x = orb.x,
                    y = orb.y - 0.04f,
                    life = 0.7f,
                    maxLife = 0.7f,
                    color = CrimsonGlow,
                )
            } else {
                remainingOrbs += orb
            }
        }

        var health = currentState.health
        var newInvuln = invulnTimer
        var parriesCount = currentState.parriesCount
        var blocksCount = currentState.blocksCount
        var vaultsCount = currentState.vaultsCount
        var hitThisFrame = false

        // Obstacle collisions & pillar vaults
        for (i in obstacles.indices) {
            val obs = obstacles[i]
            val obsLeft = obs.x
            val obsRight = obs.x + obs.width
            val obsTop = obs.bottomY - obs.height
            val obsBottom = obs.bottomY

            val marginX = 0.008f
            val marginY = 0.012f
            val overlaps = gutsRight - marginX > obsLeft &&
                gutsLeft + marginX < obsRight &&
                gutsBottom - marginY > obsTop &&
                gutsTop + marginY < obsBottom

            if (overlaps) {
                if (isDashing && !obs.vaulted) {
                    obstacles[i] = obs.copy(vaulted = true)
                    score += 35
                    vaultsCount++
                    particles += burstSparks(obsLeft + obs.width * 0.5f, obsTop + 0.02f, DragonSilver, 10)
                } else if (!obs.vaulted && obs.kind == ObstacleKind.TOMBSTONE_PILLAR &&
                    gutsVy >= 0f && prevY <= obsTop + 0.04f
                ) {
                    obstacles[i] = obs.copy(vaulted = true)
                    gutsVy = JUMP_VELOCITY * 0.88f
                    jumpsUsed = 1
                    isGrounded = false
                    flipSpinVelocity = 960f
                    vaultsCount++
                    score += 50
                    events += EngineSoundEvent.VAULT
                    particles += burstSparks(gutsX, obsTop, GoldBehelit, 10)
                    callouts += FloatingCallout(
                        id = nextEntityId++,
                        text = "VAULT +50",
                        x = gutsX,
                        y = obsTop - 0.05f,
                        life = 0.75f,
                        maxLife = 0.75f,
                        color = GoldBehelit,
                    )
                } else if (!obs.vaulted && newInvuln <= 0f && !hitThisFrame) {
                    health = max(0, health - 1)
                    newInvuln = 1.15f
                    hitThisFrame = true
                    screenShake = 0.85f
                    events += EngineSoundEvent.HURT
                    particles += burstSparks(gutsX, gutsY - gutsHeight * 0.5f, CrimsonGlow, 14)
                    callouts += FloatingCallout(
                        id = nextEntityId++,
                        text = "-1 BRAND",
                        x = gutsX,
                        y = gutsTop - 0.03f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        color = CrimsonGlow,
                    )
                }
            }
        }

        // Update projectiles & check manual block / Auto-Blocker Aegis / direct hit
        val updatedProjectiles = mutableListOf<ProjectileEntity>()
        for (proj in projectiles) {
            val nextAge = proj.age + dt
            val nextX = proj.x + proj.vx * dt
            val waveOffset = if (proj.waveAmplitude > 0f) {
                sin(nextAge * proj.waveFrequency * 2f * PI.toFloat()) * proj.waveAmplitude
            } else 0f
            val nextY = (proj.baseY + proj.vy * nextAge + waveOffset).coerceIn(0.16f, GROUND_Y - 0.02f)
            val moved = proj.copy(x = nextX, y = nextY, age = nextAge)

            if (moved.reflected) {
                if (moved.x <= PURSUER_X + 0.06f) {
                    pursuerStaggerTimer = 0.95f
                    screenShake = max(screenShake, 0.65f)
                    score += 100
                    waveElapsedSec += 2.2f
                    particles += burstSparks(PURSUER_X + 0.04f, moved.y, GoldBehelit, 16)
                    callouts += FloatingCallout(
                        id = nextEntityId++,
                        text = "STAGGER! +100",
                        x = PURSUER_X + 0.07f,
                        y = moved.y - 0.05f,
                        life = 0.9f,
                        maxLife = 0.9f,
                        color = GoldBehelit,
                    )
                    continue
                }
                if (moved.x > -0.1f) updatedProjectiles += moved
                continue
            }

            if (moved.x > 1.15f) continue

            val blockReachLeft = gutsLeft - 0.052f
            val inGuardZone = moved.x + moved.radius >= blockReachLeft &&
                moved.x - moved.radius <= gutsRight + 0.015f &&
                moved.y + moved.radius >= gutsTop - 0.045f &&
                moved.y - moved.radius <= gutsBottom + 0.025f

            if (inGuardZone && (isBlocking || autoBlockerActive)) {
                val triggeredByAuto = !isBlocking && autoBlockerActive
                val isPerfectParry = triggeredByAuto || blockHeldTime <= PARRY_WINDOW_SEC
                if (isPerfectParry) {
                    parriesCount++
                    score += if (triggeredByAuto) 120 else 150
                    if (!triggeredByAuto) {
                        guardStamina = min(1f, guardStamina + 0.22f)
                    }
                    screenShake = max(screenShake, 0.65f)
                    events += EngineSoundEvent.PARRY
                    particles += burstSparks(blockReachLeft + 0.02f, moved.y, DragonSilver, 16)
                    particles += burstSparks(blockReachLeft + 0.02f, moved.y, GoldBehelit, 8)
                    callouts += FloatingCallout(
                        id = nextEntityId++,
                        text = if (triggeredByAuto) "AEGIS AUTO-PARRY!" else "CLANG! PARRY +150",
                        x = gutsX - 0.02f,
                        y = gutsTop - 0.04f,
                        life = 0.9f,
                        maxLife = 0.9f,
                        color = GoldBehelit,
                    )
                    updatedProjectiles += moved.copy(
                        vx = -abs(moved.vx) * 2.15f,
                        vy = 0f,
                        baseY = moved.y,
                        age = 0f,
                        waveAmplitude = 0f,
                        reflected = true,
                    )
                } else {
                    blocksCount++
                    score += 45
                    guardStamina = max(0f, guardStamina - 0.14f)
                    screenShake = max(screenShake, 0.28f)
                    events += EngineSoundEvent.BLOCK
                    particles += burstSparks(blockReachLeft + 0.02f, moved.y, DragonSilver, 10)
                    callouts += FloatingCallout(
                        id = nextEntityId++,
                        text = "BLOCKED +45",
                        x = gutsX - 0.02f,
                        y = gutsTop - 0.03f,
                        life = 0.75f,
                        maxLife = 0.75f,
                        color = DragonSilver,
                    )
                }
                continue
            }

            val directHit = !isDashing &&
                moved.x + moved.radius * 0.75f >= gutsLeft + 0.008f &&
                moved.x - moved.radius * 0.75f <= gutsRight - 0.008f &&
                moved.y + moved.radius * 0.75f >= gutsTop + 0.012f &&
                moved.y - moved.radius * 0.75f <= gutsBottom - 0.01f

            if (directHit) {
                if (newInvuln <= 0f && !hitThisFrame) {
                    health = max(0, health - 1)
                    newInvuln = 1.15f
                    hitThisFrame = true
                    screenShake = 0.9f
                    events += EngineSoundEvent.HURT
                    particles += burstSparks(gutsX, moved.y, CrimsonGlow, 15)
                    callouts += FloatingCallout(
                        id = nextEntityId++,
                        text = "STRUCK! -1",
                        x = gutsX,
                        y = gutsTop - 0.04f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        color = CrimsonGlow,
                    )
                }
                continue
            }

            updatedProjectiles += moved
        }

        if (waveElapsedSec >= waveDur && health > 0) {
            waveElapsedSec = 0f
            waveNumber++
            currentPursuer = currentPursuer.nextPursuer()
            waveBannerTimer = 2.6f
            pendingBurstShots = 0
            projectileCooldown = 1.45f
            events += EngineSoundEvent.WAVE_CHANGE
            score += 200
            updatedProjectiles.removeAll { !it.reflected }

            val targetBiome = WorldBiome.forPursuerAndWave(currentPursuer, waveNumber)
            if (targetBiome != currentBiome) {
                previousBiome = currentBiome
                currentBiome = targetBiome
                biomeTransition = 0f
            }

            if (health < currentState.maxHealth && waveNumber % 2 == 1) {
                health++
                callouts += FloatingCallout(
                    id = nextEntityId++,
                    text = "ASTRAL MEND +1",
                    x = gutsX,
                    y = gutsTop - 0.06f,
                    life = 1.1f,
                    maxLife = 1.1f,
                    color = FemtoGlow,
                )
            }
        }

        val action = when {
            newInvuln > 0.9f -> GutsAction.HURT
            isDashing -> GutsAction.DASHING
            isBlocking -> GutsAction.BLOCKING
            vaultTimer > 0f -> GutsAction.VAULTING
            isSliding -> GutsAction.SLIDING
            !isGrounded -> GutsAction.JUMPING
            else -> GutsAction.RUNNING
        }

        val afterimages = currentState.afterimages.mapNotNull { ghost ->
            val nl = ghost.life - dt
            if (nl <= 0f) null
            else ghost.copy(
                x = ghost.x - obstacleScrollSpeed * dt * 0.75f,
                life = nl,
            )
        }.toMutableList()

        if (isDashing || vaultTimer > 0f || flipSpinVelocity > 0f) {
            afterimageSpawnAccum += dt
            if (afterimageSpawnAccum >= 0.032f) {
                afterimageSpawnAccum = 0f
                afterimages += AfterimageGhost(
                    x = gutsX,
                    y = gutsY,
                    action = action,
                    flipAngleDeg = flipAngleDeg,
                    life = 0.22f,
                    maxLife = 0.22f,
                    tint = if (isDashing) currentState.selectedGutsSkin.cloakAccent else currentState.selectedGutsSkin.swordBlade,
                )
            }
        } else {
            afterimageSpawnAccum = 0f
        }

        val ambientMotes = currentState.ambientMotes.map { mote ->
            var nx = mote.x + (mote.vx - obstacleScrollSpeed * 0.35f) * dt
            var ny = mote.y + mote.vy * dt
            if (nx < -0.04f) nx += 1.08f
            if (ny < 0.04f) ny = GROUND_Y - 0.03f
            if (ny > GROUND_Y) ny = 0.08f
            mote.copy(x = nx, y = ny, phase = mote.phase + dt * 2.5f)
        }

        val isGameOver = health <= 0
        val nextScreen = if (isGameOver) GameScreen.GAME_OVER else currentState.screen
        val newHighScore = max(currentState.highScore, score)
        val newBestDist = max(currentState.bestDistanceMeters, distanceMeters)

        val nextState = currentState.copy(
            screen = nextScreen,
            currentPursuer = currentPursuer,
            currentBiome = currentBiome,
            previousBiome = previousBiome,
            biomeTransition = biomeTransition,
            waveNumber = waveNumber,
            waveProgress = if (waveElapsedSec == 0f) 0f else waveProgress,
            waveBannerTimer = waveBannerTimer,
            score = score,
            distanceMeters = distanceMeters,
            parriesCount = parriesCount,
            blocksCount = blocksCount,
            vaultsCount = vaultsCount,
            cryingOrbs = cryingOrbs,
            runOrbsCollected = runOrbsCollected,
            autoBlockerRemainingSec = autoBlockerRemainingSec,
            health = health,
            guardStamina = guardStamina,
            guardBrokenTimer = guardBrokenTimer,
            isBlocking = isBlocking,
            blockHeldTime = blockHeldTime,
            gutsAction = action,
            gutsX = gutsX,
            gutsY = gutsY,
            gutsVy = gutsVy,
            jumpsUsed = jumpsUsed,
            slideTimer = slideTimer,
            dashTimer = dashTimer,
            dashCooldown = dashCooldown,
            vaultTimer = vaultTimer,
            flipAngleDeg = flipAngleDeg,
            isGrounded = isGrounded,
            onPlatform = onPlatform,
            invulnTimer = newInvuln,
            pursuerStaggerTimer = pursuerStaggerTimer,
            pursuerAttackFlash = pursuerAttackFlash,
            screenShake = screenShake,
            runCycle = currentState.runCycle + dt * 11f * speedMult * dashSpeedBoost,
            worldScroll = currentState.worldScroll + obstacleScrollSpeed * dt,
            speedMultiplier = speedMult,
            obstacles = obstacles,
            platforms = platforms,
            orbs = remainingOrbs,
            projectiles = updatedProjectiles,
            particles = particles,
            afterimages = afterimages,
            ambientMotes = ambientMotes,
            callouts = callouts,
            highScore = newHighScore,
            bestDistanceMeters = newBestDist,
        )

        return EngineStepResult(
            state = nextState,
            events = events,
            gameOverJustTriggered = isGameOver,
        )
    }

    /**
     * Spawns a cohesive multi-object "Big Route" matched to the current biome (plants, briars,
     * ruins, bridges, canopies, and Crying Orb trails) rather than isolated random spikes.
     * Returns the normalized horizontal width of the route.
     */
    private fun spawnParkourRoute(
        biome: WorldBiome,
        platforms: MutableList<PlatformEntity>,
        obstacles: MutableList<ObstacleEntity>,
        orbs: MutableList<OrbEntity>,
    ): Float {
        val startX = 1.08f
        val platKind = when (biome) {
            WorldBiome.TOWER_OF_CONVICTION -> PlatformKind.IRON_CATWALK
            WorldBiome.CRYSTAL_DRAGON_KEEP, WorldBiome.ECLIPSE_ABYSS -> PlatformKind.CRYSTAL_BRIDGE
            else -> PlatformKind.RUIN_LEDGE
        }
        val pattern = routeIndex % 5
        routeIndex++

        return when (pattern) {
            // Route 1: Overpass Bridge above a dense ground Briar/Sword Patch + Orbs across top
            0 -> {
                platforms += PlatformEntity(
                    id = nextEntityId++,
                    kind = platKind,
                    x = startX + 0.04f,
                    y = GROUND_Y - 0.145f,
                    width = 0.28f,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.IRON_SPIKES,
                    x = startX + 0.14f,
                    width = 0.068f,
                    bottomY = GROUND_Y,
                    height = 0.085f,
                    biome = biome,
                )
                for (i in 0..2) {
                    val ox = startX + 0.09f + i * 0.09f
                    val oy = GROUND_Y - 0.21f
                    orbs += OrbEntity(id = nextEntityId++, x = ox, y = oy, baseY = oy, phase = i * 0.9f)
                }
                0.42f
            }

            // Route 2: Double-Deck Stairway Climb over a Root Stump / Monument & Canopy Tunnel
            1 -> {
                platforms += PlatformEntity(
                    id = nextEntityId++,
                    kind = platKind,
                    x = startX,
                    y = GROUND_Y - 0.135f,
                    width = 0.18f,
                )
                platforms += PlatformEntity(
                    id = nextEntityId++,
                    kind = platKind,
                    x = startX + 0.22f,
                    y = GROUND_Y - 0.23f,
                    width = 0.24f,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.TOMBSTONE_PILLAR,
                    x = startX + 0.19f,
                    width = 0.052f,
                    bottomY = GROUND_Y,
                    height = 0.112f,
                    biome = biome,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.HANGING_CHAINS,
                    x = startX + 0.34f,
                    width = 0.072f,
                    bottomY = GROUND_Y - GUTS_SLIDE_HEIGHT - 0.018f,
                    height = 0.28f,
                    biome = biome,
                )
                for (i in 0..3) {
                    val ox = startX + 0.25f + i * 0.065f
                    val oy = GROUND_Y - 0.295f
                    orbs += OrbEntity(id = nextEntityId++, x = ox, y = oy, baseY = oy, phase = i * 0.7f)
                }
                0.56f
            }

            // Route 3: Low Hanging Vine/Arch Tunnel -> Slide under for Orbs, then Vault Monument onto Ledge
            2 -> {
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.HANGING_CHAINS,
                    x = startX,
                    width = 0.076f,
                    bottomY = GROUND_Y - GUTS_SLIDE_HEIGHT - 0.018f,
                    height = 0.28f,
                    biome = biome,
                )
                orbs += OrbEntity(
                    id = nextEntityId++,
                    x = startX + 0.035f,
                    y = GROUND_Y - 0.045f,
                    baseY = GROUND_Y - 0.045f,
                    phase = 0.2f,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.TOMBSTONE_PILLAR,
                    x = startX + 0.22f,
                    width = 0.050f,
                    bottomY = GROUND_Y,
                    height = 0.112f,
                    biome = biome,
                )
                platforms += PlatformEntity(
                    id = nextEntityId++,
                    kind = platKind,
                    x = startX + 0.31f,
                    y = GROUND_Y - 0.165f,
                    width = 0.22f,
                )
                orbs += OrbEntity(
                    id = nextEntityId++,
                    x = startX + 0.245f,
                    y = GROUND_Y - 0.19f,
                    baseY = GROUND_Y - 0.19f,
                    phase = 1.1f,
                )
                orbs += OrbEntity(
                    id = nextEntityId++,
                    x = startX + 0.42f,
                    y = GROUND_Y - 0.23f,
                    baseY = GROUND_Y - 0.23f,
                    phase = 2.0f,
                )
                0.60f
            }

            // Route 4: Twin Stepping Pillars + High Crystal/Stone Span
            3 -> {
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.TOMBSTONE_PILLAR,
                    x = startX,
                    width = 0.048f,
                    bottomY = GROUND_Y,
                    height = 0.11f,
                    biome = biome,
                )
                platforms += PlatformEntity(
                    id = nextEntityId++,
                    kind = platKind,
                    x = startX + 0.13f,
                    y = GROUND_Y - 0.175f,
                    width = 0.22f,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.IRON_SPIKES,
                    x = startX + 0.22f,
                    width = 0.064f,
                    bottomY = GROUND_Y,
                    height = 0.084f,
                    biome = biome,
                )
                orbs += OrbEntity(
                    id = nextEntityId++,
                    x = startX + 0.18f,
                    y = GROUND_Y - 0.24f,
                    baseY = GROUND_Y - 0.24f,
                    phase = 0.4f,
                )
                orbs += OrbEntity(
                    id = nextEntityId++,
                    x = startX + 0.29f,
                    y = GROUND_Y - 0.24f,
                    baseY = GROUND_Y - 0.24f,
                    phase = 1.3f,
                )
                0.46f
            }

            // Route 5: High-Low Split Route (Ground Thorn Briar + Overhead Hanging Vines + High Bridge)
            else -> {
                platforms += PlatformEntity(
                    id = nextEntityId++,
                    kind = platKind,
                    x = startX + 0.03f,
                    y = GROUND_Y - 0.155f,
                    width = 0.30f,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.IRON_SPIKES,
                    x = startX + 0.04f,
                    width = 0.060f,
                    bottomY = GROUND_Y,
                    height = 0.082f,
                    biome = biome,
                )
                obstacles += ObstacleEntity(
                    id = nextEntityId++,
                    kind = ObstacleKind.HANGING_CHAINS,
                    x = startX + 0.24f,
                    width = 0.068f,
                    bottomY = GROUND_Y - GUTS_SLIDE_HEIGHT - 0.018f,
                    height = 0.28f,
                    biome = biome,
                )
                for (i in 0..2) {
                    val ox = startX + 0.09f + i * 0.095f
                    val oy = GROUND_Y - 0.22f
                    orbs += OrbEntity(id = nextEntityId++, x = ox, y = oy, baseY = oy, phase = i * 0.8f)
                }
                0.46f
            }
        }
    }

    private fun createInitialMotes(): List<AmbientMote> {
        return List(26) {
            AmbientMote(
                x = random.nextFloat(),
                y = 0.08f + random.nextFloat() * (GROUND_Y - 0.12f),
                vx = -0.02f - random.nextFloat() * 0.06f,
                vy = -0.02f - random.nextFloat() * 0.04f,
                size = 2f + random.nextFloat() * 3.5f,
                alpha = 0.25f + random.nextFloat() * 0.55f,
                phase = random.nextFloat() * 6.28f,
            )
        }
    }

    private fun spawnProjectile(
        pursuer: PursuerType,
        gutsX: Float,
        speedMult: Float,
        forceAltLane: Boolean,
    ): ProjectileEntity {
        val travelDist = (gutsX - PURSUER_X).coerceAtLeast(0.18f)
        val flightSec = (pursuer.projectileFlightSec / (0.88f + (speedMult - 1f) * 0.25f)).coerceAtLeast(0.48f)
        val vx = travelDist / flightSec

        val lane = when {
            forceAltLane -> if (random.nextBoolean()) ShotLane.MID else ShotLane.HIGH
            pursuer == PursuerType.APOSTLE_HOUND -> if (random.nextFloat() < 0.65f) ShotLane.LOW else ShotLane.MID
            pursuer == PursuerType.QLIPHOTH_TROLL -> if (random.nextBoolean()) ShotLane.MID else ShotLane.LOW
            else -> ShotLane.entries[random.nextInt(ShotLane.entries.size)]
        }

        val startY = when (lane) {
            ShotLane.LOW -> GROUND_Y - 0.055f
            ShotLane.MID -> GROUND_Y - 0.115f
            ShotLane.HIGH -> GROUND_Y - 0.165f
        }

        val kind = when (pursuer) {
            PursuerType.APOSTLE_HOUND -> ProjectileKind.SHADOW_FANG
            PursuerType.QLIPHOTH_TROLL -> ProjectileKind.BILE_BOULDER
            PursuerType.SNAKE_BARON -> ProjectileKind.VENOM_SPINE
            PursuerType.NOSFERATU_ZODD -> ProjectileKind.ZODD_CRESCENT
            PursuerType.GRUNBELD -> ProjectileKind.DRAGONFIRE_ORB
            PursuerType.GRIFFITH_FEMTO -> if (random.nextFloat() < 0.48f) {
                ProjectileKind.FEMTO_GRAVITY_ORB
            } else {
                ProjectileKind.FEMTO_SPEAR
            }
        }

        val waveAmp = when (kind) {
            ProjectileKind.FEMTO_GRAVITY_ORB -> 0.042f
            ProjectileKind.BILE_BOULDER -> 0.025f
            else -> 0f
        }
        val waveFreq = when (kind) {
            ProjectileKind.FEMTO_GRAVITY_ORB -> 2.1f
            ProjectileKind.BILE_BOULDER -> 0.9f
            else -> 0f
        }

        return ProjectileEntity(
            id = nextEntityId++,
            kind = kind,
            lane = lane,
            x = PURSUER_X + 0.04f,
            y = startY,
            baseY = startY,
            vx = vx,
            radius = if (kind == ProjectileKind.ZODD_CRESCENT || kind == ProjectileKind.DRAGONFIRE_ORB) 0.026f else 0.021f,
            waveAmplitude = waveAmp,
            waveFrequency = waveFreq,
        )
    }

    private fun burstSparks(x: Float, y: Float, color: Color, count: Int): List<SparkParticle> {
        return List(count) {
            val angle = random.nextFloat() * 2f * PI.toFloat()
            val speed = 0.16f + random.nextFloat() * 0.45f
            val life = 0.25f + random.nextFloat() * 0.30f
            SparkParticle(
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 0.15f,
                life = life,
                maxLife = life,
                color = color,
                size = 3f + random.nextFloat() * 4.5f,
            )
        }
    }
}
