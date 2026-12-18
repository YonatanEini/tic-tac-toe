package com.example.tictactoe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

// Stateful: reads the state from the ViewModel and passes it down (state hoisting).
@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
    val status = when (viewModel.winner) {
        null -> "${viewModel.currentPlayer}'s turn"
        "Draw" -> "Draw!"
        else -> "${viewModel.winner} wins!"
    }
    GameContent(
        board = viewModel.board,
        status = status,
        gameOver = viewModel.winner != null,
        onCellClick = viewModel::onCellClick,
        onPlayAgain = viewModel::playAgain,
    )
}

// Stateless: only shows what it gets and reports clicks up.
@Composable
fun GameContent(
    board: List<String>,
    status: String,
    gameOver: Boolean,
    onCellClick: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            status,
            style = MaterialTheme.typography.headlineMedium,
            // TalkBack reads the new status (turn / result) when it changes.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        // weight(fill = false): the board takes the space left, so it also fits in landscape.
        Board(board, onCellClick, Modifier.weight(1f, fill = false))
        if (gameOver) {
            Button(onClick = onPlayAgain) { Text("Play again") }
        }
    }
}

@Composable
fun Board(board: List<String>, onCellClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.aspectRatio(1f, matchHeightConstraintsFirst = true)) {
        for (row in 0..2) {
            Row(Modifier.weight(1f)) {
                for (col in 0..2) {
                    val index = row * 3 + col
                    Surface(
                        onClick = { onCellClick(index) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(4.dp)
                            // so TalkBack can name an empty cell
                            .semantics { contentDescription = "Row ${row + 1}, column ${col + 1}, ${board[index].ifEmpty { "empty" }}" },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                board[index],
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                // X and O get different theme colors so the board is easy to read.
                                color = if (board[index] == "X") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameContentPreview() {
    MaterialTheme {
        GameContent(
            board = listOf("X", "O", "X", "", "O", "", "", "", ""),
            status = "X's turn",
            gameOver = false,
            onCellClick = {},
            onPlayAgain = {},
        )
    }
}
