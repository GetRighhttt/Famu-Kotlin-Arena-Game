# Ospreys vs Boars

![Ospreys vs Boars artwork showing a football play on a green field](docs/readme-header.jpg)

Ospreys vs Boars is a football game for Android, iOS, and desktop. Take the
Miami Ospreys 100 yards. Use jukes and spins to get past the Daytona Boars
and reach the end zone. Both teams are fictional. Easy, Medium, and Hard change how quickly defenders chase
and how often more join the play.

## Gameplay preview

<p>
  <img src="docs/media/iphone-kickoff-title.png" width="225" alt="Ospreys vs Boars title screen with Play, How to play, and Privacy Policy">
  <img src="docs/media/iphone-drive-home-dark.png" width="225" alt="Miami vs Daytona difficulty picker with Easy selected">
  <img src="docs/media/iphone-gameplay.png" width="225" alt="Miami runner facing two Daytona defenders with Juke and Spin controls">
</p>

Captured on an iPhone 17 Pro.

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
