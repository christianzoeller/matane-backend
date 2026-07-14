package christianzoeller.dev.matane.backend.model.domain

data class KanjiReadingMeaningGroup(
    val meanings: List<KanjiMeaning>,
    val onyomi: List<String>,
    val kunyomi: List<String>
) {
    init {
        require(
            meanings.isNotEmpty() ||
                    onyomi.isNotEmpty() ||
                    kunyomi.isNotEmpty()
        )
    }
}
