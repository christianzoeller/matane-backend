package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Radical

interface RadicalDatasource {
    suspend fun getRadicals(limit: Int, offset: Int): List<Radical>

    suspend fun getNumberOfRadicals(): Int

    suspend fun getKanjiContainingRadicals(literals: List<String>): List<String>

    suspend fun getRadicalByLiteral(
        literal: String
    ): Radical?

    suspend fun getRadicalsForKanjiByLiteral(
        kanji: String
    ): List<Radical>?
}
