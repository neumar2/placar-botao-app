package com.example.placarbotao

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey
@Serializable data object Setup : NavKey
@Serializable data object AppSettings : NavKey
@Serializable data class Game(
    val homeTeamId: String,
    val awayTeamId: String,
    val durationMinutes: Int,
    val isTwoHalves: Boolean,
    val maxGoals: Int,
    val hasSound: Boolean,
    val hasShotClock: Boolean,
    val shotClockSeconds: Int,
    val stadiumName: String = "MARACANÃ"
) : NavKey
@Serializable data object TeamEditor : NavKey
@Serializable data object Tournament : NavKey
@Serializable data object Stats : NavKey
