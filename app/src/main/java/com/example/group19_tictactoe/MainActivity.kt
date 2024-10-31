package com.example.group19_tictactoe

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.lifecycle.viewmodel.compose.viewModel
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


    private val gameViewModel: GameViewModel by viewModels()
    private var gameRepository: GameRepository = GameRepository(this)

    private lateinit var playerStatsRepository: PlayerStatsRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var backupManager: BackupManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            T3Theme {
                MainApp(gameViewModel)
            }
            playerStatsRepository = PlayerStatsRepository(this)
            settingsRepository = SettingsRepository(this)
            backupManager = BackupManager(this)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainApp(gameViewModel: GameViewModel) {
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
                        gameViewModel
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        navController = navController,
                        gameViewModel = gameViewModel
                    )
                }
                composable(Screen.PastGames.route) { PastGamesScreen(navController) }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun GameScreen(navController: NavController, gameViewModel: GameViewModel) {
        val boardState = gameViewModel.boardState
        val currentPlayer = gameViewModel.currentPlayer
        val winner = gameViewModel.winner
        val winningPositions = gameViewModel.winningPositions
        val gameDifficulty = gameViewModel.gameDifficulty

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
                if (boardState.value[i][0] != ' ' && boardState.value[i][0] == boardState.value[i][1] && boardState.value[i][1] == boardState.value[i][2]) {
                    winningPositions.value = setOf(Pair(i, 0), Pair(i, 1), Pair(i, 2)) // Row winner
                }
                if (boardState.value[0][i] != ' ' && boardState.value[0][i] == boardState.value[1][i] && boardState.value[1][i] == boardState.value[2][i]) {
                    winningPositions.value =
                        setOf(Pair(0, i), Pair(1, i), Pair(2, i)) // Column winner
                }
            }
            // Check diagonals
            if (boardState.value[0][0] != ' ' && boardState.value[0][0] == boardState.value[1][1] && boardState.value[1][1] == boardState.value[2][2]) {
                winningPositions.value =
                    setOf(Pair(0, 0), Pair(1, 1), Pair(2, 2)) // Diagonal winner
            }
            if (boardState.value[0][2] != ' ' && boardState.value[0][2] == boardState.value[1][1] && boardState.value[1][1] == boardState.value[2][0]) {
                winningPositions.value =
                    setOf(Pair(0, 2), Pair(1, 1), Pair(2, 0)) // Diagonal winner
            }
        }

        // Function to handle player moves
        fun makeMove(row: Int, col: Int) {
            if (boardState.value[row][col] == ' ' && winner.value.isEmpty()) {
                boardState.value[row][col] = currentPlayer.value
                val win = getWinner(boardState.value)
                if (win.isEmpty()) {
                    gameViewModel.winner.value = isDraw(boardState.value)
                } else {
                    gameViewModel.winner.value = win
                }
                winningpos()

                if (winner.value.isEmpty()) {
                    currentPlayer.value = if (currentPlayer.value == 'X') 'O' else 'X'


                    if (currentPlayer.value == 'O') {
                        val aiMoveResult = aiMove(boardState.value, 'O', 'X', gameDifficulty.value)

                        if (aiMoveResult != null) {
                            val (row, col) = aiMoveResult
                            boardState.value[row][col] = currentPlayer.value
                        }
                    }

                    val newWin = getWinner(boardState.value)
                    if (newWin.isEmpty()) {
                        gameViewModel.winner.value = isDraw(boardState.value)
                    } else {
                        gameViewModel.winner.value = newWin
                    }

                    winningpos()

                    if (winner.value.isEmpty()) {
                        currentPlayer.value = if (currentPlayer.value == 'O') 'X' else 'O'
                    }
                }
            }
        }

        // Reset game without clearing current state
        fun resetGame() {
            boardState.value = Array(3) { CharArray(3) { ' ' } }
            currentPlayer.value = 'X'
            winner.value = ""
            winningPositions.value = setOf()
        }

        fun getCurrentDate(): String {
            // Implement your date fetching logic here
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return dateFormat.format(Date())
        }

        fun endGame() {
            val date = getCurrentDate() // Implement this function to fetch the current date
            // Add game record to the database
            Log.d("GameRecord", "Date: $date, Winner: $winner, Difficulty: $gameDifficulty")
            if (winner.value == "X")
                gameRepository.addGameRecord(date, "Human", gameDifficulty.value)
            else if (winner.value == "O")
                gameRepository.addGameRecord(date, "Computer", gameDifficulty.value)
            else
                gameRepository.addGameRecord(date, winner.value, gameDifficulty.value)
        }

        // Show the winner mark temporarily
        LaunchedEffect(winner.value) {
            if (winner.value.isNotEmpty()) {
                delay(4000)
                endGame()
                if (winner.value == "X")
                    playerStatsRepository.updateStats(winner.value)
                else
                    playerStatsRepository.updateStats(winner.value)
                settingsRepository.saveDifficulty(gameDifficulty.value)
                resetGame()
            } else if (winner.value == "Draw") {
                delay(4000)
                endGame()
                settingsRepository.saveDifficulty(gameDifficulty.value)
                resetGame()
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
                    text = if (winner.value.isEmpty()) "Current Player: ${if (currentPlayer.value == 'X') "✖" else "❍"}"
                    else "Winner: ${if (winner.value == "X") "✖" else if (winner.value == "O") "❍" else winner.value}",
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
                                val isWinningPosition =
                                    winningPositions.value.contains(Pair(row, col))
                                val boxColor = when {
                                    winner.value == "Draw" -> Color(0xFFC0C0C0) // Set all boxes to silver if it's a draw
                                    isWinningPosition -> Color(0xFFC0C0C0) // Winning boxes turn silver
                                    boardState.value[row][col] == 'X' -> Color(0xFFDC685A)
                                    boardState.value[row][col] == 'O' -> Color(0xFFECAF4F)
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
                                        text = when (boardState.value[row][col]) {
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
                    horizontalArrangement = Arrangement.SpaceBetween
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
        gameViewModel: GameViewModel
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
                var currentDifficulty by remember { mutableStateOf(gameViewModel.gameDifficulty.value) }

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
                                selected = currentDifficulty == level,
                                onClick = {
                                    currentDifficulty = level
                                    gameViewModel.gameDifficulty.value =
                                        level // Update game difficulty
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
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Title with yellow background
                Text(
                    text = "Past Games",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF00897B))
                        .padding(16.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                // Back button at the bottom
                Button(
                    onClick = { navController.navigate(Screen.Game.route) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00897B)
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp)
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
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    items(gameRecords) { game ->
                        GameRecordRow(game)
                    }
                }
            }
        }
    }

    @Composable
    fun GameRecordRow(game: GameRecord) {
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
                        val gameViewModel: GameViewModel = viewModel()
                        GameScreen(
                            navController,
                            gameViewModel
                        )
                    }
                    composable(Screen.Settings.route) {
                        val gameViewModel: GameViewModel = viewModel()
                        SettingsScreen(
                            navController = navController,
                            gameViewModel = gameViewModel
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
            return null
        }

        if (difficulty == "Easy") {
            return randomMove(board)
        } else if (difficulty == "Medium") {
            val randomNum = (0..1).random()
            return if (randomNum == 0) {
                randomMove(board)
            } else {
                findBestMove(board, ai, human)
            }
        } else if (difficulty == "Hard") {
            return findBestMove(board, ai, human)
        }
        return null
    }

    private fun randomMove(board: Array<CharArray>): Pair<Int, Int>? {
        val options = mutableListOf<Pair<Int, Int>>()
        for (i in 0..2) {
            for (j in 0..2) {
                if (board[i][j] == ' ') {
                    options.add(Pair(i, j))
                }
            }
        }

        if (options.isEmpty()) {
            return null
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
                            player, opponent, newAlpha, newBeta
                        )
                        board[i][j] = ' '
                        bestScore = maxOf(bestScore, score)
                        newAlpha = maxOf(newAlpha, score)
                        if (newBeta <= newAlpha) {
                            break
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
                            player, opponent, newAlpha, newBeta
                        )
                        board[i][j] = ' '
                        bestScore = minOf(bestScore, score)
                        newBeta = minOf(newBeta, score)
                        if (newBeta <= newAlpha) {
                            break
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
