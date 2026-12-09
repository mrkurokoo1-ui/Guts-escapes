package com.example.game.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.BerserkEngine
import com.example.game.GameUiState
import com.example.game.MonsterSkin
import com.example.game.PursuerType
import com.example.ui.theme.BoneParchment
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.DragonFire
import com.example.ui.theme.DragonSilver
import com.example.ui.theme.EmeraldVenom
import com.example.ui.theme.FemtoGlow
import com.example.ui.theme.FemtoViolet
import com.example.ui.theme.GoldBehelit
import kotlin.math.sin

internal fun DrawScope.drawPursuer(w: Float, h: Float, state: GameUiState) {
    val px = BerserkEngine.PURSUER_X * w
    val groundY = BerserkEngine.GROUND_Y * h
    val staggerOffset = if (state.pursuerStaggerTimer > 0f) -w * 0.036f else 0f
    val cx = px + staggerOffset
    val unit = h * 0.24f

    drawPursuerArtwork(
        pursuer = state.currentPursuer,
        cx = cx,
        groundY = groundY,
        unit = unit,
        animPhase = state.runCycle,
        monsterSkin = state.selectedMonsterSkin,
        attackFlash = state.pursuerAttackFlash,
        staggered = state.pursuerStaggerTimer > 0f,
    )
}

fun DrawScope.drawPursuerArtwork(
    pursuer: PursuerType,
    cx: Float,
    groundY: Float,
    unit: Float,
    animPhase: Float,
    monsterSkin: MonsterSkin = MonsterSkin.ECLIPSE_CLASSIC,
    attackFlash: Float = 0f,
    staggered: Boolean = false,
) {
    val frameB = sin(animPhase * 1.1f) > 0f
    val bob = if (frameB) -unit * 0.035f else 0f
    val tint = monsterSkin.primaryTint
    val auraAccent = monsterSkin.accentOverride ?: pursuer.accentColor

    // Pixelated aura square cluster behind monster
    val auraAlpha = if (attackFlash > 0f) 0.45f else 0.22f
    val auraSize = unit * 0.92f
    drawRect(
        color = auraAccent.copy(alpha = auraAlpha * 0.45f),
        topLeft = Offset(cx - auraSize * 0.55f, groundY - auraSize * 1.05f + bob),
        size = Size(auraSize * 1.1f, auraSize * 0.95f),
    )

    // Pixel ground shadow
    drawRect(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(cx - unit * 0.44f, groundY - 4f),
        size = Size(unit * 0.88f, 8f),
    )

    val (rows, palette) = when (pursuer) {
        PursuerType.APOSTLE_HOUND -> (if (frameB) HOUND_A else HOUND_B) to houndPalette(monsterSkin)
        PursuerType.QLIPHOTH_TROLL -> (if (frameB) TROLL_A else TROLL_B) to trollPalette(monsterSkin)
        PursuerType.SNAKE_BARON -> (if (frameB) SNAKE_A else SNAKE_B) to snakePalette(monsterSkin)
        PursuerType.NOSFERATU_ZODD -> (if (frameB) ZODD_A else ZODD_B) to zoddPalette(monsterSkin)
        PursuerType.GRUNBELD -> (if (frameB) GRUNBELD_A else GRUNBELD_B) to grunbeldPalette(monsterSkin)
        PursuerType.GRIFFITH_FEMTO -> (if (frameB) FEMTO_A else FEMTO_B) to femtoPalette(monsterSkin)
    }

    val pixelSize = (unit / rows.size) * 1.12f
    val spriteW = rows[0].length * pixelSize
    val spriteH = rows.size * pixelSize
    val hoverOffset = if (pursuer == PursuerType.GRIFFITH_FEMTO) -unit * 0.16f + bob * 1.6f else bob

    drawPixelSprite(
        rows = rows,
        palette = palette,
        originX = cx - spriteW * 0.5f,
        originY = groundY - spriteH + hoverOffset,
        pixelSize = pixelSize,
        tintOverlay = tint,
        tintStrength = 0.48f,
    )

    if (staggered) {
        drawRect(
            color = GoldBehelit.copy(alpha = 0.85f),
            topLeft = Offset(cx - spriteW * 0.52f, groundY - spriteH + hoverOffset),
            size = Size(spriteW * 1.04f, spriteH),
            style = Stroke(width = 3f),
        )
    }
}

