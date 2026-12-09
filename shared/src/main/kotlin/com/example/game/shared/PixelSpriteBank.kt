package com.example.game.shared

import com.example.game.GutsAction
import com.example.game.GutsSkin
import com.example.game.MonsterSkin
import com.example.game.ObstacleKind
import com.example.game.PursuerType
import com.example.game.WorldBiome

data class PixelSpriteData(
    val rows: Array<String>,
    val palette: Map<Char, GameColor>,
    val tintOverlay: GameColor? = null,
    val tintStrength: Float = 0.42f,
)

object PixelSpriteBank {

    private val gutsPaletteCache = HashMap<GutsSkin, Map<Char, GameColor>>()

    fun gutsSprite(
        skin: GutsSkin,
        action: GutsAction,
        isBlocking: Boolean,
        frameB: Boolean,
    ): Array<String> = when {
        isBlocking -> GutsSprites.GUTS_BLOCK
        action == GutsAction.DASHING -> GutsSprites.GUTS_DASH
        action == GutsAction.SLIDING -> GutsSprites.GUTS_SLIDE
        action == GutsAction.JUMPING || action == GutsAction.VAULTING -> GutsSprites.GUTS_JUMP
        frameB -> GutsSprites.GUTS_RUN_2
        else -> GutsSprites.GUTS_RUN_1
    }

    fun gutsPalette(skin: GutsSkin): Map<Char, GameColor> =
        gutsPaletteCache.getOrPut(skin) { buildGutsPalette(skin) }

    private fun buildGutsPalette(skin: GutsSkin): Map<Char, GameColor> {
        val out = LinkedHashMap<Char, GameColor>(GutsSprites.GUTS_MASTER_ROLES.size)
        val cloakDeep = GameColor.lerp(skin.cloakDark, GameColors.Black, 0.38f)
        val cloakHighlight = GameColor.lerp(skin.cloakDark, skin.cloakAccent, 0.42f)

        for ((ch, base, role) in GutsSprites.GUTS_MASTER_ROLES) {
            if (skin == GutsSkin.BLACK_SWORDSMAN) {
                out[ch] = base
                continue
            }
            val argb = base.toIntArgb()
            val r = (argb ushr 16) and 0xFF
            val g = (argb ushr 8) and 0xFF
            val b = argb and 0xFF
            val lum = ((0.299f * r + 0.587f * g + 0.114f * b) / 255f).coerceIn(0f, 1f)

            val mapped = when (role) {
                "OUTLINE" -> base
                "EYE" -> if (skin.visorHelm) skin.eyeColor else base
                "HAIR" -> if (skin.visorHelm) {
                    GameColor.lerp(skin.armorDark, skin.armorLight, (lum * 1.3f).coerceIn(0f, 0.45f))
                } else {
                    base
                }
                "SKIN" -> if (skin.visorHelm) {
                    GameColor.lerp(skin.armorDark, skin.armorLight, ((lum - 0.30f) * 1.25f).coerceIn(0.15f, 0.95f))
                } else {
                    base
                }
                "CLOAK" -> {
                    val t = ((lum - 0.10f) / 0.28f).coerceIn(0f, 1f)
                    if (t < 0.5f) {
                        GameColor.lerp(cloakDeep, skin.cloakDark, t * 2f)
                    } else {
                        GameColor.lerp(skin.cloakDark, cloakHighlight, (t - 0.5f) * 2f)
                    }
                }
                "ARMOR" -> {
                    val t = ((lum - 0.16f) / 0.68f).coerceIn(0f, 1f)
                    GameColor.lerp(skin.armorDark, skin.armorLight, t)
                }
                "BLADE" -> {
                    if (lum < 0.28f) {
                        GameColor.lerp(base, skin.armorDark, 0.45f)
                    } else {
                        GameColor.lerp(base, skin.swordBlade, 0.55f)
                    }
                }
                "LEATHER" -> if (skin.visorHelm) {
                    GameColor.lerp(base, skin.armorDark, 0.48f)
                } else {
                    base
                }
                else -> base
            }
            out[ch] = mapped
        }
        return out
    }

