package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.game.render.drawAfterimages
import com.example.game.render.drawCallouts
import com.example.game.render.drawEvolvingWorld
import com.example.game.render.drawGuts
import com.example.game.render.drawObstacles
import com.example.game.render.drawOrbs
import com.example.game.render.drawParticles
import com.example.game.render.drawPlatforms
import com.example.game.render.drawProjectiles
import com.example.game.render.drawPursuer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BerserkGameCanvas(
    state: GameUiState,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val shakeMag = if (state.screenShakeEnabled) state.screenShake * 10f else 0f
        val shakeX = if (shakeMag > 0.2f) sin(state.runCycle * 19f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.2f) cos(state.runCycle * 23f) * shakeMag * 0.7f else 0f

        drawContext.canvas.save()
        drawContext.canvas.translate(shakeX, shakeY)

        drawEvolvingWorld(w, h, state)
        drawPlatforms(w, h, state.platforms, state)
        drawObstacles(w, h, state.obstacles)
        drawOrbs(w, h, state.orbs)
        drawPursuer(w, h, state)
        drawAfterimages(w, h, state.afterimages, state.selectedGutsSkin)
        drawGuts(w, h, state)
        drawProjectiles(w, h, state.projectiles, state.selectedMonsterSkin)
        drawParticles(w, h, state.particles)
        drawCallouts(w, h, state.callouts, textMeasurer)

        drawContext.canvas.restore()
    }
}
