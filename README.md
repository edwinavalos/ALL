# ALL · Amos Labs Learning

Four offline games in one Android app for shared tablets. Pick a tile to start. Tap **All games** at the top of any activity to return.

<img src="docs/launcher.png" width="340" alt="Amos Labs Learning with four illustrated game tiles">

| Game | How to play | Source |
| --- | --- | --- |
| Letter Trail | Trace uppercase and lowercase letters, words and digits. Enable Example to see the strokes. | [Letter Trail](src/letter-teacher) |
| Number Dots | Tap in ascending or descending order. Tap 10 on the bottom line to set a range within 0–20. | [Number Dots](src/number-dots) |
| Ink Tic Tac Toe | Share one board. Draw two crossing diagonals for X or a loop for O. | [Ink Tic Tac Toe](src/ink-three) |
| Pip’s Parcels | Push boxes onto stars. Levels offers 12 puzzles and an option to keep arrows on. | [Pip’s Parcels](src/pip-parcels) |

## Installation and data

The app runs on Android 13 and newer under the package name `org.amoslabs.learning`. The APK contains all four games and their audio. No standalone installs or network permissions are required. The original apps can remain installed. Android keeps their data separate, so previous progress and settings do not transfer automatically.

See the [Retro Arcade brand assets](brand/) for reusable logos and colors.

## Development

Use JDK 17, Bash, zip, Android SDK Platform 36.1 and Build Tools 37.0.0. Set ANDROID_HOME if the SDK is outside the default macOS location.

- Run `./build.sh` to create and verify a development build named ALL.apk. Keep the signing key for updates. The build uses the local Android debug keystore or creates a fallback key in build/.
- Run `./test.sh` for the board layout, game logic and puzzle solver tests.
- On an emulator, open all four tiles, test the controls, and use **All games** to return after each activity. Check Letter Trail audio, stroke feedback and replay manually.

[Home.java](src/Home.java) launches the games. [GameActivity.java](src/GameActivity.java) provides shared navigation. Game activities are internal to the APK. Shared assets are in [res](res). The offline speech clips were synthesized with Kokoro Heart.

## Standalone archives

Development continues here. The original standalone builds are preserved in [letter-teacher](https://github.com/edwinavalos/letter-teacher), [number-dots](https://github.com/edwinavalos/number-dots), [ink-three](https://github.com/edwinavalos/ink-three) and [pip-parcels](https://github.com/edwinavalos/pip-parcels).

[MIT license](LICENSE)
