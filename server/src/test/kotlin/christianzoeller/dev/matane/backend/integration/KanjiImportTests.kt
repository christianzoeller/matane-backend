package christianzoeller.dev.matane.backend.integration

import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiMeaning
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.model.domain.KyouikuGrade
import christianzoeller.dev.matane.backend.repository.KanjiImportRepository
import christianzoeller.dev.matane.backend.repository.KanjiImportRepositoryImpl
import christianzoeller.dev.matane.backend.repository.KanjiRepository
import christianzoeller.dev.matane.backend.repository.KanjiRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.io.InputStream
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KanjiImportTests {
    private fun makeKanjiRepository(): KanjiRepository {
        return KanjiRepositoryImpl()
    }

    private fun makeKanjiImportRepository(): KanjiImportRepository {
        return KanjiImportRepositoryImpl()
    }

    @ParameterizedTest
    @MethodSource("getKanjidicAndParsedKanjiPairs")
    fun `kanji are correctly parsed from KANJIDIC`(
        characterXmlContent: String,
        expectedKanji: Kanji
    ) = runTest {
        val kanjiRepository = makeKanjiRepository()
        val kanjiImportRepository = makeKanjiImportRepository()

        val xmlContent = makeKanjidicXmlForCharacterTag(characterXmlContent)
        val parsingResult = kanjiImportRepository.importFromKanjidic(xmlContent)
        val lookupResult = kanjiRepository.getKanjiByLiteral(expectedKanji.literal)
        val actualKanji = lookupResult.getOrNull()

        assertTrue(parsingResult.isSuccess)
        assertTrue(lookupResult.isSuccess)
        assertNotNull(actualKanji)
        assertEquals(
            expected = expectedKanji,
            actual = actualKanji
        )
    }

    @ParameterizedTest
    @MethodSource("getInvalidKanjidicEntries")
    fun `invalid KANJIDIC entries are rejected`(
        characterXmlContent: String,
        literal: String
    ) = runTest {
        val kanjiRepository = makeKanjiRepository()
        val kanjiImportRepository = makeKanjiImportRepository()

        val xmlContent = makeKanjidicXmlForCharacterTag(characterXmlContent)
        val parsingResult = kanjiImportRepository.importFromKanjidic(xmlContent)
        val lookupResult = kanjiRepository.getKanjiByLiteral(literal)
        val kanji = lookupResult.getOrThrow()

        assertTrue(parsingResult.isFailure)
        assertTrue(lookupResult.isSuccess)
        assertNull(kanji)
    }

    private fun makeKanjidicXmlForCharacterTag(
        characterXmlContent: String
    ): InputStream {
        val xmlContent = kanjidicXmlStart
            .plus("\n$characterXmlContent")
            .plus("\n$kanjidicXmlEnd")
        return xmlContent.byteInputStream()
    }

    companion object {
        @JvmStatic
        private fun getKanjidicAndParsedKanjiPairs(): List<Arguments> {
            return listOf(
                Arguments.argumentSet(
                    "basic kanji",
                    basicKanjiXmlContent,
                    basicKanji
                ),
                Arguments.argumentSet(
                    "kanji with nanori",
                    kanjiWithNanoriXmlContent,
                    kanjiWithNanori
                ),
                Arguments.argumentSet(
                    "kanji with category",
                    kanjiWithCategoryXmlContent,
                    kanjiWithCategory
                ),
                Arguments.argumentSet(
                    "kanji with grade",
                    kanjiWithGradeXmlContent,
                    kanjiWithGrade
                ),
                Arguments.argumentSet(
                    "kanji with meanings in multiple languages",
                    kanjiWithMeaningsInMultipleLanguagesXmlContent,
                    kanjiWithMeaningsInMultipleLanguages
                ),
                Arguments.argumentSet(
                    "kanji with multiple stroke counts",
                    kanjiWithMultipleStrokeCountsXmlContent,
                    kanjiWithMultipleStrokeCounts
                )
            )
        }

        @JvmStatic
        private fun getInvalidKanjidicEntries(): List<Arguments> {
            return listOf(
                Arguments.argumentSet(
                    "invalid XML",
                    invalidXmlXmlContent,
                    "形"
                ),
                Arguments.argumentSet(
                    "missing literal",
                    missingLiteralXmlContent,
                    "衆"
                ),
                Arguments.argumentSet(
                    "missing reading meaning",
                    missingReadingMeaningXmlContent,
                    "無"
                ),
                Arguments.argumentSet(
                    "missing stroke count",
                    missingStrokeCountXmlContent,
                    "尻"
                ),
                Arguments.argumentSet(
                    "negative frequency",
                    negativeFrequencyXmlContent,
                    "好"
                )
            )
        }

        // region Valid input
        private val basicKanjiXmlContent = """
            <!-- Entry for Kanji: 檁 -->
            <character>
            <literal>檁</literal>
            <misc>
            <stroke_count>17</stroke_count>
            </misc>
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
        """.trimIndent()

        private val basicKanji = Kanji(
            literal = "檁",
            subset = KanjiSubset.Uncategorized,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "bole of a tree",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "cross-beam",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "combing round the hatches of a ship",
                            iso639LanguageCode = "en"
                        )
                    ),
                    onyomi = listOf("リン"),
                    kunyomi = listOf("けた")
                )
            ),
            nanori = emptyList(),
            strokeCount = 17
        )

        private val kanjiWithNanoriXmlContent = """
            <!-- Entry for Kanji: 笹 -->
            <character>
            <literal>笹</literal>
            <misc>
            <stroke_count>11</stroke_count>
            </misc>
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
        """.trimIndent()

        private val kanjiWithNanori = Kanji(
            literal = "笹",
            subset = KanjiSubset.Uncategorized,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "bamboo grass",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "(kokuji)",
                            iso639LanguageCode = "en"
                        )
                    ),
                    onyomi = emptyList(),
                    kunyomi = listOf("ささ")
                )
            ),
            nanori = listOf(
                "さ",
                "さき",
                "しの",
                "じね"
            ),
            strokeCount = 11
        )

        private val kanjiWithCategoryXmlContent = """
            <!-- Entry for Kanji: 帝 -->
            <character>
            <literal>帝</literal>
            <misc>
            <grade>8</grade>
            <stroke_count>9</stroke_count>
            <freq>1276</freq>
            <jlpt>1</jlpt>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">テイ</reading>
            <reading r_type="ja_kun">みかど</reading>
            <meaning>sovereign</meaning>
            <meaning>the emperor</meaning>
            <meaning>god</meaning>
            <meaning>creator</meaning>
            </rmgroup>
            </reading_meaning>
            </character>
        """.trimIndent()

        private val kanjiWithCategory = Kanji(
            literal = "帝",
            subset = KanjiSubset.Jouyou,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "sovereign",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "the emperor",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "god",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "creator",
                            iso639LanguageCode = "en"
                        )
                    ),
                    onyomi = listOf("テイ"),
                    kunyomi = listOf("みかど")
                )
            ),
            nanori = emptyList(),
            strokeCount = 9,
            frequencyRanking = 1276
        )

        private val kanjiWithGradeXmlContent = """
            <!-- Entry for Kanji: 好 -->
            <character>
            <literal>好</literal>
            <misc>
            <grade>4</grade>
            <stroke_count>6</stroke_count>
            <freq>423</freq>
            <jlpt>3</jlpt>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">コウ</reading>
            <reading r_type="ja_kun">この.む</reading>
            <reading r_type="ja_kun">す.く</reading>
            <reading r_type="ja_kun">よ.い</reading>
            <reading r_type="ja_kun">い.い</reading>
            <meaning>fond</meaning>
            <meaning>pleasing</meaning>
            <meaning>like something</meaning>
            </rmgroup>
            <nanori>こ</nanori>
            <nanori>たか</nanori>
            <nanori>とし</nanori>
            <nanori>よし</nanori>
            </reading_meaning>
            </character>
        """.trimIndent()

        private val kanjiWithGrade = Kanji(
            literal = "好",
            subset = KanjiSubset.Kyouiku(KyouikuGrade(4)),
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "fond",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "pleasing",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "like something",
                            iso639LanguageCode = "en"
                        )
                    ),
                    onyomi = listOf("コウ"),
                    kunyomi = listOf(
                        "この.む",
                        "す.く",
                        "よ.い",
                        "い.い"
                    )
                )
            ),
            nanori = listOf(
                "こ",
                "たか",
                "とし",
                "よし"
            ),
            strokeCount = 6,
            frequencyRanking = 423
        )

        private val kanjiWithMultipleStrokeCountsXmlContent = """
            <!-- Entry for Kanji: 芯 -->
            <character>
            <literal>芯</literal>
            <misc>
            <grade>8</grade>
            <stroke_count>7</stroke_count>
            <stroke_count>8</stroke_count>
            <freq>2202</freq>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="pinyin">xin1</reading>
            <reading r_type="pinyin">xin4</reading>
            <reading r_type="korean_r">sim</reading>
            <reading r_type="korean_h">심</reading>
            <reading r_type="vietnam">Tâm</reading>
            <reading r_type="ja_on">シン</reading>
            <meaning>wick</meaning>
            <meaning m_lang="es">interior</meaning>
            <meaning m_lang="es">entrañas (cuerpo</meaning>
            <meaning m_lang="es">cosa)</meaning>
            </rmgroup>
            </reading_meaning>
            </character>
        """.trimIndent()

        private val kanjiWithMultipleStrokeCounts = Kanji(
            literal = "芯",
            subset = KanjiSubset.Jouyou,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "wick",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "interior",
                            iso639LanguageCode = "es"
                        ),
                        KanjiMeaning(
                            meaning = "entrañas (cuerpo",
                            iso639LanguageCode = "es"
                        ),
                        KanjiMeaning(
                            meaning = "cosa)",
                            iso639LanguageCode = "es"
                        )
                    ),
                    onyomi = listOf("シン"),
                    kunyomi = emptyList()
                )
            ),
            nanori = emptyList(),
            strokeCount = 7,
            frequencyRanking = 2202
        )
        // endregion

        // region Multiple languages
        private val kanjiWithMeaningsInMultipleLanguagesXmlContent = """
            <!-- Entry for Kanji: 髪 -->
            <character>
            <literal>髪</literal>
            <misc>
            <grade>8</grade>
            <stroke_count>14</stroke_count>
            <variant var_type="jis208">1-81-91</variant>
            <freq>1474</freq>
            <jlpt>2</jlpt>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">ハツ</reading>
            <reading r_type="ja_kun">かみ</reading>
            <meaning>hair of the head</meaning>
            <meaning m_lang="fr">cheveux</meaning>
            <meaning m_lang="es">pelo</meaning>
            <meaning m_lang="es">cabello</meaning>
            <meaning m_lang="pt">cabelo da cabeça</meaning>
            </rmgroup>
            <nanori>がた</nanori>
            <nanori>ひげ</nanori>
            </reading_meaning>
            </character>
        """.trimIndent()

        private val kanjiWithMeaningsInMultipleLanguages = Kanji(
            literal = "髪",
            subset = KanjiSubset.Jouyou,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "hair of the head",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "cheveux",
                            iso639LanguageCode = "fr"
                        ),
                        KanjiMeaning(
                            meaning = "pelo",
                            iso639LanguageCode = "es"
                        ),
                        KanjiMeaning(
                            meaning = "cabello",
                            iso639LanguageCode = "es"
                        ),
                        KanjiMeaning(
                            meaning = "cabelo da cabeça",
                            iso639LanguageCode = "pt"
                        ),
                    ),
                    onyomi = listOf("ハツ"),
                    kunyomi = listOf("かみ")
                )
            ),
            nanori = listOf("がた", "ひげ"),
            strokeCount = 14,
            frequencyRanking = 1474
        )
        // endregion

        // region Invalid input
        private val invalidXmlXmlContent = """
            <!-- Entry for Kanji: 形 -->
            <character>
            <literal>形</literal>
            <misc>
            <grade>2</grade>
            <stroke_count>7</stroke_count>
            <freq>418
            <jlpt>2</jlpt>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">ケイ</reading>
            <reading r_type="ja_on">ギョウ</reading>
            <reading r_type="ja_kun">かた</reading>
            <reading r_type="ja_kun">-がた</reading>
            <reading r_type="ja_kun">かたち</reading>
            <reading r_type="ja_kun">なり</reading>
            <meaning>shape</meaning>
            <meaning>form</meaning>
            <meaning>style</meaning>
            </rmgroup>
            <nanori>ち</nanori>
            </character>
        """.trimIndent()

        private val missingLiteralXmlContent = """
            <!-- Entry for Kanji: 衆 -->
            <character>
            <misc>
            <grade>6</grade>
            <stroke_count>12</stroke_count>
            <variant var_type="jis212">1-46-79</variant>
            <freq>450</freq>
            <jlpt>1</jlpt>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">シュウ</reading>
            <reading r_type="ja_on">シュ</reading>
            <reading r_type="ja_kun">おお.い</reading>
            <meaning>masses</meaning>
            <meaning>great numbers</meaning>
            <meaning>multitude</meaning>
            <meaning>populace</meaning>
            </rmgroup>
            </reading_meaning>
            </character>
        """.trimIndent()

        private val missingReadingMeaningXmlContent = """
            <!-- Entry for Kanji: 無 -->
            <character>
            <literal>無</literal>
            <misc>
            <grade>4</grade>
            <stroke_count>12</stroke_count>
            <freq>274</freq>
            <jlpt>2</jlpt>
            </misc>
            </character>
        """.trimIndent()

        private val missingStrokeCountXmlContent = """
            <!-- Entry for Kanji: 尻 -->
            <character>
            <literal>尻</literal>
            <codepoint>
            <cp_value cp_type="ucs">5c3b</cp_value>
            <cp_value cp_type="jis208">1-31-12</cp_value>
            </codepoint>
            <radical>
            <rad_value rad_type="classical">44</rad_value>
            </radical>
            <misc>
            <grade>8</grade>
            <freq>1692</freq>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="pinyin">kao1</reading>
            <reading r_type="korean_r">go</reading>
            <reading r_type="korean_h">고</reading>
            <reading r_type="vietnam">Khào</reading>
            <reading r_type="vietnam">Cừu</reading>
            <reading r_type="ja_on">コウ</reading>
            <reading r_type="ja_kun">しり</reading>
            <meaning>buttocks</meaning>
            <meaning>hips</meaning>
            <meaning>butt</meaning>
            <meaning>rear</meaning>
            <meaning m_lang="es">asentaderas</meaning>
            <meaning m_lang="es">trasero</meaning>
            <meaning m_lang="es">culo</meaning>
            <meaning m_lang="es">parte trasera</meaning>
            </rmgroup>
            <nanori>がみ</nanori>
            </reading_meaning>
            </character>
        """.trimIndent()

        private val negativeFrequencyXmlContent = """
            <!-- Entry for Kanji: 好 -->
            <character>
            <literal>好</literal>
            <misc>
            <grade>4</grade>
            <stroke_count>6</stroke_count>
            <freq>-423</freq>
            <jlpt>3</jlpt>
            </misc>
            <reading_meaning>
            <rmgroup>
            <reading r_type="ja_on">コウ</reading>
            <reading r_type="ja_kun">この.む</reading>
            <reading r_type="ja_kun">す.く</reading>
            <reading r_type="ja_kun">よ.い</reading>
            <reading r_type="ja_kun">い.い</reading>
            <meaning>fond</meaning>
            <meaning>pleasing</meaning>
            <meaning>like something</meaning>
            </rmgroup>
            <nanori>こ</nanori>
            <nanori>たか</nanori>
            <nanori>とし</nanori>
            <nanori>よし</nanori>
            </reading_meaning>
            </character>
        """.trimIndent()
        // endregion
    }
}

private const val kanjidicXmlStart = """<?xml version="1.0" encoding="UTF-8"?>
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
<kanjidic2>"""

private const val kanjidicXmlEnd = "</kanjidic2>"
