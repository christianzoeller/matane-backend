package christianzoeller.dev.matane.backend.model.domain

sealed interface KanjiSubset {
    data class Kyouiku(val taughtInGrade: KyouikuGrade) : KanjiSubset
    data object Jouyou : KanjiSubset
    data class Jinmeiyou(val isJouyouKanjiVariant: Boolean) : KanjiSubset
    data object Uncategorized : KanjiSubset
}

