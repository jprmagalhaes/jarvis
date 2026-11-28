package com.jarvis.mobile

import com.jarvis.mobile.core.voice.VoiceSelection
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceSelectionTest {
    @Test fun normalizesSupportedLanguages() {
        assertEquals("pt-PT", VoiceSelection.normalizedLanguageTag("pt"))
        assertEquals("en-US", VoiceSelection.normalizedLanguageTag("English"))
    }

    @Test fun prefersExactOfflineFeminineVoice() {
        val voices = listOf(
            VoiceSelection.Candidate("pt-PT-male", "pt-PT", 500, false),
            VoiceSelection.Candidate("Maria-local", "pt-PT", 400, false),
            VoiceSelection.Candidate("Maria-network", "pt-PT", 500, true),
            VoiceSelection.Candidate("Samantha", "en-US", 500, false),
        )
        assertEquals("Maria-local", VoiceSelection.selectFeminine(voices, "pt-PT"))
    }

    @Test fun neverSelectsWrongLanguage() {
        val voices = listOf(
            VoiceSelection.Candidate("Maria", "pt-PT", 500, false),
            VoiceSelection.Candidate("Samantha", "en-US", 300, false),
        )
        assertEquals("Samantha", VoiceSelection.selectFeminine(voices, "en-US"))
    }
}
