package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.KanjiResponse
import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.repository.KanjiRepository
import java.util.Locale

/**
 * Service exposing kanji to the presentation layer, sourcing them from a
 * [KanjiRepository] and mapping the domain [Kanji] onto the API [KanjiResponse].
 */
class KanjiService(
    private val repository: KanjiRepository
) {
    internal suspend fun getKanjiByLiteral(
        literal: String,
        preferredLanguage: Locale?
    ): Result<KanjiResponse?> =
        repository.getKanjiByLiteral(literal)
            .map { it?.toResponse(preferredLanguage) }
}

private fun Kanji.toResponse(preferredLanguage: Locale?): KanjiResponse = KanjiResponse(
    literal = literal,
    strokeCount = strokeCount,
    taughtInGrade = (subset as? KanjiSubset.Kyouiku)?.taughtInGrade?.grade,
    isJouyou = subset is KanjiSubset.Jouyou,
    isJinmeiyou = subset is KanjiSubset.Jinmeiyou,
    isJouyouVariant = (subset as? KanjiSubset.Jinmeiyou)?.isJouyouKanjiVariant == true,
    groups = groups.map { it.inPreferredLanguage(preferredLanguage) },
    nanori = nanori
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
private fun KanjiReadingMeaningGroup.inPreferredLanguage(
    preferredLanguage: Locale?
): KanjiReadingMeaningGroup {
    val preferredCode = preferredLanguage?.language?.takeIf { it.isNotEmpty() }
    val meaningsInLanguage = meanings
        .filter { it.iso639LanguageCode == preferredCode }
        .ifEmpty { meanings.filter { it.iso639LanguageCode == FALLBACK_LANGUAGE } }
    return copy(meanings = meaningsInLanguage)
}

private const val FALLBACK_LANGUAGE = "en"
