package com.stefan.floridaclassic.game.model

/**
 * Gives a renderer the move and its progress through wind-up, contact, and recovery.
 * Progress ranges from zero to one and follows the same clock as collision checks.
 *
 * @author Stefan Bayne
 * @since 2026-12-05
 */
data class ActiveRunnerMove(val move: RunnerMove, val progress: Float)
