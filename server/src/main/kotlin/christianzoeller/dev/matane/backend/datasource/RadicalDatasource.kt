package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Radical

interface RadicalDatasource {
    suspend fun getRadicalByLiteral(
        literal: String
    ): Radical?

    suspend fun getRadicalsForKanjiByLiteral(
        kanji: String
    ): List<Radical>?
}
