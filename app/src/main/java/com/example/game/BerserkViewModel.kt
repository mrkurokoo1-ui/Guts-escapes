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

    init {
        viewModelScope.launch {
            prefsRepo.recordsFlow.collect { records ->
                soundEngine.enabled = records.soundEnabled
                _uiState.update { state ->
                    state.copy(
                        highScore = maxOf(state.highScore, records.highScore),
                        bestDistanceMeters = maxOf(state.bestDistanceMeters, records.bestDistanceMeters),
                        totalParries = maxOf(state.totalParries, records.totalParries),
                        soundEnabled = records.soundEnabled,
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
            soundEnabled = current.soundEnabled,
        )
        _uiState.value = fresh
        soundEngine.playWaveTransition()
    }

    fun openBestiary() {
        _uiState.update { it.copy(screen = GameScreen.BESTIARY) }
    }

    fun backToTitle() {
        _uiState.update { it.copy(screen = GameScreen.TITLE, isBlocking = false) }
    }

    fun togglePause() {
        _uiState.update { state ->
            when (state.screen) {
                GameScreen.PLAYING -> state.copy(screen = GameScreen.PAUSED, isBlocking = false)
                GameScreen.PAUSED -> state.copy(screen = GameScreen.PLAYING)
                else -> state
            }
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        soundEngine.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(next)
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
            val finalState = result.state
            viewModelScope.launch {
                prefsRepo.saveRunResult(
                    score = finalState.score,
                    distanceMeters = finalState.distanceMeters,
                    parriesThisRun = finalState.parriesCount,
                    waveReached = finalState.waveNumber,
                )
            }
        }
    }

    private fun dispatchSound(event: EngineSoundEvent) {
        when (event) {
            EngineSoundEvent.JUMP -> soundEngine.playJump()
            EngineSoundEvent.SLIDE -> soundEngine.playSlide()
            EngineSoundEvent.DASH -> soundEngine.playDash()
            EngineSoundEvent.VAULT -> soundEngine.playVault()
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
