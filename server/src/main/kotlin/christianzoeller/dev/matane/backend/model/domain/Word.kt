package christianzoeller.dev.matane.backend.model.domain

data class Word(
    val jmdictSequenceNumber: Long,
    val kanjiElements: List<WordKanjiElement>,
    val readingElements: List<WordReadingElement>,
    val meaningGroups: List<WordMeaningGroup>
) {
    init {
        require(readingElements.isNotEmpty())
        require(meaningGroups.isNotEmpty())
    }
}


