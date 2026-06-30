package christianzoeller.dev.matane.backend.datasource

import java.io.InputStream

/**
 * Data source for importing kanji from the KANJIDIC2 XML format.
 */
interface KanjiImportDatasource {
    /**
     * Parses the KANJIDIC2 [xmlContent] and stores the contained kanji.
     */
    fun importFromKanjidic(xmlContent: InputStream)
}
