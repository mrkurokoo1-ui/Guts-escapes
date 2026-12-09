package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonFire
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit

enum class GutsSkin(
    val displayName: String,
    val description: String,
    val orbCost: Int,
    val cloakDark: Color,
    val cloakAccent: Color,
    val armorLight: Color,
    val armorDark: Color,
    val swordBlade: Color,
    val eyeColor: Color,
    val visorHelm: Boolean = false,
) {
    BLACK_SWORDSMAN(
        displayName = "Black Swordsman",
        description = "Iconic dark cloak, iron prosthetic & steel Dragonslayer.",
        orbCost = 0,
        cloakDark = Color(0xFF15121B),
        cloakAccent = CrimsonBlood,
        armorLight = Color(0xFF565E6D),
        armorDark = Color(0xFF23222E),
        swordBlade = DragonSilver,
        eyeColor = CrimsonGlow,
    ),
    GOLDEN_AGE_RAIDER(
        displayName = "Hawk Raider",
        description = "Crimson-plumed silver steel from the Band of the Hawk.",
        orbCost = 15,
        cloakDark = Color(0xFF5A101B),
        cloakAccent = GoldBehelit,
        armorLight = Color(0xFFBCC7D6),
        armorDark = Color(0xFF4B5566),
        swordBlade = Color(0xFFE5ECF5),
        eyeColor = GoldBehelit,
    ),
    BERSERKER_ARMOR(
        displayName = "Berserker Armor",
        description = "Cursed beast-helm armor forged in abyssal iron & blood.",
        orbCost = 30,
        cloakDark = Color(0xFF0B090F),
        cloakAccent = CrimsonGlow,
        armorLight = Color(0xFF393446),
        armorDark = Color(0xFF14111A),
        swordBlade = Color(0xFF8B9BB0),
        eyeColor = CrimsonGlow,
        visorHelm = true,
    ),
    ASTRAL_MOONLIGHT(
        displayName = "Astral Moonlight",
        description = "Luminous silver-violet armor blessed by astral spirits.",
        orbCost = 45,
        cloakDark = Color(0xFF1E173B),
        cloakAccent = FemtoGlow,
        armorLight = Color(0xFFD5E1F5),
        armorDark = Color(0xFF474E78),
        swordBlade = FemtoGlow,
        eyeColor = Color(0xFF8DF5FF),
    ),
}

