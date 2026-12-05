package com.stefan.neonarena.game.state

import com.stefan.neonarena.game.model.ActiveRunnerMove
import com.stefan.neonarena.game.model.FieldVector
import com.stefan.neonarena.game.model.FieldSize
import com.stefan.neonarena.game.model.RunStatus
import com.stefan.neonarena.game.model.Player
import com.stefan.neonarena.game.model.RunnerMove
import com.stefan.neonarena.game.physics.chasing
import com.stefan.neonarena.game.physics.firstContactFraction
import com.stefan.neonarena.game.physics.touches

/**
 * Owns the runner, defenders, and measured field bounds for one arena composition.
 *
 * Resize creates the initial players or constrains existing positions. A frame
 * moves the runner first, then directs every defender toward its updated position.
 * World coordinates drive movement and contact. The camera carries the runner
 * forward while input steers within the viewport. Contact or reaching the far
 * end zone ends the run; restart restores positions and camera progress.
 * All football players reuse the Player geometry model. All coordinates and
 * speeds passed here use pixels; App performs density conversion.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
class ArenaState(
    private val playerRadius: Float,
    fieldScreens: Float = 3f,
    private val openingDelaySeconds: Double = 0.0,
) {
    init {
        require(openingDelaySeconds.isFinite() && openingDelaySeconds >= 0.0)
    }

    private var openingTimeLeft = openingDelaySeconds
    private val moves = RunnerMoves()
    private val knockbacks = DefenderKnockbacks()

    val activeMove: ActiveRunnerMove? get() = if (isRunning) moves.active else null
    val knockedBackDefenderIndices: Set<Int> get() = knockbacks.indices

    fun knockbackProgress(index: Int): Float? = knockbacks.progress(index)

    fun tryMove(move: RunnerMove, steering: FieldVector = FieldVector.Zero): Boolean =
        isRunning && moves.tryStart(move, steering)

    val camera = FieldCamera(fieldScreens)
    var player: Player? = null
        private set
    var defenders: List<Player> = emptyList()
        private set
    var size = FieldSize.Zero
        private set

    var status = RunStatus.Running
        private set

    val yardsRemaining: Float
        get() = player?.let { camera.yardsToGoal(it.position.y - it.radiusIn(size)) } ?: 100f

    val isRunning: Boolean
        get() = isReady && status == RunStatus.Running

    val isReady: Boolean
        get() = player != null && defenders.isNotEmpty() && size.width > 0f && size.height > 0f

    /**
     * A resize changes the camera offset as well as the visible bounds.
     * Shift existing world positions by that offset change to keep their screen y
     * positions steady. On the first measurement, create the runner near the bottom
     * and the defender near the top. Then clamp both to their allowed areas.
     */
    fun resize(bounds: FieldSize) {
        if (bounds.width <= 0f || bounds.height <= 0f) {
            size = bounds
            return
        }
        val oldOffset = camera.offsetY
        camera.resize(bounds)
        size = bounds
        val offsetChange = FieldVector(0f, camera.offsetY - oldOffset)
        player = (player?.let { it.copy(position = it.position + offsetChange) } ?: Player(
            camera.screenToWorld(FieldVector(bounds.width / 2f, bounds.height * 0.85f)), playerRadius,
        )).withinViewport()
        defenders = if (defenders.isEmpty()) {
            listOf(Player(
                camera.screenToWorld(FieldVector(bounds.width / 2f, bounds.height * 0.15f)), playerRadius,
            ).constrainedTo(camera.fieldSize))
        } else {
            defenders.map { it.copy(position = it.position + offsetChange).constrainedTo(camera.fieldSize) }
        }
        checkForOutcome()
    }

    /**
     * Convert to screen coordinates before applying the visible boundary rules.
     * Convert back afterward because movement and collision checks use world positions.
     * The returned copy prevents the runner from steering into the hidden field.
     */
    private fun Player.withinViewport(): Player {
        val visible = copy(position = camera.worldToScreen(position)).constrainedTo(size)
        return visible.copy(position = camera.screenToWorld(visible.position))
    }

    /**
     * Accepts a world position. App converts a local tap with screenToWorld first,
     * so tapping at screen y = 100 with a camera offset of 1200 targets world y = 1300.
     */
    fun movePlayerTo(position: FieldVector) {
        if (!isRunning) return
        player = player?.copy(position = position)?.withinViewport()
        checkForOutcome()
        if (isRunning) addDefendersForProgress()
        checkForOutcome()
    }

    /**
     * Recreate the runner and initial defender after returning the camera to the near end.
     * App clears held input before calling this method, so the new run starts with no held steering.
     */
    fun restart() {
        openingTimeLeft = openingDelaySeconds
        moves.reset()
        knockbacks.clear()
        camera.reset()
        player = null
        defenders = emptyList()
        status = RunStatus.Running
        resize(size)
    }

    /**
     * Updates one frame using seconds and speeds in pixels per second.
     * A direction of length one requests full speed. Zero means no steering.
     *
     * First advance the camera, then subtract its actual travel from the runner's
     * world y. That keeps an idle runner at the same screen y as the field scrolls.
     * Steering adds direction * runnerSpeed * elapsedSeconds to that world position.
     * Each defender then chases the runner's new position.
     *
     * Check contact between movement steps so either player's move can end the run.
     */
    fun update(direction: FieldVector, runnerSpeed: Float, defenderSpeed: Float, elapsedSeconds: Float, scrollSpeed: Float = 0f) {
        if (!isRunning || !elapsedSeconds.isFinite()) return
        var remaining = elapsedSeconds.coerceAtLeast(0f).toDouble()
        do {
            val strike = moves.strike
            val contactStep = if (strike != null || knockbacks.hasPushes) 1.0 / 120.0 else Double.POSITIVE_INFINITY
            val defenseIsWaiting = openingTimeLeft > 0.0
            // Split a frame at the opening whistle so the chase uses only the time after it.
            val nextBoundary = if (defenseIsWaiting) minOf(contactStep, openingTimeLeft) else contactStep
            val step = minOf(remaining, moves.untilBoundary(), nextBoundary)
            val chaseSpeed = if (defenseIsWaiting) 0f else defenderSpeed
            advanceFrame(direction, runnerSpeed, chaseSpeed, step, scrollSpeed, strike)
            openingTimeLeft = (openingTimeLeft - step).coerceAtLeast(0.0)
            moves.advance(step)
            remaining -= step
        } while (remaining > 0.0 && isRunning)
    }

    private fun advanceFrame(
        direction: FieldVector,
        runnerSpeed: Float,
        defenderSpeed: Float,
        step: Double,
        scrollSpeed: Float,
        strike: RunnerMove?,
    ) {
        val specialContact = strike != null || knockbacks.hasPushes
        if (!specialContact) checkForOutcome()
        if (!isRunning) return

        val runner = player ?: return
        val seconds = step.toFloat()
        val cameraTravel = camera.advance(scrollSpeed, seconds)
        val carriedRunner = runner.copy(position = runner.position - FieldVector(0f, cameraTravel))
        val displacement = moves.displacement(direction, runnerSpeed, step, playerRadius / 18f)
        val destination = carriedRunner.copy(position = carriedRunner.position + displacement)
            .constrainedTo(camera.fieldSize).withinViewport()

        if (specialContact) {
            advanceSpecialContacts(destination, defenderSpeed, seconds, strike)
            if (isRunning) addDefendersForProgress()
        } else {
            player = destination
            // Ordinary steering keeps the runner-first contact rule.
            checkForOutcome()
            if (!isRunning) return
            addDefendersForProgress()
            defenders = defenders.map { it.chasing(destination.position, defenderSpeed, seconds, camera.fieldSize) }
            checkForOutcome()
        }
    }

    /**
     * Sweep the runner and defenders across the same time interval, stop at
     * the first impact, and rebuild the remaining paths from that position.
     * A defender can tackle before a rebound gets there. At an exact tie the
     * rebound applies first, so the struck defender starts to stumble.
     */
    private fun advanceSpecialContacts(destination: Player, speed: Float, seconds: Float, strike: RunnerMove?) {
        var remaining = seconds
        while (remaining > 0f && isRunning) {
            val runner = player ?: return
            val step = minOf(remaining, knockbacks.untilBoundary())
            val runnerMovement = destination.position - runner.position
            val runnerEnd = runner.copy(position = runner.position + runnerMovement * (step / remaining))
            val before = defenders
            val field = camera.fieldSize
            val after = before.mapIndexed { index, defender ->
                knockbacks.move(index, defender, step, field)
                    ?: defender.chasing(runnerEnd.position, speed, step, field)
            }
            val transfer = knockbacks.firstTransfer(before, after, size)
            val contact = firstContact(runnerEnd, swept = true, previousRunner = runner, previousDefenders = before, currentDefenders = after)
            val transferFirst = transfer != null && (contact == null || transfer.fraction <= contact.fraction)
            val fraction = if (transferFirst) transfer.fraction else contact?.fraction ?: 1f
            val elapsed = step * fraction
            player = runner.copy(position = runner.position + (runnerEnd.position - runner.position) * fraction)
            defenders = if (fraction == 1f) after else before.mapIndexed { index, defender ->
                defender.copy(position = defender.position + (after[index].position - defender.position) * fraction)
            }
            knockbacks.advance(elapsed)
            remaining -= elapsed

            if (transferFirst) {
                knockbacks.transfer(transfer)
            } else if (contact != null && !tryPush(strike, contact)) {
                status = RunStatus.Tackled
            }
        }
        checkForOutcome(strike)
    }

    /**
     * Each 10-yard milestone adds one defender, up to ten before touchdown.
     * The list size records the milestones already reached, so retreating and
     * crossing a line again cannot add duplicates. A jump across several lines
     * fills every missed milestone during the same update. Comparing world y
     * directly keeps rounding in the displayed yardage out of this decision.
     *
     * New defenders start just above the viewport and enter from upfield. Lane
     * positions cycle across the width so they approach from different sides.
     */
    private fun addDefendersForProgress() {
        val runner = player ?: return
        val leadingEdge = runner.position.y - runner.radiusIn(size)
        val milestones = (90 downTo 10 step 10).count { yards ->
            leadingEdge <= camera.endZoneHeight + camera.playingHeight * yards / 100f
        }
        val targetCount = 1 + milestones
        while (defenders.size < targetCount) {
            val lanes = listOf(0.2f, 0.8f, 0.4f, 0.6f)
            val x = size.width * lanes[(defenders.size - 1) % lanes.size]
            val radius = runner.radiusIn(size)
            val entry = camera.screenToWorld(FieldVector(x, -2f * radius))
            defenders = defenders + Player(entry, playerRadius).constrainedTo(camera.fieldSize)
        }
    }

    /**
     * Contact takes priority when a frame also reaches the goal line.
     * The runner's leading edge is center y minus radius because upfield is negative y.
     * A touchdown requires the camera to finish its travel, which keeps the runner
     * on the visible field until the far end zone is fully revealed.
     */
    private fun checkForOutcome(strike: RunnerMove? = null) {
        if (!isReady || status != RunStatus.Running) return
        val runner = player ?: return
        val swept = strike != null || knockbacks.hasPushes
        var contact = firstContact(runner, swept)
        if (contact != null && tryPush(strike, contact)) {
            contact = firstContact(runner, swept)
        }

        if (contact != null) {
            if (swept) player = runner.copy(position = contact.runnerPosition).withinViewport()
            status = RunStatus.Tackled
        } else if (camera.offsetY == 0f && runner.position.y - runner.radiusIn(size) <= camera.endZoneHeight) {
            status = RunStatus.Touchdown
        }
    }

    private fun tryPush(strike: RunnerMove?, contact: Contact): Boolean {
        if (strike == null || !moves.canPush()) return false
        val direction = strike.pushDirection(contact.defenderPosition - contact.runnerPosition) ?: return false
        val distance = strike.pushYards * camera.playingHeight / 100f
        knockbacks.start(contact.index, direction, distance, strike.chainLimit)
        moves.spendHit()
        return true
    }

    /** Choose the earliest crossing. Spawn order breaks a tie between defenders. */
    private fun firstContact(
        runner: Player,
        swept: Boolean,
        previousRunner: Player? = null,
        previousDefenders: List<Player>? = null,
        currentDefenders: List<Player> = defenders,
    ): Contact? {
        var earliest: Contact? = null
        val runnerStart = previousRunner?.position ?: runner.position
        for ((index, defender) in currentDefenders.withIndex()) {
            if (index in knockbacks) continue
            if (!swept) {
                if (runner.touches(defender, size)) return Contact(index, 1f, runner.position, defender.position)
                continue
            }

            val defenderStart = previousDefenders?.get(index)?.position ?: defender.position
            val radius = runner.radiusIn(size) + defender.radiusIn(size)
            val fraction = firstContactFraction(defenderStart - runnerStart, defender.position - runner.position, radius)
                ?: continue
            if (earliest == null || fraction < earliest.fraction) {
                earliest = Contact(
                    index, fraction,
                    runnerStart + (runner.position - runnerStart) * fraction,
                    defenderStart + (defender.position - defenderStart) * fraction,
                )
            }
        }
        return earliest
    }

    private data class Contact(
        val index: Int,
        val fraction: Float,
        val runnerPosition: FieldVector,
        val defenderPosition: FieldVector,
    )

}
