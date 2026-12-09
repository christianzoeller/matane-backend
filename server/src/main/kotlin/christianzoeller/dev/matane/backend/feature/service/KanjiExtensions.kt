package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.KanjiOverviewModel
import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import java.util.Locale

internal fun Kanji.toOverviewModel(
    context: String? = null,
    preferredLanguage: Locale? = null
): KanjiOverviewModel = KanjiOverviewModel(
    literal = literal,
    meanings = groups.flatMap { group ->
        group.inPreferredLanguage(preferredLanguage).meanings.map { it.meaning }
    },
    context = context
)

/**
 * Keeps only the meanings in the user's most preferred language, falling back to
 * [FALLBACK_LANGUAGE] when that language is unavailable (or unknown). Meanings in
 * any other language the user might accept are intentionally dropped so a single,
 * coherent language is presented.
 *
 * Unlike JMDICT words, KANJIDIC tags each meaning individually with an ISO 639-1
 * code, so the filtering happens per meaning within a group rather than per group.
 */
internal fun KanjiReadingMeaningGroup.inPreferredLanguage(
    preferredLanguage: Locale?
): KanjiReadingMeaningGroup {
    val preferredCode = preferredLanguage?.language?.takeIf { it.isNotEmpty() }
    val meaningsInLanguage = meanings
        .filter { it.iso639LanguageCode == preferredCode }
        .ifEmpty { meanings.filter { it.iso639LanguageCode == FALLBACK_LANGUAGE } }
    return copy(meanings = meaningsInLanguage)
}

private const val FALLBACK_LANGUAGE = "en"
