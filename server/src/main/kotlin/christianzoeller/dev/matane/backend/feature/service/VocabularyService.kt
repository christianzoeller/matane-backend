package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.SearchResultsResponse
import christianzoeller.dev.matane.backend.feature.model.WordOverviewModel
import christianzoeller.dev.matane.backend.feature.model.WordReadingElementModel
import christianzoeller.dev.matane.backend.feature.model.WordResponse
import christianzoeller.dev.matane.backend.model.domain.Word
import christianzoeller.dev.matane.backend.model.domain.WordMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.WordReadingElement
import christianzoeller.dev.matane.backend.repository.KanjiRepository
import christianzoeller.dev.matane.backend.repository.VocabularyRepository
import java.util.Locale
import java.util.MissingResourceException

/**
 * Service exposing vocabulary to the presentation layer, sourcing it from a
 * [VocabularyRepository] and mapping the domain [Word] onto the API
 * [WordResponse].
 */
class VocabularyService(
    private val repository: VocabularyRepository,
    private val kanjiRepository: KanjiRepository
) {
    internal suspend fun searchWords(
        query: String,
        preferredLanguage: Locale?
    ): Result<SearchResultsResponse> = runCatching {
        val words = repository.searchWords(query).getOrThrow()
        val kanji = query.codePoints().toArray()
            .filter { Character.UnicodeScript.of(it) == Character.UnicodeScript.HAN }
            .distinct()
            .mapNotNull { codePoint ->
                val literal = String(Character.toChars(codePoint))
                kanjiRepository.getKanjiByLiteral(literal).getOrThrow()
                    ?.toOverviewModel(preferredLanguage = preferredLanguage)
            }

        SearchResultsResponse(
            searchTerm = query,
            words = words.map { it.toOverviewModel(preferredLanguage) },
            kanjiContainedInSearch = kanji.ifEmpty { null }
        )
    }

    internal suspend fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long,
        preferredLanguage: Locale?
    ): Result<WordResponse?> =
        repository.getWordByJmdictSequenceNumber(jmdictSequenceNumber)
            .map { word -> word?.toResponse(preferredLanguage) }
}

private fun Word.toOverviewModel(preferredLanguage: Locale?): WordOverviewModel {
    val spellings = kanjiElements.map { it.word }
    val readings = readingElements.map { it.reading }
    val versions = spellings.ifEmpty { readings }

    return WordOverviewModel(
        jmdictSequenceNumber = jmdictSequenceNumber,
        word = versions.first(),
        otherVersions = versions.drop(1).ifEmpty { null },
        readings = readings.takeIf { spellings.isNotEmpty() },
        meanings = meaningGroups.inPreferredLanguage(preferredLanguage).flatMap { it.meanings }
    )
}

private fun Word.toResponse(preferredLanguage: Locale?): WordResponse = WordResponse(
    jmdictSequenceNumber = jmdictSequenceNumber,
    kanjiElements = kanjiElements.map { it.word }.ifEmpty { null },
    readingElements = readingElements.map { it.toModel() },
    meaningGroups = meaningGroups.inPreferredLanguage(preferredLanguage),
    commonWord = kanjiElements.any { it.frequencies.isNotEmpty() } ||
            readingElements.any { it.frequencies.isNotEmpty() }
)

/**
 * Keeps only the meaning groups in the user's most preferred language, falling
 * back to [FALLBACK_LANGUAGE] when that language is unavailable (or unknown).
 * Meanings in any other language the user might accept are intentionally
 * dropped so a single, coherent language is presented.
 */
private fun List<WordMeaningGroup>.inPreferredLanguage(
    preferredLanguage: Locale?
): List<WordMeaningGroup> {
    val preferredCode = preferredLanguage?.toIso639LanguageCode()
    return filter { it.iso639LanguageCode == preferredCode }
        .ifEmpty { filter { it.iso639LanguageCode == FALLBACK_LANGUAGE } }
}

/**
 * JMDICT identifies gloss languages with ISO 639-2/B codes, whereas [Locale]
 * yields the ISO 639-2/T variant. The two coincide for most languages but
 * differ for a handful, which [BIBLIOGRAPHIC_LANGUAGE_CODES] translates.
 */
private fun Locale.toIso639LanguageCode(): String? {
    val terminologicalCode = try {
        isO3Language
    } catch (_: MissingResourceException) {
        return null
    }

    if (terminologicalCode.isEmpty()) return null

    return BIBLIOGRAPHIC_LANGUAGE_CODES[terminologicalCode] ?: terminologicalCode
}

private const val FALLBACK_LANGUAGE = "eng"

private val BIBLIOGRAPHIC_LANGUAGE_CODES = mapOf(
    "sqi" to "alb",
    "hye" to "arm",
    "eus" to "baq",
    "mya" to "bur",
    "zho" to "chi",
    "ces" to "cze",
    "nld" to "dut",
    "fra" to "fre",
    "kat" to "geo",
    "deu" to "ger",
    "ell" to "gre",
    "isl" to "ice",
    "mkd" to "mac",
    "mri" to "mao",
    "msa" to "may",
    "fas" to "per",
    "ron" to "rum",
    "slk" to "slo",
    "bod" to "tib",
    "cym" to "wel"
)

private fun WordReadingElement.toModel(): WordReadingElementModel = WordReadingElementModel(
    reading = reading,
    restrictedToKanjiElement = restrictedToKanjiElement,
    isIllegalReadingForKanjiElement = isIllegalReadingForKanjiElement
)