enum class MonsterSkin(
    val displayName: String,
    val description: String,
    val orbCost: Int,
    val primaryTint: Color?,
    val accentOverride: Color?,
) {
    ECLIPSE_CLASSIC(
        displayName = "Eclipse Classic",
        description = "Original cursed nightmare palettes of every apostle.",
        orbCost = 0,
        primaryTint = null,
        accentOverride = null,
    ),
    CRIMSON_BLOODMOON(
        displayName = "Blood Moon",
        description = "Drenches every pursuing fiend in pulsing crimson fury.",
        orbCost = 15,
        primaryTint = Color(0xFF5E101E),
        accentOverride = CrimsonGlow,
    ),
    ABYSSAL_VOID(
        displayName = "Astral Void",
        description = "Phantasmal indigo & violet shadow-forged apostles.",
        orbCost = 30,
        primaryTint = Color(0xFF2B164E),
        accentOverride = FemtoGlow,
    ),
    GILDED_BEHELIT(
        displayName = "Gilded Behelit",
        description = "Mythic gold-and-ivory sovereign apostle armor.",
        orbCost = 45,
        primaryTint = Color(0xFF6B4C18),
        accentOverride = GoldBehelit,
    ),
}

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
        subtitle = "Plant-choked battlefield beneath the crimson Eclipse",
        skyTop = Color(0xFF0A0509),
        skyMid = Color(0xFF280812),
        skyHorizon = Color(0xFF5A111D),
        coronaColor = CrimsonGlow,
        farSilhouetteColor = Color(0xFF190A10),
        midSilhouetteColor = Color(0xFF27141C),
        groundTop = Color(0xFF22161E),
        groundBottom = Color(0xFF0A060A),
        rimColor = CrimsonBlood,
        mistColor = Color(0xFF6B1422),
        moteColor = CrimsonGlow,
    ),
    ASTRAL_MIRE(
        title = "Qliphoth Mire",
        subtitle = "Twisted swamp thick with carnivorous briars & spore pods",
        skyTop = Color(0xFF070C0A),
        skyMid = Color(0xFF13261C),
        skyHorizon = Color(0xFF274A32),
        coronaColor = EmeraldVenom,
        farSilhouetteColor = Color(0xFF0E1B14),
        midSilhouetteColor = Color(0xFF1A2D20),
        groundTop = Color(0xFF18241B),
        groundBottom = Color(0xFF070C08),
        rimColor = EmeraldVenom,
        mistColor = Color(0xFF285C3A),
        moteColor = Color(0xFF7BFF9C),
    ),
    TOWER_OF_CONVICTION(
        title = "Tower of Conviction",
        subtitle = "Ashen cathedral walkways, iron arches & burning braziers",
        skyTop = Color(0xFF0C080A),
        skyMid = Color(0xFF2B1B14),
        skyHorizon = Color(0xFF5E341D),
        coronaColor = GoldBehelit,
        farSilhouetteColor = Color(0xFF1B1211),
        midSilhouetteColor = Color(0xFF2A1D19),
        groundTop = Color(0xFF261D19),
        groundBottom = Color(0xFF0C0808),
        rimColor = GoldBehelit,
        mistColor = Color(0xFF6E4120),
        moteColor = GoldBehelit,
    ),
    CRYSTAL_DRAGON_KEEP(
        title = "Corundum Caldera",
        subtitle = "Scorched basalt crags, flame flora & dragon-crystal paths",
        skyTop = Color(0xFF110606),
        skyMid = Color(0xFF39100B),
        skyHorizon = Color(0xFF7A2411),
        coronaColor = DragonFire,
        farSilhouetteColor = Color(0xFF210B0A),
        midSilhouetteColor = Color(0xFF331411),
        groundTop = Color(0xFF291412),
        groundBottom = Color(0xFF0B0505),
        rimColor = DragonFire,
        mistColor = Color(0xFF8C2D14),
        moteColor = Color(0xFFFFA14A),
    ),
    ECLIPSE_ABYSS(
        title = "Abyssal Eclipse",
        subtitle = "Astral nexus of grasping tendrils & God Hand monoliths",
        skyTop = Color(0xFF090415),
        skyMid = Color(0xFF1E0D38),
        skyHorizon = Color(0xFF421A63),
        coronaColor = FemtoViolet,
        farSilhouetteColor = Color(0xFF140A24),
        midSilhouetteColor = Color(0xFF221339),
        groundTop = Color(0xFF1E132E),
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

enum class AppWallpaper(
    val displayName: String,
    val description: String,
    @param:DrawableRes val drawableRes: Int,
) {
    PIXEL_CATHEDRAL(
        displayName = "Pixel Eclipse Cathedral",
        description = "Black Swordsman overlooking gothic ruins beneath the crimson eclipse.",
        drawableRes = R.drawable.img_pixel_eclipse_wallpaper_1796833765371,
    ),
    ASTRAL_CITADEL(
        displayName = "Astral Void Citadel",
        description = "Midnight indigo fortress above a luminous astral sea.",
        drawableRes = R.drawable.img_astral_citadel_wallpaper_1796833765178,
    ),
    HILL_OF_SWORDS(
        displayName = "Eclipse Battlefield",
        description = "Cursed crimson horizon of the Eclipse.",
        drawableRes = R.drawable.img_eclipse_backdrop_1796831719081,
    ),
    SWORDSMAN_CLASSIC(
        displayName = "Lone Swordsman",
        description = "Original portrait of Guts facing the eclipse.",
        drawableRes = R.drawable.img_title_swordsman_1796831719336,
    ),
}

enum class GameScreen {
    TITLE,
    PLAYING,
    PAUSED,
    GAME_OVER,
    BESTIARY,
    ARMORY,
    SETTINGS,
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
    IRON_SPIKES,      // Biome-themed low hazard: Thorn Briars / Battlefield Swords / Magma Crystals / Astral Tendrils
    TOMBSTONE_PILLAR, // Biome-themed vaultable monument / gnarled tree stump / basalt totem / obelisk
    HANGING_CHAINS,   // Biome-themed overhead canopy: Hanging Strangler Vines / Gibbet Arch / Molten Stalactites
}

data class ObstacleEntity(
    val id: Long,
    val kind: ObstacleKind,
    val x: Float,
    val width: Float,
    val bottomY: Float,
    val height: Float,
    val biome: WorldBiome = WorldBiome.CURSED_MOOR,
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
    val y: Float,
    val width: Float,
    val thickness: Float = 0.030f,
)

data class OrbEntity(
    val id: Long,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val phase: Float = 0f,
    val value: Int = 1,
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
    LOW,
    MID,
    HIGH,
}

data class ProjectileEntity(
    val id: Long,
    val kind: ProjectileKind,
    val lane: ShotLane,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val vx: Float,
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
    val cryingOrbs: Int = 12,
    val runOrbsCollected: Int = 0,
    val autoBlockerRemainingSec: Float = 0f,
    val selectedGutsSkin: GutsSkin = GutsSkin.BLACK_SWORDSMAN,
    val unlockedGutsSkins: Set<GutsSkin> = setOf(GutsSkin.BLACK_SWORDSMAN),
    val selectedMonsterSkin: MonsterSkin = MonsterSkin.ECLIPSE_CLASSIC,
    val unlockedMonsterSkins: Set<MonsterSkin> = setOf(MonsterSkin.ECLIPSE_CLASSIC),
    val health: Int = 3,
    val maxHealth: Int = 3,
    val guardStamina: Float = 1f,
    val guardBrokenTimer: Float = 0f,
    val isBlocking: Boolean = false,
    val blockHeldTime: Float = 0f,
    val gutsAction: GutsAction = GutsAction.RUNNING,
    val gutsX: Float = 0.36f,
    val baseGutsX: Float = 0.36f,
    val gutsY: Float = 0.76f,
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
    val orbs: List<OrbEntity> = emptyList(),
    val projectiles: List<ProjectileEntity> = emptyList(),
    val particles: List<SparkParticle> = emptyList(),
    val afterimages: List<AfterimageGhost> = emptyList(),
    val ambientMotes: List<AmbientMote> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val highScore: Int = 0,
    val bestDistanceMeters: Int = 0,
    val totalParries: Int = 0,
    val soundEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val hapticsEnabled: Boolean = true,
    val screenShakeEnabled: Boolean = true,
    val selectedWallpaper: AppWallpaper = AppWallpaper.PIXEL_CATHEDRAL,
    val uiButtonColorArgb: Long = 0xFFC9182BL,
) {
    companion object {
        const val AUTO_BLOCK_2_MIN_COST = 10
        const val AUTO_BLOCK_2_MIN_SEC = 120f
        const val AUTO_BLOCK_5_MIN_COST = 20
        const val AUTO_BLOCK_5_MIN_SEC = 300f
    }
}
