package com.example.group19_tictactoe

import android.content.Context
import android.content.SharedPreferences

class SettingsRepository(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("game_settings", Context.MODE_PRIVATE)

    fun saveDifficulty(level: String) {
        preferences.edit().putString("difficulty", level).apply()
    }

    fun getDifficulty(): String {
        return preferences.getString("difficulty", "EASY") ?: "EASY"
    }

    fun resetSettings() {
        preferences.edit()
            .putString("difficulty", "EASY")
            .apply()
    }
}
