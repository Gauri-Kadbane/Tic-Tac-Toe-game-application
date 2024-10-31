# CSE 535 Group 19 Tic-Tac-Toe Project

## Team Members
- **Team Leader**: Ajith Kumar Panja Umasankar
- **Member 1**: Brendan Tith
- **Member 2**: Pranaya Bommana
- **Member 3**: Jahnavi Sri Sai Lavu
- **Member 4**: Gauri Milind Kadbane
- **Member 5**: Karthikeyan Sivasubramanian

## Overview
This project is an Android app of Tic-Tac-Toe, where a human can play against an AI of three difficulties, and can see the date, winner, and difficulty of the AI of the past games.

## Features
- **Game Screen**: Displays the current player or winner, updates in real-time, and highlights winning positions and draws. Includes a "Restart Game" button and access to settings, past games, and data backup/restore options.
- **Settings Screen**: Allows users to choose a difficulty level (Easy, Medium, Hard) and includes a "Back to Game" button for seamless gameplay resumption.
- **Past Games Screen**: Showcases previous games in a table format with Date, Winner, and Difficulty columns. Uses a LazyColumn for scrollable game records.
- **Backup and Restore**: Accessible from the game screen, enabling players to back up and restore game data and settings with dialog box feedback.
- **Game Logic Handling**: Manages core functionalities such as checking for a winner, resetting the game, and storing game records. The AI difficulty level impacts gameplay.

## UI Design
- **Teal and White Color Scheme**: Applied across screens for a cohesive look.
- **Top and Bottom App Bars**: Styled with titles, author credits, and navigation buttons.

## Installation
1. **Clone the repository**:
   ```sh
   git clone https://github.com/UmasankarAKP/Group19_TicTacToe.git

2. **Open the project in Android Studio**:
    - Open Android Studio.
    - Select "Open an existing Android Studio project".
    - Navigate to the cloned repository and select it.

3. **Build the project**:
    - Click on "Build" in the top menu.
    - Select "Make Project" to build the app.

4. **Run the app**:
    - Connect your Android device to your computer.
    - Click on the "Run" button in Android Studio.
    - Select your device and click "OK".

## Usage
1. **Game Screen**: Start a new game, view the current player or winner, and restart the game.

<img src="documentation/GameScreen.png" alt="Game Screen" width="300"/>

2. **Settings Screen**: Adjust the difficulty level and return to the game.

<img src="documentation/SettingsScreen.png" alt="Settings Screen" width="300"/>

3. **Past Games Screen**: Review previous games.

<img src="documentation/PastGamesScreen.png" alt="Past Games Screen" width="300"/>

4. **Backup and Restore**: Back up and restore game data and settings.

<img src="documentation/BackupScreen.png" alt="Backup Screen" width="300"/>
