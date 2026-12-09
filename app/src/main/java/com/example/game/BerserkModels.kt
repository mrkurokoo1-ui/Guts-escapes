package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonFire
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit

enum class PursuerType(
    val displayName: String,
    val subtitle: String,
    val attackName: String,
    val description: String,
    val difficultyRank: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val baseShotIntervalSec: Float,
    val projectileFlightSec: Float,
    val burstChance: Float,
) {
    APOSTLE_HOUND(
        displayName = "Demon Hound",
        subtitle = "Night Beast of the Brand",
        attackName = "Shadow Fang Bolt",
        description = "Relentless crimson-eyed hellhound that lunges through the mist firing jagged fang bolts.",
        difficultyRank = 1,
        accentColor = CrimsonGlow,
        secondaryColor = CrimsonBlood,
        baseShotIntervalSec = 2.65f,
        projectileFlightSec = 1.25f,
        burstChance = 0.0f,
    ),
    QLIPHOTH_TROLL(
        displayName = "Qliphoth Troll",
        subtitle = "Spawn of the Astral Mire",
        attackName = "Cursed Bile Boulder",
        description = "Hulking cavern fiend hurling heavy arcing boulders and toxic mire blasts from behind.",
        difficultyRank = 2,
        accentColor = GoldBehelit,
        secondaryColor = EmeraldVenom,
        baseShotIntervalSec = 2.35f,
        projectileFlightSec = 1.15f,
        burstChance = 0.15f,
    ),
    SNAKE_BARON(
        displayName = "Snake Baron",
        subtitle = "Armored Serpent Apostle",
        attackName = "Venom Spine Lance",
        description = "Sadistic serpentine apostle striking at both high and low heights with swift poison spines.",
        difficultyRank = 3,
        accentColor = EmeraldVenom,
        secondaryColor = GoldBehelit,
        baseShotIntervalSec = 2.05f,
        projectileFlightSec = 1.02f,
        burstChance = 0.28f,
    ),
    NOSFERATU_ZODD(
        displayName = "Nosferatu Zodd",
        subtitle = "The Immortal Winged Beast",
        attackName = "Abyssal Blade Crescent",
        description = "Colossal horned warrior of legend unleashing roaring shockwave crescents at high speed.",
        difficultyRank = 4,
        accentColor = CrimsonGlow,
        secondaryColor = DragonSilver,
        baseShotIntervalSec = 1.75f,
        projectileFlightSec = 0.90f,
        burstChance = 0.42f,
    ),
    GRUNBELD(
        displayName = "Grunbeld",
        subtitle = "Corundum Flame Dragon",
        attackName = "Dragonfire Meteor",
        description = "Towering crystal-armored draconic knight raining searing magma orbs behind the Black Swordsman.",
        difficultyRank = 5,
        accentColor = DragonFire,
        secondaryColor = CrimsonGlow,
        baseShotIntervalSec = 1.50f,
        projectileFlightSec = 0.80f,
        burstChance = 0.55f,
    ),
    GRIFFITH_FEMTO(
        displayName = "Griffith · Femto",
        subtitle = "Winged Hawk of Darkness",
        attackName = "Eclipse Gravity Spear",
        description = "The hardest pursuer. Commands spatial distortion spears, rapid feather volleys, and gravity orbs.",
        difficultyRank = 6,
        accentColor = FemtoGlow,
        secondaryColor = FemtoViolet,
        baseShotIntervalSec = 1.18f,
        projectileFlightSec = 0.66f,
        burstChance = 0.78f,
    );

    fun nextPursuer(): PursuerType {
        val all = entries
        val idx = all.indexOf(this)
        return all[(idx + 1) % all.size]
    }
}

