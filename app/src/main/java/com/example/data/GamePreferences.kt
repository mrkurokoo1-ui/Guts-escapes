package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "guts_eclipse_prefs")

data class PlayerRecords(
    val highScore: Int = 0,
    val bestDistanceMeters: Int = 0,
    val totalParries: Int = 0,
    val highestWave: Int = 1,
    val soundEnabled: Boolean = true,
)

class GamePreferencesRepository(private val context: Context) {
    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
        val BEST_DISTANCE = intPreferencesKey("best_distance")
        val TOTAL_PARRIES = intPreferencesKey("total_parries")
        val HIGHEST_WAVE = intPreferencesKey("highest_wave")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val recordsFlow: Flow<PlayerRecords> = context.gameDataStore.data.map { prefs ->
        PlayerRecords(
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            bestDistanceMeters = prefs[Keys.BEST_DISTANCE] ?: 0,
            totalParries = prefs[Keys.TOTAL_PARRIES] ?: 0,
            highestWave = prefs[Keys.HIGHEST_WAVE] ?: 1,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        )
    }

    suspend fun saveRunResult(
        score: Int,
        distanceMeters: Int,
        parriesThisRun: Int,
        waveReached: Int,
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
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }
}
