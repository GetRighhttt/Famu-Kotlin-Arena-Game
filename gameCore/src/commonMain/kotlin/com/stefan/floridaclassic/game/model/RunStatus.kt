package com.stefan.floridaclassic.game.model

/**
 * Describes whether the current run accepts movement or has ended in a tackle or touchdown.
 * ArenaState owns transitions; the UI reads this value to show the result.
 *
 * @author Stefan Bayne
 * @since 2026-11-27
 */
enum class RunStatus { Running, Tackled, Touchdown }
