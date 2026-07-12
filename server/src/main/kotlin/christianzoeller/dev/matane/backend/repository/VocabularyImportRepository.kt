package christianzoeller.dev.matane.backend.repository

import java.io.InputStream

interface VocabularyImportRepository {
    /**
     * Imports data from the JMDICT XML file and stores it persistently.
     *
     * @param xmlContent The content of the JMDICT XML file, supporting
     * streaming the data.
     *
     * @return Whether importing was successful or not.
     */
    fun importFromJmdict(xmlContent: InputStream): Result<Unit>
}