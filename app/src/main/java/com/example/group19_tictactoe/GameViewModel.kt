package com.example.group19_tictactoe

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {
    var boardState = mutableStateOf(Array(3) { CharArray(3) { ' ' } })
    var currentPlayer = mutableStateOf('X')
    var winner = mutableStateOf("")
    var winningPositions = mutableStateOf(setOf<Pair<Int, Int>>())
    var gameDifficulty = mutableStateOf("Medium")
}
