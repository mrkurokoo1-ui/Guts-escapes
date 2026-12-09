package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.AppWallpaper
import com.example.game.GutsSkin
import com.example.game.MonsterSkin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "guts_eclipse_prefs")

data class PlayerRecords(
    val highScore: Int = 0,
    val bestDistanceMeters: Int = 0,
    val totalParries: Int = 0,
    val highestWave: Int = 1,
    val soundEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val hapticsEnabled: Boolean = true,
    val screenShakeEnabled: Boolean = true,
    val selectedWallpaper: AppWallpaper = AppWallpaper.PIXEL_CATHEDRAL,
    val uiButtonColorArgb: Long = 0xFFC9182BL,
    val cryingOrbs: Int = 12,
    val autoBlockerRemainingSec: Float = 0f,
    val selectedGutsSkin: GutsSkin = GutsSkin.BLACK_SWORDSMAN,
    val unlockedGutsSkins: Set<GutsSkin> = setOf(GutsSkin.BLACK_SWORDSMAN),
    val selectedMonsterSkin: MonsterSkin = MonsterSkin.ECLIPSE_CLASSIC,
    val unlockedMonsterSkins: Set<MonsterSkin> = setOf(MonsterSkin.ECLIPSE_CLASSIC),
)

class GamePreferencesRepository(private val context: Context) {
    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
        val BEST_DISTANCE = intPreferencesKey("best_distance")
        val TOTAL_PARRIES = intPreferencesKey("total_parries")
        val HIGHEST_WAVE = intPreferencesKey("highest_wave")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SCREEN_SHAKE_ENABLED = booleanPreferencesKey("screen_shake_enabled")
        val SELECTED_WALLPAPER = stringPreferencesKey("selected_wallpaper")
        val UI_BUTTON_COLOR_ARGB = longPreferencesKey("ui_button_color_argb")
        val CRYING_ORBS = intPreferencesKey("crying_orbs")
        val AUTO_BLOCKER_SEC = floatPreferencesKey("auto_blocker_sec")
        val SELECTED_GUTS_SKIN = stringPreferencesKey("selected_guts_skin")
        val UNLOCKED_GUTS_SKINS = stringSetPreferencesKey("unlocked_guts_skins")
        val SELECTED_MONSTER_SKIN = stringPreferencesKey("selected_monster_skin")
        val UNLOCKED_MONSTER_SKINS = stringSetPreferencesKey("unlocked_monster_skins")
    }

    val recordsFlow: Flow<PlayerRecords> = context.gameDataStore.data.map { prefs ->
        val gutsSkinName = prefs[Keys.SELECTED_GUTS_SKIN] ?: GutsSkin.BLACK_SWORDSMAN.name
        val unlockedGutsNames = prefs[Keys.UNLOCKED_GUTS_SKINS] ?: setOf(GutsSkin.BLACK_SWORDSMAN.name)
        val monsterSkinName = prefs[Keys.SELECTED_MONSTER_SKIN] ?: MonsterSkin.ECLIPSE_CLASSIC.name
        val unlockedMonsterNames = prefs[Keys.UNLOCKED_MONSTER_SKINS] ?: setOf(MonsterSkin.ECLIPSE_CLASSIC.name)
        val wallpaperName = prefs[Keys.SELECTED_WALLPAPER] ?: AppWallpaper.PIXEL_CATHEDRAL.name

        PlayerRecords(
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            bestDistanceMeters = prefs[Keys.BEST_DISTANCE] ?: 0,
            totalParries = prefs[Keys.TOTAL_PARRIES] ?: 0,
            highestWave = prefs[Keys.HIGHEST_WAVE] ?: 1,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            screenShakeEnabled = prefs[Keys.SCREEN_SHAKE_ENABLED] ?: true,
            selectedWallpaper = AppWallpaper.entries.firstOrNull { it.name == wallpaperName } ?: AppWallpaper.PIXEL_CATHEDRAL,
            uiButtonColorArgb = prefs[Keys.UI_BUTTON_COLOR_ARGB] ?: 0xFFC9182BL,
            cryingOrbs = prefs[Keys.CRYING_ORBS] ?: 12,
            autoBlockerRemainingSec = prefs[Keys.AUTO_BLOCKER_SEC] ?: 0f,
            selectedGutsSkin = GutsSkin.entries.firstOrNull { it.name == gutsSkinName } ?: GutsSkin.BLACK_SWORDSMAN,
            unlockedGutsSkins = unlockedGutsNames.mapNotNull { n -> GutsSkin.entries.firstOrNull { it.name == n } }.toSet()
                .ifEmpty { setOf(GutsSkin.BLACK_SWORDSMAN) },
            selectedMonsterSkin = MonsterSkin.entries.firstOrNull { it.name == monsterSkinName } ?: MonsterSkin.ECLIPSE_CLASSIC,
            unlockedMonsterSkins = unlockedMonsterNames.mapNotNull { n -> MonsterSkin.entries.firstOrNull { it.name == n } }.toSet()
                .ifEmpty { setOf(MonsterSkin.ECLIPSE_CLASSIC) },
        )
    }

    suspend fun saveRunResult(
        score: Int,
        distanceMeters: Int,
        parriesThisRun: Int,
        waveReached: Int,
        cryingOrbsTotal: Int,
        autoBlockerRemainingSec: Float,
    ) {
        context.gameDataStore.edit { prefs ->
            val currentHigh = prefs[Keys.HIGH_SCORE] ?: 0
            if (score > currentHigh) prefs[Keys.HIGH_SCORE] = score

            val currentBestDist = prefs[Keys.BEST_DISTANCE] ?: 0
            if (distanceMeters > currentBestDist) prefs[Keys.BEST_DISTANCE] = distanceMeters

            val currentParries = prefs[Keys.TOTAL_PARRIES] ?: 0
            prefs[Keys.TOTAL_PARRIES] = currentParries + parriesThisRun

            val currentWave = prefs[Keys.HIGHEST_WAVE] ?: 1
            if (waveReached > currentWave) prefs[Keys.HIGHEST_WAVE] = waveReached

            prefs[Keys.CRYING_ORBS] = cryingOrbsTotal
            prefs[Keys.AUTO_BLOCKER_SEC] = autoBlockerRemainingSec.coerceAtLeast(0f)
        }
    }

    suspend fun saveShopState(
        cryingOrbs: Int,
        autoBlockerRemainingSec: Float,
        selectedGutsSkin: GutsSkin,
        unlockedGutsSkins: Set<GutsSkin>,
        selectedMonsterSkin: MonsterSkin,
        unlockedMonsterSkins: Set<MonsterSkin>,
    ) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.CRYING_ORBS] = cryingOrbs
            prefs[Keys.AUTO_BLOCKER_SEC] = autoBlockerRemainingSec.coerceAtLeast(0f)
            prefs[Keys.SELECTED_GUTS_SKIN] = selectedGutsSkin.name
            prefs[Keys.UNLOCKED_GUTS_SKINS] = unlockedGutsSkins.map { it.name }.toSet()
            prefs[Keys.SELECTED_MONSTER_SKIN] = selectedMonsterSkin.name
            prefs[Keys.UNLOCKED_MONSTER_SKINS] = unlockedMonsterSkins.map { it.name }.toSet()
        }
    }

    suspend fun saveSettings(
        soundEnabled: Boolean,
        sfxVolume: Float,
        hapticsEnabled: Boolean,
        screenShakeEnabled: Boolean,
        selectedWallpaper: AppWallpaper,
        uiButtonColorArgb: Long,
    ) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = soundEnabled
            prefs[Keys.SFX_VOLUME] = sfxVolume.coerceIn(0f, 1f)
            prefs[Keys.HAPTICS_ENABLED] = hapticsEnabled
            prefs[Keys.SCREEN_SHAKE_ENABLED] = screenShakeEnabled
            prefs[Keys.SELECTED_WALLPAPER] = selectedWallpaper.name
            prefs[Keys.UI_BUTTON_COLOR_ARGB] = uiButtonColorArgb
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }
}
