package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.RadicalImportDatasource
import christianzoeller.dev.matane.backend.datasource.RadicalImportDatasourceImpl
import java.io.InputStream

class RadicalImportRepositoryImpl(
    private val datasource: RadicalImportDatasource = RadicalImportDatasourceImpl()
) : RadicalImportRepository {
    override fun importFromKradfile(fileContent: InputStream): Result<Unit> =
        runCatching { datasource.importFromKradfile(fileContent) }

    override fun importFromRadkfile(fileContent: InputStream): Result<Unit> =
        runCatching { datasource.importFromRadkfile(fileContent) }
}
