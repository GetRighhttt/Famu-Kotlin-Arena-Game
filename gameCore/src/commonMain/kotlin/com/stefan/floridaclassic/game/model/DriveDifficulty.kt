package com.stefan.floridaclassic.game.model

/**
 * Tunes the defense without changing the field, runner, or move timing.
 * Speeds use dp per second so each platform can apply its display density.
 */
enum class DriveDifficulty(
    val defenderSpeedDp: Float,
    val yardsBetweenWaves: Int,
    val defendersPerWave: Int,
    val singleDefenderSidelines: Boolean = false,
) {
    Easy(150f, 20, 1),
    Medium(170f, 15, 1, singleDefenderSidelines = true),
    Hard(195f, 10, 2);

    val next: DriveDifficulty? get() = entries.getOrNull(ordinal + 1)

    companion object {
        const val STARTING_DEFENDERS = 2
    }
}
