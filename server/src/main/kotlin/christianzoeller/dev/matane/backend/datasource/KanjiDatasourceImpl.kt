package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.model.domain.KyouikuGrade

/**
 * Default [KanjiDatasource] backed by the shared [DictionaryDatabaseProvider].
 */
class KanjiDatasourceImpl : KanjiDatasource {
    private val queries = DictionaryDatabaseProvider.database.kanjiQueries

    override fun getKanjiByLiteral(literal: String): Kanji? {
        val row = queries.selectKanjiByLiteral(literal).executeAsOneOrNull() ?: return null
        val subset = decodeSubset(row.subsetType, row.kyouikuGrade, row.jinmeiyouIsJouyouVariant)
        val nanori = row.nanori

        val groups = queries.selectGroupsByLiteral(literal).executeAsList().map { groupRow ->
            KanjiReadingMeaningGroup(
                meanings = groupRow.meanings,
                onyomi = groupRow.onyomi,
                kunyomi = groupRow.kunyomi
            )
        }

        return Kanji(
            literal = literal,
            subset = subset,
            groups = groups,
            nanori = nanori,
            strokeCount = row.strokeCount.toInt()
        )
    }

    private fun decodeSubset(
        subsetType: String,
        kyouikuGrade: Long?,
        jinmeiyouIsJouyouVariant: Long?
    ): KanjiSubset = when (subsetType) {
        SUBSET_KYOUIKU -> KanjiSubset.Kyouiku(KyouikuGrade(kyouikuGrade!!.toInt()))
        SUBSET_JOUYOU -> KanjiSubset.Jouyou
        SUBSET_JINMEIYOU -> KanjiSubset.Jinmeiyou(jinmeiyouIsJouyouVariant == 1L)
        else -> KanjiSubset.Uncategorized
    }
}
