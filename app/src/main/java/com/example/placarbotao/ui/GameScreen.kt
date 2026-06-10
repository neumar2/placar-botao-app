package com.example.placarbotao.ui

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.placarbotao.Game
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Match
import com.example.placarbotao.model.MatchEvent
import com.example.placarbotao.theme.*
import com.example.placarbotao.util.SoundEffectsManager
import com.example.placarbotao.util.VoiceManager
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

    // Controle de voz
    var voiceManager: VoiceManager? by remember { mutableStateOf(null) }
    var isVoiceListening by remember { mutableStateOf(false) }

    // Solicitação de permissão de gravação de áudio
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                voiceManager?.startListening()
            } else {
                Toast.makeText(context, "Permissão de áudio negada para controle por voz", Toast.LENGTH_SHORT).show()
                isVoiceListening = false
            }
        }
    )

    // Efeito para gerenciar som e apitos
    fun playWhistle(type: SoundEffectsManager.WhistleType) {
        if (args.hasSound) {
            soundManager.playWhistle(type)
        }
    }

    // Efeito de Gol
    fun triggerGoal(isHome: Boolean) {
        soundManager.vibrateSuccess()
        if (isHome) {
            homeScore++
            goalScoredTeamName = homeTeam.name
            goalScoredTeamColor = Color(android.graphics.Color.parseColor(homeTeam.primaryColor))
            matchEvents.add(MatchEvent(
                minute = (totalSecondsPerHalf - timeRemainingSeconds) / 60 + (if (currentHalf == 2) args.durationMinutes else 0),
                second = (totalSecondsPerHalf - timeRemainingSeconds) % 60,
                half = currentHalf,
                type = "GOL_HOME",
                description = "Gol do ${homeTeam.name}!"
            ))
        } else {
            awayScore++
            goalScoredTeamName = awayTeam.name
            goalScoredTeamColor = Color(android.graphics.Color.parseColor(awayTeam.primaryColor))
            matchEvents.add(MatchEvent(
                minute = (totalSecondsPerHalf - timeRemainingSeconds) / 60 + (if (currentHalf == 2) args.durationMinutes else 0),
                second = (totalSecondsPerHalf - timeRemainingSeconds) % 60,
                half = currentHalf,
                type = "GOL_AWAY",
                description = "Gol do ${awayTeam.name}!"
            ))
        }

        // Exibe overlay animado de GOL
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

    // Inicializa VoiceManager se ativado
    DisposableEffect(args.hasVoice) {
        if (args.hasVoice) {
            voiceManager = VoiceManager(
                context = context,
                onCommandReceived = { cmd ->
                    when (cmd) {
                        is VoiceManager.Command.Goal -> {
                            if (cmd.teamIdentifier == "home") {
                                triggerGoal(true)
                            } else if (cmd.teamIdentifier == "away") {
                                triggerGoal(false)
                            }
                        }
                        VoiceManager.Command.Pause -> {
                            isTimerRunning = false
                            isShotClockRunning = false
                        }
                        VoiceManager.Command.Resume -> {
                            if (!isGameOver && !isHalfTimePaused) {
                                isTimerRunning = true
                                if (args.hasShotClock) isShotClockRunning = true
                            }
                        }
                        is VoiceManager.Command.Error -> {
                            Toast.makeText(context, cmd.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onListeningStateChanged = { listening ->
                    isVoiceListening = listening
                }
            ).apply {
                updateTeamNames(homeTeam.name, awayTeam.name)
            }
        }

        onDispose {
            voiceManager?.destroy()
        }
    }

    // Liga/Desliga a escuta por voz baseado no estado do cronômetro
    LaunchedEffect(isTimerRunning, voiceManager) {
        if (args.hasVoice && voiceManager != null) {
            if (isTimerRunning) {
                val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    voiceManager?.startListening()
                } else {
                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            } else {
                voiceManager?.stopListening()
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
                        soundManager.vibrateShort()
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

    // Salvar partida no banco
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
        Toast.makeText(context, "Partida salva no histórico!", Toast.LENGTH_SHORT).show()
        onBack()
    }

    // UI Principal da Partida
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumDarkBg)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header: Cronômetro + Rodada
            Spacer(modifier = Modifier.height(16.dp))
            
            // Placar de Tempo (Cronômetro)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(StadiumDarkCard)
                    .border(width = 1.dp, color = StadiumDarkOutline, shape = RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (args.isTwoHalves) "${currentHalf}º TEMPO" else "TEMPO ÚNICO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StadiumGray,
                        letterSpacing = 1.sp
                    )
                    
                    val minutes = timeRemainingSeconds / 60
                    val seconds = timeRemainingSeconds % 60
                    val isLastMinute = timeRemainingSeconds < 60 && isTimerRunning

                    // Efeito de pulso para último minuto
                    val scale by animateFloatAsState(
                        targetValue = if (isLastMinute && seconds % 2 == 0) 1.08f else 1f,
                        animationSpec = tween(durationMillis = 500), label = ""
                    )

                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = if (isLastMinute) NeonRed else NeonLime,
                        modifier = Modifier.scale(scale)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Informações extras: Shot Clock e Limitador de Toques
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Indicador de Voz ativa
                if (args.hasVoice) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = if (isVoiceListening) NeonGreen.copy(alpha = 0.2f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isVoiceListening) "🎙 Ouvindo..." else "🎙 Voz inativa",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isVoiceListening) NeonGreen else StadiumGray
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // Shot Clock
                if (args.hasShotClock) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(StadiumDarkCard, shape = RoundedCornerShape(8.dp))
                            .border(1.dp, StadiumDarkOutline, shape = RoundedCornerShape(8.dp))
                            .clickable {
                                shotClockRemainingSeconds = args.shotClockSeconds
                                isShotClockRunning = isTimerRunning
                                soundManager.vibrateShort()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "POSSE: ${shotClockRemainingSeconds}s 🔄",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (shotClockRemainingSeconds <= 5) NeonRed else NeonLime
                        )
                    }
                }

                // Toques
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(StadiumDarkCard, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, StadiumDarkOutline, shape = RoundedCornerShape(8.dp))
                        .clickable {
                            touchCount = if (touchCount < maxTouches) touchCount + 1 else 0
                            soundManager.vibrateShort()
                            if (touchCount == maxTouches) {
                                playWhistle(SoundEffectsManager.WhistleType.HALF_TIME) // beep
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "TOQUES: $touchCount/$maxTouches 🎯",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (touchCount == maxTouches) NeonRed else StadiumWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PLACAR DOS TIMES
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val teamLeft = if (isSwapped) awayTeam else homeTeam
                val teamRight = if (isSwapped) homeTeam else awayTeam
                
                val scoreLeft = if (isSwapped) awayScore else homeScore
                val scoreRight = if (isSwapped) homeScore else awayScore

                // Time da Esquerda
                TeamScoreCard(
                    team = teamLeft,
                    score = scoreLeft,
                    onIncrement = {
                        soundManager.vibrateShort()
                        if (isSwapped) triggerGoal(false) else triggerGoal(true)
                    },
                    onDecrement = {
                        soundManager.vibrateShort()
                        if (isSwapped) {
                            if (awayScore > 0) awayScore--
                        } else {
                            if (homeScore > 0) homeScore--
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Time da Direita
                TeamScoreCard(
                    team = teamRight,
                    score = scoreRight,
                    onIncrement = {
                        soundManager.vibrateShort()
                        if (isSwapped) triggerGoal(true) else triggerGoal(false)
                    },
                    onDecrement = {
                        soundManager.vibrateShort()
                        if (isSwapped) {
                            if (homeScore > 0) homeScore--
                        } else {
                            if (awayScore > 0) awayScore--
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BOTÕES DE CONTROLE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Inverter lados da tela
                Button(
                    onClick = {
                        isSwapped = !isSwapped
                        soundManager.vibrateShort()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StadiumDarkCard, contentColor = StadiumWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, StadiumDarkOutline, shape = RoundedCornerShape(12.dp))
                ) {
                    Text("🔄 Inverter", fontSize = 13.sp)
                }

                // Play / Pause Principal
                Button(
                    onClick = {
                        soundManager.vibrateShort()
                        if (isGameOver) return@Button
                        
                        isTimerRunning = !isTimerRunning
                        if (isTimerRunning) {
                            playWhistle(SoundEffectsManager.WhistleType.START)
                            if (args.hasShotClock) isShotClockRunning = true
                        } else {
                            isShotClockRunning = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTimerRunning) NeonRed else NeonLime,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(120.dp)
                ) {
                    Text(
                        text = if (isTimerRunning) "PAUSAR" else "COMEÇAR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Finalizar Partida / Salvar
                Button(
                    onClick = {
                        soundManager.vibrateShort()
                        saveMatchAndExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "Finalizar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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
                        color = NeonLime
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Invertam os times na mesa física.",
                        fontSize = 16.sp,
                        color = StadiumWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                    
                    Button(
                        onClick = {
                            isHalfTimePaused = false
                            currentHalf = 2
                            timeRemainingSeconds = totalSecondsPerHalf
                            isSwapped = !isSwapped // Inverte a tela automaticamente
                            isTimerRunning = true
                            playWhistle(SoundEffectsManager.WhistleType.START)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black),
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
                        color = NeonLime
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Placar final
                    Text(
                        text = "${homeTeam.name} $homeScore x $awayScore ${awayTeam.name}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = StadiumWhite
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (homeScore == awayScore && !isPenaltyMode) {
                        // Empate - Oferecer pênaltis
                        Button(
                            onClick = {
                                isPenaltyMode = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black),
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
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = Color.White),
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
                        Text("Descartar Partida", color = NeonRed)
                    }
                }
            }
        }

        // --- OVERLAY DA DISPUTA DE PÊNALTIS ---
        if (isPenaltyMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StadiumDarkBg),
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
                        color = NeonLime
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Placar Pênaltis
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(homeTeam.emblem, fontSize = 36.sp)
                            Text(homeTeam.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("$homePenaltyScore", fontSize = 48.sp, fontWeight = FontWeight.Black, color = NeonLime)
                            
                            // Visualizadores de Cobranças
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
                            
                            // Botões de Chute
                            Row {
                                Button(
                                    onClick = {
                                        val idx = homePenaltiesList.indexOfFirst { it == null }
                                        if (idx >= 0) {
                                            homePenaltiesList[idx] = true
                                            homePenaltyScore++
                                            soundManager.vibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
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
                                            soundManager.vibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonRed, contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text("❌ ERRO")
                                }
                            }
                        }

                        Text("VS", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = StadiumGray)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(awayTeam.emblem, fontSize = 36.sp)
                            Text(awayTeam.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("$awayPenaltyScore", fontSize = 48.sp, fontWeight = FontWeight.Black, color = NeonLime)

                            // Visualizadores de Cobranças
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

                            // Botões de Chute
                            Row {
                                Button(
                                    onClick = {
                                        val idx = awayPenaltiesList.indexOfFirst { it == null }
                                        if (idx >= 0) {
                                            awayPenaltiesList[idx] = true
                                            awayPenaltyScore++
                                            soundManager.vibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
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
                                            soundManager.vibrateShort()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonRed, contentColor = Color.White),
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
                                // Reiniciar cobradores de penalti
                                homePenaltyScore = 0
                                awayPenaltyScore = 0
                                for (i in 0 until 5) {
                                    homePenaltiesList[i] = null
                                    awayPenaltiesList[i] = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StadiumDarkCard, contentColor = StadiumWhite)
                        ) {
                            Text("Limpar Cobranças")
                        }

                        Button(
                            onClick = {
                                isGameOver = true
                                isPenaltyMode = false
                                saveMatchAndExit()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black)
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
                    .background(goalScoredTeamColor.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                LaunchedEffect(Unit) {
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
}

@Composable
private fun TeamScoreCard(
    team: com.example.placarbotao.model.Team,
    score: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(android.graphics.Color.parseColor(team.primaryColor))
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
        
        // Emblem & Name
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = team.emblem, fontSize = 48.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = team.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = StadiumWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        // Score display (clickable as big touch area)
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(StadiumDarkBg)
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

        // Control buttons
        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onDecrement,
                colors = ButtonDefaults.buttonColors(containerColor = StadiumDarkCard, contentColor = NeonRed),
                modifier = Modifier
                    .size(50.dp)
                    .border(1.dp, StadiumDarkOutline, CircleShape),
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
