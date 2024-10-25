package com.example.group19_tictactoe

import android.content.Context
import android.content.SharedPreferences

class PlayerStatsRepository(context: Context) {
    private val preferences: SharedPreferences = context.getSharedPreferences("player_stats", Context.MODE_PRIVATE)

    fun updateStats(won: Boolean) {
        val totalGames = preferences.getInt("total_games", 0) + 1
        val totalWins = preferences.getInt("total_wins", 0) + if (won) 1 else 0
        val totalLosses = preferences.getInt("total_losses", 0) + if (won) 0 else 1

        preferences.edit()
            .putInt("total_games", totalGames)
            .putInt("total_wins", totalWins)
            .putInt("total_losses", totalLosses)
            .apply()
    }

    fun getStats(): Map<String, Int> {
        return mapOf(
            "total_games" to preferences.getInt("total_games", 0),
            "total_wins" to preferences.getInt("total_wins", 0),
            "total_losses" to preferences.getInt("total_losses", 0)
        )
    }

    fun resetStats() {
        preferences.edit()
            .putInt("total_games", 0)
            .putInt("total_wins", 0)
            .putInt("total_losses", 0)
            .apply()
    }
}
