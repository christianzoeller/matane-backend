package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.model.domain.Radical

interface RadicalRepository {
    suspend fun getRadicals(limit: Int, offset: Int): Result<List<Radical>>

    suspend fun getNumberOfRadicals(): Result<Int>

    suspend fun getKanjiContainingRadicals(literals: List<String>): Result<List<String>>

    suspend fun getRadicalByLiteral(
        literal: String
    ): Result<Radical?>

    suspend fun getRadicalsForKanjiByLiteral(
        kanji: String
    ): Result<List<Radical>?>
}
