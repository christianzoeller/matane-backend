package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.RadicalDatasource
import christianzoeller.dev.matane.backend.datasource.RadicalDatasourceImpl
import christianzoeller.dev.matane.backend.model.domain.Radical

class RadicalRepositoryImpl(
    private val datasource: RadicalDatasource = RadicalDatasourceImpl()
) : RadicalRepository {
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
