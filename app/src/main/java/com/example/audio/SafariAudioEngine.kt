package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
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
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface AudioController {
    val isMuted: StateFlow<Boolean>
    fun setMuted(muted: Boolean)
    fun setLanguage(language: AppLanguage)
    fun speak(text: String, interrupt: Boolean = true)
    fun stopSpeaking()
    fun playTapPop()
    fun playCorrectChime()
    fun playTryAgainBoop()
    fun playCelebrationFanfare()
}

class SafariAudioEngine(
    context: Context,
    initialMuted: Boolean = false,
    initialLanguage: AppLanguage = AppLanguage.ENGLISH
) : AudioController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _isMuted = MutableStateFlow(initialMuted)
    override val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private var currentLanguage: AppLanguage = initialLanguage
    private var tts: TextToSpeech? = null
    @Volatile private var isTtsReady = false
    private var pendingSpeech: String? = null

    private val speechLock = Any()
    private var pendingSpeechEpoch = 0L
    private var lastSpeakJob: Job? = null
    @Volatile private var sfxEndsAtElapsedMs = 0L

    private val speechParams = Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
    }

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    scope.launch(Dispatchers.Main) {
                        val engine = tts ?: return@launch
                        engine.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        applyTtsLanguage(currentLanguage)
                        isTtsReady = true
                        val queued = synchronized(speechLock) {
                            val q = pendingSpeech
                            pendingSpeech = null
                            q
                        }
                        if (queued != null && !_isMuted.value) {
                            speakInternal(queued, TextToSpeech.QUEUE_FLUSH)
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            isTtsReady = false
        }
    }

    override fun setLanguage(language: AppLanguage) {
        currentLanguage = language
        if (isTtsReady) {
            applyTtsLanguage(language)
        }
    }

    private fun applyTtsLanguage(language: AppLanguage) {
        try {
            if (language == AppLanguage.NEPALI) {
                val nepaliLocale = Locale.Builder().setLanguage("ne").setRegion("NP").build()
                val res = tts?.setLanguage(nepaliLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val hindiLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()
                    val fallbackRes = tts?.setLanguage(hindiLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    if (fallbackRes == TextToSpeech.LANG_MISSING_DATA || fallbackRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                        applyHindiAccentEnglish()
                    }
                }
            } else {
                applyHindiAccentEnglish()
            }
            // Natural pitch (1.0f) avoids formant distortion; 0.86f gives crisp, unhurried clarity for kids
            tts?.setPitch(1.0f)
            tts?.setSpeechRate(0.86f)
        } catch (_: Throwable) {
            // Ignore TTS locale failures
        }
    }

    private fun applyHindiAccentEnglish() {
        val indianEnglish = Locale.Builder().setLanguage("en").setRegion("IN").build()
        val hindiLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()
        val availableVoices = runCatching { tts?.voices }.getOrNull().orEmpty()
            .filter { !it.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) }

        val clarityComparator = compareBy<Voice> { it.isNetworkConnectionRequired }
            .thenByDescending { it.quality }
            .thenBy { it.latency }

        // 1. Prefer an installed, offline-ready Indian English (Hindi-accented English) voice
        val bestIndianEnglishVoice = availableVoices
            .filter { voice ->
                voice.locale.language.equals("en", ignoreCase = true) &&
                    voice.locale.country.equals("IN", ignoreCase = true)
            }
            .sortedWith(clarityComparator)
            .firstOrNull()

        if (bestIndianEnglishVoice != null) {
            tts?.language = bestIndianEnglishVoice.locale
            tts?.voice = bestIndianEnglishVoice
            return
        }

        val enInResult = tts?.setLanguage(indianEnglish) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (enInResult != TextToSpeech.LANG_MISSING_DATA &&
            enInResult != TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            return
        }

        // 2. Fallback to Hindi (hi-IN) voice, which renders English words with an authentic Hindi accent
        val bestHindiVoice = availableVoices
            .filter { voice ->
                voice.locale.language.equals("hi", ignoreCase = true)
            }
            .sortedWith(clarityComparator)
            .firstOrNull()

        if (bestHindiVoice != null) {
            tts?.language = bestHindiVoice.locale
            tts?.voice = bestHindiVoice
            return
        }

        val hiRes = tts?.setLanguage(hindiLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (hiRes != TextToSpeech.LANG_MISSING_DATA &&
            hiRes != TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            return
        }

        // 3. Other South Asian English voices if present
        val southAsianEnglishVoice = availableVoices
            .filter { voice ->
                voice.locale.language.equals("en", ignoreCase = true) &&
                    voice.locale.country in setOf("NP", "PK", "BD", "LK")
            }
            .sortedWith(clarityComparator)
            .firstOrNull()

        if (southAsianEnglishVoice != null) {
            tts?.language = southAsianEnglishVoice.locale
            tts?.voice = southAsianEnglishVoice
            return
        }

        val ukRes = tts?.setLanguage(Locale.UK) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (ukRes == TextToSpeech.LANG_MISSING_DATA || ukRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.language = Locale.US
        }
    }

    override fun setMuted(muted: Boolean) {
        _isMuted.value = muted
        if (muted) {
            stopSpeaking()
        }
    }

    override fun speak(text: String, interrupt: Boolean) {
        if (_isMuted.value || text.isBlank()) return
        if (!isTtsReady) {
            synchronized(speechLock) {
                pendingSpeech = text
            }
            return
        }
        val mode = if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        synchronized(speechLock) {
            val prevJob = lastSpeakJob
            if (interrupt) {
                pendingSpeechEpoch++
                prevJob?.cancel()
            }
            val myEpoch = pendingSpeechEpoch
            lastSpeakJob = scope.launch(Dispatchers.Main) {
                if (!interrupt) {
                    prevJob?.join()
                }
                val remainingSfxMs = (sfxEndsAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                val waitMs = maxOf(50L, remainingSfxMs + 35L)
                delay(waitMs)
                if (myEpoch == pendingSpeechEpoch && !_isMuted.value) {
                    speakInternal(text, mode)
                }
            }
        }
    }

    private fun speakInternal(text: String, queueMode: Int) {
        try {
            val cleaned = sanitizeForSpeech(text)
            if (cleaned.isNotBlank()) {
                tts?.speak(cleaned, queueMode, speechParams, "safari_tts_${System.currentTimeMillis()}")
            }
        } catch (_: Throwable) {
            // Ignore TTS hardware unavailability
        }
    }

    private fun sanitizeForSpeech(raw: String): String {
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val cp = raw.codePointAt(i)
            val charCount = Character.charCount(cp)
            val isEmojiOrSymbol = cp in 0x1F000..0x1FFFF ||
                cp in 0x2600..0x27BF ||
                cp == 0xFE0F ||
                cp == 0x200D
            if (!isEmojiOrSymbol) {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    override fun stopSpeaking() {
        synchronized(speechLock) {
            pendingSpeechEpoch++
            pendingSpeech = null
            lastSpeakJob?.cancel()
            lastSpeakJob = null
        }
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Ignore
        }
    }

    override fun playTapPop() {
        if (_isMuted.value) return
        playSequence(listOf(660.0 to 40))
    }

    override fun playCorrectChime() {
        if (_isMuted.value) return
        playSequence(listOf(523.25 to 85, 659.25 to 85, 783.99 to 140))
    }

    override fun playTryAgainBoop() {
        if (_isMuted.value) return
        playSequence(listOf(329.63 to 90, 261.63 to 120))
    }

    override fun playCelebrationFanfare() {
        if (_isMuted.value) return
        playSequence(listOf(523.25 to 85, 659.25 to 85, 783.99 to 85, 1046.50 to 220))
    }

    private fun playSequence(notes: List<Pair<Double, Int>>) {
        val notesDurationMs = notes.sumOf { it.second }.toLong()
        sfxEndsAtElapsedMs = SystemClock.elapsedRealtime() + notesDurationMs
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-6.5 * t)
                        val wave = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                        val sample = (wave * attack * decay * 0.18 * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notesDurationMs + 100L
                delay(totalMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully skip if audio hardware is unavailable
            }
        }
    }

    fun shutdown() {
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
            // Ignore
        }
        scope.cancel()
    }
}