    fun pursuerSprite(pursuer: PursuerType, skin: MonsterSkin, frameB: Boolean): PixelSpriteData {
        val rows = when (pursuer) {
            PursuerType.APOSTLE_HOUND -> if (frameB) MonsterSprites.HOUND_B else MonsterSprites.HOUND_A
            PursuerType.QLIPHOTH_TROLL -> if (frameB) MonsterSprites.TROLL_B else MonsterSprites.TROLL_A
            PursuerType.SNAKE_BARON -> if (frameB) MonsterSprites.SNAKE_B else MonsterSprites.SNAKE_A
            PursuerType.NOSFERATU_ZODD -> if (frameB) MonsterSprites.ZODD_B else MonsterSprites.ZODD_A
            PursuerType.GRUNBELD -> if (frameB) MonsterSprites.GRUNBELD_B else MonsterSprites.GRUNBELD_A
            PursuerType.GRIFFITH_FEMTO -> if (frameB) MonsterSprites.FEMTO_B else MonsterSprites.FEMTO_A
        }
        val palette = when (pursuer) {
            PursuerType.APOSTLE_HOUND -> MonsterSprites.HOUND_COLORS
            PursuerType.QLIPHOTH_TROLL -> MonsterSprites.TROLL_COLORS
            PursuerType.SNAKE_BARON -> MonsterSprites.SNAKE_COLORS
            PursuerType.NOSFERATU_ZODD -> MonsterSprites.ZODD_COLORS
            PursuerType.GRUNBELD -> MonsterSprites.GRUNBELD_COLORS
            PursuerType.GRIFFITH_FEMTO -> MonsterSprites.FEMTO_COLORS
        }
        return PixelSpriteData(
            rows = rows,
            palette = palette,
            tintOverlay = skin.primaryTint,
            tintStrength = 0.44f,
        )
    }

    fun orbSprite(): PixelSpriteData = PixelSpriteData(ORB_SPRITE, ORB_PALETTE)

    fun obstacleSprite(kind: ObstacleKind, biome: WorldBiome): PixelSpriteData {
        val rows = when (kind) {
            ObstacleKind.IRON_SPIKES -> when (biome) {
                WorldBiome.ASTRAL_MIRE -> PLANT_BRIAR_SPRITE
                WorldBiome.CRYSTAL_DRAGON_KEEP -> MAGMA_CRYSTAL_SPRITE
                WorldBiome.ECLIPSE_ABYSS -> ASTRAL_HANDS_SPRITE
                else -> SWORD_THORN_SPRITE
            }
            ObstacleKind.TOMBSTONE_PILLAR -> when (biome) {
                WorldBiome.ASTRAL_MIRE -> STUMP_PILLAR_SPRITE
                else -> MONUMENT_PILLAR_SPRITE
            }
            ObstacleKind.HANGING_CHAINS -> VINE_CANOPY_SPRITE
        }
        return PixelSpriteData(rows, obstaclePalette(biome))
    }

    fun obstaclePalette(biome: WorldBiome): Map<Char, GameColor> = when (biome) {
        WorldBiome.ASTRAL_MIRE -> mapOf(
            'k' to GameColor(0xFF070908L),
            'g' to GameColor(0xFF285934L),
            'l' to GameColors.EmeraldVenom,
            's' to GameColor(0xFF4D3826L),
            'r' to GameColors.CrimsonGlow,
            'w' to GameColors.BoneParchment,
            'v' to GameColor(0xFF284B2EL),
        )
        WorldBiome.CRYSTAL_DRAGON_KEEP -> mapOf(
            'k' to GameColor(0xFF0A0505L),
            'g' to GameColor(0xFF702116L),
            'l' to GameColors.DragonFire,
            's' to GameColor(0xFF381E1AL),
            'r' to GameColors.GoldBehelit,
            'w' to GameColors.BoneParchment,
            'v' to GameColor(0xFF4A251DL),
        )
        WorldBiome.ECLIPSE_ABYSS -> mapOf(
            'k' to GameColor(0xFF06040DL),
            'g' to GameColor(0xFF3B1E5CL),
            'l' to GameColors.FemtoGlow,
            's' to GameColor(0xFF211433L),
            'r' to GameColors.CrimsonGlow,
            'w' to GameColors.BoneParchment,
            'v' to GameColor(0xFF484254L),
        )
        WorldBiome.TOWER_OF_CONVICTION -> mapOf(
            'k' to GameColor(0xFF090708L),
            'g' to GameColor(0xFF4F3E34L),
            'l' to GameColors.GoldBehelit,
            's' to GameColor(0xFF2E2628L),
            'r' to GameColors.DragonFire,
            'w' to GameColors.DragonSilver,
            'v' to GameColor(0xFF484254L),
        )
        WorldBiome.CURSED_MOOR -> mapOf(
            'k' to GameColor(0xFF08060AL),
            'g' to GameColor(0xFF2F5234L),
            'l' to GameColors.DragonSilver,
            's' to GameColor(0xFF342A38L),
            'r' to GameColors.CrimsonGlow,
            'w' to GameColors.BoneParchment,
            'v' to GameColor(0xFF284B2EL),
        )
    }

    // --- CRYING ORB, OBSTACLES, ECLIPSE SUN & PROJECTILES ---

    val ORB_SPRITE = arrayOf(
        "...kkkk...",
        "..kggggk..",
        ".kgrrrrgk.",
        "kgrrwwrrgk",
        "kgrkrrkrgk",
        "kgrrrrrrgk",
        "kgbbggbbgk",
        ".kgrrrrgk.",
        "..kggggk..",
        "...kbbk...",
        "...kbbk...",
    )

