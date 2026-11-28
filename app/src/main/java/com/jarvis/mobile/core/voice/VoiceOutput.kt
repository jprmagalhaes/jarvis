package com.jarvis.mobile.core.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import com.jarvis.mobile.data.settings.SettingsRepository
import com.jarvis.mobile.util.Logx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

/** Local TTS output (spec: VOICE OUTPUT). Concise status speech, never a narrator. */
class VoiceOutput(context: Context, settings: SettingsRepository) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var enabled = true
    @Volatile private var languageTag = "pt-PT"
    @Volatile private var voiceProfile = "FEMININE"

    init {
        tts = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                applyVoice()
                Logx.i("tts", "TTS ready (${tts?.defaultEngine})")
            } else {
                Logx.w("tts", "TTS init failed: $status")
            }
        }
        CoroutineScope(Dispatchers.Default).launch {
            settings.voiceOutput.collect { enabled = it }
        }
        CoroutineScope(Dispatchers.Default).launch {
            settings.voiceLanguage.collect {
                languageTag = VoiceSelection.normalizedLanguageTag(it)
                applyVoice()
            }
        }
        CoroutineScope(Dispatchers.Default).launch {
            settings.voiceProfile.collect {
                voiceProfile = it
                applyVoice()
            }
        }
    }

    private fun applyVoice() {
        if (!ready) return
        val engine = tts ?: return
        val locale = Locale.forLanguageTag(languageTag)
        runCatching {
            engine.language = locale
            if (voiceProfile == "FEMININE") {
                val candidates = engine.voices.orEmpty().map { voice ->
                    VoiceSelection.Candidate(
                        name = voice.name,
                        languageTag = voice.locale.toLanguageTag(),
                        quality = voice.quality,
                        networkRequired = voice.isNetworkConnectionRequired,
                    )
                }
                val selectedName = VoiceSelection.selectFeminine(candidates, languageTag)
                engine.voices?.firstOrNull { it.name == selectedName }?.let { engine.voice = it }
            }
        }.onFailure { Logx.w("tts", "Voice selection failed: ${it.message}") }
    }

    fun isReady(): Boolean = ready

    fun speak(text: String) {
        if (!enabled || !ready) return
        val trimmed = text.take(220)
        runCatching { tts?.speak(trimmed, TextToSpeech.QUEUE_ADD, null, "mafalda-${System.currentTimeMillis()}") }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
