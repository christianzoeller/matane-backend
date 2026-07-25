package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.model.domain.Radical

interface RadicalRepository {
    suspend fun getRadicalByLiteral(
        literal: String
    ): Result<Radical?>

    suspend fun getRadicalsForKanjiByLiteral(
        kanji: String
    ): Result<List<Radical>?>
}
