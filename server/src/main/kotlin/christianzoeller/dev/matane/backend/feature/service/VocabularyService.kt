package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.WordReadingElementModel
import christianzoeller.dev.matane.backend.feature.model.WordResponse
import christianzoeller.dev.matane.backend.model.domain.Word
import christianzoeller.dev.matane.backend.model.domain.WordReadingElement
import christianzoeller.dev.matane.backend.repository.VocabularyRepository

/**
 * Service exposing vocabulary to the presentation layer, sourcing it from a
 * [VocabularyRepository] and mapping the domain [Word] onto the API
 * [WordResponse].
 */
class VocabularyService(
    private val repository: VocabularyRepository
) {
    internal suspend fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long
    ): Result<WordResponse?> =
        repository.getWordByJmdictSequenceNumber(jmdictSequenceNumber)
            .map { it?.toResponse() }
}

private fun Word.toResponse(): WordResponse = WordResponse(
    jmdictSequenceNumber = jmdictSequenceNumber,
    kanjiElements = kanjiElements.map { it.word }.ifEmpty { null },
    readingElements = readingElements.map { it.toModel() },
    meaningGroups = meaningGroups,
    commonWord = kanjiElements.any { it.frequencies.isNotEmpty() } ||
            readingElements.any { it.frequencies.isNotEmpty() }
)

private fun WordReadingElement.toModel(): WordReadingElementModel = WordReadingElementModel(
    reading = reading,
    restrictedToKanjiElement = restrictedToKanjiElement,
    isIllegalReadingForKanjiElement = isIllegalReadingForKanjiElement
)
