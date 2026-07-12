package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.VocabularyImportDatasource
import christianzoeller.dev.matane.backend.datasource.VocabularyImportDatasourceImpl
import java.io.InputStream

class VocabularyImportRepositoryImpl(
    private val datasource: VocabularyImportDatasource = VocabularyImportDatasourceImpl()
) : VocabularyImportRepository {
    override fun importFromJmdict(xmlContent: InputStream): Result<Unit> =
        runCatching { datasource.importFromJmdict(xmlContent) }
}
