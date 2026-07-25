package christianzoeller.dev.matane.backend.datasource

import java.io.InputStream

interface RadicalImportDatasource {
    fun importFromKradfile(fileContent: InputStream)
    fun importFromRadkfile(fileContent: InputStream)
}
