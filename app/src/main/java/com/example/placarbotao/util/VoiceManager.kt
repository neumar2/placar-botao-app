package com.example.placarbotao.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import java.util.Locale

class VoiceManager(
    private val context: Context,
    private val onCommandReceived: (Command) -> Unit,
    private val onListeningStateChanged: (Boolean) -> Unit
) {
    sealed class Command {
        data class Goal(val teamIdentifier: String) : Command() // ex: "home" ou "away" ou nome do time
        object Pause : Command()
        object Resume : Command()
        data class Error(val message: String) : Command()
    }

    private var speechRecognizer: SpeechRecognizer? = null
    private var recognizerIntent: Intent? = null
    private var isListening = false
    
    // Nomes dos times ativos para comparação
    private var homeTeamName: String = ""
    private var awayTeamName: String = ""

    init {
        initializeRecognizer()
    }

    fun updateTeamNames(home: String, away: String) {
        homeTeamName = home.lowercase(Locale.getDefault()).trim()
        awayTeamName = away.lowercase(Locale.getDefault()).trim()
    }

    private fun initializeRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        onListeningStateChanged(true)
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}

                    override fun onError(error: Int) {
                        val errorMessage = getErrorMessage(error)
                        Log.w("VoiceManager", "Speech recognition error: $errorMessage")
                        
                        // Se deve continuar escutando, reinicia após erro (como timeout)
                        if (isListening) {
                            restartListening()
                        } else {
                            onListeningStateChanged(false)
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (matches != null) {
                            processSpeechMatches(matches)
                        }
                        
                        // Se deve continuar escutando, reinicia
                        if (isListening) {
                            restartListening()
                        } else {
                            onListeningStateChanged(false)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR") // Português do Brasil
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            }
        }
    }

    private fun processSpeechMatches(matches: ArrayList<String>) {
        for (match in matches) {
            val text = match.lowercase(Locale.getDefault()).trim()
            Log.d("VoiceManager", "Speech matched: $text")

            // Comandos de controle do tempo
            if (text.contains("pausa") || text.contains("parar") || text.contains("para tempo") || text.contains("pause")) {
                onCommandReceived(Command.Pause)
                return
            }
            if (text.contains("continua") || text.contains("retoma") || text.contains("começa") || text.contains("resume") || text.contains("play")) {
                onCommandReceived(Command.Resume)
                return
            }

            // Comandos de Gol
            if (text.contains("gol")) {
                // Verificar se mencionou o nome de um dos times
                if (homeTeamName.isNotEmpty() && text.contains(homeTeamName)) {
                    onCommandReceived(Command.Goal("home"))
                    return
                }
                if (awayTeamName.isNotEmpty() && text.contains(awayTeamName)) {
                    onCommandReceived(Command.Goal("away"))
                    return
                }
                
                // Mapeamento alternativo para "time da esquerda / casa / um"
                if (text.contains("casa") || text.contains("esquerda") || text.contains("um") || text.contains("home")) {
                    onCommandReceived(Command.Goal("home"))
                    return
                }
                // Mapeamento alternativo para "time da direita / visitante / dois"
                if (text.contains("visitante") || text.contains("direita") || text.contains("dois") || text.contains("away")) {
                    onCommandReceived(Command.Goal("away"))
                    return
                }
            }
        }
    }

    fun startListening() {
        if (speechRecognizer == null) {
            onCommandReceived(Command.Error("Reconhecimento de voz não disponível no dispositivo"))
            return
        }
        isListening = true
        try {
            speechRecognizer?.startListening(recognizerIntent)
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error starting speech recognition", e)
        }
    }

    fun stopListening() {
        isListening = false
        try {
            speechRecognizer?.stopListening()
            onListeningStateChanged(false)
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error stopping speech recognition", e)
        }
    }

    private fun restartListening() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.startListening(recognizerIntent)
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error restarting speech recognition", e)
        }
    }

    fun destroy() {
        try {
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error destroying speech recognizer", e)
        }
    }

    private fun getErrorMessage(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "Erro de gravação de áudio"
            SpeechRecognizer.ERROR_CLIENT -> "Erro do cliente de voz"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissão de gravação de áudio não concedida"
            SpeechRecognizer.ERROR_NETWORK -> "Erro de rede"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Timeout de rede"
            SpeechRecognizer.ERROR_NO_MATCH -> "Nenhuma palavra correspondente encontrada"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Serviço ocupado"
            SpeechRecognizer.ERROR_SERVER -> "Erro do servidor de voz"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Silêncio prolongado detectado"
            else -> "Erro desconhecido ($errorCode)"
        }
    }
}
