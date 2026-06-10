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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.theme.*
import com.example.placarbotao.ui.components.TeamCrest

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    var matches by remember { mutableStateOf(repository.getMatches()) }
    val allTeams = remember { repository.getAllTeams() }

    // Helper para buscar o time por nome/emblema para renderizar o escudo real no histórico
    fun findTeam(name: String, emblem: String): Team {
        return allTeams.firstOrNull { it.name == name } 
            ?: Team(id = "temp", name = name, category = "Temp", primaryColor = "#FFFFFF", secondaryColor = "#000000", emblem = emblem)
    }

    // Cálculos de Estatísticas
    val totalMatches = matches.size
    val totalGoals = matches.sumOf { it.homeTeamScore + it.awayTeamScore }
    val avgGoals = if (totalMatches > 0) String.format("%.2f", totalGoals.toDouble() / totalMatches) else "0.00"

    // Time mais vitorioso
    val teamWins = remember(matches) {
        val wins = mutableMapOf<String, Int>()
        matches.forEach { match ->
            if (match.homeTeamScore > match.awayTeamScore) {
                wins[match.homeTeamName] = (wins[match.homeTeamName] ?: 0) + 1
            } else if (match.awayTeamScore > match.homeTeamScore) {
                wins[match.awayTeamName] = (wins[match.awayTeamName] ?: 0) + 1
            } else if (match.isPenaltyShootout) {
                if (match.homePenalties > match.awayPenalties) {
                    wins[match.homeTeamName] = (wins[match.homeTeamName] ?: 0) + 1
                } else {
                    wins[match.awayTeamName] = (wins[match.awayTeamName] ?: 0) + 1
                }
            }
        }
        wins.entries.sortedByDescending { it.value }
    }

    fun clearHistory() {
        repository.clearHistory()
        matches = emptyList()
        Toast.makeText(context, "Histórico limpo!", Toast.LENGTH_SHORT).show()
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
                text = "ESTATÍSTICAS & HISTÓRICO",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.3f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CARDS DE RESUMO (KPIs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiCard(title = "Jogos", value = "$totalMatches", modifier = Modifier.weight(1f))
            KpiCard(title = "Gols Totais", value = "$totalGoals", modifier = Modifier.weight(1f))
            KpiCard(title = "Média Gols", value = avgGoals, modifier = Modifier.weight(1.2f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // TIMES MAIS VITORIOSOS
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
                    text = "🏆 Top Times Vitoriosos",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (teamWins.isEmpty()) {
                    Text(
                        text = "Jogue partidas para ranquear os times.",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                } else {
                    teamWins.take(5).forEachIndexed { index, entry ->
                        val matchingTeam = allTeams.firstOrNull { it.name == entry.key }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${index + 1}. ",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                                if (matchingTeam != null) {
                                    TeamCrest(team = matchingTeam, size = 24.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = entry.key,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Text(
                                text = "${entry.value} Vitórias",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (index < teamWins.take(5).size - 1) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // HISTÓRICO DE PARTIDAS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Histórico de Jogos",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            
            if (matches.isNotEmpty()) {
                Text(
                    text = "Limpar Tudo",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .clickable { clearHistory() }
                        .padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (matches.isEmpty()) {
            Text(
                text = "Nenhuma partida registrada no histórico.",
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 40.dp)
            )
        } else {
            matches.forEach { match ->
                val homeT = findTeam(match.homeTeamName, match.homeTeamEmblem)
                val awayT = findTeam(match.awayTeamName, match.awayTeamEmblem)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "⏱️ ${match.durationMinutes} min",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = match.date,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Home
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                TeamCrest(team = homeT, size = 28.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = match.homeTeamName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1
                                )
                            }
                            
                            // Score
                            Text(
                                text = "${match.homeTeamScore} x ${match.awayTeamScore}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            
                            // Away
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = match.awayTeamName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    textAlign = TextAlign.End
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TeamCrest(team = awayT, size = 28.dp)
                            }
                        }

                        // Se teve pênaltis
                        if (match.isPenaltyShootout) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Decidido nos pênaltis: (${match.homePenalties} x ${match.awayPenalties})",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        }
    }
}
