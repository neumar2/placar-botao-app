package com.example.placarbotao.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.example.placarbotao.Game
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Match
import com.example.placarbotao.model.MatchEvent
import com.example.placarbotao.model.Team
import com.example.placarbotao.theme.*
import com.example.placarbotao.ui.components.TeamCrest
import com.example.placarbotao.util.SoundEffectsManager
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GameScreen(
    args: Game,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }
    val soundManager = remember { SoundEffectsManager(context) }

    DisposableEffect(Unit) {
        val activity = context as? Activity
        val originalOrientation = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        
        onDispose {
            if (originalOrientation != null) {
                activity.requestedOrientation = originalOrientation
            }
        }
    }

    // Carrega os times das configurações
    val teams = remember { repository.getAllTeams() }
    val homeTeam = remember { teams.firstOrNull { it.id == args.homeTeamId } ?: teams.first() }
    val awayTeam = remember { teams.firstOrNull { it.id == args.awayTeamId } ?: teams.last() }

    // Estados da UI
    var homeScore by remember { mutableIntStateOf(0) }
    var awayScore by remember { mutableIntStateOf(0) }

    // Inversão visual das posições (útil para o 2º tempo)
    var isSwapped by remember { mutableStateOf(false) }

    // Cronômetro principal
    val totalSecondsPerHalf = remember { args.durationMinutes * 60 }
    var timeRemainingSeconds by remember { mutableIntStateOf(totalSecondsPerHalf) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var currentHalf by remember { mutableIntStateOf(1) }
    var isHalfTimePaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }

    // Shot Clock (tempo limite por lance)
    var shotClockRemainingSeconds by remember { mutableIntStateOf(args.shotClockSeconds) }
    var isShotClockRunning by remember { mutableStateOf(false) }

    // Toques por jogada (opcional, vamos simular até 12 toques)
    var touchCount by remember { mutableIntStateOf(0) }
    val maxTouches = 12

    // Efeito de Comemoração de GOL!
    var showGoalOverlay by remember { mutableStateOf(false) }
    var goalOverlayKey by remember { mutableIntStateOf(0) }
    var goalScoredTeamName by remember { mutableStateOf("") }
    var goalScoredTeamColor by remember { mutableStateOf(Color.White) }

    // Histórico de eventos da partida
    val matchEvents = remember { mutableStateListOf<MatchEvent>() }

    // Decisão por Pênaltis
    var isPenaltyMode by remember { mutableStateOf(false) }
    var homePenaltyScore by remember { mutableIntStateOf(0) }
    var awayPenaltyScore by remember { mutableIntStateOf(0) }
    val homePenaltiesList = remember { mutableStateListOf<Boolean?>() } // true=conv, false=perd, null=nao cobrado
    val awayPenaltiesList = remember { mutableStateListOf<Boolean?>() }

    // Inicializa listas de pênaltis com nulos
    LaunchedEffect(Unit) {
        repeat(5) {
            homePenaltiesList.add(null)
            awayPenaltiesList.add(null)
        }
    }

    // Efeito para gerenciar som e apitos com tratamento de erros robusto para evitar travamentos
    fun playWhistle(type: SoundEffectsManager.WhistleType) {
        if (args.hasSound) {
            try {
                soundManager.playWhistle(type)
            } catch (t: Throwable) {
                t.printStackTrace()
            }
        }
    }

    fun safeVibrateShort() {
        try {
            soundManager.vibrateShort()
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }

    fun safeVibrateSuccess() {
        try {
            soundManager.vibrateSuccess()
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }

    fun safeParseColor(colorStr: String, defaultColor: Color): Color {
        return try {
            Color(android.graphics.Color.parseColor(colorStr))
        } catch (e: Exception) {
            defaultColor
        }
    }

    // Efeito de Gol
    fun triggerGoal(isHome: Boolean) {
        val targetGameSeconds = if (args.isTwoHalves) 2700 else 5400
        val elapsedRealSeconds = totalSecondsPerHalf - timeRemainingSeconds
        val elapsedGameSeconds = if (totalSecondsPerHalf > 0) (elapsedRealSeconds.toDouble() * targetGameSeconds / totalSecondsPerHalf).toInt() else 0
        val baseGameSeconds = if (args.isTwoHalves && currentHalf == 2) 2700 else 0
        val totalGameSeconds = baseGameSeconds + elapsedGameSeconds
        val eventMinute = totalGameSeconds / 60
        val eventSecond = totalGameSeconds % 60

        safeVibrateSuccess()
        if (isHome) {
            homeScore++
            goalScoredTeamName = homeTeam.name
            goalScoredTeamColor = safeParseColor(homeTeam.primaryColor, Color.White)
            matchEvents.add(MatchEvent(
                minute = eventMinute,
                second = eventSecond,
                half = currentHalf,
                type = "GOL_HOME",
                description = "Gol do ${homeTeam.name}!"
            ))
        } else {
            awayScore++
            goalScoredTeamName = awayTeam.name
            goalScoredTeamColor = safeParseColor(awayTeam.primaryColor, Color.White)
            matchEvents.add(MatchEvent(
                minute = eventMinute,
                second = eventSecond,
                half = currentHalf,
                type = "GOL_AWAY",
                description = "Gol do ${awayTeam.name}!"
            ))
        }

        // Exibe overlay animado de GOL
        showGoalOverlay = false // Reset first to force re-trigger
        goalOverlayKey++
        showGoalOverlay = true
        playWhistle(SoundEffectsManager.WhistleType.GOAL)
        
        // Verifica limite de gols (morte súbita / mercy rule)
        if (args.maxGoals > 0) {
            if (homeScore >= args.maxGoals || awayScore >= args.maxGoals) {
                isTimerRunning = false
                isGameOver = true
                playWhistle(SoundEffectsManager.WhistleType.FINISH)
            }
        }
    }

    // Loop do Cronômetro Principal e Shot Clock
    LaunchedEffect(isTimerRunning, timeRemainingSeconds) {
        if (isTimerRunning) {
            delay(1000)
            if (timeRemainingSeconds > 0) {
                timeRemainingSeconds--

                // Controle do Shot Clock
                if (args.hasShotClock && isShotClockRunning) {
                    if (shotClockRemainingSeconds > 0) {
                        shotClockRemainingSeconds--
                    } else {
                        // Tempo de jogada acabou
                        playWhistle(SoundEffectsManager.WhistleType.HALF_TIME) // Bip rápido
                        isShotClockRunning = false
                        safeVibrateShort()
                    }
                }
            } else {
                // Fim do tempo atual
                isTimerRunning = false
                isShotClockRunning = false

                if (args.isTwoHalves && currentHalf == 1) {
                    // Fim do Primeiro Tempo
                    isHalfTimePaused = true
                    playWhistle(SoundEffectsManager.WhistleType.HALF_TIME)
                } else {
                    // Fim de Jogo
                    isGameOver = true
                    playWhistle(SoundEffectsManager.WhistleType.FINISH)
                }
            }
        }
    }

    // Salvar partida no banco e integrar ao torneio se houver
    fun saveMatchAndExit() {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val formattedDate = dateFormat.format(Date())

        val match = Match(
            id = UUID.randomUUID().toString(),
            homeTeamName = homeTeam.name,
            homeTeamEmblem = homeTeam.emblem,
            homeTeamPrimaryColor = homeTeam.primaryColor,
            homeTeamScore = homeScore,
            awayTeamName = awayTeam.name,
            awayTeamEmblem = awayTeam.emblem,
            awayTeamPrimaryColor = awayTeam.primaryColor,
            awayTeamScore = awayScore,
            durationMinutes = args.durationMinutes * (if (args.isTwoHalves) 2 else 1),
            date = formattedDate,
            events = matchEvents.toList(),
            isPenaltyShootout = isPenaltyMode,
            homePenalties = homePenaltyScore,
            awayPenalties = awayPenaltyScore
        )
        repository.saveMatch(match)

        // --- INTEGRADO AO TORNEIO ---
        val activeTour = repository.getActiveTournament()
        if (activeTour != null && !activeTour.isFinished) {
            val matchesList = activeTour.matches.toMutableList()
            val matchIdx = matchesList.indexOfFirst { 
                !it.isFinished && 
                ((it.homeTeam?.id == homeTeam.id && it.awayTeam?.id == awayTeam.id) || 
                 (it.homeTeam?.id == awayTeam.id && it.awayTeam?.id == homeTeam.id))
            }
            if (matchIdx >= 0) {
                val originalMatch = matchesList[matchIdx]
                val isHomeSwapped = originalMatch.homeTeam?.id != homeTeam.id
                
                val finalHomeScore = if (isHomeSwapped) awayScore else homeScore
                val finalAwayScore = if (isHomeSwapped) homeScore else awayScore
                
                val winnerId = if (finalHomeScore > finalAwayScore) {
                    originalMatch.homeTeam?.id
                } else if (finalAwayScore > finalHomeScore) {
                    originalMatch.awayTeam?.id
                } else {
                    // Empate -> Pênaltis
                    if (homePenaltyScore > awayPenaltyScore) {
                        if (isHomeSwapped) originalMatch.awayTeam?.id else originalMatch.homeTeam?.id
                    } else {
                        if (isHomeSwapped) originalMatch.homeTeam?.id else originalMatch.awayTeam?.id
                    }
                }
                
                val updatedMatch = originalMatch.copy(
                    homeScore = finalHomeScore,
                    awayScore = finalAwayScore,
                    isFinished = true,
                    winnerTeamId = winnerId,
                    homePenalties = if (isPenaltyMode) (if (isHomeSwapped) awayPenaltyScore else homePenaltyScore) else null,
                    awayPenalties = if (isPenaltyMode) (if (isHomeSwapped) homePenaltyScore else awayPenaltyScore) else null
                )
                matchesList[matchIdx] = updatedMatch
                
                // Avançar vencedor
                val tourSize = activeTour.size
                val matchId = originalMatch.id
                val winnerTeam = if (winnerId == originalMatch.homeTeam?.id) originalMatch.homeTeam else originalMatch.awayTeam
                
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
                    
                    val nextIdx = matchesList.indexOfFirst { it.id == nextMatchId }
                    if (nextIdx >= 0) {
                        val nextMatch = matchesList[nextIdx]
                        val isHomeSlot = matchId in listOf("O1", "O3", "O5", "O7", "Q1", "Q3", "S1")
                        matchesList[nextIdx] = if (isHomeSlot) nextMatch.copy(homeTeam = winnerTeam) else nextMatch.copy(awayTeam = winnerTeam)
                    }
                }
                
                var isFinished = false
                var champion: Team? = null
                if (matchId == "F1") {
                    isFinished = true
                    champion = winnerTeam
                }
                
                val updatedTour = activeTour.copy(
                    matches = matchesList,
                    isFinished = isFinished,
                    winnerTeam = champion
                )
                
                // Resolve automaticamente os BYEs recursivos criados pela nova classificação se existirem
                resolveAutomaticByes(updatedTour, repository)
            }
        }

        Toast.makeText(context, "Partida salva no histórico!", Toast.LENGTH_SHORT).show()
        onBack()
    }

    // UI Principal da Partida
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Tempo
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .clickable { 
                        if (isGameOver) return@clickable
                        isTimerRunning = !isTimerRunning
                        safeVibrateShort()
                        if (isTimerRunning) playWhistle(SoundEffectsManager.WhistleType.START)
                    }
                    .padding(8.dp)
            ) {
                val targetGameSeconds = if (args.isTwoHalves) 2700 else 5400
                val elapsedRealSeconds = totalSecondsPerHalf - timeRemainingSeconds
                val elapsedGameSeconds = if (totalSecondsPerHalf > 0) (elapsedRealSeconds.toDouble() * targetGameSeconds / totalSecondsPerHalf).toInt() else 0
                val baseGameSeconds = if (args.isTwoHalves && currentHalf == 2) 2700 else 0
                val totalGameSeconds = baseGameSeconds + elapsedGameSeconds
                val displayMinutes = totalGameSeconds / 60
                val displaySeconds = totalGameSeconds % 60
                
                Text(
                    text = String.format("%02d:%02d", displayMinutes, displaySeconds),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (args.isTwoHalves) "${currentHalf}º tempo" else "tempo único",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Times e Placar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                val teamLeft = if (isSwapped) awayTeam else homeTeam
                val teamRight = if (isSwapped) homeTeam else awayTeam
                
                val scoreLeft = if (isSwapped) awayScore else homeScore
                val scoreRight = if (isSwapped) homeScore else awayScore

                // Escudo Esquerda
                TeamCrest(team = teamLeft, size = 80.dp)
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Nome Esquerda
                Text(
                    text = teamLeft.name.uppercase(),
                    fontSize = 28.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                safeVibrateShort()
                                if (isSwapped) triggerGoal(false) else triggerGoal(true)
                            },
                            onLongPress = {
                                safeVibrateShort()
                                if (isSwapped) {
                                    if (awayScore > 0) awayScore--
                                } else {
                                    if (homeScore > 0) homeScore--
                                }
                            }
                        )
                    }
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Placar Numérico
                Text(
                    text = "${scoreLeft}x${scoreRight}",
                    fontSize = 36.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.wrapContentWidth()
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Nome Direita
                Text(
                    text = teamRight.name.uppercase(),
                    fontSize = 28.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                safeVibrateShort()
                                if (isSwapped) triggerGoal(true) else triggerGoal(false)
                            },
                            onLongPress = {
                                safeVibrateShort()
                                if (isSwapped) {
                                    if (homeScore > 0) homeScore--
                                } else {
                                    if (awayScore > 0) awayScore--
                                }
                            }
                        )
                    }
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Escudo Direita
                TeamCrest(team = teamRight, size = 80.dp)
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Rodapé
            Text(
                text = "${args.stadiumName.uppercase()} - PLACAR",
                fontSize = 20.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        
        // Controles Discretos (Inverter, Salvar)
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "🔄",
                fontSize = 24.sp,
                modifier = Modifier
                    .clickable { isSwapped = !isSwapped; safeVibrateShort() }
                    .padding(8.dp)
            )
            Text(
                text = "⏹",
                fontSize = 24.sp,
                modifier = Modifier
                    .clickable { saveMatchAndExit() }
                    .padding(8.dp)
            )
        }
    }

        // --- OVERLAY DO FIM DE TEMPO (INTERVALO) ---
        if (isHalfTimePaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FIM DO 1º TEMPO! ⏱️",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Invertam os times na mesa física.",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                    
                    Button(
                        onClick = {
                            isHalfTimePaused = false
                            currentHalf = 2
                            timeRemainingSeconds = totalSecondsPerHalf
                            isSwapped = !isSwapped
                            isTimerRunning = true
                            playWhistle(SoundEffectsManager.WhistleType.START)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("INICIAR 2º TEMPO ⚽", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // --- OVERLAY DO FIM DE JOGO ---
        if (isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "FIM DE PARTIDA 🏁",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "${homeTeam.name} $homeScore x $awayScore ${awayTeam.name}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (homeScore == awayScore && !isPenaltyMode) {
                        Button(
                            onClick = {
                                isPenaltyMode = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text("DISPUTAR PÊNALTIS 🥅", fontWeight = FontWeight.Black)
                        }
                    }

                    Button(
                        onClick = { saveMatchAndExit() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text("SALVAR E SAIR 💾", fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = { onBack() },
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text("Descartar Partida", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // --- OVERLAY DA DISPUTA DE PÊNALTIS ---
        if (isPenaltyMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(30.dp))
                    Text(
                        text = "🥅 DECISÃO POR PÊNALTIS",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TeamCrest(team = homeTeam, size = 48.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(homeTeam.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("$homePenaltyScore", fontSize = 48.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            
                            Row {
                                homePenaltiesList.forEach { valPen ->
                                    Text(
                                        text = if (valPen == null) "⚪" else if (valPen) "🟢" else "🔴",
                                        modifier = Modifier.padding(2.dp),
                                        fontSize = 18.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row {
                                Button(
                                    onClick = {
                                        val idx = homePenaltiesList.indexOfFirst { it == null }
                                        if (idx >= 0) {
                                            homePenaltiesList[idx] = true
                                            homePenaltyScore++
                                            safeVibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text("⚽ GOL")
                                }
                                Button(
                                    onClick = {
                                        val idx = homePenaltiesList.indexOfFirst { it == null }
                                        if (idx >= 0) {
                                            homePenaltiesList[idx] = false
                                            safeVibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text("❌ ERRO")
                                }
                            }
                        }

                        Text("VS", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TeamCrest(team = awayTeam, size = 48.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(awayTeam.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("$awayPenaltyScore", fontSize = 48.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

                            Row {
                                awayPenaltiesList.forEach { valPen ->
                                    Text(
                                        text = if (valPen == null) "⚪" else if (valPen) "🟢" else "🔴",
                                        modifier = Modifier.padding(2.dp),
                                        fontSize = 18.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row {
                                Button(
                                    onClick = {
                                        val idx = awayPenaltiesList.indexOfFirst { it == null }
                                        if (idx >= 0) {
                                            awayPenaltiesList[idx] = true
                                            awayPenaltyScore++
                                            safeVibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text("⚽ GOL")
                                }
                                Button(
                                    onClick = {
                                        val idx = awayPenaltiesList.indexOfFirst { it == null }
                                        if (idx >= 0) {
                                            awayPenaltiesList[idx] = false
                                            safeVibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text("❌ ERRO")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = {
                                homePenaltyScore = 0
                                awayPenaltyScore = 0
                                for (i in 0 until 5) {
                                    homePenaltiesList[i] = null
                                    awayPenaltiesList[i] = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onBackground)
                        ) {
                            Text("Limpar Cobranças")
                        }

                        Button(
                            onClick = {
                                isGameOver = true
                                isPenaltyMode = false
                                saveMatchAndExit()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black)
                        ) {
                            Text("SALVAR DECISÃO 💾", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // --- OVERLAY ANIMADO DE GOL ---
        AnimatedVisibility(
            visible = showGoalOverlay,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(animationSpec = tween(300, easing = EaseOutBack)),
            exit = fadeOut(animationSpec = tween(500))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(goalScoredTeamColor.copy(alpha = 0.9f))
                    .clickable { showGoalOverlay = false },
                contentAlignment = Alignment.Center
            ) {
                LaunchedEffect(goalOverlayKey) {
                    delay(2200)
                    showGoalOverlay = false
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚽ GOL! ⚽",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = goalScoredTeamName.uppercase(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

// Método auxiliar recursivo para avançar BYEs (Isentos) nas chaves do torneio
fun resolveAutomaticByes(tour: com.example.placarbotao.model.Tournament, repository: AppRepository) {
    val matchesList = tour.matches.toMutableList()
    var changed = false

    // Percorre as partidas prontas e verifica se uma delas enfrenta "BYE" (id == "bye")
    for (i in 0 until matchesList.size) {
        val match = matchesList[i]
        if (!match.isFinished && match.homeTeam != null && match.awayTeam != null) {
            val hasHomeBye = match.homeTeam.id == "bye"
            val hasAwayBye = match.awayTeam.id == "bye"
            
            if (hasHomeBye || hasAwayBye) {
                val winner = if (hasHomeBye) match.awayTeam else match.homeTeam
                val updatedMatch = match.copy(
                    homeScore = if (hasHomeBye) 0 else 1,
                    awayScore = if (hasAwayBye) 0 else 1,
                    isFinished = true,
                    winnerTeamId = winner.id
                )
                matchesList[i] = updatedMatch
                changed = true

                // Avança na chave
                val nextMatchId = when {
                    tour.size == 4 -> "F1"
                    tour.size == 8 -> {
                        when (match.id) {
                            "Q1", "Q2" -> "S1"
                            "Q3", "Q4" -> "S2"
                            else -> "F1"
                        }
                    }
                    else -> { // 16
                        when (match.id) {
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

                val nextIdx = matchesList.indexOfFirst { it.id == nextMatchId }
                if (nextIdx >= 0) {
                    val nextMatch = matchesList[nextIdx]
                    val isHomeSlot = match.id in listOf("O1", "O3", "O5", "O7", "Q1", "Q3", "S1")
                    matchesList[nextIdx] = if (isHomeSlot) nextMatch.copy(homeTeam = winner) else nextMatch.copy(awayTeam = winner)
                }
            }
        }
    }

    if (changed) {
        var isFinished = false
        var champion: Team? = null
        val finalMatch = matchesList.firstOrNull { it.id == "F1" }
        if (finalMatch != null && finalMatch.isFinished) {
            isFinished = true
            champion = if (finalMatch.winnerTeamId == finalMatch.homeTeam?.id) finalMatch.homeTeam else finalMatch.awayTeam
        }

        val updated = tour.copy(
            matches = matchesList,
            isFinished = isFinished,
            winnerTeam = champion
        )
        repository.saveActiveTournament(updated)
        
        // Chamada recursiva para caso o avanço de um BYE destranque outro BYE no nível seguinte!
        resolveAutomaticByes(updated, repository)
    }
}

@Composable
private fun TeamScoreCard(
    team: com.example.placarbotao.model.Team,
    score: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = try {
        Color(android.graphics.Color.parseColor(team.primaryColor))
    } catch (e: Exception) {
        Color.Gray
    }
    val bgBlend = primaryColor.copy(alpha = 0.12f)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(bgBlend)
            .border(width = 2.dp, color = primaryColor, shape = RoundedCornerShape(24.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TeamCrest(team = team, size = 64.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = team.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background)
                .border(2.dp, primaryColor.copy(alpha = 0.4f), CircleShape)
                .size(120.dp)
                .clickable { onIncrement() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$score",
                fontSize = 64.sp,
                fontWeight = FontWeight.Black,
                color = primaryColor
            )
        }

        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onDecrement,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .size(50.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(text = "-", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = onIncrement,
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.Black),
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(text = "+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
