package christianzoeller.dev.matane.backend.acceptance

import christianzoeller.dev.matane.backend.feature.model.WordReadingElementModel
import christianzoeller.dev.matane.backend.feature.model.WordResponse
import christianzoeller.dev.matane.backend.feature.serializer.WordMeaningGroupSerializer
import christianzoeller.dev.matane.backend.model.domain.WordField
import christianzoeller.dev.matane.backend.model.domain.WordMeaningGroup
import christianzoeller.dev.matane.backend.module
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class VocabularyLookupTests {
    private fun ApplicationTestBuilder.makeClient(): HttpClient {
        // TODO prevent deviation from production code
        val json = Json {
            serializersModule = SerializersModule {
                contextual(WordMeaningGroupSerializer)
            }
        }

        return createClient {
            install(ContentNegotiation) {
                json(json)
            }
        }
    }

    @Test
    fun `looking up a valid word by JMDICT sequence number`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for sequence number 1151180
        val response = client.get("/api/v1/word/1151180")

        // Then: The information on the word "葵" is returned
        assertEquals(HttpStatusCode.OK, response.status)

        // TODO the word response should only contain the meanings for one
        // language plus a fallback language
        val expectedWord = WordResponse(
            jmdictSequenceNumber = 1151180,
            kanjiElements = listOf("葵"),
            readingElements = listOf(
                WordReadingElementModel(reading = "あおい"),
                WordReadingElementModel(
                    reading = "アオイ",
                    isIllegalReadingForKanjiElement = true
                )
            ),
            meaningGroups = listOf(
                WordMeaningGroup(
                    meanings = listOf("mallow (any plant of family Malvaceae)"),
                    iso639LanguageCode = "eng",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("Asarum caulescens (species of wild ginger)"),
                    iso639LanguageCode = "eng",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{plantk.} plant van de familie Malvaceae (bv. kaasjeskruid",
                        "malve",
                        "maluwe)"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{plantk.} Asarum caulescens (soort van mansoor",
                        "hazelwortel)"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{plantk.} oude naam voor het dessertblad",
                        "krulmalva (Malva verticillata)"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{plantk.} hennepbladstokroos",
                        "Althaea cannabina"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("{plantk.} Heterotropa nipponica"),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("{plantk.} Pelargonium inquinans"),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "aoi-kleurencombinatie {naam van een soort kleurschikking",
                        "gebruikt bij het draperen van meerdere lagen kimono}"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("stokroosbladdessin"),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{hofdamesjargon} boekweit",
                        "soba"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("{Jap.herald.} gestileerd mansoorblad"),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{Jap.herald.} wervel van drie mansoorbladeren (wapen van het Huis Tokugawa)",
                        "{meton.} het Huis Tokugawa",
                        "het Tokugawa-shogunaat"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("Aoi-festival"),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "{Barg.",
                        "hoerentaal} geld",
                        "poen"
                    ),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("\"Aoi\" {titel van het 9e hoofdstuk van de Genji monogatari 源氏物語}"),
                    iso639LanguageCode = "dut",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "Malve",
                        "Stockmalve",
                        "Malva",
                        "Aoi"
                    ),
                    iso639LanguageCode = "ger",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("mályvarózsa"),
                    iso639LanguageCode = "hun",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("(бот.) мальва китайская, Malva verticillata (L.)"),
                    iso639LanguageCode = "rus",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf(
                        "malva loca",
                        "malva hortense"
                    ),
                    iso639LanguageCode = "spa",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
                WordMeaningGroup(
                    meanings = listOf("stockros"),
                    iso639LanguageCode = "swe",
                    field = null,
                    restrictedToKanjiElement = null,
                    restrictedToReadingElement = null
                ),
            )
        )
        val actualWord = response.body<WordResponse>()
        assertEquals(expectedWord, actualWord)
    }

    @Test
    fun `looking up a common word with field information by JMDICT sequence number`() =
        testApplication {
            // Given: The dictionary service is running with standard data
            val client = makeClient()
            application {
                module()
            }

            // When: The user searches for sequence number 1047860
            val response = client.get("/api/v1/word/1047860")

            // Then: The information on the word "ケーキ" is returned
            // And: The word has the field information and common word flag set
            assertEquals(HttpStatusCode.OK, response.status)

            // TODO the word response should only contain the meanings for one
            // language plus a fallback language
            val expectedWord = WordResponse(
                jmdictSequenceNumber = 1047860,
                kanjiElements = null,
                readingElements = listOf(WordReadingElementModel(reading = "ケーキ")),
                meaningGroups = listOf(
                    WordMeaningGroup(
                        meanings = listOf("cake"),
                        iso639LanguageCode = "eng",
                        field = WordField.FoodCooking,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf(
                            "gebak",
                            "taart",
                            "banket"
                        ),
                        iso639LanguageCode = "dut",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf(
                            "cake",
                            "koek"
                        ),
                        iso639LanguageCode = "dut",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf(
                            "gâteau",
                            "pâtisserie"
                        ),
                        iso639LanguageCode = "fre",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf(
                            "Kuchen",
                            "Torte",
                            "Biskuit",
                            "Backwerk"
                        ),
                        iso639LanguageCode = "ger",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf(
                            "pogácsa",
                            "süti",
                            "takarmánypogácsa",
                            "tészta",
                            "torta",
                            "zablepény"
                        ),
                        iso639LanguageCode = "hun",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf("((англ.) cake) пирожное, торт, кекс (и т. п.)"),
                        iso639LanguageCode = "rus",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf(
                            "torta",
                            "kolač"
                        ),
                        iso639LanguageCode = "slv",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf("pastel (eng: cake)"),
                        iso639LanguageCode = "spa",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    ),
                    WordMeaningGroup(
                        meanings = listOf("kaka"),
                        iso639LanguageCode = "swe",
                        field = null,
                        restrictedToKanjiElement = null,
                        restrictedToReadingElement = null
                    )
                ),
                commonWord = true
            )
            val actualWord = response.body<WordResponse>()
            assertEquals(expectedWord, actualWord)
        }

    @Test
    fun `looking up an invalid JMDICT sequence number`() = testApplication {
        // Given: The dictionary service is running with standard data
        application {
            module()
        }

        // When: The user searches for sequence number 11037
        val response = client.get("/api/v1/word/11037")

        // Then: The information that such a word does not exist is returned
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertFails { response.body<WordResponse>() }
    }
}
