package christianzoeller.dev.matane.backend.model.domain

data class Kanji(
    val literal: String,
    val subset: KanjiSubset,
    val groups: List<KanjiReadingMeaningGroup>,
    val nanori: List<String>,
    val strokeCount: Int,
    val frequencyRanking: Int? = null
) {
    init {
        require(strokeCount > 0)

        frequencyRanking?.let {
            require(it > 0)
        }
    }
}
