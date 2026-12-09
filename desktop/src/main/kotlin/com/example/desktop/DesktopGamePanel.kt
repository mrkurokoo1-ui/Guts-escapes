package com.example.desktop

import com.example.game.AppWallpaper
import com.example.game.BerserkEngine
import com.example.game.EngineSoundEvent
import com.example.game.GameScreen
import com.example.game.GameUiState
import com.example.game.GutsSkin
import com.example.game.MonsterSkin
import com.example.game.PursuerType
import com.example.game.shared.GameColor
import com.example.game.shared.GameColors
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Font
import java.awt.GradientPaint
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Rectangle
import java.awt.RenderingHints
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.MouseMotionAdapter
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import javax.swing.JPanel
import javax.swing.Timer
import kotlin.math.roundToInt

private data class ClickTarget(
    val rect: Rectangle,
    val onClick: () -> Unit,
)

private data class DragSliderTarget(
    val rect: Rectangle,
    val onFraction: (Float) -> Unit,
)

private data class DesktopColorPreset(
    val label: String,
    val argb: Long,
)

private val DESKTOP_COLOR_PRESETS = listOf(
    DesktopColorPreset("Black", 0xFF141218L),
    DesktopColorPreset("Red", 0xFFC9182BL),
    DesktopColorPreset("Blue", 0xFF1E6BFFL),
    DesktopColorPreset("Cyan", 0xFF00B8D9L),
    DesktopColorPreset("Green", 0xFF22A85AL),
    DesktopColorPreset("Violet", 0xFF7B3FE4L),
    DesktopColorPreset("Gold", 0xFFD49B27L),
    DesktopColorPreset("Orange", 0xFFE05A1BL),
    DesktopColorPreset("Steel", 0xFF4C5564L),
    DesktopColorPreset("White", 0xFFEAE2D6L),
)

class DesktopGamePanel : JPanel() {
    private val prefsRepo = DesktopPreferencesRepository()
    private var records = prefsRepo.load()
    private val engine = BerserkEngine()
    private val sound = DesktopSoundEngine().apply {
        enabled = records.soundEnabled
        masterVolume = records.sfxVolume
    }

    private var state: GameUiState = GameUiState(
        highScore = records.highScore,
        bestDistanceMeters = records.bestDistanceMeters,
        totalParries = records.totalParries,
        soundEnabled = records.soundEnabled,
        sfxVolume = records.sfxVolume,
        hapticsEnabled = false,
        screenShakeEnabled = records.screenShakeEnabled,
        selectedWallpaper = records.selectedWallpaper,
        uiButtonColorArgb = records.uiButtonColorArgb,
        cryingOrbs = records.cryingOrbs,
        autoBlockerRemainingSec = records.autoBlockerRemainingSec,
        selectedGutsSkin = records.selectedGutsSkin,
        unlockedGutsSkins = records.unlockedGutsSkins,
        selectedMonsterSkin = records.selectedMonsterSkin,
        unlockedMonsterSkins = records.unlockedMonsterSkins,
    )

    private var settingsReturnScreen = GameScreen.TITLE
    private var scrollOffset = 0
    private val clickTargets = mutableListOf<ClickTarget>()
    private val dragSliders = mutableListOf<DragSliderTarget>()
    private var activeSlider: DragSliderTarget? = null
    private var blockMouseHeld = false
    private var slideMouseHeld = false
    private var hoverPoint = java.awt.Point(-1, -1)

    private val wallpapers = mutableMapOf<AppWallpaper, BufferedImage>()
    private val titleFont: Font
    private val bodyFont: Font
    private val boldFont: Font
    private val smallFont: Font

    private var lastNanos = System.nanoTime()
    private val loopTimer: Timer

    init {
        preferredSize = Dimension(1200, 720)
        background = GameColors.EclipseObsidian.toAwt()
        isFocusable = true

        val cinzelBase = loadFont("cinzel.ttf", Font.BOLD, 28f)
        val groteskBase = loadFont("space_grotesk.ttf", Font.PLAIN, 15f)
        titleFont = cinzelBase.deriveFont(Font.BOLD, 40f)
        bodyFont = groteskBase.deriveFont(Font.PLAIN, 14f)
        boldFont = groteskBase.deriveFont(Font.BOLD, 14f)
        smallFont = groteskBase.deriveFont(Font.BOLD, 12f)

        for (wp in AppWallpaper.entries) {
            runCatching {
                javaClass.classLoader.getResourceAsStream(wp.assetFileName)?.use { stream ->
                    wallpapers[wp] = ImageIO.read(stream)
                }
            }
        }

        addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                when (e.keyCode) {
                    KeyEvent.VK_F -> if (state.screen == GameScreen.PLAYING) {
                        state = engine.onBlockChanged(state, true)
                    }
                    KeyEvent.VK_D, KeyEvent.VK_SHIFT -> if (state.screen == GameScreen.PLAYING) {
                        val (next, evt) = engine.onDashPressed(state)
                        evt?.let(::playSound)
                        state = next
                    }
                    KeyEvent.VK_W, KeyEvent.VK_UP, KeyEvent.VK_SPACE -> when (state.screen) {
                        GameScreen.PLAYING -> {
                            val (next, evt) = engine.onJumpPressed(state)
                            evt?.let(::playSound)
                            state = next
                        }
                        GameScreen.TITLE -> if (e.keyCode == KeyEvent.VK_SPACE) startRun()
                        else -> Unit
                    }
                    KeyEvent.VK_S, KeyEvent.VK_DOWN -> if (state.screen == GameScreen.PLAYING) {
                        val (next, evt) = engine.onSlideChanged(state, true)
                        evt?.let(::playSound)
                        state = next
                    }
                    KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> when (state.screen) {
                        GameScreen.PLAYING -> {
                            saveRecordsFromState()
                            state = state.copy(screen = GameScreen.PAUSED, isBlocking = false)
                        }
                        GameScreen.PAUSED -> state = state.copy(screen = GameScreen.PLAYING)
                        GameScreen.SETTINGS -> closeSettings()
                        GameScreen.ARMORY, GameScreen.BESTIARY -> backToTitle()
                        else -> Unit
                    }
                    KeyEvent.VK_R, KeyEvent.VK_ENTER -> {
                        if (state.screen == GameScreen.TITLE || state.screen == GameScreen.GAME_OVER) {
                            startRun()
                        }
                    }
                }
            }

