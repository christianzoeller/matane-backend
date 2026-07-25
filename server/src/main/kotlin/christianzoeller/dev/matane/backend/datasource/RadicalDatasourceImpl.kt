package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Radical

class RadicalDatasourceImpl : RadicalDatasource {
    private val radicalQueries = DictionaryDatabaseProvider.database.radicalQueries
    private val kanjiQueries = DictionaryDatabaseProvider.database.kanjiQueries

    override suspend fun getRadicalByLiteral(literal: String): Radical? {
        val row = radicalQueries.selectRadicalByLiteral(literal).executeAsOneOrNull() ?: return null
        return Radical(
            literal = row.literal,
            strokeCount = row.strokeCount.toInt(),
            numberOfKanji = row.numberOfKanji.toInt(),
            // The kanji stroke counts are not stored on the radical; they are
            // resolved from the kanji table on demand. A referenced kanji that
            // has no entry there points at inconsistent import data, so we fail
            // loudly rather than silently substituting a placeholder count.
            kanjiWithStrokeCounts = row.kanjiLiterals.associateWith { kanjiLiteral ->
                val strokeCount = kanjiQueries
                    .selectStrokeCountByLiteral(kanjiLiteral)
                    .executeAsOneOrNull()
                requireNotNull(strokeCount) {
                    "Radical '${row.literal}' references kanji '$kanjiLiteral', " +
                        "which has no entry in the kanji table"
                }.toInt()
            }
        )
    }

    override suspend fun getRadicalsForKanjiByLiteral(kanji: String): List<Radical>? {
        TODO("Not yet implemented")
    }
}
