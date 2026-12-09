package com.example.game

import com.example.game.shared.GameColor
import com.example.game.shared.GameColors

enum class GutsSkin(
    val displayName: String,
    val description: String,
    val orbCost: Int,
    val cloakDark: GameColor,
    val cloakAccent: GameColor,
    val armorLight: GameColor,
    val armorDark: GameColor,
    val swordBlade: GameColor,
    val eyeColor: GameColor,
    val visorHelm: Boolean = false,
) {
    BLACK_SWORDSMAN(
        displayName = "Black Swordsman",
        description = "Iconic dark cloak, iron prosthetic & steel Dragonslayer.",
        orbCost = 0,
        cloakDark = GameColor(0xFF211B2BL),
        cloakAccent = GameColors.CrimsonBlood,
        armorLight = GameColor(0xFF6B7588L),
        armorDark = GameColor(0xFF252834L),
        swordBlade = GameColor(0xFFC9D5E6L),
        eyeColor = GameColors.CrimsonGlow,
    ),
    GOLDEN_AGE_RAIDER(
        displayName = "Hawk Raider",
        description = "Crimson-plumed silver steel from the Band of the Hawk.",
        orbCost = 15,
        cloakDark = GameColor(0xFF631220L),
        cloakAccent = GameColors.GoldBehelit,
        armorLight = GameColor(0xFFBCC7D6L),
        armorDark = GameColor(0xFF4B5566L),
        swordBlade = GameColor(0xFFE5ECF5L),
        eyeColor = GameColors.GoldBehelit,
    ),
    BERSERKER_ARMOR(
        displayName = "Berserker Armor",
        description = "Cursed beast-helm armor forged in abyssal iron & blood.",
        orbCost = 30,
        cloakDark = GameColor(0xFF100D16L),
        cloakAccent = GameColors.CrimsonGlow,
        armorLight = GameColor(0xFF423C52L),
        armorDark = GameColor(0xFF17131FL),
        swordBlade = GameColor(0xFF96A6BCL),
        eyeColor = GameColors.CrimsonGlow,
        visorHelm = true,
    ),
    ASTRAL_MOONLIGHT(
        displayName = "Astral Moonlight",
        description = "Luminous silver-violet armor blessed by astral spirits.",
        orbCost = 45,
        cloakDark = GameColor(0xFF211A42L),
        cloakAccent = GameColors.FemtoGlow,
        armorLight = GameColor(0xFFD5E1F5L),
        armorDark = GameColor(0xFF474E78L),
        swordBlade = GameColors.FemtoGlow,
        eyeColor = GameColor(0xFF8DF5FFL),
    ),
}

enum class MonsterSkin(
    val displayName: String,
    val description: String,
    val orbCost: Int,
    val primaryTint: GameColor?,
    val accentOverride: GameColor?,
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
        primaryTint = GameColor(0xFF5E101EL),
        accentOverride = GameColors.CrimsonGlow,
    ),
    ABYSSAL_VOID(
        displayName = "Astral Void",
        description = "Phantasmal indigo & violet shadow-forged apostles.",
        orbCost = 30,
        primaryTint = GameColor(0xFF2B164EL),
        accentOverride = GameColors.FemtoGlow,
    ),
    GILDED_BEHELIT(
        displayName = "Gilded Behelit",
        description = "Mythic gold-and-ivory sovereign apostle armor.",
        orbCost = 45,
        primaryTint = GameColor(0xFF6B4C18L),
        accentOverride = GameColors.GoldBehelit,
    ),
}

