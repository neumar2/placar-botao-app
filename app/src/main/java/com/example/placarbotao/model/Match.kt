package com.example.placarbotao.model

import kotlinx.serialization.Serializable

@Serializable
data class MatchEvent(
    val minute: Int,
    val second: Int,
    val half: Int, // 1 ou 2
    val type: String, // "GOL_HOME", "GOL_AWAY", "CARTAO_HOME", "CARTAO_AWAY", "APITO"
    val description: String
)

@Serializable
data class Match(
    val id: String,
    val homeTeamName: String,
    val homeTeamEmblem: String,
    val homeTeamPrimaryColor: String,
    val homeTeamScore: Int,
    val awayTeamName: String,
    val awayTeamEmblem: String,
    val awayTeamPrimaryColor: String,
    val awayTeamScore: Int,
    val durationMinutes: Int,
    val date: String, // Data formatada
    val events: List<MatchEvent> = emptyList(),
    val isPenaltyShootout: Boolean = false,
    val homePenalties: Int = 0,
    val awayPenalties: Int = 0
)
