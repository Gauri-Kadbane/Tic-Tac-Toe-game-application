package com.example.group19_tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.group19_tictactoe.ui.theme.Group19_TicTacToeTheme

class MainActivity : ComponentActivity() {
    private lateinit var playerStatsRepository: PlayerStatsRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var gameRepository: GameRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Group19_TicTacToeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        playerStatsRepository = PlayerStatsRepository(this)
        settingsRepository = SettingsRepository(this)
        gameRepository = GameRepository(this)

        // Example: Reset game data, stats, and settings if required
        resetGameData()
    }

    private fun resetGameData() {
        gameRepository.resetGameData()
        playerStatsRepository.resetStats()
        settingsRepository.resetSettings()
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Group19_TicTacToeTheme {
        Greeting("Android")
    }
}

fun aiMove(board: Array<CharArray>, ai:Char, human:Char, difficulty:String): Pair<Int, Int>? {
    // This only returns the spot on the board that the AI would choose, does not modify board
    if(difficulty == "Easy") {
        return randomMove(board)
    }
    else if(difficulty == "Medium") {
        val randomNum = (0..1).random()
        if(randomNum == 0) {
            return randomMove(board)
        }
        else {
            return findBestMove(board, ai, human)
        }
    }
    else if(difficulty == "Hard") {
        return findBestMove(board, ai, human)
    }
    return null
}

fun randomMove(board: Array<CharArray>): Pair<Int, Int> {
    var options = mutableListOf<Pair<Int, Int>>()
    for (i in 0..2) {
        for (j in 0..2) {
            if (board[i][j] == ' ') {
                options.add(Pair(i, j))
            }
        }
    }
    val randomNum = (0 until options.size).random()
    return options[randomNum]
}

fun findBestMove(board: Array<CharArray>, player:Char, opponent:Char): Pair<Int, Int> {
    var bestScore = Int.MIN_VALUE
    var bestMove = Pair(-1, -1)

    for (i in 0..2) {
        for (j in 0..2) {
            if (board[i][j] == ' ') {
                board[i][j] = player
                val score = minimax(board, 0, false,
                    player, opponent, Int.MIN_VALUE, Int.MAX_VALUE)
                board[i][j] = ' '
                if (score > bestScore) {
                    bestScore = score
                    bestMove = Pair(i, j)
                }
            }
        }
    }
    return bestMove
}

fun minimax(board: Array<CharArray>, depth: Int, isMaximizing: Boolean,
            player:Char, opponent:Char, alpha:Int, beta:Int): Int {
    //Psuedocode found here: https://github.com/GeorgeSeif/Tic-Tac-Toe-AI
    val winner = getWinner(board)
    if (winner == player) {
        return 10 - depth
    }
    if (winner == opponent) {
        return depth - 10
    }
    if (isDraw(board)) {
        return 0
    }

    var newAlpha = alpha
    var newBeta = beta

    if (isMaximizing) {
        var bestScore = Int.MIN_VALUE
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    board[i][j] = player
                    val score = minimax(board, depth + 1, false,
                        player, opponent, alpha, beta)
                    board[i][j] = ' '
                    bestScore = maxOf(bestScore, score)
                    newAlpha = maxOf(newAlpha, score)
                    if (newBeta <= newAlpha) {
                        break // Beta cutoff
                    }
                }
            }
        }
        return bestScore
    } else {
        var bestScore = Int.MAX_VALUE
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    board[i][j] = opponent
                    val score = minimax(board, depth + 1, true,
                        player, opponent, alpha, beta)
                    board[i][j] = ' '
                    bestScore = minOf(bestScore, score)
                    newBeta = minOf(newBeta, score)
                    if (newBeta <= newAlpha) {
                        break // Alpha cutoff
                    }
                }
            }
        }
        return bestScore
    }
}

fun getWinner(board: Array<CharArray>): Char {
    val lines = listOf(
        // Rows
        listOf(Pair(0, 0), Pair(0, 1), Pair(0, 2)),
        listOf(Pair(1, 0), Pair(1, 1), Pair(1, 2)),
        listOf(Pair(2, 0), Pair(2, 1), Pair(2, 2)),

        // Columns
        listOf(Pair(0, 0), Pair(1, 0), Pair(2, 0)),
        listOf(Pair(0, 1), Pair(1, 1), Pair(2, 1)),
        listOf(Pair(0, 2), Pair(1, 2), Pair(2, 2)),

        // Diagonals
        listOf(Pair(0, 0), Pair(1, 1), Pair(2, 2)),
        listOf(Pair(0, 2), Pair(1, 1), Pair(2, 0))
    )

    for (line in lines) {
        val (a, b, c) = line
        if (board[a.first][a.second] != ' ' &&
            board[a.first][a.second] == board[b.first][b.second] &&
            board[a.first][a.second] == board[c.first][c.second])
        {
            return board[a.first][a.second]
        }
    }
    return ' '
}

fun isDraw(board: Array<CharArray>): Boolean {
    for (i in 0..2) {
        for (j in 0..2) {
            if (board[i][j] == ' ') {
                return false
            }
        }
    }
    return true
}