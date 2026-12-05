package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

enum class VoiceMood(
    val pitch: Float,
    val speechRate: Float,
    val priority: Boolean
) {
    WARM_WELCOME(pitch = 1.05f, speechRate = 0.92f, priority = true),
    STAGE_NARRATOR(pitch = 0.99f, speechRate = 0.90f, priority = true),
    MYSTERY_INTRIGUE(pitch = 1.09f, speechRate = 0.97f, priority = false),
    COMBO_EXCITEMENT(pitch = 1.13f, speechRate = 1.02f, priority = false),
    TRAY_WARNING(pitch = 0.92f, speechRate = 0.93f, priority = true),
    VICTORY_CELEBRATION(pitch = 1.11f, speechRate = 0.95f, priority = true),
    ENCOURAGE_RETRY(pitch = 0.96f, speechRate = 0.91f, priority = true)
}

/**
 * Humanized, emotionally expressive multi-language Voice-Over Narrator powered by Android TTS.
 *
 * Humanization techniques:
 * 1. Automatically ranks and selects the highest-quality neural/enhanced voice installed on the device.
 * 2. Smart Devanagari fallback (ne-NP -> hi-IN) so Nepali, Newari, Maithili & Tamang lines always
 *    sound clear and warm even on devices missing a dedicated ne-NP pack.
 * 3. Per-emotion pitch and cadence modulation (warm welcome, dramatic stage intro, playful peek,
 *    energetic combo cheers, calm warning, celebratory victory).
 * 4. Smooth music ducking callbacks + animated live caption state flow.
 */
class HumanizedVoiceOverEngine(
    context: Context,
    private val onSpeakingStateChanged: (Boolean) -> Unit
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var enabled: Boolean = true
    private var currentLanguage: AppLanguage = AppLanguage.NEPALI
    private var lastNonPrioritySpokenMs: Long = 0L
    private var pendingLine: Triple<String, VoiceMood, AppLanguage>? = null
    private var captionClearJob: Job? = null
    private val utteranceCounter = AtomicLong(1L)

    private val _activeCaption = MutableStateFlow<String?>(null)
    val activeCaption: StateFlow<String?> = _activeCaption.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                configureBestVoiceFor(currentLanguage)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        onSpeakingStateChanged(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        onSpeakingStateChanged(false)
                        scheduleCaptionClear(900L)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        onSpeakingStateChanged(false)
                        scheduleCaptionClear(500L)
                    }
                })
                pendingLine?.let { (text, mood, lang) ->
                    pendingLine = null
                    speak(text, mood, lang)
                }
            } else {
                Log.w(TAG, "TTS initialization returned status=$status")
            }
        }
    }

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
        if (!isEnabled) {
            stopSpeaking()
        }
    }

    fun setLanguage(language: AppLanguage) {
        if (currentLanguage != language) {
            currentLanguage = language
            if (isReady) {
                configureBestVoiceFor(language)
            }
        }
    }

    fun speak(
        text: String,
        mood: VoiceMood,
        language: AppLanguage = currentLanguage,
        comboBoost: Int = 0
    ) {
        if (!enabled || text.isBlank()) return

        val now = System.currentTimeMillis()
        if (!mood.priority && now - lastNonPrioritySpokenMs < 2400L) {
            return
        }
        if (!mood.priority) {
            lastNonPrioritySpokenMs = now
        }

        if (language != currentLanguage) {
            currentLanguage = language
            if (isReady) configureBestVoiceFor(language)
        }

        // Always display the crisp live voice-over caption pill (even if TTS is warming up)
        captionClearJob?.cancel()
        _activeCaption.value = text
        scheduleCaptionClear((text.length * 62L).coerceIn(2400L, 5600L))

        val engine = tts
        if (!isReady || engine == null) {
            pendingLine = Triple(text, mood, language)
            return
        }

        val dynamicPitch = (mood.pitch + (comboBoost.coerceIn(0, 5) * 0.025f)).coerceIn(0.85f, 1.28f)
        engine.setPitch(dynamicPitch)
        engine.setSpeechRate(mood.speechRate)

        val queueMode = if (mood.priority) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_FLUSH
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val uid = "himjodi_vo_${utteranceCounter.incrementAndGet()}"
        runCatching {
            engine.speak(text, queueMode, params, uid)
        }.onFailure {
            Log.w(TAG, "TTS speak failed gracefully", it)
        }
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
        onSpeakingStateChanged(false)
        _activeCaption.value = null
    }

    fun release() {
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        isReady = false
        scope.cancel()
    }

    private fun scheduleCaptionClear(delayMs: Long) {
        captionClearJob?.cancel()
        captionClearJob = scope.launch {
            delay(delayMs)
            _activeCaption.value = null
        }
    }

    /**
     * Picks the warmest, highest-quality neural/enhanced voice available for the selected language.
     * For Devanagari Nepali/Newari/Maithili/Tamang, gracefully falls back to Hindi (hi-IN)
     * if ne-NP isn't installed so Devanagari script is still spoken fluently!
     */
    private fun configureBestVoiceFor(language: AppLanguage) {
        val engine = tts ?: return
        val preferredLocales = when (language) {
            AppLanguage.ENGLISH -> listOf(
                Locale.forLanguageTag("en-IN"),
                Locale.forLanguageTag("en-US"),
                Locale.forLanguageTag("en-GB")
            )
            AppLanguage.HINDI, AppLanguage.MAITHILI -> listOf(
                Locale.forLanguageTag("hi-IN"),
                Locale.forLanguageTag("ne-NP")
            )
            AppLanguage.NEPALI, AppLanguage.NEWARI, AppLanguage.TAMANG -> listOf(
                Locale.forLanguageTag("ne-NP"),
                Locale.forLanguageTag("hi-IN")
            )
        }

        val installedVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        for (targetLocale in preferredLocales) {
            val matchingVoices = installedVoices.filter { v ->
                v.locale.language.equals(targetLocale.language, ignoreCase = true)
            }
            if (matchingVoices.isNotEmpty()) {
                val best = matchingVoices.maxByOrNull { scoreHumanVoice(it, targetLocale) }
                if (best != null) {
                    runCatching { engine.voice = best }
                    return
                }
            }
            val res = runCatching { engine.setLanguage(targetLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return
            }
        }
    }

    private fun scoreHumanVoice(voice: Voice, targetLocale: Locale): Int {
        var score = 0
        if (voice.locale.country.equals(targetLocale.country, ignoreCase = true)) score += 40
        when (voice.quality) {
            Voice.QUALITY_VERY_HIGH -> score += 60
            Voice.QUALITY_HIGH -> score += 45
            Voice.QUALITY_NORMAL -> score += 20
        }
        val lowerName = voice.name.lowercase(Locale.ROOT)
        // Prefer Google Neural / WaveNet / Studio expressive local voices
        if ("local" in lowerName && !voice.isNetworkConnectionRequired) score += 25
        if ("wavenet" in lowerName || "neural" in lowerName || "x-" in lowerName) score += 20
        if (voice.isNetworkConnectionRequired) score -= 10
        return score
    }

    private companion object {
        const val TAG = "HumanizedVO"
    }
}
