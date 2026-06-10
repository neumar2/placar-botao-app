package com.example.placarbotao.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.placarbotao.Game
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.theme.*
import com.example.placarbotao.ui.components.TeamCrest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    onNavigate: (NavKey) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val teams = remember { repository.getVisibleTeams() }

    var selectedHomeTeam by remember { mutableStateOf(teams.firstOrNull { it.id == "br-fla" } ?: teams.first()) }
    var selectedAwayTeam by remember { mutableStateOf(teams.firstOrNull { it.id == "br-pal" } ?: teams.last()) }

    var durationText by remember { mutableStateOf("10") }
    var isTwoHalves by remember { mutableStateOf(true) }
    var maxGoalsText by remember { mutableStateOf("0") }
    var hasShotClock by remember { mutableStateOf(false) }
    var shotClockText by remember { mutableStateOf("30") }
    var hasSound by remember { mutableStateOf(true) }

    val defaultStadiums = listOf(
        "Maracanã", "Morumbi", "Allianz Parque", "Neo Química Arena", "Mineirão", "Arena do Grêmio", "Beira-Rio",
        "Santiago Bernabéu", "Camp Nou", "Wembley", "Old Trafford", "Anfield", "San Siro", "Parc des Princes"
    )
    var selectedStadium by remember { mutableStateOf(defaultStadiums.first()) }
    var showStadiumSelector by remember { mutableStateOf(false) }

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
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⬅ Voltar",
                color = MaterialTheme.colorScheme.primary,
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
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.2f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SELEÇÃO DE TIMES
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamSelectionCard(
                label = "CASA",
                team = selectedHomeTeam,
                onClick = { showHomeSelector = true },
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "VS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = PremiumTextMuted,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            TeamSelectionCard(
                label = "VISITA",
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
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Regras e Duração",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Duração do tempo (minutos)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                PremiumSwitchRow(
                    title = "Dividir em 2 tempos",
                    subtitle = "Pausa e inverte lados na metade",
                    checked = isTwoHalves,
                    onCheckedChange = { isTwoHalves = it }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                OutlinedTextField(
                    value = maxGoalsText,
                    onValueChange = { maxGoalsText = it },
                    label = { Text("Limite de gols (0 para ilimitado)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                PremiumSwitchRow(
                    title = "Tempo de Lance (Shot Clock)",
                    subtitle = "Limite de tempo por jogada",
                    checked = hasShotClock,
                    onCheckedChange = { hasShotClock = it }
                )

                if (hasShotClock) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = shotClockText,
                        onValueChange = { shotClockText = it },
                        label = { Text("Segundos por lance") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                PremiumSwitchRow(
                    title = "Efeitos Sonoros",
                    subtitle = "Apitos e sons de gol",
                    checked = hasSound,
                    onCheckedChange = { hasSound = it }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(text = "Estádio", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showStadiumSelector = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
                    ) {
                        Text(selectedStadium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                val dur = durationText.toIntOrNull() ?: 10
                val goals = maxGoalsText.toIntOrNull() ?: 0
                val clock = shotClockText.toIntOrNull() ?: 30

                if (dur <= 0) {
                    Toast.makeText(context, "Insira um tempo válido!", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                onNavigate(
                    Game(
                        homeTeamId = selectedHomeTeam.id,
                        awayTeamId = selectedAwayTeam.id,
                        durationMinutes = dur,
                        isTwoHalves = isTwoHalves,
                        maxGoals = goals,
                        hasSound = hasSound,
                        hasShotClock = hasShotClock,
                        shotClockSeconds = clock,
                        stadiumName = selectedStadium
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "INICIAR PARTIDA ⚽", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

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

    if (showStadiumSelector) {
        AlertDialog(
            onDismissRequest = { showStadiumSelector = false },
            title = { Text(text = "Escolha o Estádio", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().height(300.dp).verticalScroll(rememberScrollState())) {
                    defaultStadiums.forEach { stadium ->
                        Text(
                            text = stadium,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedStadium = stadium
                                    showStadiumSelector = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStadiumSelector = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun PremiumSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = PremiumTextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = PremiumTextMuted,
                uncheckedTrackColor = PremiumOutline
            )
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
    val teamColor = try { Color(android.graphics.Color.parseColor(team.primaryColor)) } catch(e: Exception) { PremiumOutline }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PremiumTextMuted,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(teamColor.copy(alpha = 0.1f))
                .border(1.dp, teamColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            TeamCrest(team = team, size = 48.dp, emojiPercent = 0.6f)
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = team.name,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamSelectorDialog(
    teams: List<Team>,
    title: String,
    onDismiss: () -> Unit,
    onSelect: (Team) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxHeight(0.8f).fillMaxWidth(0.95f),
        title = { Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) },
        text = {
            val categories = teams.groupBy { it.category }
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                categories.forEach { (category, categoryTeams) ->
                    Text(
                        text = category,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                    categoryTeams.forEach { team ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(team) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TeamCrest(team = team, size = 32.dp, emojiPercent = 0.8f)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = team.name, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.error)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}
