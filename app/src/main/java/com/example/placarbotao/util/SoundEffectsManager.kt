package com.example.placarbotao.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class SoundEffectsManager(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    // Método para vibrar (haptic feedback curto)
    fun vibrateShort() {
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(50)
            }
        }
    }

    fun vibrateSuccess() {
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 80, 50, 150)
                val amplitudes = intArrayOf(0, 180, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(200)
            }
        }
    }

    // --- SINTETIZADOR DE APITO DO ÁRBITRO ---
    // Cria uma onda senoidal dupla (ex: 2000Hz + 2200Hz) modulada em amplitude (30Hz)
    // para emular perfeitamente o efeito de chocalhar da bolinha dentro do apito.
    fun playWhistle(type: WhistleType) {
        scope.launch {
            try {
                when (type) {
                    WhistleType.START -> {
                        generateAndPlayWhistle(1000) // 1 apito longo de 1.0s
                    }
                    WhistleType.HALF_TIME -> {
                        generateAndPlayWhistle(400) // 2 apitos curtos de 0.4s
                        Thread.sleep(200)
                        generateAndPlayWhistle(400)
                    }
                    WhistleType.FINISH -> {
                        generateAndPlayWhistle(400) // 3 apitos (curto, curto, longo)
                        Thread.sleep(150)
                        generateAndPlayWhistle(400)
                        Thread.sleep(150)
                        generateAndPlayWhistle(1200)
                    }
                    WhistleType.GOAL -> {
                        generateGoalEffect() // Efeito eletrônico de gol ascendente
                    }
                }
            } catch (e: Exception) {
                Log.e("SoundEffectsManager", "Error playing sound effect", e)
            }
        }
    }

    enum class WhistleType {
        START, HALF_TIME, FINISH, GOAL
    }

    private fun generateAndPlayWhistle(durationMs: Int) {
        val sampleRate = 44100
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)

        val freq1 = 2100.0 // Frequência fundamental 1
        val freq2 = 2300.0 // Frequência fundamental 2 (cria batimento)
        val modFreq = 35.0 // Modulação de amplitude (efeito da bolinha)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            
            // Ondas senoidais básicas
            val wave1 = sin(2.0 * Math.PI * freq1 * t)
            val wave2 = sin(2.0 * Math.PI * freq2 * t)
            val mixedWave = (wave1 + wave2) / 2.0
            
            // Modulação de amplitude (tremolo de 35Hz)
            val modulation = 0.7 + 0.3 * sin(2.0 * Math.PI * modFreq * t)
            
            // Envelope simples para suavizar início e fim (fade in / fade out)
            val envelope = when {
                i < 2000 -> i.toDouble() / 2000.0 // Fade in (primeiras ~45ms)
                i > numSamples - 3000 -> (numSamples - i).toDouble() / 3000.0 // Fade out (últimas ~68ms)
                else -> 1.0
            }

            val sampleVal = (mixedWave * modulation * envelope * Short.MAX_VALUE).toInt()
            buffer[i] = sampleVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        playAudioBuffer(buffer, sampleRate)
    }

    private fun generateGoalEffect() {
        val sampleRate = 44100
        val durationMs = 800
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            
            // Frequência sobe (varredura/sweep) de 400Hz para 1200Hz
            val currentFreq = 400.0 + (800.0 * (i.toDouble() / numSamples))
            val wave = sin(2.0 * Math.PI * currentFreq * t)
            
            // Envelope de Fade Out
            val envelope = (numSamples - i).toDouble() / numSamples

            val sampleVal = (wave * envelope * Short.MAX_VALUE * 0.8).toInt()
            buffer[i] = sampleVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        playAudioBuffer(buffer, sampleRate)
    }

    private fun playAudioBuffer(buffer: ShortArray, sampleRate: Int) {
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        
        val bufferSize = minBufferSize.coerceAtLeast(buffer.size * 2)

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        
        // Aguarda a reprodução terminar antes de liberar recursos
        val playDurationMs = (buffer.size.toDouble() / sampleRate * 1000).toLong()
        scope.launch {
            try {
                Thread.sleep(playDurationMs + 100)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                // Silencioso
            }
        }
    }
}
