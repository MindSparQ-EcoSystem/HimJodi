package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Studio-Grade 44.1 kHz 16-bit PCM Nepali Himalayan Audio & Tactile SFX Synthesizer.
 *
 * Acoustic Polish:
 * - Warm 44.1 kHz synthesis with gentle 1-pole low-pass acoustic filtering & soft harmonic reverb tail
 *   (completely eliminates digital harshness or buzzing).
 * - Authentic Nepali Himalayan Folk Music: Expressive bamboo Bansuri with natural breath attack &
 *   vibrato, warm plucked Tungna/Sarangi pentatonic arpeggio, serene Tibetan Singing Bowl drone,
 *   and gentle wooden Madal pulse.
 * - Velvety smooth fade-in and voice-over ducking gain ramp.
 * - Authentic wooden/ceramic Mahjong tile clacks, soft silk peek shimmer, harmonic singing-bowl
 *   combo chimes, tray clear wind sweep, and golden temple celebration fanfare.
 */
class HimalayanAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    @Volatile private var musicEnabled: Boolean = true
    @Volatile private var sfxEnabled: Boolean = true
    @Volatile private var appForeground: Boolean = true
    @Volatile private var duckFactor: Float = 1.0f
    @Volatile private var targetDuckFactor: Float = 1.0f
    @Volatile private var released: Boolean = false

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled && appForeground && !released) {
            startMusicIfNeeded()
        } else {
            stopMusicLoop()
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
    }

    fun setVoiceDucking(isSpeaking: Boolean) {
        targetDuckFactor = if (isSpeaking) 0.24f else 1.0f
    }

    fun onAppResume() {
        appForeground = true
        if (musicEnabled && !released) {
            startMusicIfNeeded()
        }
    }

    fun onAppPause() {
        appForeground = false
        stopMusicLoop()
    }

    fun release() {
        released = true
        stopMusicLoop()
        scope.cancel()
    }

    private fun startMusicIfNeeded() {
        if (musicJob?.isActive == true || released) return
        musicJob = scope.launch {
            val sampleRate = SAMPLE_RATE
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(8192)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                Log.w(TAG, "Unable to initialize AudioTrack for music", e)
                return@launch
            }

            musicTrack = track
            try {
                track.play()

                // Serene Nepali Himalayan Pentatonic Suite (D Major Pentatonic: D4, E4, F#4, A4, B4, D5, E5, F#5)
                val melody = arrayOf(
                    587.33 to 1.5, // D5
                    659.25 to 0.5, // E5
                    739.99 to 1.5, // F#5
                    659.25 to 0.5, // E5
                    587.33 to 1.0, // D5
                    493.88 to 1.0, // B4
                    440.00 to 2.0, // A4
                    0.0 to 1.0,    // gentle mountain breath
                    493.88 to 1.0, // B4
                    587.33 to 1.0, // D5
                    659.25 to 1.5, // E5
                    739.99 to 0.5, // F#5
                    880.00 to 1.5, // A5
                    739.99 to 0.5, // F#5
                    659.25 to 2.0, // E5
                    0.0 to 1.0,    // breath
                    739.99 to 1.0, // F#5
                    659.25 to 1.0, // E5
                    587.33 to 1.5, // D5
                    493.88 to 0.5, // B4
                    440.00 to 1.0, // A4
                    493.88 to 1.0, // B4
                    587.33 to 2.5, // D5 resolve
                    0.0 to 1.5     // calm echo tail
                )

                // Soft plucked Tungna / Sarangi backing pattern
                val tungnaNotes = doubleArrayOf(293.66, 440.00, 369.99, 440.00, 293.66, 493.88, 440.00, 369.99)

                val chunkSamples = 2048
                val pcm = ShortArray(chunkSamples)
                // Warm studio feedback delay buffer (~180ms soft mountain reverb)
                val reverbSize = (sampleRate * 0.18).toInt()
                val reverbBuf = FloatArray(reverbSize)
                var reverbIdx = 0

                // Low-pass filter state for silky acoustic warmth
                var lpState = 0.0
                val lpAlpha = 0.24 // Warm natural roll-off above ~3.5kHz

                var globalSample = 0L
                var noteIdx = 0
                var noteSamplePos = 0
                val beatSamples = (sampleRate * 0.48).toInt()
                var flutePhase = 0.0
                var currentFluteFreq = 587.33
                var fadeInGain = 0.0

                while (isActive && musicEnabled && appForeground && !released) {
                    val (targetFreq, beats) = melody[noteIdx]
                    val noteLength = (beatSamples * beats).toInt().coerceAtLeast(1)

                    for (i in 0 until chunkSamples) {
                        val t = globalSample.toDouble() / sampleRate.toDouble()

                        // Velvety 1.2s startup fade-in & smooth voice ducking
                        if (fadeInGain < 1.0) fadeInGain = (fadeInGain + 1.0 / (sampleRate * 1.2)).coerceAtMost(1.0)
                        duckFactor += (targetDuckFactor - duckFactor) * 0.0008f

                        // 1. Warm Singing Bowl / Tanpura Harmonic Drone (D3 = 146.83Hz, A3 = 220.0Hz)
                        val droneSwell = 0.80 + 0.20 * sin(2.0 * PI * 0.11 * t)
                        val drone = (
                            0.55 * sin(2.0 * PI * 146.83 * t) +
                            0.30 * sin(2.0 * PI * 220.00 * t) +
                            0.15 * sin(2.0 * PI * 293.66 * t)
                        ) * 0.105 * droneSwell

                        // 2. Soft Plucked Himalayan Tungna (every half-beat)
                        val halfBeat = beatSamples / 2
                        val pluckPos = (globalSample % halfBeat).toDouble() / halfBeat.toDouble()
                        val pluckIdx = ((globalSample / halfBeat) % tungnaNotes.size).toInt()
                        val pluckFreq = tungnaNotes[pluckIdx]
                        val pluckEnv = (pluckPos / 0.015).coerceAtMost(1.0) * exp(-pluckPos * 6.5)
                        val tungna = (
                            0.72 * sin(2.0 * PI * pluckFreq * t) +
                            0.28 * sin(2.0 * PI * pluckFreq * 2.0 * t) * exp(-pluckPos * 3.0)
                        ) * pluckEnv * 0.075

                        // 3. Soft Resonant Madal Pulse (warm bass skin, zero sharp click)
                        val beatPhase = (globalSample % beatSamples).toDouble() / beatSamples.toDouble()
                        val beatNum = ((globalSample / beatSamples) % 4).toInt()
                        val madalAttack = (beatPhase / 0.012).coerceAtMost(1.0)
                        val madalEnv = madalAttack * exp(-beatPhase * 12.5)
                        val madalFreq = when (beatNum) {
                            0 -> 92.0
                            2 -> 124.0
                            else -> 146.0
                        }
                        val madalAmp = if (beatNum == 0 || beatNum == 2) 0.095 else 0.042
                        val madal = sin(2.0 * PI * madalFreq * t) * madalEnv * madalAmp

                        // 4. Expressive Bamboo Bansuri with gentle portamento glide & soft breath vibrato
                        val flute = if (targetFreq > 0.0) {
                            currentFluteFreq += (targetFreq - currentFluteFreq) * 0.0035
                            val progress = noteSamplePos.toDouble() / noteLength.toDouble()
                            val attack = sin((progress / 0.16).coerceIn(0.0, 1.0) * (PI / 2.0))
                            val release = sin(((1.0 - progress) / 0.24).coerceIn(0.0, 1.0) * (PI / 2.0))
                            val env = attack * release
                            val vibratoDepth = 0.0055 * (progress / 0.35).coerceIn(0.0, 1.0)
                            val vibrato = 1.0 + vibratoDepth * sin(2.0 * PI * 4.8 * t)
                            flutePhase += 2.0 * PI * (currentFluteFreq * vibrato) / sampleRate.toDouble()
                            // Warm bamboo flute overtones
                            (
                                0.80 * sin(flutePhase) +
                                0.14 * sin(2.0 * flutePhase) +
                                0.04 * sin(3.0 * flutePhase)
                            ) * env * 0.20
                        } else {
                            0.0
                        }

                        noteSamplePos++
                        if (noteSamplePos >= noteLength) {
                            noteSamplePos = 0
                            noteIdx = (noteIdx + 1) % melody.size
                        }

                        // Soft studio low-pass filter + warm subtle echo reverb
                        val dry = drone + tungna + madal + flute
                        lpState += lpAlpha * (dry - lpState)
                        val delayed = reverbBuf[reverbIdx].toDouble()
                        val wet = lpState + delayed * 0.28
                        reverbBuf[reverbIdx] = (lpState + delayed * 0.24).toFloat()
                        reverbIdx = (reverbIdx + 1) % reverbSize

                        // Warm analog-style soft limiter (tanh) prevents clipping completely
                        val mastered = tanh(wet * 0.85) * fadeInGain * duckFactor * 0.72
                        pcm[i] = (mastered * Short.MAX_VALUE).toInt().toShort()
                        globalSample++
                    }

                    val written = track.write(pcm, 0, pcm.size)
                    if (written < 0) break
                }
            } catch (e: Exception) {
                Log.w(TAG, "Music loop stopped gracefully", e)
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
                if (musicTrack === track) musicTrack = null
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    // ---- STUDIO-GRADE TACTILE 3D MAHJONG SOUND EFFECTS (44.1 kHz) ----

    fun playTileDrop() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 90) { t, p ->
            // Dual-transient carved rosewood & ivory tile clack
            val env1 = (p / 0.04).coerceAtMost(1.0) * exp(-p * 14.0)
            val env2 = if (p > 0.12) exp(-(p - 0.12) * 16.0) else 0.0
            val woodBody = sin(2.0 * PI * 380.0 * t) * 0.55 + sin(2.0 * PI * 740.0 * t) * 0.30
            val ivoryClick = sin(2.0 * PI * 1420.0 * t) * 0.25 * env2
            (woodBody * env1 + ivoryClick) * 0.52
        }
    }

    fun playMysteryPeek() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 190) { t, p ->
            // Velvety upward shimmer chime for flipping a Dhaka mystery tile
            val env = sin(PI * p) * exp(-p * 2.8)
            val f1 = 587.33 + 293.66 * p
            (sin(2.0 * PI * f1 * t) * 0.65 + sin(2.0 * PI * f1 * 1.5 * t) * 0.25) * env * 0.44
        }
    }

    fun playMatchChime(combo: Int) {
        if (!sfxEnabled || released) return
        val step = (combo - 1).coerceIn(0, 7)
        val base = 587.33 * 2.0.pow(step / 12.0) // D5 rising harmoniously per combo
        playShortSynth(durationMs = 460) { t, p ->
            val e1 = (p / 0.03).coerceAtMost(1.0) * exp(-p * 5.0)
            val e2 = if (p > 0.14) ((p - 0.14) / 0.03).coerceAtMost(1.0) * exp(-(p - 0.14) * 4.8) else 0.0
            val e3 = if (p > 0.28) ((p - 0.28) / 0.03).coerceAtMost(1.0) * exp(-(p - 0.28) * 4.2) else 0.0
            val c1 = (sin(2.0 * PI * base * t) + 0.2 * sin(4.0 * PI * base * t)) * e1
            val c2 = (sin(2.0 * PI * (base * 1.25) * t) + 0.2 * sin(4.0 * PI * (base * 1.25) * t)) * e2
            val c3 = (sin(2.0 * PI * (base * 1.5) * t) + 0.18 * sin(4.0 * PI * (base * 1.5) * t)) * e3
            tanh((c1 * 0.36 + c2 * 0.34 + c3 * 0.42)) * 0.50
        }
    }

    fun playTrayClearWhoosh() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 340) { t, p ->
            // Refreshing ascending wind-chime sweep when Clear 4-Slot Tray or One Chance activates
            val env = sin(PI * p)
            val f = 440.0 + 520.0 * p
            (sin(2.0 * PI * f * t) * 0.55 + sin(2.0 * PI * (f * 1.25) * t) * 0.35) * env * 0.48
        }
    }

    fun playBlockedThud() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 95) { t, p ->
            val env = (p / 0.05).coerceAtMost(1.0) * exp(-p * 13.0)
            val freq = 155.0 - 40.0 * p
            sin(2.0 * PI * freq * t) * env * 0.46
        }
    }

    fun playTrayWarning() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 380) { t, p ->
            // Warm bronze temple warning tone (smooth envelope, never shrill)
            val env = (p / 0.04).coerceAtMost(1.0) * exp(-p * 4.5)
            (sin(2.0 * PI * 220.0 * t) * 0.62 + sin(2.0 * PI * 329.63 * t) * 0.28) * env * 0.46
        }
    }

    fun playStageTransitionGong() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 780) { t, p ->
            val gongEnv = (p / 0.06).coerceAtMost(1.0) * exp(-p * 3.0)
            val gong = sin(2.0 * PI * 146.83 * t) * 0.48 +
                sin(2.0 * PI * 220.00 * t) * 0.30 +
                sin(2.0 * PI * 440.00 * t) * 0.14
            val shimmerEnv = if (p > 0.18) exp(-(p - 0.18) * 5.0) else 0.0
            val shimmer = sin(2.0 * PI * (587.33 + 293.66 * p) * t) * shimmerEnv * 0.20
            tanh((gong * gongEnv + shimmer)) * 0.50
        }
    }

    fun playVictoryFanfare() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 950) { t, p ->
            val notes = doubleArrayOf(587.33, 739.99, 880.00, 1174.66) // D5-F#5-A5-D6
            var sum = 0.0
            for (idx in notes.indices) {
                val start = idx * 0.15
                if (p >= start) {
                    val local = p - start
                    val env = (local / 0.025).coerceAtMost(1.0) * exp(-local * 4.0)
                    sum += (sin(2.0 * PI * notes[idx] * t) * 0.72 + sin(2.0 * PI * notes[idx] * 2.0 * t) * 0.18) * env
                }
            }
            tanh(sum * 0.34) * 0.56
        }
    }

    fun playGameOverBell() {
        if (!sfxEnabled || released) return
        playShortSynth(durationMs = 660) { t, p ->
            val e1 = (p / 0.04).coerceAtMost(1.0) * exp(-p * 3.8)
            val e2 = if (p > 0.28) ((p - 0.28) / 0.04).coerceAtMost(1.0) * exp(-(p - 0.28) * 3.8) else 0.0
            val n1 = sin(2.0 * PI * 329.63 * t) * e1 * 0.45
            val n2 = sin(2.0 * PI * 220.00 * t) * e2 * 0.48
            tanh(n1 + n2) * 0.50
        }
    }

    private fun playShortSynth(
        durationMs: Int,
        sampleFn: (tSeconds: Double, progress: Double) -> Double
    ) {
        scope.launch {
            val sampleRate = SAMPLE_RATE
            val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(512)
            val pcm = ShortArray(count)
            var lp = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate.toDouble()
                val progress = i.toDouble() / count.toDouble()
                // Smooth 5ms end fade prevents any click
                val tailFade = ((1.0 - progress) / 0.05).coerceIn(0.0, 1.0)
                val raw = sampleFn(t, progress) * tailFade
                lp += 0.42 * (raw - lp)
                val clamped = lp.coerceIn(-0.92, 0.92)
                pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }

            val track = try {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(count * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (e: Exception) {
                Log.w(TAG, "SFX AudioTrack creation failed", e)
                return@launch
            }

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(durationMs.toLong() + 60L)
            } catch (_: Exception) {
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    private companion object {
        const val TAG = "HimalayanAudio"
        const val SAMPLE_RATE = 44100
    }
}