enum class PursuerType(
    val displayName: String,
    val subtitle: String,
    val attackName: String,
    val description: String,
    val difficultyRank: Int,
    val accentColor: GameColor,
    val secondaryColor: GameColor,
    val baseShotIntervalSec: Float,
    val projectileFlightSec: Float,
    val burstChance: Float,
) {
    APOSTLE_HOUND(
        displayName = "Irvine · Apostle",
        subtitle = "Beast of the Woodland Shadow",
        attackName = "Shadow Fang Bolt",
        description = "Relentless horned hunter apostle that bounds through the mist firing jagged shadow fang bolts.",
        difficultyRank = 1,
        accentColor = GameColors.CrimsonGlow,
        secondaryColor = GameColors.CrimsonBlood,
        baseShotIntervalSec = 2.65f,
        projectileFlightSec = 1.25f,
        burstChance = 0.0f,
    ),
    QLIPHOTH_TROLL(
        displayName = "Wyald · Apostle",
        subtitle = "Frenzied Gorilla Behemoth",
        attackName = "Cursed Bile Boulder",
        description = "Monstrous fur-clad Black Dog brute hurling heavy arcing boulders and cursed blasts from behind.",
        difficultyRank = 2,
        accentColor = GameColors.GoldBehelit,
        secondaryColor = GameColors.EmeraldVenom,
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
        accentColor = GameColors.EmeraldVenom,
        secondaryColor = GameColors.GoldBehelit,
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
        accentColor = GameColors.CrimsonGlow,
        secondaryColor = GameColors.DragonSilver,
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
        accentColor = GameColors.DragonFire,
        secondaryColor = GameColors.CrimsonGlow,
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
        accentColor = GameColors.FemtoGlow,
        secondaryColor = GameColors.FemtoViolet,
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
    val skyTop: GameColor,
    val skyMid: GameColor,
    val skyHorizon: GameColor,
    val coronaColor: GameColor,
    val farSilhouetteColor: GameColor,
    val midSilhouetteColor: GameColor,
    val groundTop: GameColor,
    val groundBottom: GameColor,
    val rimColor: GameColor,
    val mistColor: GameColor,
    val moteColor: GameColor,
) {
    CURSED_MOOR(
        title = "Hill of Swords",
        subtitle = "Plant-choked battlefield beneath the crimson Eclipse",
        skyTop = GameColor(0xFF0A0509L),
        skyMid = GameColor(0xFF280812L),
        skyHorizon = GameColor(0xFF5A111DL),
        coronaColor = GameColors.CrimsonGlow,
        farSilhouetteColor = GameColor(0xFF190A10L),
        midSilhouetteColor = GameColor(0xFF27141CL),
        groundTop = GameColor(0xFF22161EL),
        groundBottom = GameColor(0xFF0A060AL),
        rimColor = GameColors.CrimsonBlood,
        mistColor = GameColor(0xFF6B1422L),
        moteColor = GameColors.CrimsonGlow,
    ),
    ASTRAL_MIRE(
        title = "Qliphoth Mire",
        subtitle = "Twisted swamp thick with carnivorous briars & spore pods",
        skyTop = GameColor(0xFF070C0AL),
        skyMid = GameColor(0xFF13261CL),
        skyHorizon = GameColor(0xFF274A32L),
        coronaColor = GameColors.EmeraldVenom,
        farSilhouetteColor = GameColor(0xFF0E1B14L),
        midSilhouetteColor = GameColor(0xFF1A2D20L),
        groundTop = GameColor(0xFF18241BL),
        groundBottom = GameColor(0xFF070C08L),
        rimColor = GameColors.EmeraldVenom,
        mistColor = GameColor(0xFF285C3AL),
        moteColor = GameColor(0xFF7BFF9CL),
    ),
    TOWER_OF_CONVICTION(
        title = "Tower of Conviction",
        subtitle = "Ashen cathedral walkways, iron arches & burning braziers",
        skyTop = GameColor(0xFF0C080AL),
        skyMid = GameColor(0xFF2B1B14L),
        skyHorizon = GameColor(0xFF5E341DL),
        coronaColor = GameColors.GoldBehelit,
        farSilhouetteColor = GameColor(0xFF1B1211L),
        midSilhouetteColor = GameColor(0xFF2A1D19L),
        groundTop = GameColor(0xFF261D19L),
        groundBottom = GameColor(0xFF0C0808L),
        rimColor = GameColors.GoldBehelit,
        mistColor = GameColor(0xFF6E4120L),
        moteColor = GameColors.GoldBehelit,
    ),
    CRYSTAL_DRAGON_KEEP(
        title = "Corundum Caldera",
        subtitle = "Scorched basalt crags, flame flora & dragon-crystal paths",
        skyTop = GameColor(0xFF110606L),
        skyMid = GameColor(0xFF39100BL),
        skyHorizon = GameColor(0xFF7A2411L),
        coronaColor = GameColors.DragonFire,
        farSilhouetteColor = GameColor(0xFF210B0AL),
        midSilhouetteColor = GameColor(0xFF331411L),
        groundTop = GameColor(0xFF291412L),
        groundBottom = GameColor(0xFF0B0505L),
        rimColor = GameColors.DragonFire,
        mistColor = GameColor(0xFF8C2D14L),
        moteColor = GameColor(0xFFFFA14AL),
    ),
    ECLIPSE_ABYSS(
        title = "Abyssal Eclipse",
        subtitle = "Astral nexus of grasping tendrils & God Hand monoliths",
        skyTop = GameColor(0xFF090415L),
        skyMid = GameColor(0xFF1E0D38L),
        skyHorizon = GameColor(0xFF421A63L),
        coronaColor = GameColors.FemtoViolet,
        farSilhouetteColor = GameColor(0xFF140A24L),
        midSilhouetteColor = GameColor(0xFF221339L),
        groundTop = GameColor(0xFF1E132EL),
        groundBottom = GameColor(0xFF07040CL),
        rimColor = GameColors.FemtoGlow,
        mistColor = GameColor(0xFF532480L),
        moteColor = GameColors.FemtoGlow,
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
    val assetFileName: String,
) {
    PIXEL_CATHEDRAL(
        displayName = "Pixel Eclipse Cathedral",
        description = "Black Swordsman overlooking gothic ruins beneath the crimson eclipse.",
        assetFileName = "img_pixel_eclipse_wallpaper_1796833765371.jpg",
    ),
    ASTRAL_CITADEL(
        displayName = "Astral Void Citadel",
        description = "Midnight indigo fortress above a luminous astral sea.",
        assetFileName = "img_astral_citadel_wallpaper_1796833765178.jpg",
    ),
    HILL_OF_SWORDS(
        displayName = "Eclipse Battlefield",
        description = "Cursed crimson horizon of the Eclipse.",
        assetFileName = "img_eclipse_backdrop_1796831719081.jpg",
    ),
    SWORDSMAN_CLASSIC(
        displayName = "Lone Swordsman",
        description = "Original portrait of Guts facing the eclipse.",
        assetFileName = "img_title_swordsman_1796831719336.jpg",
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
    IRON_SPIKES,
    TOMBSTONE_PILLAR,
    HANGING_CHAINS,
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
    val thickness: Float = 0.028f,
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
    val color: GameColor,
    val size: Float,
)

data class AfterimageGhost(
    val x: Float,
    val y: Float,
    val action: GutsAction,
    val flipAngleDeg: Float,
    val life: Float,
    val maxLife: Float,
    val tint: GameColor,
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
    val color: GameColor,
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
