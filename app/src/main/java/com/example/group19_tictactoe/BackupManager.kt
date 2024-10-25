package com.example.group19_tictactoe

import android.content.Context
import java.io.File

class BackupManager(private val context: Context) {

    private val backupFile = File(context.filesDir, "backup.txt")

    fun backupGameData(data: String) {
        backupFile.writeText(data)
    }

    fun restoreGameData(): String {
        return if (backupFile.exists()) backupFile.readText() else ""
    }
}