private val OUTLINE = Color(0xFF07050A)

private fun houndPalette(skin: MonsterSkin): Map<Char, Color> = mapOf(
    'k' to OUTLINE,
    'b' to Color(0xFF231118),
    'd' to Color(0xFF3E1824),
    'r' to (skin.accentOverride ?: CrimsonGlow),
    'c' to DragonSilver,
    'w' to BoneParchment,
    'e' to (skin.accentOverride ?: CrimsonGlow),
)

private fun trollPalette(skin: MonsterSkin): Map<Char, Color> = mapOf(
    'k' to OUTLINE,
    'b' to Color(0xFF313A24),
    'd' to Color(0xFF1E2416),
    'm' to Color(0xFF4F5E38),
    'w' to BoneParchment,
    'l' to Color(0xFF5A3B28),
    'g' to (skin.accentOverride ?: GoldBehelit),
    'e' to (skin.accentOverride ?: EmeraldVenom),
)

private fun snakePalette(skin: MonsterSkin): Map<Char, Color> = mapOf(
    'k' to OUTLINE,
    'b' to Color(0xFF1D452D),
    'd' to Color(0xFF0F2618),
    's' to (skin.accentOverride ?: EmeraldVenom),
    'g' to GoldBehelit,
    'r' to CrimsonGlow,
    'w' to BoneParchment,
    'e' to (skin.accentOverride ?: GoldBehelit),
)

private fun zoddPalette(skin: MonsterSkin): Map<Char, Color> = mapOf(
    'k' to OUTLINE,
    'b' to Color(0xFF2D1E26),
    'd' to Color(0xFF180F14),
    'm' to Color(0xFF472530),
    'v' to CrimsonBlood,
    'w' to BoneParchment,
    's' to DragonSilver,
    'e' to (skin.accentOverride ?: CrimsonGlow),
)

private fun grunbeldPalette(skin: MonsterSkin): Map<Char, Color> = mapOf(
    'k' to OUTLINE,
    'b' to Color(0xFF6B1B1B),
    'd' to Color(0xFF360B0C),
    'f' to (skin.accentOverride ?: DragonFire),
    'g' to GoldBehelit,
    's' to DragonSilver,
    'e' to (skin.accentOverride ?: GoldBehelit),
)

private fun femtoPalette(skin: MonsterSkin): Map<Char, Color> = mapOf(
    'k' to OUTLINE,
    'b' to Color(0xFF241740),
    'd' to Color(0xFF120B22),
    'l' to (skin.accentOverride ?: FemtoGlow),
    'v' to FemtoViolet,
    'w' to Color.White,
    'e' to (skin.accentOverride ?: Color.White),
)

// --- 16-BIT MONSTER PIXEL SPRITES ---

private val HOUND_A = arrayOf(
    "........kk....kk........",
    ".......krk...krk........",
    "....kk.kdk..kddkk.......",
    "...krkkbbkkkkbdek.......",
    "..kkbbbbbbbbbbbbbkk.....",
    ".kkrbbbbbbbbbbcccckk....",
    "kkddbbbbbbbbbbbbbwwkk...",
    "k.kbbbbbbbbbbbbbbk..kk..",
    "..kbbbbbbbbbbbbbdkwwk...",
    "..kkdbbbbbbbbbbbbkkkk...",
    "...kkddbbbbbbbbddk......",
    "....kbbkk...kkbbk.......",
    "...kbbk.......kbbk......",
    "..kddk.........kddk.....",
    ".kkdk...........kdkk....",
)

private val HOUND_B = arrayOf(
    "........kk....kk........",
    ".......krk...krk........",
    "....kk.kdk..kddkk.......",
    "...krkkbbkkkkbdek.......",
    "..kkbbbbbbbbbbbbbkk.....",
    ".kkrbbbbbbbbbbcccckk....",
    "kkddbbbbbbbbbbbbbwwkk...",
    "k.kbbbbbbbbbbbbbbk..kk..",
    "..kbbbbbbbbbbbbbdkwwk...",
    "..kkdbbbbbbbbbbbbkkkk...",
    "...kkddbbbbbbbbddk......",
    ".....kbbk...kbbk........",
    ".....kddk...kddk........",
    "....kkdk.....kdkk.......",
    "........................",
)

