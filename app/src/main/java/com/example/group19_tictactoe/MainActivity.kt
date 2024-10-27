package com.example.group19_tictactoe

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.group19_tictactoe.ui.theme.Group19_TicTacToeTheme
import com.example.group19_tictactoe.ui.theme.T3Theme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class Screen(val route: String) {
    object Game : Screen("game")
    object Settings : Screen("settings")
    object PastGames : Screen("past_games")
}

class MainActivity : ComponentActivity() {

    private var game_difficulty: String = "Medium"
    private var gameRepository: GameRepository = GameRepository(this)

    private lateinit var playerStatsRepository: PlayerStatsRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var backupManager: BackupManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            T3Theme {
                MainApp()
            }
            playerStatsRepository = PlayerStatsRepository(this)
            settingsRepository = SettingsRepository(this)
            backupManager = BackupManager(this)
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainApp() {
        val navController = rememberNavController()

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Game.route,
                Modifier.padding(innerPadding)
            ) {
                composable(Screen.Game.route) {
                    GameScreen(
                        navController,
                        game_difficulty
                    )
                } // Pass the existing game_difficulty
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        navController = navController,
                        selectedDifficulty = game_difficulty, // Pass the current difficulty
                        onDifficultySelected = { selectedDifficulty ->
                            game_difficulty = selectedDifficulty // Update game_difficulty directly
                        }
                    )
                }
                composable(Screen.PastGames.route) { PastGamesScreen(navController) }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun GameScreen(navController: NavController, gameDifficulty: String) {
        var boardState by remember { mutableStateOf(Array(3) { CharArray(3) { ' ' } }) }
        var currentPlayer by remember { mutableStateOf('X') }
        var winner by remember { mutableStateOf("") }
        var winningPositions by remember { mutableStateOf(setOf<Pair<Int, Int>>()) } // To track winning positions
        var win = ""

        // Method to reset game data, stats, and settings
        fun resetGameData() {
            gameRepository.resetGameData()
            playerStatsRepository.resetStats()
            settingsRepository.resetSettings()
        }

        // Method to perform backup of game-related data
        fun performBackup() {
            val stats = playerStatsRepository.getStats()
            val difficulty = settingsRepository.getDifficulty()
            val backupData = "Stats: $stats, Difficulty: $difficulty"
            backupManager.backupGameData(backupData)

            //dialogue box for backup msg
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Backup Completed")
            builder.setMessage("Backup saved in /data/data/com.example/group19_tictactoe/files/backup.txt")
            builder.setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss() // Dismiss the dialog when "OK" is clicked
            }
            builder.create().show()
        }

        // Method to perform restore of game-related data
        fun performRestore() {
            val (restoredData, restoredStats) = backupManager.restoreGameData()

            //dialogue box for restoration msg
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Restoration Completed")
            builder.setMessage("Restoration performed. Loading status...\n\nSTATS: $restoredData")
            builder.setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss() // Dismiss the dialog when "OK" is clicked
            }
            builder.create().show()
        }

        fun winningpos() {
            // Check rows, columns, and diagonals for a winner
            for (i in 0 until 3) {
                if (boardState[i][0] != ' ' && boardState[i][0] == boardState[i][1] && boardState[i][1] == boardState[i][2]) {
                    winningPositions = setOf(Pair(i, 0), Pair(i, 1), Pair(i, 2)) // Row winner

                }
                if (boardState[0][i] != ' ' && boardState[0][i] == boardState[1][i] && boardState[1][i] == boardState[2][i]) {
                    winningPositions = setOf(Pair(0, i), Pair(1, i), Pair(2, i)) // Column winner

                }
            }
            // Check diagonals
            if (boardState[0][0] != ' ' && boardState[0][0] == boardState[1][1] && boardState[1][1] == boardState[2][2]) {
                winningPositions = setOf(Pair(0, 0), Pair(1, 1), Pair(2, 2)) // Diagonal winner

            }
            if (boardState[0][2] != ' ' && boardState[0][2] == boardState[1][1] && boardState[1][1] == boardState[2][0]) {
                winningPositions = setOf(Pair(0, 2), Pair(1, 1), Pair(2, 0)) // Diagonal winner

            }

        }

        // Function to handle player moves
        fun makeMove(row: Int, col: Int) {
            if (boardState[row][col] == ' ' && winner.isEmpty()) {
                boardState[row][col] = currentPlayer
                win = getWinner(boardState)
                if (win.isEmpty()) {
                    win = isDraw(boardState)
                    winner = win

                } else
                    winner = win
                winningpos()

                if (winner.isEmpty()) {
                    currentPlayer = if (currentPlayer == 'X') 'O' else 'X' // Alternate player

                    if (currentPlayer == 'O') {
                        val aiMoveResult =
                            aiMove(boardState, 'O', 'X', gameDifficulty) // AI makes its move

                        if (aiMoveResult != null) {
                            val (row, col) = aiMoveResult
                            boardState[row][col] = currentPlayer
                        }
                    }

                    win = getWinner(boardState)
                    if (win.isEmpty()) {
                        win = isDraw(boardState)
                        winner = win
                    } else
                        winner = win

                    winningpos()

                    if (winner.isEmpty()) {
                        currentPlayer = if (currentPlayer == 'O') 'X' else 'O' // Alternate player
                    }

                }
            }
        }

        // Reset game
        fun resetGame() {
            boardState = Array(3) { CharArray(3) { ' ' } }
            currentPlayer = 'X'
            winner = ""
            winningPositions = setOf()
        }

        fun getCurrentDate(): String {
            // Implement your date fetching logic here
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return dateFormat.format(Date())
        }

        fun endGame() {
            val date = getCurrentDate() // Implement this function to fetch the current date
            // Add game record to the database
            Log.d("GameRecord", "Date: $date, Winner: $winner, Difficulty: $gameDifficulty")
            gameRepository.addGameRecord(date, winner, gameDifficulty)
        }

        // Show the winner mark temporarily
        LaunchedEffect(winner) {
            if (winner.isNotEmpty()) {
                delay(4000) // Wait for 4 seconds
                endGame()
                if (winner == "X")
                    playerStatsRepository.updateStats(winner)
                else
                    playerStatsRepository.updateStats(winner)
                settingsRepository.saveDifficulty(gameDifficulty)
                resetGame() // Reset the game after displaying the winner

            } else if (winner == "Draw") {
                delay(4000) // Wait for 4 second
                endGame()
                settingsRepository.saveDifficulty(gameDifficulty)
                resetGame() // Reset the game after displaying the draw

            }

        }


        Scaffold(
//            topBar = {
//                TopAppBar(title = { Text("TIC-TAC-TOE") })
//            }
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✖    TIC-TAC-TOE    ❍",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF00897B),
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                BottomAppBar(
                    containerColor = Color(0xFF00897B),
                    contentColor = Color.White,
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        text = "Made by Group 19",
                        fontWeight = FontWeight.Bold
                    )
                }
            }


        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    //text = if (winner.isEmpty()) "Current Player: $currentPlayer" else "Winner: $winner",
                    text = if (winner.isEmpty()) "Current Player: ${if (currentPlayer == 'X') "✖" else if (winner == "O") "❍" else currentPlayer}" else "Winner: ${if (winner == "X") "✖" else if (winner == "O") "❍" else winner}",
                    fontSize = 20.sp
                )

                // Game Board (3x3 Grid)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    repeat(3) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(3) { col ->
                                val isWinningPosition = winningPositions.contains(Pair(row, col))
                                val boxColor = when {
                                    winner == "Draw" -> Color(0xFFC0C0C0) // Set all boxes to silver if it's a draw
                                    isWinningPosition -> Color(0xFFC0C0C0) // Winning boxes turn silver
                                    boardState[row][col] == 'X' -> Color(0xFFDC685A)
                                    boardState[row][col] == 'O' -> Color(0xFFECAF4F)
                                    else -> Color(0xFF78BEC5)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .padding(4.dp)
                                        .shadow(4.dp, RoundedCornerShape(8.dp))
                                        .background(boxColor, RoundedCornerShape(8.dp))
                                        .clickable { makeMove(row, col) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when (boardState[row][col]) {
                                            'X' -> "✖"
                                            'O' -> "❍"
                                            else -> ""
                                        },
                                        fontSize = 40.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }


                Button(
                    onClick = { resetGame() }, colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00897B)
                    )
                ) {
                    Text("Restart Game")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { navController.navigate(Screen.Settings.route) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00897B)
                        )
                    ) {
                        Text("Settings")
                    }
                    Button(
                        onClick = { navController.navigate(Screen.PastGames.route) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00897B)
                        )
                    ) {
                        Text("Past Games")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween // Change made here
                ) {
                    Button(
                        onClick = { performBackup() }, colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00897B)
                        )
                    ) {
                        Text("Backup Data")
                    }
                    Button(
                        onClick = { performRestore() }, colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00897B)
                        )
                    ) {
                        Text("Restore Data")
                    }
                    Button(
                        onClick = { resetGameData() }, colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00897B)
                        )
                    ) {
                        Text("Reset Data")
                    }
                }

            }


        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsScreen(
        navController: NavController,
        selectedDifficulty: String,
        onDifficultySelected: (String) -> Unit // Add this parameter
    ) {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Settings") })
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select Difficulty Level", style = MaterialTheme.typography.headlineMedium)

                // Difficulty Radio Buttons
                val difficultyLevels = listOf("Easy", "Medium", "Hard")
                var selectedDifficulty by remember { mutableStateOf("Easy") }

                Column {
                    difficultyLevels.forEach { level ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                colors = RadioButtonDefaults.colors(
                                    Color(0xFF00897B)
                                ),
                                selected = selectedDifficulty == level,
                                onClick = {
                                    selectedDifficulty = level
                                    onDifficultySelected(level) // Update game_difficulty
                                }
                            )
                            Text(level)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { navController.navigate(Screen.Game.route) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00897B)
                    )
                ) {
                    Text("Back to Game")
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PastGamesScreen(navController: NavController) {

        val gameRecords = remember { gameRepository.getAllGames() }

        Scaffold(

        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.SpaceBetween // Space between title and button
            ) {
                // Title with yellow background
                Text(
                    text = "Past Games",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF00897B)) // Yellow background
                        .padding(16.dp), // Padding around the text
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center // Center the text
                )

                // Back button at the bottom
                Button(
                    onClick = { navController.navigate(Screen.Game.route) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00897B)
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally) // Center the button horizontally
                        .padding(16.dp) // Padding around the button
                ) {
                    Text("Back to Game")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text("Date", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Winner", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Difficulty", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }

                // Divider line
                Divider()

                // Display game records
                LazyColumn(
                    modifier = Modifier
                        .weight(1f) // Take remaining space
                        .fillMaxSize() // Fill available space for scrolling
                ) {
                    items(gameRecords) { game ->
                        GameRecordRow(game) // Call a composable to display each game record in a row
                    }
                }


            }
        }
    }

    @Composable
    fun GameRecordRow(game: GameRecord) {
        // Layout for a single game record in a table row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(game.date, modifier = Modifier.weight(1f))
            Text(game.winner, modifier = Modifier.weight(1f))
            Text(game.difficulty, modifier = Modifier.weight(1f))
        }
    }


    @Composable
    private fun Greeting(name: String, modifier: Modifier = Modifier) {
        Text(
            text = "Hello $name!",
            modifier = modifier
        )
    }

    @Preview(showBackground = true)
    @Composable
    private fun GreetingPreview() {
        Group19_TicTacToeTheme {
            val navController = rememberNavController()

            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Game.route,
                    Modifier.padding(innerPadding)
                ) {
                    composable(Screen.Game.route) {
                        GameScreen(
                            navController,
                            game_difficulty
                        )
                    } // Pass the existing game_difficulty
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            navController = navController,
                            selectedDifficulty = game_difficulty, // Pass the current difficulty
                            onDifficultySelected = { selectedDifficulty ->
                                game_difficulty =
                                    selectedDifficulty // Update game_difficulty directly
                            }
                        )
                    }
                    composable(Screen.PastGames.route) { PastGamesScreen(navController) }
                }
            }
        }
    }

    private fun aiMove(
        board: Array<CharArray>,
        ai: Char,
        human: Char,
        difficulty: String
    ): Pair<Int, Int>? {

        if (board.all { row -> row.all { cell -> cell != ' ' } }) {
            // Return null if no moves are available (indicating a draw)
            return null
        }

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

    private fun randomMove(board: Array<CharArray>): Pair<Int, Int>? {
        var options = mutableListOf<Pair<Int, Int>>()
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    options.add(Pair(i, j))
                }
            }
        }

        if (options.isEmpty()) {
            return null // No moves left
        }

        val randomNum = (0 until options.size).random()
        return options[randomNum]
    }

    private fun findBestMove(
        board: Array<CharArray>,
        player: Char,
        opponent: Char
    ): Pair<Int, Int> {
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
        if (winner == player.toString()) {
            return 10 - depth
        }
        if (winner == opponent.toString()) {
            return depth - 10
        }
        if (isDraw(board) == "Draw") {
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

    private fun getWinner(board: Array<CharArray>): String {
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
                return board[a.first][a.second].toString()
            }
        }
        return ""
    }

    private fun isDraw(board: Array<CharArray>): String {
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    return ""
                }
            }
        }
        return "Draw"
    }
}