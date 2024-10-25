package com.example.group19_tictactoe

import android.content.Context
import java.io.File

class BackupManager(private val context: Context) {

    private val backupFile = File(context.filesDir, "backup.txt")
    private val playerStatsRepository = PlayerStatsRepository(context)
    private val settingsRepository = SettingsRepository(context)

    fun backupGameData(data: String) {
        val stats = playerStatsRepository.getStats()
        val difficulty = settingsRepository.getDifficulty()
        val backupContent = "$data\nStats:$stats\nDifficulty:$difficulty"
        backupFile.writeText(backupContent)
    }

    fun restoreGameData(): Pair<String, Map<String, Int>> {
        if (!backupFile.exists()) return Pair("", emptyMap())

        val backupContent = backupFile.readText()
        val lines = backupContent.split("\n")
        val gameData = lines.firstOrNull() ?: ""
        val statsLine = lines.find { it.startsWith("Stats:") }
        val stats = statsLine?.removePrefix("Stats:")?.let { parseStats(it) } ?: emptyMap()

        return Pair(gameData, stats)
    }

    private fun parseStats(statsString: String): Map<String, Int> {
        return statsString.removeSurrounding("{", "}").split(", ").associate {
            val (key, value) = it.split("=")
            key to value.toInt()
        }
    }
}