private val TROLL_A = arrayOf(
    "......kkkkkkkk........",
    ".....kmmmmmmmmk.......",
    "....kmmbbbbbbmmk......",
    "...kmbbbkkkkbbbek.....",
    "...kmbbbwkkwbbbbk.....",
    "..kkmmbbbbbbbbwkk..kk.",
    ".kmmmmbbbbbbbbkk..kggk",
    "kmmbbbbbbbbbbbkkk.kllk",
    "kmbddbbbbbbbbbmmkkllk.",
    "kmbddbbbbbbbbbmmkllk..",
    "kmmbbllllllllbmmllk...",
    ".kkbbllllllllbmmkk....",
    "..kdbbbbbbbbbddk......",
    "..kddbkkkkkkbddk......",
    "..kddk......kddk......",
    ".kdddk......kdddk.....",
    ".kkkk........kkkk.....",
)

private val TROLL_B = arrayOf(
    "......kkkkkkkk........",
    ".....kmmmmmmmmk.......",
    "....kmmbbbbbbmmk......",
    "...kmbbbkkkkbbbek.....",
    "...kmbbbwkkwbbbbk.....",
    "..kkmmbbbbbbbbwkk.....",
    ".kmmmmbbbbbbbbkk..kk..",
    "kmmbbbbbbbbbbbkkk.kggk",
    "kmbddbbbbbbbbbmmkkllk.",
    "kmbddbbbbbbbbbmmkllk..",
    "kmmbbllllllllbmmllk...",
    ".kkbbllllllllbmmkk....",
    "..kdbbbbbbbbbddk......",
    "..kddbkkkkkkbddk......",
    "...kddk....kddk.......",
    "...kdddk..kdddk.......",
    "...kkkk....kkkk.......",
)

private val SNAKE_A = arrayOf(
    "........kkkkkk........",
    "......kkssggsskk......",
    ".....kssbbbbbbssk.....",
    "....ksbbggggbbbesk....",
    "....ksbbgbbgbbbwwk....",
    "....ksbbbbbbbbbkrrkk..",
    ".....ksbbggggbbk..r...",
    "......kkbbbbbbkk......",
    ".....kkbggggbbk.......",
    "....kdbbbggbbdk.......",
    "...kddbbbbbbddk.......",
    "...kdbggggbbddk.......",
    "....kddbbbbddk........",
    ".....kkbbbbggkk.......",
    "....kddbbbbbbddk......",
    "...kddggggggggddk.....",
    "..kddddbbbbbbddddk....",
    "..kkkkkkkkkkkkkkkk....",
)

private val SNAKE_B = arrayOf(
    "........kkkkkk........",
    "......kkssggsskk......",
    ".....kssbbbbbbssk.....",
    "....ksbbggggbbbesk....",
    "....ksbbgbbgbbbwwk....",
    "....ksbbbbbbbbbk.rkk..",
    ".....ksbbggggbbk..r...",
    "......kkbbbbbbkk......",
    "......kbbggggbbk......",
    ".....kdbbbggbbdk......",
    "....kddbbbbbbddk......",
    "...kddbggggbbddk......",
    "...kddbbbbbbddk.......",
    "....kkbbbbggkk........",
    "....kddbbbbbbddk......",
    "...kddggggggggddk.....",
    "..kddddbbbbbbddddk....",
    "..kkkkkkkkkkkkkkkk....",
)

private val ZODD_A = arrayOf(
    ".kk............kwwk..kwwk.",
    "kddk..........kwwk....kwwk",
    "kdddk..kk.....kwk.kkkk.kwk",
    "kddddkkddk....kkkmmmmmmkkk",
    "kddvvddddddk..kmmbbekbbmmk",
    "kddvvdddddddskkmbbbbwbbbmk",
    ".kddvvdddddddkkmmbbbbbbmmk",
    ".kdddvdddddddkkbbmvvvvbbk.",
    "..kdddddddddkkbbbmvbbbbk..",
    "...kkdddddddkbbbbbvvbbbkss",
    "....kkdddddkbbbbbbbbbkkssk",
    ".....kkdddkkbbbbbbbbksskk.",
    "......kkkkkddbbbbbbddk....",
    ".........kdddkkkkkdddk....",
    "........kdddk.....kdddk...",
    ".......kdddk.......kdddk..",
    ".......kkkk.........kkkk..",
)

