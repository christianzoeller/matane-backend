package christianzoeller.dev.matane.backend.integration

import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.repository.KanjiImportRepository
import christianzoeller.dev.matane.backend.repository.KanjiImportRepositoryImpl
import christianzoeller.dev.matane.backend.repository.KanjiRepository
import christianzoeller.dev.matane.backend.repository.KanjiRepositoryImpl
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KanjiImportTests {
    private fun makeKanjiRepository(): KanjiRepository {
        return KanjiRepositoryImpl()
    }

    private fun makeKanjiImportRepository(): KanjiImportRepository {
        return KanjiImportRepositoryImpl()
    }

    @Test
    fun `basic kanji are imported correctly`() = runTest {
        val kanjiRepository = makeKanjiRepository()
        val kanjiImportRepository = makeKanjiImportRepository()

        val xmlContent = """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE kanjidic2 [
	            <!-- Version 1.6 - April 2008
                ...
                -->
                ...
                <!ELEMENT nanori (#PCDATA)>
            	<!-- 
            	    Japanese readings that are now only associated with names.
            	    -->
            ]>
            <kanjidic2>
            <!-- Entry for Kanji: 檁 -->
            <character>
            <literal>檁</literal>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">リン</reading>
            <reading r_type="ja_kun">けた</reading>
            <meaning>bole of a tree</meaning>
            <meaning>cross-beam</meaning>
            <meaning>combing round the hatches of a ship</meaning>
            </rmgroup>
            </reading_meaning>
            </character>
            </kanjidic2>
        """.trimIndent().byteInputStream()

        kanjiImportRepository.importFromKanjidic(xmlContent)
        val literal = "檁"
        val result = kanjiRepository.getKanjiByLiteral(literal)
        val kanji = result.getOrNull()
        val groups = kanji?.groups
        val group = kanji?.groups?.singleOrNull()

        val meanings = listOf(
            "bole of a tree",
            "cross-beam",
            "combing round the hatches of a ship"
        )
        val onyomi = listOf("リン")
        val kunyomi = listOf("けた")
        assertTrue(result.isSuccess)
        assertNotNull(kanji)
        assertEquals(literal, kanji.literal)
        assertIs<KanjiSubset.Uncategorized>(kanji.subset)
        assertNotNull(groups)
        assertNotNull(group)
        assertEquals(meanings, group.meanings)
        assertEquals(onyomi, group.onyomi)
        assertEquals(kunyomi, group.kunyomi)
        assertTrue(kanji.nanori.isEmpty())
    }

    @Test
    fun `nanori are parsed correctly`() = runTest {
        val kanjiRepository = makeKanjiRepository()
        val kanjiImportRepository = makeKanjiImportRepository()

        val xmlContent = """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE kanjidic2 [
	            <!-- Version 1.6 - April 2008
                ...
                -->
                ...
                <!ELEMENT nanori (#PCDATA)>
            	<!-- 
            	    Japanese readings that are now only associated with names.
            	    -->
            ]>
            <kanjidic2>
            <!-- Entry for Kanji: 笹 -->
            <character>
            <literal>笹</literal>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_kun">ささ</reading>
            <meaning>bamboo grass</meaning>
            <meaning>(kokuji)</meaning>
            </rmgroup>
            <nanori>さ</nanori>
            <nanori>さき</nanori>
            <nanori>しの</nanori>
            <nanori>じね</nanori>
            </reading_meaning>
            </character>
            </kanjidic2>
        """.trimIndent().byteInputStream()

        kanjiImportRepository.importFromKanjidic(xmlContent)
        val literal = "笹"
        val result = kanjiRepository.getKanjiByLiteral(literal)
        val kanji = result.getOrNull()
        val groups = kanji?.groups
        val group = kanji?.groups?.singleOrNull()

        val meanings = listOf(
            "bamboo grass",
            "(kokuji)"
        )
        val kunyomi = listOf("ささ")
        val nanori = listOf(
            "さ",
            "さき",
            "しの",
            "じね"
        )
        assertTrue(result.isSuccess)
        assertNotNull(kanji)
        assertEquals(literal, kanji.literal)
        assertIs<KanjiSubset.Uncategorized>(kanji.subset)
        assertNotNull(groups)
        assertNotNull(group)
        assertEquals(meanings, group.meanings)
        assertTrue(group.onyomi.isEmpty())
        assertEquals(kunyomi, group.kunyomi)
        assertEquals(nanori, kanji.nanori)
    }
}