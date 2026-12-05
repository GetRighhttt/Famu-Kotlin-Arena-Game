# Florida Klassic

Florida Klassic is a football game for Android, iOS, and desktop. Take the
FAMU runner 100 yards, use jukes and spins to get past Bethune-Cookman, and
reach the end zone. Easy, Medium, and Hard change how quickly defenders chase
and how often more join the play.

## Gameplay preview

<p>
  <img src="docs/media/iphone-kickoff-title.png" width="225" alt="Florida Klassic title screen with Play and How to play">
  <img src="docs/media/iphone-drive-home-dark.png" width="225" alt="Difficulty picker in dark mode with Easy selected">
  <img src="docs/media/iphone-drive-spin.png" width="225" alt="FAMU runner using Spin above the move controls">
</p>

Captured on an iPhone 17 Pro. [Light mode](docs/media/iphone-drive-home-light.png) · [Gameplay video](docs/media/bcu-defender-drive.mp4?raw=true)

## Controls

- Drag and hold with a finger or mouse to steer. Drag farther for more speed.
  Move back to where you started the drag or release to stop. A quick touch
  flick adds a short glide.
- Steer with WASD or the arrow keys. Press Q or E to juke and Space to spin.

## Run locally

- On Android, run the `androidApp` configuration in Android Studio.
- On iOS, open `iosApp/FloridaClassic.xcodeproj` and run the `FloridaClassic`
  scheme in Xcode.
- On desktop, run `./gradlew :desktopApp:run` from the repository root.

The [development guide](docs/development-guide.md) covers setup, source files,
and tests. The [learning sequence](docs/development-guide.md#learning-sequence)
links to the Kotlin Multiplatform lessons and their checkpoint branches.

[MIT license](LICENSE)
