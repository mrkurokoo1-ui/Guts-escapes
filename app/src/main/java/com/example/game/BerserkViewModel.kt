package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GamePreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BerserkViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = GamePreferencesRepository(application)
    private val engine = BerserkEngine()
    private val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var latestWideScreen = false
    private var settingsReturnScreen: GameScreen = GameScreen.TITLE

    init {
        viewModelScope.launch {
            prefsRepo.recordsFlow.collect { records ->
                soundEngine.enabled = records.soundEnabled
                soundEngine.masterVolume = records.sfxVolume
                _uiState.update { state ->
                    state.copy(
                        highScore = maxOf(state.highScore, records.highScore),
                        bestDistanceMeters = maxOf(state.bestDistanceMeters, records.bestDistanceMeters),
                        totalParries = maxOf(state.totalParries, records.totalParries),
                        soundEnabled = records.soundEnabled,
                        sfxVolume = records.sfxVolume,
                        hapticsEnabled = records.hapticsEnabled,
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
                }
            }
        }
    }

    fun updateScreenSize(isWideScreen: Boolean) {
        latestWideScreen = isWideScreen
        _uiState.update { engine.updateLayoutWidth(it, isWideScreen) }
    }

    fun selectStartingPursuer(pursuer: PursuerType) {
        _uiState.update { it.copy(startingPursuer = pursuer) }
    }

    fun startGame(pursuer: PursuerType = _uiState.value.startingPursuer) {
        val current = _uiState.value
        val fresh = engine.createNewRun(
            startingPursuer = pursuer,
            isWideScreen = latestWideScreen,
            recordsHighScore = current.highScore,
            recordsBestDist = current.bestDistanceMeters,
            recordsTotalParries = current.totalParries,
            cryingOrbs = current.cryingOrbs,
            autoBlockerRemainingSec = current.autoBlockerRemainingSec,
            selectedGutsSkin = current.selectedGutsSkin,
            unlockedGutsSkins = current.unlockedGutsSkins,
            selectedMonsterSkin = current.selectedMonsterSkin,
            unlockedMonsterSkins = current.unlockedMonsterSkins,
            soundEnabled = current.soundEnabled,
            sfxVolume = current.sfxVolume,
            hapticsEnabled = current.hapticsEnabled,
            screenShakeEnabled = current.screenShakeEnabled,
            selectedWallpaper = current.selectedWallpaper,
            uiButtonColorArgb = current.uiButtonColorArgb,
        )
        _uiState.value = fresh
        soundEngine.playWaveTransition()
    }

    fun openBestiary() {
        _uiState.update { it.copy(screen = GameScreen.BESTIARY) }
    }

    fun openArmory() {
        _uiState.update { it.copy(screen = GameScreen.ARMORY) }
    }

    fun openSettings() {
        val curr = _uiState.value.screen
        settingsReturnScreen = if (curr == GameScreen.PAUSED) GameScreen.PAUSED else GameScreen.TITLE
        _uiState.update { it.copy(screen = GameScreen.SETTINGS) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(screen = settingsReturnScreen) }
    }

    fun backToTitle() {
        val st = _uiState.value
        if (st.screen == GameScreen.PLAYING || st.screen == GameScreen.PAUSED) {
            persistRunProgress(st)
        }
        _uiState.update { it.copy(screen = GameScreen.TITLE, isBlocking = false) }
    }

    fun togglePause() {
        _uiState.update { state ->
            when (state.screen) {
                GameScreen.PLAYING -> {
                    persistRunProgress(state)
                    state.copy(screen = GameScreen.PAUSED, isBlocking = false)
                }
                GameScreen.PAUSED -> state.copy(screen = GameScreen.PLAYING)
                else -> state
            }
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundEngine.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
        saveSettingsSnapshot()
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        soundEngine.masterVolume = clamped
        _uiState.update { it.copy(sfxVolume = clamped) }
        saveSettingsSnapshot()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hapticsEnabled = enabled) }
        saveSettingsSnapshot()
    }

    fun setScreenShakeEnabled(enabled: Boolean) {
        _uiState.update { it.copy(screenShakeEnabled = enabled) }
        saveSettingsSnapshot()
    }

    fun selectWallpaper(wallpaper: AppWallpaper) {
        _uiState.update { it.copy(selectedWallpaper = wallpaper) }
        saveSettingsSnapshot()
    }

    fun setUiButtonColor(argb: Long) {
        _uiState.update { it.copy(uiButtonColorArgb = argb) }
        saveSettingsSnapshot()
    }

    fun buyAutoBlocker(durationSec: Float, orbCost: Int) {
        val st = _uiState.value
        if (st.cryingOrbs < orbCost) return
        val updatedOrbs = st.cryingOrbs - orbCost
        val updatedTimer = st.autoBlockerRemainingSec + durationSec
        _uiState.update {
            it.copy(
                cryingOrbs = updatedOrbs,
                autoBlockerRemainingSec = updatedTimer,
            )
        }
        soundEngine.playOrbPickup()
        saveShopSnapshot()
    }

    fun selectOrBuyGutsSkin(skin: GutsSkin) {
        val st = _uiState.value
        if (skin in st.unlockedGutsSkins) {
            _uiState.update { it.copy(selectedGutsSkin = skin) }
            soundEngine.playVault()
            saveShopSnapshot()
        } else if (st.cryingOrbs >= skin.orbCost) {
            _uiState.update {
                it.copy(
                    cryingOrbs = it.cryingOrbs - skin.orbCost,
                    unlockedGutsSkins = it.unlockedGutsSkins + skin,
                    selectedGutsSkin = skin,
                )
            }
            soundEngine.playParry()
            saveShopSnapshot()
        }
    }

    fun selectOrBuyMonsterSkin(skin: MonsterSkin) {
        val st = _uiState.value
        if (skin in st.unlockedMonsterSkins) {
            _uiState.update { it.copy(selectedMonsterSkin = skin) }
            soundEngine.playVault()
            saveShopSnapshot()
        } else if (st.cryingOrbs >= skin.orbCost) {
            _uiState.update {
                it.copy(
                    cryingOrbs = it.cryingOrbs - skin.orbCost,
                    unlockedMonsterSkins = it.unlockedMonsterSkins + skin,
                    selectedMonsterSkin = skin,
                )
            }
            soundEngine.playParry()
            saveShopSnapshot()
        }
    }

    fun jump() {
        _uiState.update { state ->
            val (next, event) = engine.onJumpPressed(state)
            event?.let(::dispatchSound)
            next
        }
    }

    fun setSlideHeld(held: Boolean) {
        _uiState.update { state ->
            val (next, event) = engine.onSlideChanged(state, held)
            event?.let(::dispatchSound)
            next
        }
    }

    fun dash() {
        _uiState.update { state ->
            val (next, event) = engine.onDashPressed(state)
            event?.let(::dispatchSound)
            next
        }
    }

    fun setBlockHeld(held: Boolean) {
        _uiState.update { state ->
            engine.onBlockChanged(state, held)
        }
    }

    fun tickFrame(dtSeconds: Float) {
        val current = _uiState.value
        if (current.screen != GameScreen.PLAYING) return

        val result = engine.step(current, dtSeconds)
        result.events.forEach(::dispatchSound)
        _uiState.value = result.state

        if (result.gameOverJustTriggered) {
            persistRunProgress(result.state)
        }
    }

    private fun persistRunProgress(finalState: GameUiState) {
        viewModelScope.launch {
            prefsRepo.saveRunResult(
                score = finalState.score,
                distanceMeters = finalState.distanceMeters,
                parriesThisRun = finalState.parriesCount,
                waveReached = finalState.waveNumber,
                cryingOrbsTotal = finalState.cryingOrbs,
                autoBlockerRemainingSec = finalState.autoBlockerRemainingSec,
            )
        }
    }

    private fun saveShopSnapshot() {
        val st = _uiState.value
        viewModelScope.launch {
            prefsRepo.saveShopState(
                cryingOrbs = st.cryingOrbs,
                autoBlockerRemainingSec = st.autoBlockerRemainingSec,
                selectedGutsSkin = st.selectedGutsSkin,
                unlockedGutsSkins = st.unlockedGutsSkins,
                selectedMonsterSkin = st.selectedMonsterSkin,
                unlockedMonsterSkins = st.unlockedMonsterSkins,
            )
        }
    }

    private fun saveSettingsSnapshot() {
        val st = _uiState.value
        viewModelScope.launch {
            prefsRepo.saveSettings(
                soundEnabled = st.soundEnabled,
                sfxVolume = st.sfxVolume,
                hapticsEnabled = st.hapticsEnabled,
                screenShakeEnabled = st.screenShakeEnabled,
                selectedWallpaper = st.selectedWallpaper,
                uiButtonColorArgb = st.uiButtonColorArgb,
            )
        }
    }

    private fun dispatchSound(event: EngineSoundEvent) {
        when (event) {
            EngineSoundEvent.JUMP -> soundEngine.playJump()
            EngineSoundEvent.SLIDE -> soundEngine.playSlide()
            EngineSoundEvent.DASH -> soundEngine.playDash()
            EngineSoundEvent.VAULT -> soundEngine.playVault()
            EngineSoundEvent.ORB_PICKUP -> soundEngine.playOrbPickup()
            EngineSoundEvent.BLOCK -> soundEngine.playBlock()
            EngineSoundEvent.PARRY -> soundEngine.playParry()
            EngineSoundEvent.HURT -> soundEngine.playHurt()
            EngineSoundEvent.WAVE_CHANGE -> soundEngine.playWaveTransition()
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
