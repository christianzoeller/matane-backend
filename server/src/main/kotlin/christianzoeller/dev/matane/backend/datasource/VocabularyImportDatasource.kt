package christianzoeller.dev.matane.backend.datasource

import java.io.InputStream

interface VocabularyImportDatasource {
    fun importFromJmdict(xmlContent: InputStream)
}