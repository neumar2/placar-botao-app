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
import com.example.placarbotao.Game
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.model.Tournament
import com.example.placarbotao.model.TournamentMatch
import com.example.placarbotao.theme.*
import com.example.placarbotao.ui.components.TeamCrest
import java.util.UUID

@Composable
fun TournamentScreen(
    onNavigate: (androidx.navigation3.runtime.NavKey) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    var activeTournament by remember { mutableStateOf(repository.getActiveTournament()) }
    val teams = remember { repository.getVisibleTeams() }

    // Criação do torneio
    var tournamentName by remember { mutableStateOf("Copa de Botão Hamoa") }
    val selectedTeams = remember { mutableStateListOf<Team>() }

    var showTeamPicker by remember { mutableStateOf(false) }
    var showMatchOptionsDialog by remember { mutableStateOf<TournamentMatch?>(null) }
    var showManualResultDialog by remember { mutableStateOf<TournamentMatch?>(null) }

    fun refreshTournament() {
        activeTournament = repository.getActiveTournament()
    }

    // Função para gerar chaves
    fun generateTournament() {
        val numTeams = selectedTeams.size
        if (numTeams < 3) {
            Toast.makeText(context, "Selecione pelo menos 3 times!", Toast.LENGTH_SHORT).show()
            return
        }
        if (numTeams > 16) {
            Toast.makeText(context, "O limite máximo é de 16 times!", Toast.LENGTH_SHORT).show()
            return
        }

        val tournamentId = UUID.randomUUID().toString()
        val matches = mutableListOf<TournamentMatch>()

        val selectedSize = when {
            numTeams <= 4 -> 4
            numTeams <= 8 -> 8
            else -> 16
        }

        val paddedTeams = selectedTeams.toMutableList()
        val byeTeam = Team(
            id = "bye",
            name = "ISENTO (BYE)",
            emblem = "💤",
            primaryColor = "#7F8C8D",
            secondaryColor = "#95A5A6",
            category = "Sistema"
        )
        while (paddedTeams.size < selectedSize) {
            paddedTeams.add(byeTeam)
        }

        // Embaralha para chaves dinâmicas e justas
        paddedTeams.shuffle()

        if (selectedSize == 4) {
            // Semifinais
            matches.add(TournamentMatch("S1", "Semifinais", paddedTeams[0], paddedTeams[1]))
            matches.add(TournamentMatch("S2", "Semifinais", paddedTeams[2], paddedTeams[3]))
            // Final
            matches.add(TournamentMatch("F1", "Final", null, null))
        } else if (selectedSize == 8) {
            // Quartas
            matches.add(TournamentMatch("Q1", "Quartas de Final", paddedTeams[0], paddedTeams[1]))
            matches.add(TournamentMatch("Q2", "Quartas de Final", paddedTeams[2], paddedTeams[3]))
            matches.add(TournamentMatch("Q3", "Quartas de Final", paddedTeams[4], paddedTeams[5]))
            matches.add(TournamentMatch("Q4", "Quartas de Final", paddedTeams[6], paddedTeams[7]))
            // Semifinais
            matches.add(TournamentMatch("S1", "Semifinais", null, null))
            matches.add(TournamentMatch("S2", "Semifinais", null, null))
            // Final
            matches.add(TournamentMatch("F1", "Final", null, null))
        } else {
            // Oitavas
            matches.add(TournamentMatch("O1", "Oitavas de Final", paddedTeams[0], paddedTeams[1]))
            matches.add(TournamentMatch("O2", "Oitavas de Final", paddedTeams[2], paddedTeams[3]))
            matches.add(TournamentMatch("O3", "Oitavas de Final", paddedTeams[4], paddedTeams[5]))
            matches.add(TournamentMatch("O4", "Oitavas de Final", paddedTeams[6], paddedTeams[7]))
            matches.add(TournamentMatch("O5", "Oitavas de Final", paddedTeams[8], paddedTeams[9]))
            matches.add(TournamentMatch("O6", "Oitavas de Final", paddedTeams[10], paddedTeams[11]))
            matches.add(TournamentMatch("O7", "Oitavas de Final", paddedTeams[12], paddedTeams[13]))
            matches.add(TournamentMatch("O8", "Oitavas de Final", paddedTeams[14], paddedTeams[15]))
            // Quartas
            matches.add(TournamentMatch("Q1", "Quartas de Final", null, null))
            matches.add(TournamentMatch("Q2", "Quartas de Final", null, null))
            matches.add(TournamentMatch("Q3", "Quartas de Final", null, null))
            matches.add(TournamentMatch("Q4", "Quartas de Final", null, null))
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
        resolveAutomaticByes(newTournament, repository)
        refreshTournament()
    }

    // Avança vencedor do torneio (para lançamento manual)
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
        val tourSize = tour.size
        if (tourSize in listOf(4, 8, 16)) {
            val nextMatchId = when {
                tourSize == 4 -> "F1"
                tourSize == 8 -> {
                    when (matchId) {
                        "Q1", "Q2" -> "S1"
                        "Q3", "Q4" -> "S2"
                        else -> "F1"
                    }
                }
                else -> { // 16
                    when (matchId) {
                        "O1", "O2" -> "Q1"
                        "O3", "O4" -> "Q2"
                        "O5", "O6" -> "Q3"
                        "O7", "O8" -> "Q4"
                        "Q1", "Q2" -> "S1"
                        "Q3", "Q4" -> "S2"
                        else -> "F1"
                    }
                }
            }

            val nextIdx = currentMatches.indexOfFirst { it.id == nextMatchId }
            if (nextIdx >= 0) {
                val nextMatch = currentMatches[nextIdx]
                val isHomeSlot = matchId in listOf("O1", "O3", "O5", "O7", "Q1", "Q3", "S1")
                currentMatches[nextIdx] = if (isHomeSlot) nextMatch.copy(homeTeam = winnerTeam) else nextMatch.copy(awayTeam = winnerTeam)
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
        resolveAutomaticByes(updatedTour, repository)
        refreshTournament()
        showManualResultDialog = null
        showMatchOptionsDialog = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                color = MaterialTheme.colorScheme.secondary,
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
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.3f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTournament == null) {
            // TELA DE CRIAÇÃO DO TORNEIO (LIVRE QUANTIDADE DE TIMES)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Novo Campeonato",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tournamentName,
                        onValueChange = { tournamentName = it },
                        label = { Text("Nome do Torneio") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Times Participantes (${selectedTeams.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Button(
                            onClick = { showTeamPicker = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("➕ ADICIONAR", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedTeams.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Nenhum time adicionado.\nAdicione entre 3 e 16 times.",
                                color = Color.Gray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column {
                            selectedTeams.forEachIndexed { index, team ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(8.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    TeamCrest(team = team, size = 32.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = team.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "❌",
                                        modifier = Modifier
                                            .clickable { selectedTeams.removeAt(index) }
                                            .padding(8.dp),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    val roundSizeText = when {
                        selectedTeams.size <= 4 -> "Chave de 4 Times (Semifinais)"
                        selectedTeams.size <= 8 -> "Chave de 8 Times (Quartas)"
                        else -> "Chave de 16 Times (Oitavas)"
                    }
                    if (selectedTeams.size >= 3) {
                        Text(
                            text = "Configuração sugerida: $roundSizeText",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        onClick = { generateTournament() },
                        enabled = selectedTeams.size >= 3,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.Black,
                            disabledContainerColor = MaterialTheme.colorScheme.outline,
                            disabledContentColor = Color.Gray
                        ),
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tournament.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Modo: Mata-mata com ${tournament.size} times",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (tournament.isFinished && tournament.winnerTeam != null) {
                        // Campeão Banner
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                                .border(2.dp, MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("👑 CAMPEÃO DO TORNEIO 👑", fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            TeamCrest(team = tournament.winnerTeam, size = 80.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(tournament.winnerTeam.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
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
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        roundMatches.forEach { match ->
                            val isClickable = match.homeTeam != null && match.awayTeam != null && 
                                             match.homeTeam.id != "bye" && match.awayTeam.id != "bye" && 
                                             !match.isFinished
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isClickable) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.background.copy(alpha = 0.5f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isClickable) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = isClickable) {
                                        showMatchOptionsDialog = match
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Home Team
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (match.homeTeam != null) {
                                        TeamCrest(team = match.homeTeam, size = 28.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = match.homeTeam.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    } else {
                                        Text(text = "❓", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "A definir",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                // Placar
                                if (match.isFinished) {
                                    Text(
                                        text = "${match.homeScore} x ${match.awayScore}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    if (match.homePenalties != null && match.awayPenalties != null && match.homeScore == match.awayScore) {
                                        Text(
                                            text = "(${match.homePenalties}x${match.awayPenalties} P)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "VS",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }

                                // Away Team
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (match.awayTeam != null) {
                                        Text(
                                            text = match.awayTeam.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        TeamCrest(team = match.awayTeam, size = 28.dp)
                                    } else {
                                        Text(
                                            text = "A definir",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "❓", fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            repository.saveActiveTournament(null)
                            refreshTournament()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f), contentColor = MaterialTheme.colorScheme.error),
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

    // Modal de seleção de time
    if (showTeamPicker) {
        TeamSelectorDialog(
            teams = teams.filter { t -> !selectedTeams.contains(t) },
            title = "Escolha o Time",
            onDismiss = { showTeamPicker = false },
            onSelect = {
                selectedTeams.add(it)
                showTeamPicker = false
            }
        )
    }

    // Modal de OPÇÕES DA PARTIDA (JOGAR OU DIGITAR PLACAR)
    if (showMatchOptionsDialog != null) {
        val match = showMatchOptionsDialog!!
        
        // Configurações do Placar Rápido
        var gameDuration by remember { mutableIntStateOf(5) }
        var isTwoHalves by remember { mutableStateOf(true) }
        var maxGoals by remember { mutableIntStateOf(0) }
        var hasShotClock by remember { mutableStateOf(false) }
        var shotClockSeconds by remember { mutableIntStateOf(12) }
        var hasSound by remember { mutableStateOf(true) }

        var displayPlaySettings by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showMatchOptionsDialog = null },
            title = {
                Text(
                    text = "Opções da Partida",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Times do Confronto
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TeamCrest(team = match.homeTeam!!, size = 40.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(match.homeTeam.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        }
                        Text("VS", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TeamCrest(team = match.awayTeam!!, size = 40.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(match.awayTeam.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!displayPlaySettings) {
                        // Pergunta o que o usuário quer fazer
                        Text(
                            text = "Como deseja definir o resultado deste jogo?",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // Tela de Ajustes do Jogo
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("Ajustes da Partida:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Tempo de Jogo
                            Text("Duração (por tempo): $gameDuration min", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                listOf(3, 5, 8, 10).forEach { t ->
                                    Text(
                                        text = "${t}m",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (gameDuration == t) Color.Black else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .background(
                                                color = if (gameDuration == t) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .clickable { gameDuration = t }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Dois Tempos
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Dois tempos (1º e 2º)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
                                Switch(
                                    checked = isTwoHalves,
                                    onCheckedChange = { isTwoHalves = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                                )
                            }

                            // Limite de Gols
                            Text("Limite de Gols (Mercy Rule): ${if (maxGoals == 0) "Desativado" else "$maxGoals gols"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                listOf(0, 3, 5, 10).forEach { g ->
                                    Text(
                                        text = if (g == 0) "Sem Limite" else "${g} gols",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (maxGoals == g) Color.Black else MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .background(
                                                color = if (maxGoals == g) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .clickable { maxGoals = g }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Shot Clock
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Shot Clock (Tempo de Lance)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
                                Switch(
                                    checked = hasShotClock,
                                    onCheckedChange = { hasShotClock = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                                )
                            }
                            if (hasShotClock) {
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    listOf(10, 12, 15, 20).forEach { sec ->
                                        Text(
                                            text = "${sec}s",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (shotClockSeconds == sec) Color.Black else MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier
                                                .padding(end = 8.dp)
                                                .background(
                                                    color = if (shotClockSeconds == sec) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .clickable { shotClockSeconds = sec }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!displayPlaySettings) {
                        Button(
                            onClick = { displayPlaySettings = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🎮 JOGAR PARTIDA NO PLACAR", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                showManualResultDialog = match
                                showMatchOptionsDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("📝 DIGITAR PLACAR MANUAL", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    } else {
                        Button(
                            onClick = {
                                showMatchOptionsDialog = null
                                onNavigate(
                                    Game(
                                        homeTeamId = match.homeTeam!!.id,
                                        awayTeamId = match.awayTeam!!.id,
                                        durationMinutes = gameDuration,
                                        isTwoHalves = isTwoHalves,
                                        maxGoals = maxGoals,
                                        hasSound = hasSound,
                                        hasShotClock = hasShotClock,
                                        shotClockSeconds = shotClockSeconds
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("INICIAR NO PLACAR 🏁", fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { displayPlaySettings = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Voltar Opções", color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showMatchOptionsDialog = null }
                ) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // Modal para registrar resultado da partida da chave (manual)
    if (showManualResultDialog != null) {
        val match = showManualResultDialog!!
        var hs by remember { mutableStateOf("0") }
        var ascore by remember { mutableStateOf("0") }
        
        var isPenaltyDraw by remember { mutableStateOf(false) }
        var hp by remember { mutableStateOf("0") }
        var ap by remember { mutableStateOf("0") }

        AlertDialog(
            onDismissRequest = { showManualResultDialog = null },
            title = { Text("Registrar Placar", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            TeamCrest(team = match.homeTeam!!, size = 32.dp)
                            Text(match.homeTeam.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = hs,
                                onValueChange = { hs = it },
                                singleLine = true,
                                modifier = Modifier.width(60.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text("x", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            TeamCrest(team = match.awayTeam!!, size = 32.dp)
                            Text(match.awayTeam.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = ascore,
                                onValueChange = { ascore = it },
                                singleLine = true,
                                modifier = Modifier.width(60.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }

                    // Se empatou, pede resultado nos pênaltis
                    val homeInt = hs.toIntOrNull() ?: 0
                    val awayInt = ascore.toIntOrNull() ?: 0
                    isPenaltyDraw = homeInt == awayInt

                    if (isPenaltyDraw) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Decisão por Pênaltis:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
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
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            OutlinedTextField(
                                value = ap,
                                onValueChange = { ap = it },
                                label = { Text("Pen. Visit") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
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
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black)
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualResultDialog = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}