enum class WorldBiome(
    val title: String,
    val subtitle: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyHorizon: Color,
    val coronaColor: Color,
    val farSilhouetteColor: Color,
    val midSilhouetteColor: Color,
    val groundTop: Color,
    val groundBottom: Color,
    val rimColor: Color,
    val mistColor: Color,
    val moteColor: Color,
) {
    CURSED_MOOR(
        title = "Hill of Swords",
        subtitle = "Blood-soaked battlefield beneath the crimson Eclipse",
        skyTop = Color(0xFF0A0509),
        skyMid = Color(0xFF280812),
        skyHorizon = Color(0xFF5A111D),
        coronaColor = CrimsonGlow,
        farSilhouetteColor = Color(0xFF190A10),
        midSilhouetteColor = Color(0xFF27141C),
        groundTop = Color(0xFF1C131A),
        groundBottom = Color(0xFF090609),
        rimColor = CrimsonBlood,
        mistColor = Color(0xFF6B1422),
        moteColor = CrimsonGlow,
    ),
    ASTRAL_MIRE(
        title = "Qliphoth Mire",
        subtitle = "Twisted astral swamp choked with toxic spores",
        skyTop = Color(0xFF070C0A),
        skyMid = Color(0xFF13261C),
        skyHorizon = Color(0xFF274A32),
        coronaColor = EmeraldVenom,
        farSilhouetteColor = Color(0xFF0E1B14),
        midSilhouetteColor = Color(0xFF1A2D20),
        groundTop = Color(0xFF162019),
        groundBottom = Color(0xFF070B08),
        rimColor = EmeraldVenom,
        mistColor = Color(0xFF285C3A),
        moteColor = Color(0xFF7BFF9C),
    ),
    TOWER_OF_CONVICTION(
        title = "Tower of Conviction",
        subtitle = "Ashen cathedral ruins & iron gibbets at dusk",
        skyTop = Color(0xFF0C080A),
        skyMid = Color(0xFF2B1B14),
        skyHorizon = Color(0xFF5E341D),
        coronaColor = GoldBehelit,
        farSilhouetteColor = Color(0xFF1B1211),
        midSilhouetteColor = Color(0xFF2A1D19),
        groundTop = Color(0xFF211A18),
        groundBottom = Color(0xFF0B0808),
        rimColor = GoldBehelit,
        mistColor = Color(0xFF6E4120),
        moteColor = GoldBehelit,
    ),
    CRYSTAL_DRAGON_KEEP(
        title = "Corundum Caldera",
        subtitle = "Scorched basalt crags & glowing dragon-flame veins",
        skyTop = Color(0xFF110606),
        skyMid = Color(0xFF39100B),
        skyHorizon = Color(0xFF7A2411),
        coronaColor = DragonFire,
        farSilhouetteColor = Color(0xFF210B0A),
        midSilhouetteColor = Color(0xFF331411),
        groundTop = Color(0xFF231312),
        groundBottom = Color(0xFF0B0505),
        rimColor = DragonFire,
        mistColor = Color(0xFF8C2D14),
        moteColor = Color(0xFFFFA14A),
    ),
    ECLIPSE_ABYSS(
        title = "Abyssal Eclipse",
        subtitle = "Astral nexus where the God Hand's shadow looms",
        skyTop = Color(0xFF090415),
        skyMid = Color(0xFF1E0D38),
        skyHorizon = Color(0xFF421A63),
        coronaColor = FemtoViolet,
        farSilhouetteColor = Color(0xFF140A24),
        midSilhouetteColor = Color(0xFF221339),
        groundTop = Color(0xFF191126),
        groundBottom = Color(0xFF07040C),
        rimColor = FemtoGlow,
        mistColor = Color(0xFF532480),
        moteColor = FemtoGlow,
    );

    fun nextBiome(): WorldBiome {
        val all = entries
        val idx = all.indexOf(this)
        return all[(idx + 1) % all.size]
    }

    companion object {
        fun forPursuerAndWave(pursuer: PursuerType, waveNumber: Int): WorldBiome {
            return when {
                pursuer == PursuerType.GRIFFITH_FEMTO -> ECLIPSE_ABYSS
                pursuer == PursuerType.GRUNBELD -> CRYSTAL_DRAGON_KEEP
                pursuer == PursuerType.QLIPHOTH_TROLL -> ASTRAL_MIRE
                else -> entries[(waveNumber - 1) % entries.size]
            }
        }
    }
}

enum class GameScreen {
    TITLE,
    PLAYING,
    PAUSED,
    GAME_OVER,
    BESTIARY,
}

enum class GutsAction {
    RUNNING,
    JUMPING,
    SLIDING,
    BLOCKING,
    DASHING,
    VAULTING,
    HURT,
}

enum class ObstacleKind {
    IRON_SPIKES,      // Low sharp barrier -> Jump over or Dash through
    TOMBSTONE_PILLAR, // Taller carved ruin -> Jump over / Vault off top edge
    HANGING_CHAINS,   // Overhead spiked chains / skull cage -> Slide under
}

