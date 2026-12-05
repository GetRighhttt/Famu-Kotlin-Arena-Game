# Kotlin football game lab

A small FAMU vs. BCU football game built with Kotlin and Compose Multiplatform for Android, desktop, and iOS. Steer a FAMU runner past chasing defenders toward the Rattlers end zone.

I built the game in runnable lessons to work through steering, frame timing, movement, collisions, and Canvas drawing. It remains a learning project, with the earlier experiments available as branch checkpoints.

## Screenshots and demos

<p>
  <img src="docs/media/kickoff-title.png" width="225" alt="Florida Classic title screen with Play and How to play">
  <img src="docs/media/kickoff-playbook.png" width="225" alt="Full-screen playbook showing how to dodge BCU defenders">
  <img src="docs/media/kickoff-drive.png" width="225" alt="FAMU runner weaving through defenders with yards and defender count on the scoreboard">
</p>

- [Watch the kickoff and playbook (12 sec, MP4)](docs/media/kickoff-walkthrough.mp4?raw=true) covers the stadium reveal and all three playbook pages.
- [Watch a drive (17 sec, MP4)](docs/media/bcu-defender-drive.mp4?raw=true) follows a run from one defender to six, ending in a tackle.

Both clips use scripted steering and navigation in the shared Compose renderer at 480 × 800.

The previews show the [kickoff checkpoint](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/tree/bayne/kickoff-intro).

## Features

- Steer with WASD or arrow keys, a mouse drag, or a touch drag. Tapping moves the runner directly as a coordinate-learning shortcut.
- Run up a scrolling field while BCU defenders chase. Another defender joins at each 10-yard milestone.
- Track yards to goal and the active defender count. A tackle or touchdown ends the run; Try again resets it.
- The `bayne/kickoff-intro` checkpoint adds the Florida Classic title screen and a three-page playbook shown above.

## Architecture and technology

The game shares Kotlin rules and Compose Canvas rendering across platforms. `ArenaState` owns the runner, defenders, camera, and run outcome. Input code turns held keys or drag displacement into a direction. A coroutine waits for Compose frame timestamps, computes elapsed seconds, and passes them to movement and pursuit calculations. Long frame gaps are capped to limit movement jumps.

```mermaid
flowchart LR
    input["Held keys or drag"] --> direction["Direction"]
    direction --> update["ArenaState.update"]
    time["Elapsed seconds"] --> update
    update --> state["Player and camera state"]
    state --> drawing["Canvas drawing"]
```

| Module | Responsibility |
| --- | --- |
| `shared/` | Game state, input, physics, frame loop, and Compose rendering |
| `androidApp/` | Android launcher |
| `desktopApp/` | JVM desktop window and rendering tests on gameplay branches |
| `iosApp/` | SwiftUI launcher hosting the shared Compose screen |

## Run locally

Use the included Gradle wrapper and JDK 21. The first build needs internet access for dependencies. Android uses SDK 36 and supports API 26 and later. iOS requires macOS and Xcode; use an Apple Silicon simulator or configure your signing team for a physical device.

The branches serve different purposes:

- `master` contains the original drawing and tap experiments, plus the repository landing page.
- `develop` contains the gameplay learning sequence and full guide.
- `bayne/kickoff-intro` contains the title screen, playbook, and gameplay shown in the previews above.

To run the previewed version:

```sh
git clone https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game.git
cd Famu-Kotlin-Arena-Game
git switch bayne/kickoff-intro
./gradlew :desktopApp:run
```

For Android, open the project in Android Studio with Kotlin Multiplatform support and run `androidApp`, or build with `./gradlew :androidApp:assembleDebug`. For iOS, open `iosApp/NeonArena.xcodeproj` and run the `NeonArena` scheme.

To follow the lessons instead, switch to `develop` and start with the [learning guide](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#start-here). The guide also covers [setup and troubleshooting](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#run) and [one frame through the game](https://github.com/GetRighhttt/Famu-Kotlin-Arena-Game/blob/develop/README.md#follow-one-frame).

## Learning checkpoints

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

## Verification

On `develop` or `bayne/kickoff-intro`, run:

```sh
./gradlew :shared:jvmTest :desktopApp:jvmTest
```

The tests cover movement, input, boundaries, collisions, camera progress, and rendered frames. Desktop rendering tests save previews under `desktopApp/build/reports/field-camera/`. These test tasks belong to the gameplay branches, rather than the original `master` experiments.

The source code is available under the [MIT license](LICENSE).
