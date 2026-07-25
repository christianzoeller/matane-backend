package christianzoeller.dev.matane.backend.repository

import java.io.InputStream

interface RadicalImportRepository {
    fun importFromKradfile(fileContent: InputStream): Result<Unit>
    fun importFromRadkfile(fileContent: InputStream): Result<Unit>
}
