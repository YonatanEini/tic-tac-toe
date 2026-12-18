# Tic Tac Toe (Jetpack Compose)

An Android app where two players take turns on one device and play Tic Tac Toe. It is written in Kotlin with Jetpack Compose and Material 3. Assignment 1 for course 681180, Mobile Application Development.

## Features

- Two players on one device. X plays first.
- The screen shows whose turn it is.
- When the game ends, it shows the result (X wins, O wins, or draw) and a "Play again" button.
- The game survives screen rotation (state is kept in a ViewModel).
- UI is Compose and Material 3 only, with no XML layouts.

## Requirements to build

- JDK 17
- Android SDK 34
- Gradle is downloaded by the Gradle wrapper (`gradlew`), so you do not need to install it.

## How to run

**Android Studio:** open the project folder and run the `app` configuration on an emulator or device.

**Command line:**

- Build: `./gradlew assembleDebug` (on Windows: `gradlew.bat assembleDebug`)
- The APK is at `app/build/outputs/apk/debug/app-debug.apk`
- Install on a running emulator or connected device: `./gradlew installDebug`
- Unit tests: `./gradlew test`

## Project structure

Under `app/src/main/java/com/example/tictactoe/`:

- `MainActivity.kt` - sets up `MaterialTheme` and a `Surface`, then shows `GameScreen`.
- `GameViewModel.kt` - game state and logic: board, current player, winner or draw, `onCellClick`, `playAgain`.
- `GameScreen.kt` - Compose UI: status text, 3x3 board, "Play again" button.

Under `app/src/test/java/com/example/tictactoe/`:

- `GameTest.kt` - JUnit tests for win, draw, ignored clicks and "Play again".

## Screen recording

Demo video (2:24): https://drive.google.com/file/d/1nTJEbYYgL-B5-jN_I3IYBJjQ0WpGGqQ9/view

## Docs

- [SPEC.md](SPEC.md) - what the app must do
- [CLAUDE.md](CLAUDE.md) - rules and context for the coding agent
- [REVIEW_LOG.md](REVIEW_LOG.md) - mistakes the agent made and how we fixed them

## Students

- יונתן עיני (Yonatan Eini), 325049237
- אביב זרחיהו (Aviv Zerahiahu), 214237208
