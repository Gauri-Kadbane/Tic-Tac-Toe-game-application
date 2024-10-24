package com.example.group19_tictactoe

import android.content.ContentValues
import android.content.Context

class GameRepository(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun addGameRecord(date: String, winner: String, difficulty: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_DATE, date)
            put(DatabaseHelper.COLUMN_WINNER, winner)
            put(DatabaseHelper.COLUMN_DIFFICULTY, difficulty)
        }
        return db.insert(DatabaseHelper.TABLE_NAME, null, values)
    }

}