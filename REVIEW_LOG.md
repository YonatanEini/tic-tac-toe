# Review log

Three real mistakes the coding agent made, how we noticed them, and how we fixed them. Commit hashes refer to this repository's history.

---

## 1. The game said "O's turn" after X had already won

**The mistake:** In `GameViewModel.kt`, `onCellClick` always switched the player, even after a winning move:

```kotlin
winner = findWinner(board)
currentPlayer = if (currentPlayer == "X") "O" else "X"
```

When X won, `winner` became `"X"`, but `currentPlayer` still became `"O"`. The game was over, but the code said it was O's turn. The screen showed "X wins!", so the bug was hidden, but the state was wrong.

**How we noticed:** While reviewing the code, we asked: "After someone wins, whose turn is it?" The answer should be "nobody", but the code said "O".

**The fix** (commit `b68fef3`): switch the turn only while the game is still running.

```kotlin
if (winner == null) currentPlayer = if (currentPlayer == "X") "O" else "X"
```

We also added a unit test for a win on the last (9th) move, so it is counted as a win and not as a draw.

---

## 2. CLAUDE.md described a function that does not exist

**The mistake:** The agent wrote CLAUDE.md before it wrote the code. CLAUDE.md said the ViewModel has a function called `reset`. The function in the code is called `playAgain`.

**Why it matters:** CLAUDE.md is the instruction file the agent reads. If it names the wrong function, the next time we ask the agent for a change, it may look for `reset`, or add a second function that does the same thing.

**How we noticed:** We compared CLAUDE.md with the code, line by line.

**The fix** (commit `95595ab`): changed `reset` to `playAgain` in CLAUDE.md.

**Lesson:** When the code changes, update CLAUDE.md in the same step.

---

## 3. The screen did not use the Material 3 colors

**The mistake:** In `MainActivity.kt`, the agent put the game straight inside `MaterialTheme`:

```kotlin
MaterialTheme {
    GameScreen()
}
```

`MaterialTheme` only holds the colors. Something has to draw them. Without a `Surface`, the background came from the old Android window theme (plain gray-white), and the text was plain black, not the theme's text color. The brief asks for Material 3, so this was wrong.

**How we noticed:** In a code review we asked: "Where does the background color come from?" The answer was "not from Material 3".

**The fix** (commit `5d7f1ee`): wrap the screen in a `Surface`, which paints the theme's background and sets the theme's text color.

```kotlin
MaterialTheme {
    Surface(Modifier.fillMaxSize()) {
        GameScreen()
    }
}
```
