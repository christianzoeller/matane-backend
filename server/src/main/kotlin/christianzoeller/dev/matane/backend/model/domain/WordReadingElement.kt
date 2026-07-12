package christianzoeller.dev.matane.backend.model.domain

data class WordReadingElement(
    val reading: String,
    val frequencies: List<WordFrequency>,
    val restrictedToKanjiElement: String?,
    val isIllegalReadingForKanjiElement: Boolean
)
