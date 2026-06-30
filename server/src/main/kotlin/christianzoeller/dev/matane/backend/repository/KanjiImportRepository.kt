package christianzoeller.dev.matane.backend.repository

import java.io.InputStream

interface KanjiImportRepository {
    /**
     * Imports data from the KANJIDIC2 XML file and stores it persistently.
     *
     * @param xmlContent The content of the KANJIDIC2 XML file, supporting
     * streaming the data.
     *
     * @return Whether importing was successful or not.
     */
    fun importFromKanjidic(xmlContent: InputStream): Result<Unit>
}