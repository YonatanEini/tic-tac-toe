# Review log

Real mistakes the coding agent made in this project, how we found them, and how they were fixed. Commit hashes refer to this repository's history.

## 1. gradlew was not executable

- **What went wrong:** The repo was created on Windows, so `gradlew` was committed with git mode `100644` (no executable bit). On macOS/Linux, `./gradlew assembleDebug` would fail with "permission denied".
- **How we noticed:** Before review we ran `git ls-files -s gradlew` and saw `100644`.
- **How we fixed it:** `git update-index --chmod=+x gradlew`, now mode `100755` (commit `886c54e`, "Make gradlew executable for macOS/Linux"). `.gitattributes` (added in `369e65b`) also keeps `gradlew` with LF line endings, so the script runs on Unix shells.

## 2. CLAUDE.md did not match the code

- **What went wrong:** The agent wrote CLAUDE.md before the code. It listed a `reset` function, but the code calls it `playAgain`. The same draft said Kotlin 1.9 and an XML theme in `res/values`, but the build uses Kotlin 2.0 and the built-in platform theme, with no `res/` folder.
- **How we noticed:** A requirements-check review agent compared the docs to the code.
- **How we fixed it:** The stack line and theme line were corrected in `369e65b` ("Add Gradle build setup and manifest"), and the function name in `b5659f3` ("Fix CLAUDE.md: function is playAgain, not reset").
- **Lesson:** CLAUDE.md must be updated together with the code.

## 3. Board was not usable with TalkBack

- **What went wrong:** Empty cells were `Surface` buttons with `Text("")`, so TalkBack said only "Button", with no position. Changes to the status (turn, winner) were not announced.
- **How we noticed:** A Compose code-review agent.
- **How we fixed it:** Each cell got a `contentDescription` like "Row 1, column 1, empty" (or X/O), and the status `Text` got `liveRegion = LiveRegionMode.Polite` (commit `2c537eb`, "UI: TalkBack labels, Surface background, modifier param"). Checked on the emulator with a `uiautomator dump`, which showed `content-desc="Row 1, column 1, empty"`.

## 4. No Material Surface, no modifier parameter

- **What went wrong:** `MainActivity` put `GameScreen` directly inside `MaterialTheme`. The background came from the XML window theme instead of the Material 3 color scheme, and text did not use theme colors. `GameContent` also had no `modifier` parameter, which is the Compose convention.
- **How we noticed:** The Compose code-review agent.
- **How we fixed it:** Wrapped `GameScreen` in `Surface(Modifier.fillMaxSize())` in `MainActivity` and added `modifier: Modifier = Modifier` to `GameContent` (same commit, `2c537eb`).

## 5. Turn switched after a win; no test for a 9th-move win

- **What went wrong:** After a win, `currentPlayer` still switched to the other player. It was not visible on screen, but the state was wrong and hard to explain. No test covered a win on the 9th move, which must be a win, not a draw.
- **How we noticed:** The requirements-check agent.
- **How we fixed it:** The turn now switches only `if (winner == null)`, and we added the test `winOnLastMoveIsWinNotDraw` (commit `8b6ba7b`, "Keep turn after game over; test win on last move").
