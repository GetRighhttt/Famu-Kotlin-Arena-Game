# Rattler football icon

The built-in image-generation tool produced the transparent foreground. The
icon uses FAMU orange and green, with cream details and the game's dark green
background. The source image is `rattler-foreground.png`. The opaque
512-pixel preview is `app-icon.png`.

Platform exports are in the following files.

- `androidApp/src/main/res/drawable-nodpi/ic_launcher_foreground.png` is a transparent 432-pixel foreground. The source is scaled to 88% of the canvas to leave space for launcher masks.
- `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon.png` is an opaque 1024-pixel square.
- `desktopApp/src/jvmMain/resources/app-icon.png` is an opaque 512-pixel square for the window icon.

The opaque versions enlarge the source to 125% of the canvas, which uses the
transparent source margins to give the mascot more room. They sit on `#07160D`.

The generation prompt was the following.

> Use case logo-brand. Asset type production app launcher foreground illustration for a FAMU-inspired college football learning game. Create one square image with a genuinely transparent background. Center a bold original rattlesnake mascot head in three-quarter view facing right, wearing an orange American football helmet with one dark green center stripe and a cream face guard. A small orange football with cream laces is tucked beneath the head, integrated into the silhouette. Main colors FAMU orange #F4811F, deep green #008344, very dark green #07160D, warm cream #FBF0D7. Thick clean contours, strong readable silhouette, polished flat sports emblem illustration with subtle two-tone shading, crisp shapes. No words, letters, typography, logos, badges, outer circles, drop shadows, or mockup. Keep all artwork centered within the middle 60 percent of the canvas width and height with generous equal transparent margins for Android adaptive icon cropping. Original illustration inspired by Rattlers and football.
