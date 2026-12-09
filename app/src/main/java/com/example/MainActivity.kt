package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Color
import com.example.game.BerserkAppRoot
import com.example.game.BerserkViewModel
import com.example.game.GameScreen
import com.example.ui.theme.GutsEclipseTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BerserkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            GutsEclipseTheme(accentColor = Color(uiState.uiButtonColorArgb)) {
                BerserkAppRoot(
                    state = uiState,
                    onUpdateScreenSize = viewModel::updateScreenSize,
                    onSelectStartingPursuer = viewModel::selectStartingPursuer,
                    onStartGame = viewModel::startGame,
                    onOpenBestiary = viewModel::openBestiary,
                    onOpenArmory = viewModel::openArmory,
                    onOpenSettings = viewModel::openSettings,
                    onCloseSettings = viewModel::closeSettings,
                    onBackToTitle = viewModel::backToTitle,
                    onTogglePause = viewModel::togglePause,
                    onToggleSound = viewModel::toggleSound,
                    onSetSfxVolume = viewModel::setSfxVolume,
                    onSetHapticsEnabled = viewModel::setHapticsEnabled,
                    onSetScreenShakeEnabled = viewModel::setScreenShakeEnabled,
                    onSelectWallpaper = viewModel::selectWallpaper,
                    onSetUiButtonColor = viewModel::setUiButtonColor,
                    onBuyAutoBlocker = viewModel::buyAutoBlocker,
                    onSelectOrBuyGutsSkin = viewModel::selectOrBuyGutsSkin,
                    onSelectOrBuyMonsterSkin = viewModel::selectOrBuyMonsterSkin,
                    onJump = viewModel::jump,
                    onSlideChanged = viewModel::setSlideHeld,
                    onDash = viewModel::dash,
                    onBlockChanged = viewModel::setBlockHeld,
                    onTickFrame = viewModel::tickFrame,
                )
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val action = event.action
        val code = event.keyCode
        val state = viewModel.uiState.value

        if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            when (code) {
                KeyEvent.KEYCODE_F -> {
                    if (state.screen == GameScreen.PLAYING) {
                        viewModel.setBlockHeld(true)
                        return true
                    }
                }
                KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_SHIFT_LEFT -> {
                    if (state.screen == GameScreen.PLAYING) {
                        viewModel.dash()
                        return true
                    }
                }
                KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_SPACE -> {
                    when (state.screen) {
                        GameScreen.PLAYING -> {
                            viewModel.jump()
                            return true
                        }
                        GameScreen.TITLE -> if (code == KeyEvent.KEYCODE_SPACE) {
                            viewModel.startGame()
                            return true
                        }
                        else -> Unit
                    }
                }
                KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> {
                    if (state.screen == GameScreen.PLAYING) {
                        viewModel.setSlideHeld(true)
                        return true
                    }
                }
                KeyEvent.KEYCODE_P, KeyEvent.KEYCODE_ESCAPE -> {
                    if (state.screen == GameScreen.PLAYING || state.screen == GameScreen.PAUSED) {
                        viewModel.togglePause()
                        return true
                    }
                }
                KeyEvent.KEYCODE_R, KeyEvent.KEYCODE_ENTER -> {
                    if (state.screen == GameScreen.TITLE || state.screen == GameScreen.GAME_OVER) {
                        viewModel.startGame()
                        return true
                    }
                }
            }
        } else if (action == KeyEvent.ACTION_UP) {
            when (code) {
                KeyEvent.KEYCODE_F -> {
                    viewModel.setBlockHeld(false)
                    if (state.screen == GameScreen.PLAYING) return true
                }
                KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> {
                    viewModel.setSlideHeld(false)
                    if (state.screen == GameScreen.PLAYING) return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.uiState.value.screen == GameScreen.PLAYING) {
            viewModel.togglePause()
        }
    }
}
