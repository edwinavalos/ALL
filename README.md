# ALL · Amos Labs Learning

Six offline games in one Android app for shared tablets. Pick a tile to start. Tap **All games** at the top of any activity to return.

<img src="docs/launcher.png" width="340" alt="Amos Labs Learning with six illustrated game tiles">

| Game | How to play | Source |
| --- | --- | --- |
| Letter Trail | Trace uppercase and lowercase letters, words and digits. Enable Example to see the strokes. | [Letter Trail](src/letter-teacher) |
| Number Dots | Tap in ascending or descending order. Tap 10 on the bottom line to set a range within 0–20. | [Number Dots](src/number-dots) |
| Ink Tic Tac Toe | Share one board. Draw two crossing diagonals for X or a loop for O. | [Ink Tic Tac Toe](src/ink-three) |
| Pip’s Parcels | Push boxes onto stars. Levels offers 12 puzzles and an option to keep arrows on. | [Pip’s Parcels](src/pip-parcels) |
| Apple Snake | Tap the arrows to steer. Apples grow your snake. Edges wrap around, and hitting your tail ends the round. The center button pauses or resumes. | [Snake](src/snake) |
| Star Maze | Trace from the green circle to the star. Backtrack to erase, or tap Hint for the next move. Use + and − to adjust difficulty. | [Maze](src/maze) |

<img src="docs/snake.png" width="280" alt="Snake and four-way pad"> <img src="docs/maze.png" width="280" alt="Maze with a partial path and hint">

Star Maze has 200 numbered puzzles. Tap the level number to jump to a board. The groups are Beginner (1–10), Explorer (11–30), Adventurer (31–60), Thinker (61–90), Detective (91–120), Expert (121–150), Master (151–180) and Champion (181–200). Grids grow from 3×3 to 18×18. Version 1.4 keeps the selected number but replaces the old layouts.

![One maze from each group](docs/maze-levels.png)

The Growing Tree generator starts at the star and mixes newest-cell and random-cell selection. The offline selector considers 192,000 candidates. Scores increase across the pack based on moves, turns, steps away from the star, branch depth, forks with detours of at least three steps and bends just past junctions. These are estimates of difficulty. New maze samples up to 32 layouts for a similar score. To reproduce the pack after running tests, run `javac -cp build/tests -d build/tests tools/Select.java` and `java -cp build/tests local.maze.Select > build/Boards.java`, then compare with `src/maze/Boards.java`.

Restart clears the trail. The selected level and Snake high score are stored on the device.

## Installation and data

The app runs on Android 13 and newer under the package name `org.amoslabs.learning`. The APK contains all six games and their audio. No standalone installs or network permissions are required. The original apps can remain installed. Android keeps their data separate, so previous progress and settings do not transfer automatically.

See the [Retro Arcade brand assets](brand/) for reusable logos and colors.

## Development

Use JDK 17, Bash, zip, Android SDK Platform 36.1 and Build Tools 37.0.0. Set ANDROID_HOME if the SDK is outside the default macOS location.

- Run `./build.sh` to create and verify a development build named ALL.apk. Keep the signing key for updates. The build uses the local Android debug keystore or creates a fallback key in build/.
- Run `./test.sh` for the board layout, game logic and puzzle solver tests.
- On an emulator, open all six tiles, test the controls, and use **All games** to return after each activity. Check Letter Trail audio, stroke feedback and replay manually.

[Home.java](src/Home.java) launches the games. [GameActivity.java](src/GameActivity.java) provides shared navigation. Game activities are internal to the APK. Shared assets are in [res](res). The offline speech clips were synthesized with Kokoro Heart.

## Standalone archives

Development continues here. The original standalone builds are preserved in [letter-teacher](https://github.com/edwinavalos/letter-teacher), [number-dots](https://github.com/edwinavalos/number-dots), [ink-three](https://github.com/edwinavalos/ink-three) and [pip-parcels](https://github.com/edwinavalos/pip-parcels).

[MITNC-1.0 license](LICENSE)
