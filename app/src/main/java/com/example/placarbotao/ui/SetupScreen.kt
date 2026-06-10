package com.example.placarbotao.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.navigation3.runtime.NavKey
import com.example.placarbotao.Game
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    onNavigate: (NavKey) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val teams = remember { repository.getAllTeams() }

    var selectedHomeTeam by remember { mutableStateOf(teams.firstOrNull { it.id == "se-bra" } ?: teams.first()) }
    var selectedAwayTeam by remember { mutableStateOf(teams.firstOrNull { it.id == "se-arg" } ?: teams.last()) }

    var durationMinutes by remember { mutableIntStateOf(10) }
    var isTwoHalves by remember { mutableStateOf(true) }
    var maxGoals by remember { mutableIntStateOf(0) } // 0 = Sem limite
    var hasShotClock by remember { mutableStateOf(false) }
    var shotClockSeconds by remember { mutableIntStateOf(30) }
    var hasVoice by remember { mutableStateOf(false) }
    var hasSound by remember { mutableStateOf(true) }

    // Dialogs de seleção de times
    var showHomeSelector by remember { mutableStateOf(false) }
    var showAwaySelector by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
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
                text = "NOVA PARTIDA",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NeonLime,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.2f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SELEÇÃO DE TIMES
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Time da Casa
            TeamSelectionCard(
                label = "CASA (LEFT)",
                team = selectedHomeTeam,
                onClick = { showHomeSelector = true },
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "VS",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = NeonBlue,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Time Visitante
            TeamSelectionCard(
                label = "VISITANTE (RIGHT)",
                team = selectedAwayTeam,
                onClick = { showAwaySelector = true },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CONFIGURAÇÕES DE REGRAS
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Regras e Duração",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonLime,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Duração do tempo
                Text(
                    text = "Duração do tempo: $durationMinutes minutos",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = durationMinutes.toFloat(),
                    onValueChange = { durationMinutes = it.toInt() },
                    valueRange = 1f..30f,
                    steps = 29,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonLime,
                        activeTrackColor = NeonLime
                    )
                )

                // Dividir em tempos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Dividir em 2 tempos", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Pausa e inverte lados na metade",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    Switch(
                        checked = isTwoHalves,
                        onCheckedChange = { isTwoHalves = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonLime, checkedTrackColor = NeonLime.copy(alpha = 0.5f))
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                // Limite de gols
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Limite de Gols", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Fim de jogo se atingir este limite",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf(0, 3, 5).forEach { valGoal ->
                            Text(
                                text = if (valGoal == 0) "Sem" else "$valGoal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (maxGoals == valGoal) NeonLime else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (maxGoals == valGoal) NeonLime else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable { maxGoals = valGoal }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                // Cronômetro de lance (Shot Clock)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Tempo de Lance (Shot Clock)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Limite de tempo por jogada",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    Switch(
                        checked = hasShotClock,
                        onCheckedChange = { hasShotClock = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonLime, checkedTrackColor = NeonLime.copy(alpha = 0.5f))
                    )
                }

                if (hasShotClock) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        listOf(15, 30, 45).forEach { sec ->
                            Text(
                                text = "${sec}s",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (shotClockSeconds == sec) NeonLime else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (shotClockSeconds == sec) NeonLime else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable { shotClockSeconds = sec }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                // Som
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Efeitos Sonoros (Apitos/Gols)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = hasSound,
                        onCheckedChange = { hasSound = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonLime, checkedTrackColor = NeonLime.copy(alpha = 0.5f))
                    )
                }

                // Voz
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Controle por Voz (Hands-free)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Comande 'Gol' ou 'Pausa' falando",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                    Switch(
                        checked = hasVoice,
                        onCheckedChange = { hasVoice = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonLime, checkedTrackColor = NeonLime.copy(alpha = 0.5f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // BOTÃO DE INICIAR
        Button(
            onClick = {
                onNavigate(
                    Game(
                        homeTeamId = selectedHomeTeam.id,
                        awayTeamId = selectedAwayTeam.id,
                        durationMinutes = durationMinutes,
                        isTwoHalves = isTwoHalves,
                        maxGoals = maxGoals,
                        hasVoice = hasVoice,
                        hasSound = hasSound,
                        hasShotClock = hasShotClock,
                        shotClockSeconds = shotClockSeconds
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "INICIAR PARTIDA ⚽", fontSize = 18.sp, fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    // Modal de seleção de time da Casa
    if (showHomeSelector) {
        TeamSelectorDialog(
            teams = teams,
            title = "Escolha o Time da Casa",
            onDismiss = { showHomeSelector = false },
            onSelect = {
                selectedHomeTeam = it
                showHomeSelector = false
            }
        )
    }

    // Modal de seleção de time Visitante
    if (showAwaySelector) {
        TeamSelectorDialog(
            teams = teams,
            title = "Escolha o Time Visitante",
            onDismiss = { showAwaySelector = false },
            onSelect = {
                selectedAwayTeam = it
                showAwaySelector = false
            }
        )
    }
}

@Composable
private fun TeamSelectionCard(
    label: String,
    team: Team,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val teamBg = Color(android.graphics.Color.parseColor(team.primaryColor)).copy(alpha = 0.15f)
    val teamBorder = Color(android.graphics.Color.parseColor(team.primaryColor))

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(teamBg)
            .border(width = 2.dp, color = teamBorder, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = team.emblem,
            fontSize = 44.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = team.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = team.category.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = teamBorder
        )
    }
}

@Composable
fun TeamSelectorDialog(
    teams: List<Team>,
    title: String,
    onDismiss: () -> Unit,
    onSelect: (Team) -> Unit
) {
    val categories = listOf("Todos", "Brasileiro", "Europeu", "Seleção", "Personalizado")
    var selectedCat by remember { mutableStateOf("Todos") }
    val filteredTeams = remember(selectedCat, teams) {
        if (selectedCat == "Todos") teams else teams.filter { it.category == selectedCat }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NeonLime) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Categorias
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedCat == cat) Color.Black else StadiumWhite,
                            modifier = Modifier
                                .background(
                                    color = if (selectedCat == cat) NeonLime else StadiumDarkCard,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedCat = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Grid/Lista de Times
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        filteredTeams.chunked(2).forEach { rowTeams ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTeams.forEach { team ->
                                    val itemColor = Color(android.graphics.Color.parseColor(team.primaryColor))
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(vertical = 4.dp)
                                            .background(
                                                color = StadiumDarkBg,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .border(width = 1.dp, color = itemColor.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
                                            .clickable { onSelect(team) }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = team.emblem, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = team.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            color = StadiumWhite
                                        )
                                    }
                                }
                                if (rowTeams.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancelar", color = NeonRed)
            }
        },
        containerColor = StadiumDarkCard,
        shape = RoundedCornerShape(16.dp)
    )
}