            override fun keyReleased(e: KeyEvent) {
                when (e.keyCode) {
                    KeyEvent.VK_F -> state = engine.onBlockChanged(state, false)
                    KeyEvent.VK_S, KeyEvent.VK_DOWN -> {
                        val (next, evt) = engine.onSlideChanged(state, false)
                        evt?.let(::playSound)
                        state = next
                    }
                }
            }
        })

        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                requestFocusInWindow()
                val slider = dragSliders.lastOrNull { it.rect.contains(e.point) }
                if (slider != null) {
                    activeSlider = slider
                    val frac = ((e.x - slider.rect.x).toFloat() / slider.rect.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    slider.onFraction(frac)
                    return
                }
                if (state.screen == GameScreen.PLAYING) {
                    // Check HUD buttons first
                    val clickedHud = clickTargets.lastOrNull { it.rect.contains(e.point) }
                    if (clickedHud != null) {
                        clickedHud.onClick()
                        return
                    }
                } else {
                    val target = clickTargets.lastOrNull { it.rect.contains(e.point) }
                    target?.onClick()
                }
            }

            override fun mouseReleased(e: MouseEvent) {
                activeSlider = null
                if (blockMouseHeld) {
                    blockMouseHeld = false
                    state = engine.onBlockChanged(state, false)
                }
                if (slideMouseHeld) {
                    slideMouseHeld = false
                    val (next, _) = engine.onSlideChanged(state, false)
                    state = next
                }
            }
        })

        addMouseMotionListener(object : MouseMotionAdapter() {
            override fun mouseDragged(e: MouseEvent) {
                val slider = activeSlider ?: return
                val frac = ((e.x - slider.rect.x).toFloat() / slider.rect.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                slider.onFraction(frac)
            }

            override fun mouseMoved(e: MouseEvent) {
                hoverPoint = e.point
                val overInteractive = clickTargets.any { it.rect.contains(e.point) } || dragSliders.any { it.rect.contains(e.point) }
                cursor = Cursor.getPredefinedCursor(if (overInteractive) Cursor.HAND_CURSOR else Cursor.DEFAULT_CURSOR)
            }
        })

        addMouseWheelListener { e ->
            if (state.screen == GameScreen.SETTINGS || state.screen == GameScreen.ARMORY || state.screen == GameScreen.BESTIARY) {
                scrollOffset = (scrollOffset + e.wheelRotation * 42).coerceAtLeast(0)
            }
        }

        loopTimer = Timer(16) {
            val now = System.nanoTime()
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            if (state.screen == GameScreen.PLAYING) {
                val result = engine.step(state, dt)
                result.events.forEach(::playSound)
                state = result.state
                if (result.gameOverJustTriggered) {
                    saveRecordsFromState()
                }
            }
            repaint()
        }
        loopTimer.start()
    }

    private fun loadFont(name: String, style: Int, size: Float): Font {
        return runCatching {
            javaClass.classLoader.getResourceAsStream(name)?.use { stream ->
                Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(style, size)
            }
        }.getOrNull() ?: Font("SansSerif", style, size.toInt())
    }

    private fun startRun(pursuer: PursuerType = state.startingPursuer) {
        state = engine.createNewRun(
            startingPursuer = pursuer,
            isWideScreen = width >= height,
            recordsHighScore = state.highScore,
            recordsBestDist = state.bestDistanceMeters,
            recordsTotalParries = state.totalParries,
            cryingOrbs = state.cryingOrbs,
            autoBlockerRemainingSec = state.autoBlockerRemainingSec,
            selectedGutsSkin = state.selectedGutsSkin,
            unlockedGutsSkins = state.unlockedGutsSkins,
            selectedMonsterSkin = state.selectedMonsterSkin,
            unlockedMonsterSkins = state.unlockedMonsterSkins,
            soundEnabled = state.soundEnabled,
            sfxVolume = state.sfxVolume,
            hapticsEnabled = false,
            screenShakeEnabled = state.screenShakeEnabled,
            selectedWallpaper = state.selectedWallpaper,
            uiButtonColorArgb = state.uiButtonColorArgb,
        )
        sound.playWaveTransition()
        requestFocusInWindow()
    }

    private fun openSettings() {
        settingsReturnScreen = if (state.screen == GameScreen.PAUSED) GameScreen.PAUSED else GameScreen.TITLE
        scrollOffset = 0
        state = state.copy(screen = GameScreen.SETTINGS)
    }

    private fun closeSettings() {
        scrollOffset = 0
        state = state.copy(screen = settingsReturnScreen)
    }

    private fun backToTitle() {
        if (state.screen == GameScreen.PLAYING || state.screen == GameScreen.PAUSED) {
            saveRecordsFromState()
        }
        scrollOffset = 0
        state = state.copy(screen = GameScreen.TITLE, isBlocking = false)
    }

    private fun saveRecordsFromState() {
        records = records.copy(
            highScore = maxOf(records.highScore, state.score),
            bestDistanceMeters = maxOf(records.bestDistanceMeters, state.distanceMeters),
            totalParries = records.totalParries + state.parriesCount,
            highestWave = maxOf(records.highestWave, state.waveNumber),
            soundEnabled = state.soundEnabled,
            sfxVolume = state.sfxVolume,
            screenShakeEnabled = state.screenShakeEnabled,
            selectedWallpaper = state.selectedWallpaper,
            uiButtonColorArgb = state.uiButtonColorArgb,
            cryingOrbs = state.cryingOrbs,
            autoBlockerRemainingSec = state.autoBlockerRemainingSec,
            selectedGutsSkin = state.selectedGutsSkin,
            unlockedGutsSkins = state.unlockedGutsSkins,
            selectedMonsterSkin = state.selectedMonsterSkin,
            unlockedMonsterSkins = state.unlockedMonsterSkins,
        )
        prefsRepo.save(records)
    }

    private fun playSound(event: EngineSoundEvent) {
        when (event) {
            EngineSoundEvent.JUMP -> sound.playJump()
            EngineSoundEvent.SLIDE -> sound.playSlide()
            EngineSoundEvent.DASH -> sound.playDash()
            EngineSoundEvent.VAULT -> sound.playVault()
            EngineSoundEvent.ORB_PICKUP -> sound.playOrbPickup()
            EngineSoundEvent.BLOCK -> sound.playBlock()
            EngineSoundEvent.PARRY -> sound.playParry()
            EngineSoundEvent.HURT -> sound.playHurt()
            EngineSoundEvent.WAVE_CHANGE -> sound.playWaveTransition()
        }
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF)

        clickTargets.clear()
        dragSliders.clear()

        when (state.screen) {
            GameScreen.TITLE -> drawTitleScreen(g2)
            GameScreen.SETTINGS -> drawSettingsScreen(g2)
            GameScreen.ARMORY -> drawArmoryScreen(g2)
            GameScreen.BESTIARY -> drawBestiaryScreen(g2)
            GameScreen.PLAYING, GameScreen.PAUSED, GameScreen.GAME_OVER -> {
                DesktopRenderer.drawWorldAndEntities(g2, width.toFloat(), height.toFloat(), state, boldFont)
                drawGameHud(g2)
                if (state.screen == GameScreen.PAUSED) drawPauseOverlay(g2)
                if (state.screen == GameScreen.GAME_OVER) drawGameOverOverlay(g2)
            }
        }
    }

    private fun drawWallpaperBackdrop(g: Graphics2D, darkAlpha: Int = 185) {
        val wp = wallpapers[state.selectedWallpaper]
        if (wp != null) {
            val scale = maxOf(width.toFloat() / wp.width, height.toFloat() / wp.height)
            val dw = (wp.width * scale).roundToInt()
            val dh = (wp.height * scale).roundToInt()
            val dx = (width - dw) / 2
            val dy = (height - dh) / 2
            g.drawImage(wp, dx, dy, dw, dh, null)
        } else {
            g.color = GameColors.EclipseObsidian.toAwt()
            g.fillRect(0, 0, width, height)
        }
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        g.paint = GradientPaint(
            0f, 0f, Color(10, 8, 12, darkAlpha),
            0f, height.toFloat(), Color(uiBtn.red / 6, uiBtn.green / 6, uiBtn.blue / 6, (darkAlpha + 40).coerceAtMost(245)),
        )
        g.fillRect(0, 0, width, height)
    }

    private fun drawButton(
        g: Graphics2D,
        rect: Rectangle,
        text: String,
        bg: Color,
        fg: Color,
        border: Color,
        onClick: () -> Unit,
    ) {
        val hovered = rect.contains(hoverPoint)
        val fill = if (hovered) Color(
            (bg.red + 18).coerceAtMost(255),
            (bg.green + 18).coerceAtMost(255),
            (bg.blue + 18).coerceAtMost(255),
            bg.alpha,
        ) else bg
        g.color = fill
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12)
        g.color = border
        g.stroke = BasicStroke(if (hovered) 2.5f else 1.8f)
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12)

        g.font = boldFont
        val fm = g.fontMetrics
        val tx = rect.x + (rect.width - fm.stringWidth(text)) / 2
        val ty = rect.y + (rect.height + fm.ascent - fm.descent) / 2
        g.color = fg
        g.drawString(text, tx, ty)
        clickTargets += ClickTarget(rect, onClick)
    }

    private fun drawTitleScreen(g: Graphics2D) {
        drawWallpaperBackdrop(g, darkAlpha = 175)
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        val uiText = contrastAwtFor(uiBtn)
        val uiBorder = borderAwtFor(uiBtn)

        // Top Bar Pills
        val pillY = 18
        drawPill(g, 24, pillY, "BEST: ${state.highScore}", GameColors.GoldBehelit.toAwt())
        drawPill(g, 165, pillY, "DIST: ${state.bestDistanceMeters}m", GameColors.BoneParchment.toAwt())
        drawPill(g, 295, pillY, "ORBS: ${state.cryingOrbs}", GameColors.CrimsonGlow.toAwt())

        drawButton(
            g,
            Rectangle(width - 230, pillY, 100, 38),
            "SETTINGS",
            uiBtn,
            uiText,
            uiBorder,
        ) { openSettings() }

        drawButton(
            g,
            Rectangle(width - 118, pillY, 94, 38),
            if (state.soundEnabled) "SFX: ON" else "SFX: OFF",
            GameColors.CharcoalIron.toAwt(),
            GameColors.BoneParchment.toAwt(),
            uiBorder,
        ) {
            val next = !state.soundEnabled
            sound.enabled = next
            state = state.copy(soundEnabled = next)
            saveRecordsFromState()
        }

        // Hero Card
        val heroW = 680.coerceAtMost(width - 60)
        val heroX = (width - heroW) / 2
        val heroY = 92
        g.color = Color(21, 17, 24, 210)
        g.fillRoundRect(heroX, heroY, heroW, 184, 16, 16)
        g.color = uiBorder
        g.stroke = BasicStroke(2f)
        g.drawRoundRect(heroX, heroY, heroW, 184, 16, 16)

        g.font = titleFont
        val tStr = "GUTS: ECLIPSE"
        val tw = g.fontMetrics.stringWidth(tStr)
        g.color = GameColors.BoneParchment.toAwt()
        g.drawString(tStr, heroX + (heroW - tw) / 2, heroY + 64)

        g.font = bodyFont
        val sub = "PC & Android Cross-Platform Edition  |  16-Bit Pixel Berserk Survival"
        val sw = g.fontMetrics.stringWidth(sub)
        g.color = GameColors.DragonSilver.toAwt()
        g.drawString(sub, heroX + (heroW - sw) / 2, heroY + 98)

        val info = "Skin: ${state.selectedGutsSkin.displayName}   |   Wallpaper: ${state.selectedWallpaper.displayName}"
        val iw = g.fontMetrics.stringWidth(info)
        g.color = GameColors.GoldBehelit.toAwt()
        g.drawString(info, heroX + (heroW - iw) / 2, heroY + 128)

        // Small live preview of Guts & Pursuer inside Hero Card!
        DesktopRenderer.drawGutsPreview(g, state.selectedGutsSkin, heroX + 64f, heroY + 170f, 68f)
        DesktopRenderer.drawPursuerPreview(g, state.startingPursuer, state.selectedMonsterSkin, heroX + heroW - 68f, heroY + 170f, 76f)

        // Pursuer Selector Row
        val allPursuers = PursuerType.entries
        val cardW = ((width - 80 - (allPursuers.size - 1) * 8) / allPursuers.size).coerceIn(120, 175)
        val rowW = allPursuers.size * cardW + (allPursuers.size - 1) * 8
        var cx = (width - rowW) / 2
        val py = 304
        for (p in allPursuers) {
            val selected = p == state.startingPursuer
            val r = Rectangle(cx, py, cardW, 74)
            g.color = if (selected) Color(32, 26, 40, 240) else Color(14, 11, 18, 210)
            g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10)
            g.color = if (selected) uiBorder else GameColors.ShadowSteel.toAwt()
            g.stroke = BasicStroke(if (selected) 2.4f else 1.2f)
            g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10)

            g.font = boldFont
            g.color = if (selected) p.accentColor.toAwt() else GameColors.BoneParchment.toAwt()
            g.drawString(p.displayName, r.x + 10, r.y + 28)

            g.font = smallFont
            g.color = GameColors.AshGrey.toAwt()
            g.drawString("Tier ${p.difficultyRank}/6", r.x + 10, r.y + 52)
            clickTargets += ClickTarget(r) { state = state.copy(startingPursuer = p) }
            cx += cardW + 8
        }

        // Primary CTA Deck
        val ctaW = 540.coerceAtMost(width - 60)
        val ctaX = (width - ctaW) / 2
        drawButton(g, Rectangle(ctaX, 410, ctaW, 56), "START RUN  [SPACE]", uiBtn, uiText, uiBorder) { startRun() }

        val thirdW = (ctaW - 16) / 3
        drawButton(g, Rectangle(ctaX, 480, thirdW, 48), "SETTINGS", uiBtn, uiText, uiBorder) { openSettings() }
        drawButton(
            g,
            Rectangle(ctaX + thirdW + 8, 480, thirdW, 48),
            "SHRINE & SKINS",
            Color(24, 20, 28, 225),
            GameColors.GoldBehelit.toAwt(),
            GameColors.GoldBehelit.toAwt(),
        ) {
            scrollOffset = 0
            state = state.copy(screen = GameScreen.ARMORY)
        }
        drawButton(
            g,
            Rectangle(ctaX + (thirdW + 8) * 2, 480, thirdW, 48),
            "BESTIARY",
            Color(24, 20, 28, 225),
            GameColors.DragonSilver.toAwt(),
            GameColors.DragonSilver.toAwt(),
        ) {
            scrollOffset = 0
            state = state.copy(screen = GameScreen.BESTIARY)
        }

        g.font = smallFont
        val hint = "Controls: W / Up / Space = Jump  |  S / Down = Slide & Drop  |  D / Shift = Shadow Dash  |  F = Block / Parry"
        val hw = g.fontMetrics.stringWidth(hint)
        g.color = GameColors.DragonSilver.toAwt()
        g.drawString(hint, (width - hw) / 2, height - 28)
    }

    private fun drawSettingsScreen(g: Graphics2D) {
        drawWallpaperBackdrop(g, darkAlpha = 210)
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        val uiText = contrastAwtFor(uiBtn)
        val uiBorder = borderAwtFor(uiBtn)

        drawButton(g, Rectangle(24, 18, 96, 40), "< BACK", GameColors.CharcoalIron.toAwt(), GameColors.BoneParchment.toAwt(), uiBorder) {
            closeSettings()
        }
        g.font = titleFont.deriveFont(28f)
        g.color = GameColors.BoneParchment.toAwt()
        g.drawString("SETTINGS & THEME", 136, 48)

        val panelW = 740.coerceAtMost(width - 64)
        val px = (width - panelW) / 2
        val baseY = 84 - scrollOffset

        // Audio & Feedback Card
        val audioY = baseY
        g.color = Color(21, 17, 24, 232)
        g.fillRoundRect(px, audioY, panelW, 180, 14, 14)
        g.color = uiBorder
        g.stroke = BasicStroke(1.5f)
        g.drawRoundRect(px, audioY, panelW, 180, 14, 14)

        g.font = boldFont
        g.color = GameColors.GoldBehelit.toAwt()
        g.drawString("AUDIO & GAMEPLAY FEEL", px + 18, audioY + 28)

        drawButton(
            g,
            Rectangle(px + 18, audioY + 46, 190, 38),
            if (state.soundEnabled) "SOUND: ON" else "SOUND: OFF",
            uiBtn, uiText, uiBorder,
        ) {
            val next = !state.soundEnabled
            sound.enabled = next
            state = state.copy(soundEnabled = next)
            saveRecordsFromState()
        }

        drawButton(
            g,
            Rectangle(px + 224, audioY + 46, 230, 38),
            if (state.screenShakeEnabled) "SCREEN SHAKE: ON" else "SCREEN SHAKE: OFF",
            GameColors.CharcoalIron.toAwt(),
            GameColors.BoneParchment.toAwt(),
            uiBorder,
        ) {
            state = state.copy(screenShakeEnabled = !state.screenShakeEnabled)
            saveRecordsFromState()
        }

        g.font = boldFont
        g.color = GameColors.BoneParchment.toAwt()
        g.drawString("SFX Volume: ${(state.sfxVolume * 100).roundToInt()}%", px + 18, audioY + 114)
        drawSlider(g, Rectangle(px + 18, audioY + 126, panelW - 36, 24), state.sfxVolume, uiBorder) { frac ->
            sound.masterVolume = frac
            state = state.copy(sfxVolume = frac)
            saveRecordsFromState()
        }

        // UI Button Color Mixer Card
        val colorY = audioY + 198
        g.color = Color(21, 17, 24, 232)
        g.fillRoundRect(px, colorY, panelW, 250, 14, 14)
        g.color = uiBorder
        g.drawRoundRect(px, colorY, panelW, 250, 14, 14)

        g.font = boldFont
        g.color = uiBorder
        val hex = "#%02X%02X%02X".format(uiBtn.red, uiBtn.green, uiBtn.blue)
        g.drawString("UI BUTTONS & MENU COLOR ($hex)", px + 18, colorY + 28)

        var sx = px + 18
        var sy = colorY + 42
        for (preset in DESKTOP_COLOR_PRESETS) {
            val swCol = GameColor(preset.argb).toAwt()
            val swText = contrastAwtFor(swCol)
            val swBorder = borderAwtFor(swCol)
            val wChip = 64
            if (sx + wChip > px + panelW - 18) {
                sx = px + 18
                sy += 40
            }
            drawButton(g, Rectangle(sx, sy, wChip, 34), preset.label, swCol, swText, swBorder) {
                state = state.copy(uiButtonColorArgb = preset.argb)
                saveRecordsFromState()
            }
            sx += wChip + 8
        }

        val rVal = uiBtn.red
        val gVal = uiBtn.green
        val bVal = uiBtn.blue
        fun setRgb(r: Int, gr: Int, b: Int) {
            val packed = (0xFFL shl 24) or ((r.toLong() and 0xFFL) shl 16) or ((gr.toLong() and 0xFFL) shl 8) or (b.toLong() and 0xFFL)
            state = state.copy(uiButtonColorArgb = packed)
            saveRecordsFromState()
        }

        val sliderBaseY = colorY + 132
        g.font = smallFont
        g.color = Color(235, 70, 85)
        g.drawString("RED ($rVal)", px + 18, sliderBaseY + 14)
        drawSlider(g, Rectangle(px + 115, sliderBaseY, panelW - 140, 20), rVal / 255f, Color(235, 70, 85)) { f ->
            setRgb((f * 255f).roundToInt(), gVal, bVal)
        }

        g.color = Color(70, 205, 115)
        g.drawString("GREEN ($gVal)", px + 18, sliderBaseY + 46)
        drawSlider(g, Rectangle(px + 115, sliderBaseY + 32, panelW - 140, 20), gVal / 255f, Color(70, 205, 115)) { f ->
            setRgb(rVal, (f * 255f).roundToInt(), bVal)
        }

        g.color = Color(70, 145, 255)
        g.drawString("BLUE ($bVal)", px + 18, sliderBaseY + 78)
        drawSlider(g, Rectangle(px + 115, sliderBaseY + 64, panelW - 140, 20), bVal / 255f, Color(70, 145, 255)) { f ->
            setRgb(rVal, gVal, (f * 255f).roundToInt())
        }

        // Wallpapers Card
        val wpY = colorY + 268
        g.font = boldFont
        g.color = GameColors.DragonSilver.toAwt()
        g.drawString("APP WALLPAPER (Scroll wheel to view all)", px, wpY + 14)
        var wy = wpY + 26
        for (wp in AppWallpaper.entries) {
            val selected = wp == state.selectedWallpaper
            val rect = Rectangle(px, wy, panelW, 64)
            g.color = Color(21, 17, 24, 232)
            g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10)
            g.color = if (selected) uiBorder else GameColors.ShadowSteel.toAwt()
            g.stroke = BasicStroke(if (selected) 2.2f else 1.2f)
            g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10)

            val thumb = wallpapers[wp]
            if (thumb != null) {
                g.drawImage(thumb, rect.x + 10, rect.y + 8, 76, 48, null)
            }
            g.font = boldFont
            g.color = if (selected) GameColors.GoldBehelit.toAwt() else GameColors.BoneParchment.toAwt()
            g.drawString(wp.displayName + if (selected) "  [ACTIVE]" else "", rect.x + 100, rect.y + 28)
            g.font = smallFont
            g.color = GameColors.AshGrey.toAwt()
            g.drawString(wp.description, rect.x + 100, rect.y + 48)
            clickTargets += ClickTarget(rect) {
                state = state.copy(selectedWallpaper = wp)
                saveRecordsFromState()
            }
            wy += 74
        }
    }

    private fun drawArmoryScreen(g: Graphics2D) {
        drawWallpaperBackdrop(g, darkAlpha = 215)
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        val uiText = contrastAwtFor(uiBtn)
        val uiBorder = borderAwtFor(uiBtn)

        drawButton(g, Rectangle(24, 18, 96, 40), "< BACK", GameColors.CharcoalIron.toAwt(), GameColors.BoneParchment.toAwt(), uiBorder) {
            backToTitle()
        }
        g.font = titleFont.deriveFont(26f)
        g.color = GameColors.BoneParchment.toAwt()
        g.drawString("BEHELIT SHRINE & SKINS", 136, 48)
        drawPill(g, width - 150, 18, "ORBS: ${state.cryingOrbs}", GameColors.CrimsonGlow.toAwt())

        val pw = 760.coerceAtMost(width - 60)
        val px = (width - pw) / 2
        var y = 84 - scrollOffset

        // Auto-Blocker
        g.color = Color(21, 17, 24, 232)
        g.fillRoundRect(px, y, pw, 108, 12, 12)
        g.color = GameColors.GoldBehelit.toAwt()
        g.stroke = BasicStroke(1.5f)
        g.drawRoundRect(px, y, pw, 108, 12, 12)
        g.font = boldFont
        g.drawString("AEGIS AUTO-BLOCKER  (Remaining: ${state.autoBlockerRemainingSec.toInt()}s)", px + 16, y + 28)
        g.font = smallFont
        g.color = GameColors.AshGrey.toAwt()
        g.drawString("Automatically parries & reflects incoming monster projectiles.", px + 16, y + 48)

        drawButton(
            g,
            Rectangle(px + 16, y + 60, 210, 36),
            "2 MIN · ${GameUiState.AUTO_BLOCK_2_MIN_COST} ORBS",
            uiBtn, uiText, uiBorder,
        ) {
            if (state.cryingOrbs >= GameUiState.AUTO_BLOCK_2_MIN_COST) {
                state = state.copy(
                    cryingOrbs = state.cryingOrbs - GameUiState.AUTO_BLOCK_2_MIN_COST,
                    autoBlockerRemainingSec = state.autoBlockerRemainingSec + GameUiState.AUTO_BLOCK_2_MIN_SEC,
                )
                sound.playOrbPickup()
                saveRecordsFromState()
            }
        }
        drawButton(
            g,
            Rectangle(px + 240, y + 60, 210, 36),
            "5 MIN · ${GameUiState.AUTO_BLOCK_5_MIN_COST} ORBS",
            GameColors.FemtoViolet.toAwt(),
            GameColors.BoneParchment.toAwt(),
            GameColors.FemtoGlow.toAwt(),
        ) {
            if (state.cryingOrbs >= GameUiState.AUTO_BLOCK_5_MIN_COST) {
                state = state.copy(
                    cryingOrbs = state.cryingOrbs - GameUiState.AUTO_BLOCK_5_MIN_COST,
                    autoBlockerRemainingSec = state.autoBlockerRemainingSec + GameUiState.AUTO_BLOCK_5_MIN_SEC,
                )
                sound.playOrbPickup()
                saveRecordsFromState()
            }
        }
        y += 126

        g.font = boldFont
        g.color = GameColors.CrimsonGlow.toAwt()
        g.drawString("GUTS PIXEL SKINS (Scroll mouse wheel)", px, y + 14)
        y += 24
        for (skin in GutsSkin.entries) {
            val unlocked = skin in state.unlockedGutsSkins
            val equipped = skin == state.selectedGutsSkin
            g.color = Color(21, 17, 24, 232)
            g.fillRoundRect(px, y, pw, 72, 10, 10)
            g.color = if (equipped) GameColors.GoldBehelit.toAwt() else GameColors.ShadowSteel.toAwt()
            g.drawRoundRect(px, y, pw, 72, 10, 10)

            DesktopRenderer.drawGutsPreview(g, skin, px + 44f, y + 64f, 54f)
            g.font = boldFont
            g.color = GameColors.BoneParchment.toAwt()
            g.drawString(skin.displayName, px + 92, y + 28)
            g.font = smallFont
            g.color = GameColors.AshGrey.toAwt()
            g.drawString(skin.description, px + 92, y + 48)

            val btnLabel = when {
                equipped -> "EQUIPPED"
                unlocked -> "EQUIP"
                else -> "${skin.orbCost} ORBS"
            }
            drawButton(
                g,
                Rectangle(px + pw - 134, y + 18, 118, 36),
                btnLabel,
                if (equipped) GameColors.CharcoalIron.toAwt() else uiBtn,
                if (equipped) GameColors.GoldBehelit.toAwt() else uiText,
                if (equipped) GameColors.GoldBehelit.toAwt() else uiBorder,
            ) {
                if (unlocked) {
                    state = state.copy(selectedGutsSkin = skin)
                    sound.playVault()
                    saveRecordsFromState()
                } else if (state.cryingOrbs >= skin.orbCost) {
                    state = state.copy(
                        cryingOrbs = state.cryingOrbs - skin.orbCost,
                        unlockedGutsSkins = state.unlockedGutsSkins + skin,
                        selectedGutsSkin = skin,
                    )
                    sound.playParry()
                    saveRecordsFromState()
                }
            }
            y += 82
        }

        y += 10
        g.font = boldFont
        g.color = GameColors.FemtoGlow.toAwt()
        g.drawString("MONSTER PIXEL SKINS", px, y + 14)
        y += 24
        for (skin in MonsterSkin.entries) {
            val unlocked = skin in state.unlockedMonsterSkins
            val equipped = skin == state.selectedMonsterSkin
            g.color = Color(21, 17, 24, 232)
            g.fillRoundRect(px, y, pw, 72, 10, 10)
            g.color = if (equipped) GameColors.FemtoGlow.toAwt() else GameColors.ShadowSteel.toAwt()
            g.drawRoundRect(px, y, pw, 72, 10, 10)

            DesktopRenderer.drawPursuerPreview(g, state.startingPursuer, skin, px + 44f, y + 64f, 54f)
            g.font = boldFont
            g.color = GameColors.BoneParchment.toAwt()
            g.drawString(skin.displayName, px + 92, y + 28)
            g.font = smallFont
            g.color = GameColors.AshGrey.toAwt()
            g.drawString(skin.description, px + 92, y + 48)

            val btnLabel = when {
                equipped -> "EQUIPPED"
                unlocked -> "EQUIP"
                else -> "${skin.orbCost} ORBS"
            }
            drawButton(
                g,
                Rectangle(px + pw - 134, y + 18, 118, 36),
                btnLabel,
                if (equipped) GameColors.CharcoalIron.toAwt() else GameColors.FemtoViolet.toAwt(),
                if (equipped) GameColors.FemtoGlow.toAwt() else GameColors.BoneParchment.toAwt(),
                GameColors.FemtoGlow.toAwt(),
            ) {
                if (unlocked) {
                    state = state.copy(selectedMonsterSkin = skin)
                    sound.playVault()
                    saveRecordsFromState()
                } else if (state.cryingOrbs >= skin.orbCost) {
                    state = state.copy(
                        cryingOrbs = state.cryingOrbs - skin.orbCost,
                        unlockedMonsterSkins = state.unlockedMonsterSkins + skin,
                        selectedMonsterSkin = skin,
                    )
                    sound.playParry()
                    saveRecordsFromState()
                }
            }
            y += 82
        }
    }

    private fun drawBestiaryScreen(g: Graphics2D) {
        drawWallpaperBackdrop(g, darkAlpha = 215)
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        val uiText = contrastAwtFor(uiBtn)
        val uiBorder = borderAwtFor(uiBtn)

        drawButton(g, Rectangle(24, 18, 96, 40), "< BACK", GameColors.CharcoalIron.toAwt(), GameColors.BoneParchment.toAwt(), uiBorder) {
            backToTitle()
        }
        g.font = titleFont.deriveFont(26f)
        g.color = GameColors.BoneParchment.toAwt()
        g.drawString("APOSTLE BESTIARY", 136, 48)

        val pw = 760.coerceAtMost(width - 60)
        val px = (width - pw) / 2
        var y = 84 - scrollOffset
        for (p in PursuerType.entries) {
            g.color = Color(21, 17, 24, 232)
            g.fillRoundRect(px, y, pw, 86, 12, 12)
            g.color = p.accentColor.toAwt()
            g.stroke = BasicStroke(1.5f)
            g.drawRoundRect(px, y, pw, 86, 12, 12)

            DesktopRenderer.drawPursuerPreview(g, p, state.selectedMonsterSkin, px + 50f, y + 76f, 64f)
            g.font = boldFont
            g.color = p.accentColor.toAwt()
            g.drawString("${p.displayName.uppercase()}  ·  TIER ${p.difficultyRank}/6", px + 104, y + 28)
            g.font = smallFont
            g.color = GameColors.BoneParchment.toAwt()
            g.drawString("${p.subtitle}  ·  ${p.attackName}", px + 104, y + 48)
            g.color = GameColors.AshGrey.toAwt()
            g.drawString(p.description, px + 104, y + 68)

            drawButton(g, Rectangle(px + pw - 116, y + 24, 96, 38), "FIGHT", uiBtn, uiText, uiBorder) {
                startRun(p)
            }
            y += 98
        }
    }

    private fun drawGameHud(g: Graphics2D) {
        val uiBorder = borderAwtFor(GameColor(state.uiButtonColorArgb).toAwt())
        drawPill(g, 18, 16, "HP: ${state.health}/${state.maxHealth}  |  GUARD ${(state.guardStamina * 100).roundToInt()}%", GameColors.CrimsonGlow.toAwt())
        drawPill(g, 260, 16, "W${state.waveNumber} · ${state.currentPursuer.displayName} (${state.currentBiome.title})", state.currentPursuer.accentColor.toAwt())
        drawPill(g, width - 380, 16, "SOULS ${state.score}  ·  ${state.distanceMeters}m  ·  ORBS ${state.cryingOrbs}", GameColors.GoldBehelit.toAwt())

        drawButton(g, Rectangle(width - 116, 14, 96, 34), "PAUSE [P]", GameColors.CharcoalIron.toAwt(), GameColors.BoneParchment.toAwt(), uiBorder) {
            if (state.screen == GameScreen.PLAYING) {
                saveRecordsFromState()
                state = state.copy(screen = GameScreen.PAUSED, isBlocking = false)
            }
        }
    }

    private fun drawPauseOverlay(g: Graphics2D) {
        g.color = Color(8, 6, 10, 185)
        g.fillRect(0, 0, width, height)
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        val uiText = contrastAwtFor(uiBtn)
        val uiBorder = borderAwtFor(uiBtn)

        val cw = 360
        val ch = 300
        val cx = (width - cw) / 2
        val cy = (height - ch) / 2
        g.color = GameColors.CharcoalIron.toAwt()
        g.fillRoundRect(cx, cy, cw, ch, 14, 14)
        g.color = uiBorder
        g.stroke = BasicStroke(2f)
        g.drawRoundRect(cx, cy, cw, ch, 14, 14)

        g.font = titleFont.deriveFont(24f)
        g.color = GameColors.BoneParchment.toAwt()
        g.drawString("ECLIPSE PAUSED", cx + 68, cy + 44)

        drawButton(g, Rectangle(cx + 30, cy + 72, cw - 60, 44), "RESUME", uiBtn, uiText, uiBorder) {
            state = state.copy(screen = GameScreen.PLAYING)
        }
        drawButton(g, Rectangle(cx + 30, cy + 126, cw - 60, 44), "SETTINGS & THEME", GameColors.CharcoalIron.toAwt(), GameColors.BoneParchment.toAwt(), uiBorder) {
            openSettings()
        }
        drawButton(g, Rectangle(cx + 30, cy + 180, cw - 60, 44), "RESTART [R]", GameColors.CharcoalIron.toAwt(), GameColors.DragonSilver.toAwt(), GameColors.DragonSilver.toAwt()) {
            startRun()
        }
        drawButton(g, Rectangle(cx + 30, cy + 234, cw - 60, 44), "TITLE SCREEN", GameColors.CharcoalIron.toAwt(), GameColors.AshGrey.toAwt(), GameColors.ShadowSteel.toAwt()) {
            backToTitle()
        }
    }

    private fun drawGameOverOverlay(g: Graphics2D) {
        g.color = Color(8, 6, 10, 200)
        g.fillRect(0, 0, width, height)
        val uiBtn = GameColor(state.uiButtonColorArgb).toAwt()
        val uiText = contrastAwtFor(uiBtn)
        val uiBorder = borderAwtFor(uiBtn)

        val cw = 400
        val ch = 260
        val cx = (width - cw) / 2
        val cy = (height - ch) / 2
        g.color = GameColors.CharcoalIron.toAwt()
        g.fillRoundRect(cx, cy, cw, ch, 14, 14)
        g.color = uiBorder
        g.stroke = BasicStroke(2f)
        g.drawRoundRect(cx, cy, cw, ch, 14, 14)

        g.font = titleFont.deriveFont(22f)
        g.color = GameColors.CrimsonGlow.toAwt()
        g.drawString("CLAIMED BY THE ECLIPSE", cx + 36, cy + 44)

        g.font = boldFont
        g.color = GameColors.GoldBehelit.toAwt()
        g.drawString("SOULS: ${state.score}   |   DIST: ${state.distanceMeters}m   |   ORBS: +${state.runOrbsCollected}", cx + 36, cy + 88)

        drawButton(g, Rectangle(cx + 30, cy + 126, cw - 60, 46), "FIGHT AGAIN [R]", uiBtn, uiText, uiBorder) {
            startRun()
        }
        drawButton(g, Rectangle(cx + 30, cy + 184, cw - 60, 44), "TITLE SCREEN", GameColors.CharcoalIron.toAwt(), GameColors.DragonSilver.toAwt(), GameColors.DragonSilver.toAwt()) {
            backToTitle()
        }
    }

    private fun drawPill(g: Graphics2D, x: Int, y: Int, text: String, textColor: Color) {
        g.font = smallFont
        val w = g.fontMetrics.stringWidth(text) + 20
        g.color = Color(21, 17, 24, 220)
        g.fillRoundRect(x, y, w, 30, 8, 8)
        g.color = GameColors.ShadowSteel.toAwt()
        g.stroke = BasicStroke(1.2f)
        g.drawRoundRect(x, y, w, 30, 8, 8)
        g.color = textColor
        g.drawString(text, x + 10, y + 20)
    }

    private fun drawSlider(g: Graphics2D, rect: Rectangle, value: Float, accent: Color, onFraction: (Float) -> Unit) {
        g.color = GameColors.EclipseObsidian.toAwt()
        g.fillRoundRect(rect.x, rect.y + rect.height / 2 - 4, rect.width, 8, 6, 6)
        val fillW = (rect.width * value.coerceIn(0f, 1f)).roundToInt()
        g.color = accent
        g.fillRoundRect(rect.x, rect.y + rect.height / 2 - 4, fillW, 8, 6, 6)
        val knobX = rect.x + fillW
        g.fillOval(knobX - 8, rect.y + rect.height / 2 - 8, 16, 16)
        g.color = GameColors.BoneParchment.toAwt()
        g.drawOval(knobX - 8, rect.y + rect.height / 2 - 8, 16, 16)
        dragSliders += DragSliderTarget(rect, onFraction)
    }

    fun disposeResources() {
        loopTimer.stop()
        sound.release()
    }
}
