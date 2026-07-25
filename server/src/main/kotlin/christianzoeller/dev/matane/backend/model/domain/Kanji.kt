package christianzoeller.dev.matane.backend.model.domain

data class Kanji(
    val literal: String,
    val subset: KanjiSubset,
    val groups: List<KanjiReadingMeaningGroup>,
    val nanori: List<String>,
    val strokeCount: Int
) {
    init {
        require(strokeCount > 0)
    }
}
