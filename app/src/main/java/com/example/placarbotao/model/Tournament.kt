package com.example.placarbotao.model

import kotlinx.serialization.Serializable

@Serializable
data class TournamentMatch(
    val id: String, // ex: "Q1", "Q2", "S1", "F1"
    val roundName: String, // "Quartas", "Semifinais", "Final"
    val homeTeam: Team?,
    val awayTeam: Team?,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val isFinished: Boolean = false,
    val winnerTeamId: String? = null,
    val homePenalties: Int? = null,
    val awayPenalties: Int? = null
)

@Serializable
data class Tournament(
    val id: String,
    val name: String,
    val size: Int, // 4, 8 ou 16
    val matches: List<TournamentMatch>,
    val isFinished: Boolean = false,
    val winnerTeam: Team? = null
)
