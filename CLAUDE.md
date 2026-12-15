# CLAUDE.md

Tic Tac Toe for two players on one Android device, written in Jetpack Compose. University assignment (course 681180, Assignment 1) done by a pair of students. See SPEC.md for what to build.

## Stack

- Kotlin 2.0, AGP 8.5, Gradle 8.7, JDK 17, single Gradle module `app`, package `com.example.tictactoe`
- minSdk 24, compileSdk and targetSdk 34
- Jetpack Compose (via Compose BOM) and Material 3
- Dependencies in the version catalog `gradle/libs.versions.toml`

## File layout

- `app/src/main/java/com/example/tictactoe/MainActivity.kt` - only `setContent`, `MaterialTheme`, and a call to `GameScreen`
- `.../GameViewModel.kt` - game state and logic: 9 cells, current player, winner or draw, `onCellClick`, `playAgain`
- `.../GameScreen.kt` - UI composables; the board and cells are stateless
- `app/src/test/...` - one small JUnit test for the win and draw logic
- The only XML is `AndroidManifest.xml` (Android requires it). The window theme is the built-in `@android:style/Theme.Material.Light.NoActionBar`, so there is no `res/` folder

## Rules

- Compose and Material 3 only. Never add XML layouts, Views, or Fragments.
- State hoisting: stateless composables receive state and event lambdas as parameters.
- Game state lives in `GameViewModel`, exposed as Compose state. Never keep it in plain `remember`, which is lost on rotation.
- Clicking a taken cell, or any cell after the game ended, must do nothing.
- Keep the code minimal and readable. The students must be able to explain every line.
- No extra architecture or libraries (no DI/Hilt, navigation, repositories, extra dependencies) unless the students ask.
- Never put secrets or keys in git.
- Never commit build outputs (`build/`, `.gradle/`, `local.properties`) or the screen recording.
- Do not create remote repositories, push, or tag without the students' approval.
- Make small commits, one change each.
- Before saying something works, run `./gradlew assembleDebug` and `./gradlew test` and check they pass.

## How to run

- Build: `./gradlew assembleDebug` (on Windows: `gradlew.bat assembleDebug`)
- Unit tests: `./gradlew test`
- Run: open the project in Android Studio and run the `app` configuration on an emulator, or `./gradlew installDebug` with an emulator running.
