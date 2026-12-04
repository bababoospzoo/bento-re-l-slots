package com.Lokkizi4.Peqcub.data.local

import android.content.Context
import com.Lokkizi4.Peqcub.domain.model.GameSettings
import com.Lokkizi4.Peqcub.domain.model.PlayerProgress

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readProgress(): PlayerProgress = PlayerProgress(
        unlockedNodes = prefs.getInt(KEY_UNLOCKED, 1).coerceAtLeast(1),
        bestSignal = prefs.getInt(KEY_BEST, 0)
    )

    fun writeProgress(progress: PlayerProgress) {
        prefs.edit()
            .putInt(KEY_UNLOCKED, progress.unlockedNodes)
            .putInt(KEY_BEST, progress.bestSignal)
            .apply()
    }

    fun readSettings(): GameSettings = GameSettings(
        symbolMarks = prefs.getBoolean(KEY_MARKS, true),
        reducedMotion = prefs.getBoolean(KEY_MOTION, false),
        hintAssist = prefs.getBoolean(KEY_HINTS, true)
    )

    fun writeSettings(settings: GameSettings) {
        prefs.edit()
            .putBoolean(KEY_MARKS, settings.symbolMarks)
            .putBoolean(KEY_MOTION, settings.reducedMotion)
            .putBoolean(KEY_HINTS, settings.hintAssist)
            .apply()
    }

    private companion object {
        const val STORE = "bento_reel_grid"
        const val KEY_UNLOCKED = "unlocked_nodes"
        const val KEY_BEST = "best_signal"
        const val KEY_MARKS = "symbol_marks"
        const val KEY_MOTION = "reduced_motion"
        const val KEY_HINTS = "hint_assist"
    }
}
