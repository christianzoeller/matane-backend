package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Word
import christianzoeller.dev.matane.backend.model.domain.WordField
import christianzoeller.dev.matane.backend.model.domain.WordFrequency
import christianzoeller.dev.matane.backend.model.domain.WordFrequencyInNewsGroup
import christianzoeller.dev.matane.backend.model.domain.WordKanjiElement
import christianzoeller.dev.matane.backend.model.domain.WordMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.WordReadingElement

/**
 * Default [VocabularyDatasource] backed by the shared [DictionaryDatabaseProvider].
 */
class VocabularyDatasourceImpl : VocabularyDatasource {
    private val queries = DictionaryDatabaseProvider.database.vocabularyQueries

    override fun searchWords(query: String): List<Word> =
        queries.selectMatchingWordSequenceNumbers(query).executeAsList()
            .mapNotNull(::getWordByJmdictSequenceNumber)

    override fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long
    ): Word? {
        queries.selectWordByJmdictSequenceNumber(jmdictSequenceNumber)
            .executeAsOneOrNull() ?: return null

        val kanjiElements = queries
            .selectKanjiElementsByJmdictSequenceNumber(jmdictSequenceNumber)
            .executeAsList()
            .mapIndexed { index, word ->
                WordKanjiElement(
                    word = word,
                    frequencies = queries
                        .selectKanjiElementFrequencies(jmdictSequenceNumber, index.toLong())
                        .executeAsList()
                        .map { decodeFrequency(it.frequencyType, it.frequencyGroup) }
                )
            }

        val readingElements = queries
            .selectReadingElementsByJmdictSequenceNumber(jmdictSequenceNumber)
            .executeAsList()
            .mapIndexed { index, row ->
                WordReadingElement(
                    reading = row.reading,
                    frequencies = queries
                        .selectReadingElementFrequencies(jmdictSequenceNumber, index.toLong())
                        .executeAsList()
                        .map { decodeFrequency(it.frequencyType, it.frequencyGroup) },
                    restrictedToKanjiElement = row.restrictedToKanjiElement,
                    isIllegalReadingForKanjiElement =
                        row.isIllegalReadingForKanjiElement == 1L
                )
            }

        val meaningGroups = queries
            .selectMeaningGroupsByJmdictSequenceNumber(jmdictSequenceNumber)
            .executeAsList()
            .map { row ->
                WordMeaningGroup(
                    meanings = row.meanings,
                    iso639LanguageCode = row.iso639LanguageCode,
                    field = row.fieldName?.let { WordField.valueOf(it) },
                    restrictedToKanjiElement = row.restrictedToKanjiElement,
                    restrictedToReadingElement = row.restrictedToReadingElement
                )
            }

        return Word(
            jmdictSequenceNumber = jmdictSequenceNumber,
            kanjiElements = kanjiElements,
            readingElements = readingElements,
            meaningGroups = meaningGroups
        )
    }

    private fun decodeFrequency(type: String, group: Long?): WordFrequency = when (type) {
        FREQUENCY_NEWS ->
            WordFrequency.News(WordFrequencyInNewsGroup(group!!.toInt()))

        FREQUENCY_TEN_THOUSAND -> when (group) {
            FREQUENCY_GROUP_FIRST -> WordFrequency.TenThousandWordsCollection.FirstGroup
            FREQUENCY_GROUP_SECOND -> WordFrequency.TenThousandWordsCollection.SecondGroup
            else -> throw unexpectedGroup(type, group)
        }

        FREQUENCY_UNLISTED_COMMON -> when (group) {
            FREQUENCY_GROUP_FIRST -> WordFrequency.UnlistedCommonWord.FirstGroup
            FREQUENCY_GROUP_SECOND -> WordFrequency.UnlistedCommonWord.SecondGroup
            else -> throw unexpectedGroup(type, group)
        }

        FREQUENCY_COMMON_LOANWORD -> when (group) {
            FREQUENCY_GROUP_FIRST -> WordFrequency.CommonLoanword.FirstGroup
            FREQUENCY_GROUP_SECOND -> WordFrequency.CommonLoanword.SecondGroup
            else -> throw unexpectedGroup(type, group)
        }

        else -> WordFrequency.Uncategorized
    }

    private fun unexpectedGroup(type: String, group: Long?): IllegalStateException =
        IllegalStateException("Unexpected frequency group $group for frequency type $type")
}
