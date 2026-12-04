package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.KanjiListResponse
import christianzoeller.dev.matane.backend.feature.model.KanjiOverviewModel
import christianzoeller.dev.matane.backend.feature.model.KanjiResponse
import christianzoeller.dev.matane.backend.feature.model.PaginationModel
import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.repository.KanjiRepository
import java.text.MessageFormat
import java.util.Locale
import java.util.ResourceBundle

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

    internal suspend fun getKanjiTaughtInSchool(
        limit: Int,
        offset: Int,
        preferredLanguages: List<Locale>
    ): Result<KanjiListResponse> = runCatching {
        val kanji = repository.getKanjiTaughtInSchool(amount = limit, offset = offset)
            .getOrThrow()
        val totalRecords = repository.getNumberOfKanjiTaughtInSchool().getOrThrow()
        val messages = applicationMessages(preferredLanguages)
        kanjiListResponse(limit, offset, totalRecords, kanji.map {
            it.toOverviewModel(context = it.subset.listContext(messages))
        })
    }

    internal suspend fun getMostFrequentKanji(limit: Int, offset: Int): Result<KanjiListResponse> = runCatching {
        val kanji = repository.getMostFrequentKanji(limit, offset).getOrThrow()
        val totalRecords = repository.getNumberOfMostFrequentKanji().getOrThrow()
        kanjiListResponse(limit, offset, totalRecords, kanji.map {
            it.toOverviewModel(context = "# ${requireNotNull(it.frequencyRanking)}")
        })
    }

    internal suspend fun getJinmeiyouKanji(
        limit: Int,
        offset: Int,
        preferredLanguages: List<Locale>
    ): Result<KanjiListResponse> = runCatching {
        val kanji = repository.getJinmeiyouKanji(limit, offset).getOrThrow()
        val totalRecords = repository.getNumberOfJinmeiyouKanji().getOrThrow()
        val messages = applicationMessages(preferredLanguages)
        kanjiListResponse(limit, offset, totalRecords, kanji.map {
            it.toOverviewModel(context = it.subset.listContext(messages))
        })
    }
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

private fun kanjiListResponse(
    limit: Int,
    offset: Int,
    totalRecords: Int,
    kanji: List<KanjiOverviewModel>
): KanjiListResponse = KanjiListResponse(
    pagination = PaginationModel(
        currentOffset = offset,
        limit = limit,
        nextOffset = (offset.toLong() + limit).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        totalRecords = totalRecords
    ),
    kanji = kanji
)

private fun Kanji.toOverviewModel(context: String?): KanjiOverviewModel = KanjiOverviewModel(
    literal = literal,
    meanings = groups.flatMap { group ->
        group.inPreferredLanguage(null).meanings.map { it.meaning }
    },
    context = context
)

private val applicationMessagesControl =
    ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES)

private fun applicationMessages(preferredLanguages: List<Locale>): ResourceBundle =
    preferredLanguages.asSequence()
        .filter { it.language.isNotEmpty() }
        .map { locale -> locale to ResourceBundle.getBundle("messages", locale, applicationMessagesControl) }
        .firstOrNull { (locale, messages) -> locale.language == "en" || messages.locale != Locale.ROOT }
        ?.second
        ?: ResourceBundle.getBundle("messages", Locale.ROOT, applicationMessagesControl)

private fun KanjiSubset.listContext(messages: ResourceBundle): String? = when (this) {
    is KanjiSubset.Kyouiku -> MessageFormat(messages.getString("kanji.school.grade"), messages.locale)
        .format(arrayOf(taughtInGrade.grade))
    KanjiSubset.Jouyou -> messages.getString("kanji.school.juniorHigh")
    is KanjiSubset.Jinmeiyou ->
        if (isJouyouKanjiVariant) messages.getString("kanji.jinmeiyou.jouyouVariant") else null
    else -> null
}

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
