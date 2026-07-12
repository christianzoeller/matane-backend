package christianzoeller.dev.matane.backend.model.domain

data class WordKanjiElement(
    val word: String,
    val frequencies: List<WordFrequency>
)