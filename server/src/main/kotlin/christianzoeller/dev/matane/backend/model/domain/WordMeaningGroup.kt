package christianzoeller.dev.matane.backend.model.domain

data class WordMeaningGroup(
    val meanings: List<String>,
    val iso639LanguageCode: String,
    val field: WordField?,
    val restrictedToKanjiElement: String?,
    val restrictedToReadingElement: String?
)