private val ZODD_B = arrayOf(
    "...............kwwk..kwwk.",
    "..kk..........kwwk....kwwk",
    ".kddk..kk.....kwk.kkkk.kwk",
    "kddddkkddk....kkkmmmmmmkkk",
    "kddvvddddddk..kmmbbekbbmmk",
    "kddvvdddddddskkmbbbbwbbbmk",
    ".kddvvdddddddkkmmbbbbbbmmk",
    ".kdddvdddddddkkbbmvvvvbbk.",
    "..kdddddddddkkbbbmvbbbbk..",
    "...kkdddddddkbbbbbvvbbbkss",
    "....kkdddddkbbbbbbbbbkkssk",
    ".....kkdddkkbbbbbbbbksskk.",
    "......kkkkkddbbbbbbddk....",
    ".........kdddkkkkkdddk....",
    ".........kdddk...kdddk....",
    ".........kdddk...kdddk....",
    ".........kkkk.....kkkk....",
)

private val GRUNBELD_A = arrayOf(
    "......kk......kk........",
    ".....kffk....kffk.......",
    "....kfbbk...kfbbfk......",
    "...kfbbbbkkkfbbeffk.....",
    "...kbbbbbbbbbbbbbfk.....",
    "..kkbbbbbffffbbbbbkk....",
    ".kfbbbbbbggggbbbbbbk.kk.",
    "kfbbbddddbbbbddddbbkkffk",
    "kbbbdbbbbffffbbbbdbkfgfk",
    "kbbbdbbbbbggbbbbbdbkfgfk",
    ".kbbddddbbbbbbddddbkffk.",
    ".kbbbbbffffffffbbbbbkk..",
    "..kddbbbbbbbbbbbbddk....",
    "..kddbbkkkkkkkkbbddk....",
    ".kdddk..........kdddk...",
    ".kddk............kddk...",
    ".kkkk............kkkk...",
)

private val GRUNBELD_B = arrayOf(
    "......kk......kk........",
    ".....kffk....kffk.......",
    "....kfbbk...kfbbfk......",
    "...kfbbbbkkkfbbeffk.....",
    "...kbbbbbbbbbbbbbfk.....",
    "..kkbbbbbffffbbbbbkk....",
    ".kfbbbbbbggggbbbbbbk.kk.",
    "kfbbbddddbbbbddddbbkkffk",
    "kbbbdbbbbffffbbbbdbkfgfk",
    "kbbbdbbbbbggbbbbbdbkfgfk",
    ".kbbddddbbbbbbddddbkffk.",
    ".kbbbbbffffffffbbbbbkk..",
    "..kddbbbbbbbbbbbbddk....",
    "..kddbbkkkkkkkkbbddk....",
    "..kdddk........kdddk....",
    "..kddk..........kddk....",
    "..kkkk..........kkkk....",
)

private val FEMTO_A = arrayOf(
    ".kk..........kk.........",
    "kllk........kllk..kkk...",
    "kllvk......klbvk.klllk..",
    "klbbvk....klbbbkklbbekk.",
    "klbbbvk..klbbbbbbbbbllk.",
    "klbbbbvkkbbbbbbbbbbllk..",
    ".klbbbbbbbbbbbbbbbkk....",
    ".kllbbbbvvbbbbbbkk......",
    "..klbbbbvvbbbbbbk.......",
    "..kkbbbbllbbbbbbk.......",
    "...kddbbbbbbbbddk.......",
    "....kddbbbbbbddk........",
    ".....kddbbbbddk.........",
    "......kddbbddk..........",
    ".......kddddk...........",
    "........kddk............",
    ".........kk.............",
)

private val FEMTO_B = arrayOf(
    "........................",
    "kk...........kk...kkk...",
    "kllk........kllk.klllk..",
    "klbvk......klbvkklbbekk.",
    "klbbvk....klbbbbbbbbllk.",
    "klbbbvkkkkbbbbbbbbbllk..",
    ".klbbbbbbbbbbbbbbbkk....",
    ".kllbbbbvvbbbbbbkk......",
    "..klbbbbvvbbbbbbk.......",
    "..kkbbbbllbbbbbbk.......",
    "...kddbbbbbbbbddk.......",
    "....kddbbbbbbddk........",
    ".....kddbbbbddk.........",
    "......kddbbddk..........",
    ".......kddddk...........",
    "........kddk............",
    ".........kk.............",
)
