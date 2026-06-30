package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.KanjiImportDatasource
import christianzoeller.dev.matane.backend.datasource.KanjiImportDatasourceImpl
import java.io.InputStream

class KanjiImportRepositoryImpl(
    private val datasource: KanjiImportDatasource = KanjiImportDatasourceImpl()
) : KanjiImportRepository {
    override fun importFromKanjidic(xmlContent: InputStream): Result<Unit> =
        runCatching { datasource.importFromKanjidic(xmlContent) }
}
