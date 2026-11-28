package com.jarvis.mobile.core.voice

import java.util.Locale

/** Pure, testable policy for bilingual TTS selection. */
object VoiceSelection {
    data class Candidate(
        val name: String,
        val languageTag: String,
        val quality: Int,
        val networkRequired: Boolean,
    )

    private val feminineHints = setOf(
        "female", "feminine", "woman", "mulher", "fem",
        "maria", "joana", "helena", "catarina", "samantha", "victoria",
        "zira", "susan", "ava", "allison", "karen", "moira", "tessa", "serena",
        "x-afs", "x-ptd", "x-sfg",
    )

    fun normalizedLanguageTag(value: String): String = when (value.lowercase(Locale.ROOT)) {
        "pt", "pt-pt", "portuguese", "português" -> "pt-PT"
        "en", "en-us", "english" -> "en-US"
        else -> "pt-PT"
    }

    fun selectFeminine(candidates: Collection<Candidate>, requestedTag: String): String? {
        val wanted = Locale.forLanguageTag(normalizedLanguageTag(requestedTag))
        return candidates
            .asSequence()
            .filter { Locale.forLanguageTag(it.languageTag).language == wanted.language }
            .maxByOrNull { candidate ->
                val locale = Locale.forLanguageTag(candidate.languageTag)
                val exactLocale = if (locale.country == wanted.country) 1_000_000 else 0
                val feminine = if (feminineHints.any { it in candidate.name.lowercase(Locale.ROOT) }) 100_000 else 0
                val offline = if (!candidate.networkRequired) 10_000 else 0
                exactLocale + feminine + offline + candidate.quality
            }
            ?.name
    }
}
