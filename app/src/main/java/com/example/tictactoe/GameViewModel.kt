package com.example.tictactoe

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// The ViewModel survives screen rotation, so the board is not reset.
class GameViewModel : ViewModel() {
    // 9 cells, index = row * 3 + column. "" = empty, otherwise "X" or "O".
    var board by mutableStateOf(List(9) { "" })
        private set
    var currentPlayer by mutableStateOf("X")
        private set
    // null while playing, then "X", "O" or "Draw".
    var winner by mutableStateOf<String?>(null)
        private set

    fun onCellClick(index: Int) {
        if (board[index] != "" || winner != null) return
        board = board.toMutableList().apply { set(index, currentPlayer) }
        winner = findWinner(board)
        if (winner == null) currentPlayer = if (currentPlayer == "X") "O" else "X"
    }

    fun playAgain() {
        board = List(9) { "" }
        currentPlayer = "X"
        winner = null
    }
}

private val lines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
    listOf(0, 4, 8), listOf(2, 4, 6),                  // diagonals
)

fun findWinner(board: List<String>): String? {
    for ((a, b, c) in lines) {
        if (board[a] != "" && board[a] == board[b] && board[a] == board[c]) return board[a]
    }
    return if ("" in board) null else "Draw"
}
