package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.db.Radical as RadicalRow
import christianzoeller.dev.matane.backend.model.domain.Radical

class RadicalDatasourceImpl : RadicalDatasource {
    private val radicalQueries = DictionaryDatabaseProvider.database.radicalQueries
    private val kanjiQueries = DictionaryDatabaseProvider.database.kanjiQueries

    override suspend fun getRadicals(limit: Int, offset: Int): List<Radical> =
        radicalQueries.selectRadicals(limit.toLong(), offset.toLong()).executeAsList().map { row ->
            // The list can include radicals whose kanji records were only partially imported.
            val strokeCounts = row.kanjiLiterals.mapNotNull { literal ->
                getStrokeCount(literal)?.let { literal to it }
            }.toMap()
            row.toRadical(strokeCounts)
        }

    override suspend fun getNumberOfRadicals(): Int =
        radicalQueries.countRadicals().executeAsOne().toInt()

    override suspend fun getKanjiContainingRadicals(literals: List<String>): List<String> {
        val matchingKanji = literals.distinct().map { literal ->
            radicalQueries.selectRadicalByLiteral(literal).executeAsOneOrNull()
                ?.kanjiLiterals?.toSet() ?: return emptyList()
        }.reduceOrNull { matches, kanji -> matches intersect kanji }.orEmpty()

        return if (matchingKanji.isEmpty()) emptyList()
        else kanjiQueries.selectSortedKanjiLiterals(matchingKanji).executeAsList()
    }

    override suspend fun getRadicalByLiteral(literal: String): Radical? =
        radicalQueries.selectRadicalByLiteral(literal).executeAsOneOrNull()?.let { row ->
            require(row.kanjiLiterals.isNotEmpty())
            row.toRadical(row.kanjiLiterals.associateWith { kanjiLiteral ->
                requireNotNull(getStrokeCount(kanjiLiteral)) {
                    "Radical '${row.literal}' references kanji '$kanjiLiteral', " +
                        "which has no entry in the kanji table"
                }
            })
        }

    private fun getStrokeCount(literal: String): Int? =
        kanjiQueries.selectStrokeCountByLiteral(literal).executeAsOneOrNull()?.toInt()

    private fun RadicalRow.toRadical(strokeCounts: Map<String, Int>): Radical = Radical(
        literal = literal,
        strokeCount = strokeCount.toInt(),
        numberOfKanji = numberOfKanji.toInt(),
        kanjiWithStrokeCounts = strokeCounts
    )

    override suspend fun getRadicalsForKanjiByLiteral(kanji: String): List<Radical>? {
        TODO("Not yet implemented")
    }
}
