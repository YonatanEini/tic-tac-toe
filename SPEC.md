# SPEC: Tic Tac Toe (Jetpack Compose)

Course 681180 Mobile Application Development, Assignment 1.

## Goal

An Android app where two players take turns on one device and play Tic Tac Toe, built with Jetpack Compose and Material 3.

## Requirements

- [x] Two players on one device. X plays first, O second.
- [x] The screen shows whose turn it is.
- [x] When the game ends, show the result (X wins, O wins, or draw) and a "Play again" button.
- [x] Rotating the phone mid-game does not reset the board.
- [x] UI is Compose and Material 3 only, no XML layouts.
- [x] `./gradlew assembleDebug` passes. No secrets in git.

## Screen

One screen, top to bottom:

1. Status text: "X's turn" / "O's turn" during play, or "X wins!" / "O wins!" / "Draw!" when the game is over.
2. A 3x3 grid of cells. Tapping an empty cell places the current player's mark. Tapping a taken cell, or any cell after the game is over, does nothing.
3. A "Play again" button, shown only when the game is over. It clears the board and X starts again.

## Out of scope

AI opponent, online play, score keeping, animations, sound.

## Done means

- `./gradlew assembleDebug` passes.
- Tested on an emulator: X win, O win, draw, "Play again", and rotation mid-game keeps the board.
