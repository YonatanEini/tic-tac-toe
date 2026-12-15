package com.example.tictactoe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameTest {
    @Test
    fun emptyBoardHasNoWinner() = assertNull(findWinner(List(9) { "" }))

    @Test
    fun columnWins() = assertEquals("O", findWinner(listOf("O", "X", "", "O", "X", "", "O", "", "X")))

    @Test
    fun fullBoardWithoutLineIsDraw() =
        assertEquals("Draw", findWinner(listOf("X", "O", "X", "X", "O", "O", "O", "X", "X")))

    @Test
    fun winOnLastMoveIsWinNotDraw() =
        assertEquals("X", findWinner(listOf("X", "O", "X", "O", "X", "O", "O", "X", "X")))

    @Test
    fun xWinsAndTakenCellIsIgnored() {
        val game = GameViewModel()
        game.onCellClick(0) // X
        game.onCellClick(0) // taken: ignored, still O's turn
        assertEquals("O", game.currentPlayer)
        listOf(3, 1, 4, 2).forEach(game::onCellClick) // O, X, O, X -> X has 0,1,2
        assertEquals("X", game.winner)
        game.onCellClick(8) // game over: ignored
        assertEquals("", game.board[8])
        game.playAgain()
        assertEquals(List(9) { "" }, game.board)
        assertEquals("X", game.currentPlayer)
        assertNull(game.winner)
    }
}
