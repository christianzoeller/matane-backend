package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.RadicalDatasource
import christianzoeller.dev.matane.backend.datasource.RadicalDatasourceImpl
import christianzoeller.dev.matane.backend.model.domain.Radical

class RadicalRepositoryImpl(
    private val datasource: RadicalDatasource = RadicalDatasourceImpl()
) : RadicalRepository {
    override suspend fun getRadicals(limit: Int, offset: Int): Result<List<Radical>> =
        runCatching { datasource.getRadicals(limit, offset) }

    override suspend fun getNumberOfRadicals(): Result<Int> =
        runCatching { datasource.getNumberOfRadicals() }

    override suspend fun getKanjiContainingRadicals(literals: List<String>): Result<List<String>> =
        runCatching { datasource.getKanjiContainingRadicals(literals) }

    override suspend fun getRadicalByLiteral(
        literal: String
    ): Result<Radical?> =
        runCatching { datasource.getRadicalByLiteral(literal) }

    override suspend fun getRadicalsForKanjiByLiteral(
        kanji: String
    ): Result<List<Radical>?> {
        TODO("Not yet implemented")
    }
}
