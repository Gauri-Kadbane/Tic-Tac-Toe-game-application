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
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var game_difficulty: String = "Medium"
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
                // Setup Navigation
                AppNavHost()

               //v
        }
        gameRepository = GameRepository(this)
        startGame()
    }

    @Composable
    fun AppNavHost() {
        val navController = rememberNavController()
        NavHost(navController, startDestination = "main") {
            composable("main") { MainScreen(navController) }
            composable("past_games") { PastGamesScreen(onBackButtonClick = { navController.popBackStack() }) }
        }
    }

    @Composable
    fun MainScreen(navController: NavHostController) {
        // Main Screen Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = { navController.navigate("past_games") }) {
                Text("Go to Past Games") //need to modify according to the UI
            }
        }
    }

    @Composable
    private fun Greeting(name: String, modifier: Modifier = Modifier) {
        Text(
            text = "Hello $name!",
            modifier = modifier
        )
    }

    private fun startGame() {
        /*

    UI Code to get the difficulty settings

     */

        val winner = playTicTacToe()

        val date = getCurrentDate() // Implement this function to fetch the current date

        // Add game record to the database
        gameRepository.addGameRecord(date, winner, game_difficulty)
    }

    private fun getCurrentDate(): String {
        // Implement your date fetching logic here
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }

    private fun playTicTacToe(): Char {
        val board = Array(3) { CharArray(3) { ' ' } }
        var currentPlayer = 'X'

        while (true) { // Main game loop
            if (currentPlayer == 'X') {

                //Human's turn
                val (row, col) = getPlayerMove() //get the player to click a node in the board and return the coordinates
                if (board[row][col] == ' ') {
                    board[row][col] = currentPlayer


                    when (val winner = getWinner(board)) {
                        'X' -> return 'X' // Human player wins
                        'O' -> return 'O' // AI wins
                        ' ' -> if (isDraw(board)) return ' ' // Draw
                    }

                    // Switch to AI's turn
                    currentPlayer = 'O'
                } else {
                    Toast.makeText(this@MainActivity, "Cell already occupied! Try again.", Toast.LENGTH_SHORT)
                        .show()
                }

            } else {
                // AI's turn
                val aiMoveResult = aiMove(board, 'O', 'X', game_difficulty) // AI makes its move

                if(aiMoveResult!=null) {
                    val (row, col) = aiMoveResult
                    board[row][col] = currentPlayer
                }

                when (val winner = getWinner(board)) {
                    'X' -> return 'X'
                    'O' -> return 'O'
                    ' ' -> if (isDraw(board)) return ' '
                }

                currentPlayer = 'X'
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    private fun GreetingPreview() {
        Group19_TicTacToeTheme {
            Greeting("Android")
        }
    }

    private fun aiMove(board: Array<CharArray>, ai: Char,human: Char, difficulty: String): Pair<Int, Int>? {

        if (difficulty == "Easy") {
            return randomMove(board)
        } else if (difficulty == "Medium") {
            val randomNum = (0..1).random()
            if (randomNum == 0) {
                return randomMove(board)
            } else {
                return findBestMove(board, ai, human)
            }
        } else if (difficulty == "Hard") {
            return findBestMove(board, ai, human)
        }
        return null
    }

    private fun randomMove(board: Array<CharArray>): Pair<Int, Int> {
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

    private fun findBestMove(board: Array<CharArray>, player: Char, opponent: Char): Pair<Int, Int> {
        var bestScore = Int.MIN_VALUE
        var bestMove = Pair(-1, -1)

        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    board[i][j] = player
                    val score = minimax(
                        board, 0, false,
                        player, opponent, Int.MIN_VALUE, Int.MAX_VALUE
                    )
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

    private fun minimax(
        board: Array<CharArray>, depth: Int, isMaximizing: Boolean,
        player: Char, opponent: Char, alpha: Int, beta: Int
    ): Int {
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
                        val score = minimax(
                            board, depth + 1, false,
                            player, opponent, alpha, beta
                        )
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
                        val score = minimax(
                            board, depth + 1, true,
                            player, opponent, alpha, beta
                        )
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

    private fun getWinner(board: Array<CharArray>): Char {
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
                board[a.first][a.second] == board[c.first][c.second]
            ) {
                return board[a.first][a.second]
            }
        }
        return ' '
    }

    private fun isDraw(board: Array<CharArray>): Boolean {
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    return false
                }
            }
        }
        return true
    }
}