    val ORB_PALETTE = mapOf(
        'k' to GameColor(0xFF09060CL),
        'g' to GameColors.GoldBehelit,
        'r' to GameColors.CrimsonGlow,
        'w' to GameColors.BoneParchment,
        'b' to GameColor(0xFF70D6FFL),
    )

    val PLANT_BRIAR_SPRITE = arrayOf(
        "....kk......kk....",
        "...kllk....kllk...",
        "..klrrk....krrlk..",
        ".kllggk.kk.kggllk.",
        ".kggglkklrkklgggk.",
        "kgggggllggllgggggk",
        "kssggssggggssggssk",
        "kssssssssssssssssk",
        ".kkkkkkkkkkkkkkkk.",
    )

    val SWORD_THORN_SPRITE = arrayOf(
        ".....kk....kk.....",
        "....kllk..kllk....",
        "..kkklwk..kwlkkk..",
        ".krrklwk..kwlkrrk.",
        ".kllksskkkksskllk.",
        "kgggkllkssklgkgggk",
        "kgggssggssggssgggk",
        "kssssssssssssssssk",
        ".kkkkkkkkkkkkkkkk.",
    )

    val MAGMA_CRYSTAL_SPRITE = arrayOf(
        "......kk..kk......",
        ".....kllkkrrk.....",
        "..kk.kllkkrrk.kk..",
        ".kllkklrkkrlkkllk.",
        ".klrkklrkkrlkklrk.",
        "kssggggggggggggssk",
        "kssssssssssssssssk",
        ".kkkkkkkkkkkkkkkk.",
    )

    val ASTRAL_HANDS_SPRITE = arrayOf(
        "..kk...kk...kk....",
        ".kllk.kwwk.kllk...",
        ".klgk.klgk.klgk...",
        "kgggk.kggk.kgggk..",
        "kssgkkssgkkssggk..",
        "ksssssssssssssssk.",
        ".kkkkkkkkkkkkkkkk.",
    )

    val MONUMENT_PILLAR_SPRITE = arrayOf(
        "..kkkkkkkkkk..",
        ".kggggggggggk.",
        ".kggwwggwwggk.",
        ".kggggrrggggk.",
        ".kgggrrrrgggk.",
        ".kggggrrggggk.",
        ".kssggssggssk.",
        "kssssssssssssk",
        "kssggssssggssk",
        "kssssssssssssk",
        ".kkkkkkkkkkkk.",
    )

    val STUMP_PILLAR_SPRITE = arrayOf(
        "..kkkkkkkkkk..",
        ".kllggggggllk.",
        ".kggggggggggk.",
        ".kssggllggssk.",
        ".kssgllllgssk.",
        ".kssggssggssk.",
        "kssssssssssssk",
        "kssllssssllssk",
        "kssssssssssssk",
        ".kkkkkkkkkkkk.",
    )

    val VINE_CANOPY_SPRITE = arrayOf(
        "kkkkkkkkkkkkkkkk",
        "kvvvllllvvvvllvk",
        "kggvvvvvvvvvvggk",
        "kllggvvrrvvggllk",
        ".kkllkkrkkkllkk.",
        "...kk..kk..kk...",
    )

    val ECLIPSE_SUN_SPRITE = arrayOf(
        "....cccccc....",
        "..ccggggggcc..",
        ".cggddddddggc.",
        ".cgddddddddgc.",
        "cgddddddddddgc",
        "cgddddddddddgc",
        "cgddddddddddgc",
        "cgddddddddddgc",
        "cgddddddddddgc",
        "cgddddddddddgc",
        ".cgddddddddgc.",
        ".cggddddddggc.",
        "..ccggggggcc..",
        "....cccccc....",
    )

    val BOLT_RIGHT_SPRITE = arrayOf(
        "...kk...",
        ".kkckk..",
        "kccwwck.",
        "kcccccck",
        "kccwwck.",
        ".kkckk..",
        "...kk...",
    )

    val BOLT_LEFT_SPRITE = arrayOf(
        "...kk...",
        "..kkckk.",
        ".kcwwcck",
        "kcccccck",
        ".kcwwcck",
        "..kkckk.",
        "...kk...",
    )

    val CRESCENT_RIGHT_SPRITE = arrayOf(
        "kk.....",
        ".kck...",
        "..kcwk.",
        "...kcwk",
        "..kcwk.",
        ".kck...",
        "kk.....",
    )

    val CRESCENT_LEFT_SPRITE = arrayOf(
        ".....kk",
        "...kck.",
        ".kwck..",
        "kwck...",
        ".kwck..",
        "...kck.",
        ".....kk",
    )

    val ORB_PROJECTILE_SPRITE = arrayOf(
        "..kkkk..",
        ".kcccck.",
        "kccwwcck",
        "kcwwwwck",
        "kccwwcck",
        ".kcccck.",
        "..kkkk..",
    )
}
