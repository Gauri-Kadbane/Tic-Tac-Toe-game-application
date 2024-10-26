package com.example.group19_tictactoe

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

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

    fun getAllGames(): List<GameRecord> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_NAME,
            null, null, null, null, null, null
        )
        val games = mutableListOf<GameRecord>()
        with(cursor) {
            while (moveToNext()) {
                val id = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                val date = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
                val winner = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_WINNER))
                val difficulty = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY))
                games.add(GameRecord(id, date, winner, difficulty))
            }
        }
        cursor.close()
        return games
    }

    fun getGamesByDifficulty(difficulty: String): List<GameRecord> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_NAME,
            null,
            "${DatabaseHelper.COLUMN_DIFFICULTY} = ?",
            arrayOf(difficulty),
            null, null, null
        )
        val games = mutableListOf<GameRecord>()
        with(cursor) {
            while (moveToNext()) {
                val id = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                val date = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE))
                val winner = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_WINNER))
                val difficultyLevel =
                    getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY))
                games.add(GameRecord(id, date, winner, difficultyLevel))
            }
        }
        cursor.close()
        return games
    }

    fun saveGameResult(date: String, winner: String, difficulty: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_DATE, date)
            put(DatabaseHelper.COLUMN_WINNER, winner)
            put(DatabaseHelper.COLUMN_DIFFICULTY, difficulty)
        }
        db.insert(DatabaseHelper.TABLE_NAME, null, values)
    }

    fun resetGameData() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_NAME, null, null)
    }
}