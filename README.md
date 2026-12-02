# Kotlin football game lab

Learn Kotlin and Compose Multiplatform by building a small football game for
Android, desktop, and iOS. Steer a FAMU runner past BCU defenders toward the
Rattlers end zone. Each lesson adds a working piece of the game and explains
how input, state, time, and Canvas drawing fit together.

The current game and full learning guide are on
[`develop`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/develop).
`master` contains the original drawing and tap experiments.

## Gameplay preview

<p>
  <img src="docs/media/kickoff-title.png" width="225" alt="Florida Classic title screen with Play and How to play">
  <img src="docs/media/kickoff-playbook.png" width="225" alt="Full-screen playbook showing how to dodge BCU defenders">
  <img src="docs/media/kickoff-drive.png" width="225" alt="FAMU runner weaving through defenders with yards and defender count on the scoreboard">
</p>

- [Watch the kickoff and playbook (12 sec, MP4)](docs/media/kickoff-walkthrough.mp4?raw=true) covers the stadium reveal and all three playbook pages.
- [Watch a drive (17 sec, MP4)](docs/media/bcu-defender-drive.mp4?raw=true) follows a run from one defender to six, ending in a tackle.

Both clips use scripted steering and navigation in the shared Compose renderer at 480 × 800.

The previews show the [kickoff checkpoint](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/kickoff-intro).

## Start here

Read the [learning guide](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#start-here)
for prerequisites, exercises, and an explanation of how one frame moves from
input to the rendered screen. Some Kotlin basics help, including functions,
data classes, nullable values, and lambdas.

To run the current game, clone the repository and select `develop`.

```sh
git clone https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game.git
cd Famu-Kotlin-Arena-Game
git switch develop
./gradlew :desktopApp:run
```

The project has been built with JDK 21. Use the included Gradle wrapper.
The first build needs internet access to download dependencies.

For Android, open the project in Android Studio with the Kotlin Multiplatform
plugin and run `androidApp` on a connected device or emulator. The project uses
Android SDK 36 and supports devices on API 26 or later. Build an APK with
`./gradlew :androidApp:assembleDebug`.

For iOS, use macOS and Xcode. Open `iosApp/NeonArena.xcodeproj`, select the
`NeonArena` scheme and an Apple Silicon simulator, then run. Physical devices
need your signing team configured in Xcode.

See the [setup and troubleshooting instructions](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#run)
for SDK paths and test commands.

## Play the game

Use WASD or arrow keys on desktop. On a touchscreen, drag away from the initial
finger-down position and hold to steer. Return to that position to stop steering,
or release your finger. Mouse dragging works too. Tapping jumps the runner to
the tapped spot as a coordinate-learning shortcut.

On the kickoff checkpoint, choose Play to start a drive or How to play to see
the controls and scoring rules. The field scrolls toward the Rattlers end zone.
Another BCU defender joins every 10 yards you reach. The scoreboard shows
yards to goal and active defenders. A tackle or touchdown ends the run. Select
Try again to restart.

## Follow the lessons

Each branch below is a runnable checkpoint. Open its link to browse the code,
or use `git switch` with its branch name after saving your local experiments.
Keep the [full guide](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#learning-sequence)
open when trying older checkpoints, which contain earlier README versions.

| Checkpoint | What you learn |
| --- | --- |
| [`bayne/project-setup`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/project-setup) | Platform launchers and a shared Compose screen |
| [`bayne/draw-arena`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/draw-arena) | Canvas layout and drawing order |
| [`bayne/draw-player`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/draw-player) | Coordinates, density, and shapes |
| [`bayne/tap-input`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/tap-input) | Observable state and tap gestures |
| [`bayne/player-state`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/player-state) | Data classes, extensions, and boundaries |
| [`bayne/color-scheme`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/color-scheme) | Team colors and field markings |
| [`bayne/game-loop`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/game-loop) | Frame timing, velocity, and elapsed seconds |
| [`bayne/keyboard-controls`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/keyboard-controls) | Held keys, focus, and diagonal movement |
| [`bayne/touch-controls`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/touch-controls) | Continuous steering from drag input |
| [`bayne/chasing-enemy`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/chasing-enemy) | Direction vectors and pursuit |
| [`bayne/collisions`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/collisions) | Circle contact, tackles, and restart |
| [`bayne/end-zone`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/end-zone) | World coordinates, camera scrolling, and touchdown |
| [`bayne/gameday-presentation`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/gameday-presentation) | Field paint and a fixed yardage display |
| [`bayne/learning-guide`](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/learning-guide) | Method explanations and a guide to the completed lessons |

Try each lesson's experiment by predicting the result, changing one value, and
running again. The [merged lesson stack](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/stack/5)
records the later changes in order.

The current game follows this path on each frame. Read the
[frame walkthrough](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#follow-one-frame)
for a worked example of the movement calculation.

```mermaid
flowchart LR
    input["Held keys or drag"] --> direction["Direction"]
    direction --> update["ArenaState.update"]
    time["Elapsed seconds"] --> update
    update --> state["Player and camera state"]
    state --> drawing["Canvas drawing"]
```

## Check your changes

On `develop`, run the shared rule tests and desktop rendering tests.

```sh
./gradlew :shared:jvmTest :desktopApp:jvmTest
```

The tests cover movement, input, boundaries, collisions, camera progress, and
rendered frames. Desktop rendering tests save previews under
`desktopApp/build/reports/field-camera/`.

The source code is available under the [MIT license](LICENSE).
