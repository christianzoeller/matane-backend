package christianzoeller.dev.matane.backend.model.domain

data class Radical(
    val literal: String,
    val strokeCount: Int,
    val numberOfKanji: Int,
    val kanjiWithStrokeCounts: Map<String, Int>
) {
    init {
        require(strokeCount > 0)
        require(numberOfKanji > 0)
        require(kanjiWithStrokeCounts.isNotEmpty())
    }
}
