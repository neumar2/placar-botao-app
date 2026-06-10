package com.example.placarbotao.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.model.Tournament
import com.example.placarbotao.model.TournamentMatch
import com.example.placarbotao.theme.*
import java.util.UUID

@Composable
fun TournamentScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    var activeTournament by remember { mutableStateOf(repository.getActiveTournament()) }
    val teams = remember { repository.getAllTeams() }

    // Criação do torneio
    var tournamentName by remember { mutableStateOf("Copa Hamoa Botão") }
    var selectedSize by remember { mutableIntStateOf(4) } // 4 ou 8
    val selectedTeams = remember { mutableStateListOf<Team>() }

    var showTeamPickerForIndex by remember { mutableStateOf<Int?>(null) }
    var showMatchResultDialog by remember { mutableStateOf<TournamentMatch?>(null) }

    fun refreshTournament() {
        activeTournament = repository.getActiveTournament()
    }

    // Função para gerar chaves
    fun generateTournament() {
        if (selectedTeams.size < selectedSize) {
            Toast.makeText(context, "Selecione todos os $selectedSize times!", Toast.LENGTH_SHORT).show()
            return
        }

        val tournamentId = UUID.randomUUID().toString()
        val matches = mutableListOf<TournamentMatch>()

        if (selectedSize == 4) {
            // Semifinais
            matches.add(TournamentMatch("S1", "Semifinais", selectedTeams[0], selectedTeams[1]))
            matches.add(TournamentMatch("S2", "Semifinais", selectedTeams[2], selectedTeams[3]))
            // Final
            matches.add(TournamentMatch("F1", "Final", null, null))
        } else {
            // Quartas
            matches.add(TournamentMatch("Q1", "Quartas", selectedTeams[0], selectedTeams[1]))
            matches.add(TournamentMatch("Q2", "Quartas", selectedTeams[2], selectedTeams[3]))
            matches.add(TournamentMatch("Q3", "Quartas", selectedTeams[4], selectedTeams[5]))
            matches.add(TournamentMatch("Q4", "Quartas", selectedTeams[6], selectedTeams[7]))
            // Semifinais
            matches.add(TournamentMatch("S1", "Semifinais", null, null))
            matches.add(TournamentMatch("S2", "Semifinais", null, null))
            // Final
            matches.add(TournamentMatch("F1", "Final", null, null))
        }

        val newTournament = Tournament(
            id = tournamentId,
            name = tournamentName.trim(),
            size = selectedSize,
            matches = matches
        )

        repository.saveActiveTournament(newTournament)
        refreshTournament()
    }

    // Avança vencedor do torneio
    fun registerMatchResult(matchId: String, homeScore: Int, awayScore: Int, homePen: Int?, awayPen: Int?) {
        val tour = activeTournament ?: return
        val currentMatches = tour.matches.toMutableList()
        val idx = currentMatches.indexOfFirst { it.id == matchId }
        if (idx < 0) return

        val originalMatch = currentMatches[idx]
        val homeT = originalMatch.homeTeam ?: return
        val awayT = originalMatch.awayTeam ?: return

        // Determina vencedor
        val winnerTeam = if (homeScore > awayScore) {
            homeT
        } else if (awayScore > homeScore) {
            awayT
        } else {
            // Pênaltis
            val hp = homePen ?: 0
            val ap = awayPen ?: 0
            if (hp > ap) homeT else awayT
        }

        // Atualiza a partida atual
        val updatedMatch = originalMatch.copy(
            homeScore = homeScore,
            awayScore = awayScore,
            isFinished = true,
            winnerTeamId = winnerTeam.id,
            homePenalties = homePen,
            awayPenalties = awayPen
        )
        currentMatches[idx] = updatedMatch

        // Avança na chave
        if (tour.size == 4) {
            // Semifinais para Final
            val finalIdx = currentMatches.indexOfFirst { it.id == "F1" }
            if (finalIdx >= 0) {
                val finalMatch = currentMatches[finalIdx]
                val updatedFinal = if (matchId == "S1") {
                    finalMatch.copy(homeTeam = winnerTeam)
                } else {
                    finalMatch.copy(awayTeam = winnerTeam)
                }
                currentMatches[finalIdx] = updatedFinal
            }
        } else {
            // Quartas para Semis
            val nextMatchId = when (matchId) {
                "Q1", "Q2" -> "S1"
                "Q3", "Q4" -> "S2"
                else -> null
            }
            if (nextMatchId != null) {
                val semiIdx = currentMatches.indexOfFirst { it.id == nextMatchId }
                if (semiIdx >= 0) {
                    val semiMatch = currentMatches[semiIdx]
                    val updatedSemi = if (matchId == "Q1" || matchId == "Q3") {
                        semiMatch.copy(homeTeam = winnerTeam)
                    } else {
                        semiMatch.copy(awayTeam = winnerTeam)
                    }
                    currentMatches[semiIdx] = updatedSemi
                }
            }

            // Semis para Final
            if (matchId == "S1" || matchId == "S2") {
                val finalIdx = currentMatches.indexOfFirst { it.id == "F1" }
                if (finalIdx >= 0) {
                    val finalMatch = currentMatches[finalIdx]
                    val updatedFinal = if (matchId == "S1") {
                        finalMatch.copy(homeTeam = winnerTeam)
                    } else {
                        finalMatch.copy(awayTeam = winnerTeam)
                    }
                    currentMatches[finalIdx] = updatedFinal
                }
            }
        }

        // Verifica se o campeonato acabou
        var isFinished = false
        var champion: Team? = null
        if (matchId == "F1") {
            isFinished = true
            champion = winnerTeam
        }

        val updatedTour = tour.copy(
            matches = currentMatches,
            isFinished = isFinished,
            winnerTeam = champion
        )

        repository.saveActiveTournament(updatedTour)
        refreshTournament()
        showMatchResultDialog = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumDarkBg)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⬅ Voltar",
                color = NeonBlue,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "CAMPEONATO",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NeonLime,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.3f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTournament == null) {
            // TELA DE CRIAÇÃO DO TORNEIO
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                colors = CardDefaults.cardColors(containerColor = StadiumDarkCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StadiumDarkOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Novo Campeonato",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonLime
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tournamentName,
                        onValueChange = { tournamentName = it },
                        label = { Text("Nome do Torneio") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            focusedLabelColor = NeonLime
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = "Tamanho das chaves", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        listOf(4, 8).forEach { size ->
                            Text(
                                text = "$size Times",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedSize == size) Color.Black else StadiumWhite,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .background(
                                        color = if (selectedSize == size) NeonLime else StadiumDarkBg,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedSize == size) NeonLime else StadiumDarkOutline,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        selectedSize = size
                                        selectedTeams.clear()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Selecione os Times (${selectedTeams.size}/$selectedSize)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = StadiumWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Listagem de slots para preencher
                    for (i in 0 until selectedSize) {
                        val team = selectedTeams.getOrNull(i)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(StadiumDarkBg, shape = RoundedCornerShape(8.dp))
                                .border(1.dp, StadiumDarkOutline, shape = RoundedCornerShape(8.dp))
                                .clickable { showTeamPickerForIndex = i }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "#${i + 1}", fontWeight = FontWeight.Bold, color = NeonLime, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            if (team != null) {
                                Text(text = team.emblem, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = team.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = StadiumWhite)
                            } else {
                                Text(text = "Selecionar time...", fontSize = 13.sp, color = StadiumGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { generateTournament() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("GERAR CHAVES DO TORNEIO 🏆", fontWeight = FontWeight.Black)
                    }
                }
            }
        } else {
            // MOSTRAR TORNEIO ATIVO (CHAVES)
            val tournament = activeTournament!!

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                colors = CardDefaults.cardColors(containerColor = StadiumDarkCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StadiumDarkOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tournament.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonLime
                    )
                    Text(
                        text = "Modo: Mata-mata com ${tournament.size} times",
                        fontSize = 11.sp,
                        color = StadiumGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (tournament.isFinished && tournament.winnerTeam != null) {
                        // Campeão Banner
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NeonLime.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                                .border(2.dp, NeonLime, shape = RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("👑 CAMPEÃO DO TORNEIO 👑", fontSize = 16.sp, fontWeight = FontWeight.Black, color = NeonLime)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(tournament.winnerTeam.emblem, fontSize = 64.sp)
                            Text(tournament.winnerTeam.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = StadiumWhite)
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    // Agrupa partidas por rodada
                    val rounds = tournament.matches.groupBy { it.roundName }
                    
                    rounds.forEach { (roundName, roundMatches) ->
                        Text(
                            text = roundName.uppercase(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonBlue,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        roundMatches.forEach { match ->
                            val isClickable = match.homeTeam != null && match.awayTeam != null && !match.isFinished
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isClickable) StadiumDarkBg else StadiumDarkBg.copy(alpha = 0.5f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isClickable) NeonLime.copy(alpha = 0.3f) else StadiumDarkOutline,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = isClickable) {
                                        showMatchResultDialog = match
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Home Team
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = match.homeTeam?.emblem ?: "❓", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = match.homeTeam?.name ?: "A definir",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (match.homeTeam != null) StadiumWhite else StadiumGray
                                    )
                                }

                                // Placar
                                if (match.isFinished) {
                                    Text(
                                        text = "${match.homeScore} x ${match.awayScore}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NeonLime,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    if (match.homePenalties != null && match.awayPenalties != null && match.homeScore == match.awayScore) {
                                        Text(
                                            text = "(${match.homePenalties}x${match.awayPenalties} P)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StadiumGray
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "VS",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StadiumGray,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }

                                // Away Team
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = match.awayTeam?.name ?: "A definir",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (match.awayTeam != null) StadiumWhite else StadiumGray
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = match.awayTeam?.emblem ?: "❓", fontSize = 20.sp)
                                }
                            }
                        }
                        HorizontalDivider(color = StadiumDarkOutline, modifier = Modifier.padding(vertical = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            repository.saveActiveTournament(null)
                            refreshTournament()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed.copy(alpha = 0.2f), contentColor = NeonRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Finalizar / Excluir Torneio 🚮", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    // Modal de seleção de time para slot
    if (showTeamPickerForIndex != null) {
        val idx = showTeamPickerForIndex!!
        TeamSelectorDialog(
            teams = teams.filter { t -> !selectedTeams.contains(t) }, // Oculta já escolhidos
            title = "Escolha o Time #${idx + 1}",
            onDismiss = { showTeamPickerForIndex = null },
            onSelect = {
                if (idx < selectedTeams.size) {
                    selectedTeams[idx] = it
                } else {
                    selectedTeams.add(it)
                }
                showTeamPickerForIndex = null
            }
        )
    }

    // Modal para registrar resultado da partida da chave
    if (showMatchResultDialog != null) {
        val match = showMatchResultDialog!!
        var hs by remember { mutableStateOf("0") }
        var ascore by remember { mutableStateOf("0") }
        
        var isPenaltyDraw by remember { mutableStateOf(false) }
        var hp by remember { mutableStateOf("0") }
        var ap by remember { mutableStateOf("0") }

        AlertDialog(
            onDismissRequest = { showMatchResultDialog = null },
            title = { Text("Registrar Placar", fontWeight = FontWeight.Bold, color = NeonLime) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(match.homeTeam?.emblem ?: "", fontSize = 24.sp)
                            Text(match.homeTeam?.name ?: "", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = hs,
                                onValueChange = { hs = it },
                                singleLine = true,
                                modifier = Modifier.width(60.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonLime)
                            )
                        }
                        Text("x", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(match.awayTeam?.emblem ?: "", fontSize = 24.sp)
                            Text(match.awayTeam?.name ?: "", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = ascore,
                                onValueChange = { ascore = it },
                                singleLine = true,
                                modifier = Modifier.width(60.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonLime)
                            )
                        }
                    }

                    // Se empatou, pede resultado nos pênaltis
                    val homeInt = hs.toIntOrNull() ?: 0
                    val awayInt = ascore.toIntOrNull() ?: 0
                    isPenaltyDraw = homeInt == awayInt

                    if (isPenaltyDraw) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Decisão por Pênaltis:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NeonBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = hp,
                                onValueChange = { hp = it },
                                label = { Text("Pen. Casa") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonLime)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            OutlinedTextField(
                                value = ap,
                                onValueChange = { ap = it },
                                label = { Text("Pen. Visit") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonLime)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val homeInt = hs.toIntOrNull() ?: 0
                        val awayInt = ascore.toIntOrNull() ?: 0
                        val hpInt = hp.toIntOrNull()
                        val apInt = ap.toIntOrNull()

                        if (homeInt == awayInt && (hpInt == null || apInt == null || hpInt == apInt)) {
                            Toast.makeText(context, "Decisão por pênaltis não pode terminar empatada!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        registerMatchResult(match.id, homeInt, awayInt, hpInt, apInt)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMatchResultDialog = null }) {
                    Text("Cancelar", color = NeonRed)
                }
            },
            containerColor = StadiumDarkCard
        )
    }
}