data class ObstacleEntity(
    val id: Long,
    val kind: ObstacleKind,
    val x: Float,      // Normalized screen X (0..1+)
    val width: Float,
    val bottomY: Float, // Ground = 0.76f; hanging chains sit above Guts' slide height
    val height: Float,
    val vaulted: Boolean = false,
)

enum class PlatformKind {
    RUIN_LEDGE,
    IRON_CATWALK,
    CRYSTAL_BRIDGE,
}

data class PlatformEntity(
    val id: Long,
    val kind: PlatformKind,
    val x: Float,
    val y: Float, // Top surface Y in normalized screen coordinates
    val width: Float,
    val thickness: Float = 0.026f,
)

enum class ProjectileKind {
    SHADOW_FANG,
    BILE_BOULDER,
    VENOM_SPINE,
    ZODD_CRESCENT,
    DRAGONFIRE_ORB,
    FEMTO_SPEAR,
    FEMTO_GRAVITY_ORB,
}

enum class ShotLane {
    LOW,   // Hits standing/sliding -> Jump or Block!
    MID,   // Hits standing/jumping -> Block or Slide!
    HIGH,  // Hits jumping/tall standing -> Slide or Block!
}

data class ProjectileEntity(
    val id: Long,
    val kind: ProjectileKind,
    val lane: ShotLane,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val vx: Float,          // Positive when fired from pursuer behind -> right toward Guts; negative if parried back!
    val vy: Float = 0f,
    val radius: Float,
    val age: Float = 0f,
    val reflected: Boolean = false,
    val waveAmplitude: Float = 0f,
    val waveFrequency: Float = 0f,
)

data class SparkParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
    val size: Float,
)

data class AfterimageGhost(
    val x: Float,
    val y: Float,
    val action: GutsAction,
    val flipAngleDeg: Float,
    val life: Float,
    val maxLife: Float,
    val tint: Color,
)

data class AmbientMote(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val alpha: Float,
    val phase: Float,
)

data class FloatingCallout(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
)

data class GameUiState(
    val screen: GameScreen = GameScreen.TITLE,
    val startingPursuer: PursuerType = PursuerType.APOSTLE_HOUND,
    val currentPursuer: PursuerType = PursuerType.APOSTLE_HOUND,
    val currentBiome: WorldBiome = WorldBiome.CURSED_MOOR,
    val previousBiome: WorldBiome = WorldBiome.CURSED_MOOR,
    val biomeTransition: Float = 1f,
    val waveNumber: Int = 1,
    val waveProgress: Float = 0f,
    val waveBannerTimer: Float = 0f,
    val score: Int = 0,
    val distanceMeters: Int = 0,
    val parriesCount: Int = 0,
    val blocksCount: Int = 0,
    val vaultsCount: Int = 0,
    val health: Int = 3,
    val maxHealth: Int = 3,
    val guardStamina: Float = 1f,
    val guardBrokenTimer: Float = 0f,
    val isBlocking: Boolean = false,
    val blockHeldTime: Float = 0f,
    val gutsAction: GutsAction = GutsAction.RUNNING,
    val gutsX: Float = 0.36f,
    val baseGutsX: Float = 0.36f,
    val gutsY: Float = 0.76f,        // Bottom feet Y in normalized coords
    val gutsVy: Float = 0f,
    val jumpsUsed: Int = 0,
    val slideTimer: Float = 0f,
    val dashTimer: Float = 0f,
    val dashCooldown: Float = 0f,
    val vaultTimer: Float = 0f,
    val flipAngleDeg: Float = 0f,
    val isGrounded: Boolean = true,
    val onPlatform: Boolean = false,
    val invulnTimer: Float = 0f,
    val pursuerStaggerTimer: Float = 0f,
    val pursuerAttackFlash: Float = 0f,
    val screenShake: Float = 0f,
    val runCycle: Float = 0f,
    val worldScroll: Float = 0f,
    val speedMultiplier: Float = 1f,
    val obstacles: List<ObstacleEntity> = emptyList(),
    val platforms: List<PlatformEntity> = emptyList(),
    val projectiles: List<ProjectileEntity> = emptyList(),
    val particles: List<SparkParticle> = emptyList(),
    val afterimages: List<AfterimageGhost> = emptyList(),
    val ambientMotes: List<AmbientMote> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val highScore: Int = 0,
    val bestDistanceMeters: Int = 0,
    val totalParries: Int = 0,
    val soundEnabled: Boolean = true,
)
