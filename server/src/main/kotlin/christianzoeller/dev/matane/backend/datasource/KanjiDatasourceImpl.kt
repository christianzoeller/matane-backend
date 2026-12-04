package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.db.Kanji as KanjiRow
import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.model.domain.KyouikuGrade

/**
 * Default [KanjiDatasource] backed by the shared [DictionaryDatabaseProvider].
 */
class KanjiDatasourceImpl : KanjiDatasource {
    private val queries = DictionaryDatabaseProvider.database.kanjiQueries

    override fun getKanjiByLiteral(literal: String): Kanji? =
        queries.selectKanjiByLiteral(literal).executeAsOneOrNull()?.let(::toKanji)

    override fun getKanjiTaughtInSchool(amount: Int, offset: Int): List<Kanji> =
        queries.selectKanjiTaughtInSchool(
            kyouikuSubsetType = SUBSET_KYOUIKU,
            jouyouSubsetType = SUBSET_JOUYOU,
            amount = amount.toLong(),
            offset = offset.toLong()
        ).executeAsList().map(::toKanji)

    override fun getNumberOfKanjiTaughtInSchool(): Int =
        queries.countKanjiTaughtInSchool(
            kyouikuSubsetType = SUBSET_KYOUIKU,
            jouyouSubsetType = SUBSET_JOUYOU
        ).executeAsOne().toInt()

    override fun getJinmeiyouKanji(amount: Int, offset: Int): List<Kanji> =
        queries.selectJinmeiyouKanji(
            subsetType = SUBSET_JINMEIYOU,
            amount = amount.toLong(),
            offset = offset.toLong()
        ).executeAsList().map(::toKanji)

    override fun getNumberOfJinmeiyouKanji(): Int =
        queries.countJinmeiyouKanji(SUBSET_JINMEIYOU).executeAsOne().toInt()

    override fun getMostFrequentKanji(amount: Int, offset: Int): List<Kanji> =
        queries.selectMostFrequentKanji(
            amount = amount.toLong(),
            offset = offset.toLong(),
            mapper = ::KanjiRow
        ).executeAsList().map(::toKanji)

    override fun getNumberOfMostFrequentKanji(): Int =
        queries.countMostFrequentKanji().executeAsOne().toInt()

    private fun toKanji(row: KanjiRow): Kanji {
        val groups = queries.selectGroupsByLiteral(row.literal).executeAsList().map { groupRow ->
            KanjiReadingMeaningGroup(
                meanings = groupRow.meanings,
                onyomi = groupRow.onyomi,
                kunyomi = groupRow.kunyomi
            )
        }

        return Kanji(
            literal = row.literal,
            subset = decodeSubset(row.subsetType, row.kyouikuGrade, row.jinmeiyouIsJouyouVariant),
            groups = groups,
            nanori = row.nanori,
            strokeCount = row.strokeCount.toInt(),
            frequencyRanking = row.frequencyRanking?.toInt()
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
