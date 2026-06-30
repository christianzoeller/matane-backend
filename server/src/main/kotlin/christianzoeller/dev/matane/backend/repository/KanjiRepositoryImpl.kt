package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.KanjiDatasource
import christianzoeller.dev.matane.backend.datasource.KanjiDatasourceImpl
import christianzoeller.dev.matane.backend.model.domain.Kanji

class KanjiRepositoryImpl(
    private val datasource: KanjiDatasource = KanjiDatasourceImpl()
) : KanjiRepository {
    override suspend fun getKanjiByLiteral(literal: String): Result<Kanji?> =
        runCatching { datasource.getKanjiByLiteral(literal) }
}
