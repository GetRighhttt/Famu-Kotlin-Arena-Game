# Drive movement and collisions

Hold a drag to keep steering. Swipe and lift quickly to fling the runner in the
direction your finger was moving. A slow release outside the dead zone coasts
briefly in the drag direction. Both gestures
take place on the field, so you can still tap a move with your other thumb.

## From touch to movement

A drag measures **displacement** from where your finger first touched. The
finger can sit still away from that point and the runner keeps moving. Inside
the dead zone around the starting point, the runner stays still on screen as
the field scrolls.

A fling measures **velocity** from recent pointer positions. A finger traveling
24 pixels in 40 milliseconds is moving at approximately 600 pixels per second.
That value describes the gesture. The game uses it to choose a direction and
a starting speed. A fast fling needs at least 420 dp per second, with finger
motion in the last 50 ms. From that threshold up to 1,200 dp per second, the
runner's starting speed rises from 0.8 to 1.6 times normal running speed.
Momentum fades to zero over 440 ms, which gives about 46 to 92 dp of travel on
a clear field at the current 260 dp per second running speed. A slow release
outside the dead zone coasts about 6 dp over 160 ms. Touch the field again
or start keyboard steering to cancel the remaining motion.

Each frame spends only its share of the fling. In the simple case of constant
speed, distance is speed multiplied by elapsed seconds. During a linear
slowdown, multiply the average of the start and end speeds by the time spent
moving. This gives two short updates about the same travel as one long update.
For example, slowing from 300 pixels per second to 200 over 40 milliseconds
covers 10 pixels. Splitting that interval at 250 pixels per second gives
5.5 pixels, then 4.5 pixels.

Start with the gesture and release handling, then follow the resulting steering
input into the game loop. [TouchInput.kt](../shared/src/commonMain/kotlin/com/stefan/floridaclassic/game/input/TouchInput.kt) · [TouchState.kt](../shared/src/commonMain/kotlin/com/stefan/floridaclassic/game/input/TouchState.kt) · [App.kt](../shared/src/commonMain/kotlin/com/stefan/floridaclassic/App.kt)

## Move travel and recovery

A move has a windup, a strike window, and recovery. These are the distances
for a clear path with no extra sideways steering.

| Move | Burst distance | Strike time | Burst direction |
| --- | --- | --- | --- |
| Juke | 100 dp | 180 ms | Left or right, based on the button pressed |
| Spin | 84 dp | 210 ms | The direction the runner is facing |

The runner keeps facing the last steering direction after input stops. A new
drive starts facing upfield. The burst heading stays fixed. You can steer a little across it during the
strike, then steer freely again during recovery. A boundary or a tackle can
shorten the move.

The runner covers most of the distance up front and eases out near the end.
The engine takes the difference between two positions on the travel curve to
find the distance for each step. At the midpoint of a clear Spin strike, the runner has covered 75% of its
distance. It moves 63 dp in the first 105 ms and 21 dp in the next 105 ms. The same curve works when the frame timing changes.

Each move runs through windup, strike, and recovery. When recovery ends,
the runner can repeat that move or start another one right away. The game loop
supplies elapsed time, and the ViewModel sends the move’s progress to the
screen so the pose and button state follow the engine. [RunnerMove.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/model/RunnerMove.kt) · [RunnerMoves.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/state/RunnerMoves.kt) · [ArenaViewModel.kt](../shared/src/commonMain/kotlin/com/stefan/floridaclassic/ui/arena/ArenaViewModel.kt)

## When two players touch

The engine represents each player by a circle. To check contact at one instant,
compare the squared center distance with the squared sum of the radii.

```text
dx² + dy² ≤ (runner radius + defender radius)²
```

Two circles with radii of 18 pixels touch when their centers are 36 pixels
apart. Comparing squared values saves a square root for this yes-or-no
check. [PlayerCollision.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/physics/PlayerCollision.kt)

A fast move can pass a defender entirely between two updates. At the start of
the update the defender might be 60 pixels ahead and at the end they might
be 60 pixels behind. The circles are clear at both ends, even though their
paths cross. A **swept collision check** looks for the first touch along the
step.

Subtract the runner center from the defender center at the start and again at
the end. This gives the defender's motion relative to the runner, including
movement from both players. In those coordinates the runner is at the origin.
The test asks when the relative line segment first comes within the sum of
both radii. In the 60-to-minus-60 example, first contact occurs when the gap
reaches 36 pixels, 24 pixels into a 120-pixel change. That's 20% of the way
through the step. The engine can compare fractions to decide which defender
was reached first. [SweptContact.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/physics/SweptContact.kt)

## How knockback reaches the next defender

During the strike window, Juke gives one defender a 2-yard base push on side
contact. Spin gives the first defender a 3-yard base push away from the runner,
including on a head-on hit. Spin can pass some of that push to a second defender.

```text
runner → defender 1 → defender 2
          first hit    weaker transfer
```

The arrows require contact. When a shoved player reaches a second defender,
the line between their centers at impact gives the **collision normal**.
The part of the shove aimed along that line determines the strength of the
next push. A straight collision transfers half of the source defender’s
assigned push distance. A glancing collision transfers less. That fraction
is a game tuning value. Each defender can be pushed once per chain.

The first defender slides for 320 ms. Defenders reached by a transfer slide
for 260 ms. A direct hit adds 600 dp/s at the start of the slide, about 10 dp per
frame at 60 Hz. The extra speed eases to zero, adding 96 dp over the glide on an
open field. The engine uses elapsed time so the same hit travels the same
distance at different refresh rates. Each
defender then stumbles in place for 55 ms before returning to the chase. The
runner can get past a defender who is sliding or stumbling. Other defenders
can still tackle the runner.

During a burst or a knockback, the engine compares both players’ paths in
the same short step. It finds the time of the next transfer and compares it
with the time of a tackle. If the tackle comes first, it ends the drive. If a
transfer comes first, the engine advances to that impact and works through the
rest of the step with the new push in place. A transfer and tackle at the same
instant resolve the transfer first.

The camera defines how many world pixels fit between the goal lines. To
convert yards into world distance, multiply the yards by
`FieldCamera.playingHeight / 100`. On a field with 1,400 playing pixels,
three yards is 42 pixels before the speed boost. These are distance budgets.
An angled hit can transfer less, and a field boundary limits how far players
can slide. [DefenderKnockbacks.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/state/DefenderKnockbacks.kt) · [ArenaState.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/state/ArenaState.kt) · [FieldCamera.kt](../gameCore/src/commonMain/kotlin/com/stefan/floridaclassic/game/state/FieldCamera.kt)

## From engine state to the screen

The ViewModel passes each defender’s glide progress and spin direction to the
Canvas. The Canvas flashes at impact, turns the defender if Spin hit them, and
returns them to their normal pose as the glide ends. Collision checks use the
engine’s current positions and radii throughout the animation. [ArenaUiState.kt](../shared/src/commonMain/kotlin/com/stefan/floridaclassic/ui/arena/ArenaUiState.kt) · [Arena.kt](../shared/src/commonMain/kotlin/com/stefan/floridaclassic/ui/arena/Arena.kt)

## Try it

- Spin past closely spaced defenders. Compare that with a drive
  where the defenders have room between them. Predict which defenders will
  actually touch before looking at the result.
- Fling across a clear part of the field, then drag in the same direction and
  hold. Watch what changes at release and whether touching down again stops
  the remaining motion.
- In the collision example above, move the defender 40 pixels to the side.
  The relative path now passes 40 pixels from the runner's center. Predict
  the result for two 18-pixel circles before checking the math.
