package christianzoeller.dev.matane.backend.acceptance

import christianzoeller.dev.matane.backend.feature.model.SearchResultsResponse
import christianzoeller.dev.matane.backend.feature.model.WordOverviewModel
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
import io.ktor.client.request.headers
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

    // region Looking up words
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
                )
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
                    )
                ),
                commonWord = true
            )
            val actualWord = response.body<WordResponse>()
            assertEquals(expectedWord, actualWord)
        }

    // region Other languages
    @Test
    fun `looking up a word in another language by JMDICT sequence number`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for sequence number 1151180
        // And: They prefer results in Dutch
        // And: There are meanings for this word in Dutch
        val response = client.get("/api/v1/word/1151180") {
            headers {
                append(
                    name = "Accept-Language",
                    value = "nl-NL,nl;q=0.9,de;q=0.8,en;q=0.7"
                )
            }
        }

        // Then: The information on the word "葵" is returned
        // And: Only the Dutch meanings are presented to the user
        assertEquals(HttpStatusCode.OK, response.status)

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
                )
            )
        )
        val actualWord = response.body<WordResponse>()
        assertEquals(expectedWord, actualWord)
    }

    @Test
    fun `looking up a word in another language without meanings in that language by JMDICT sequence number`() =
        testApplication {
            // Given: The dictionary service is running with standard data
            val client = makeClient()
            application {
                module()
            }

            // When: The user searches for sequence number 1047860
            // And: They prefer results in Portuguese
            // And: There are no meanings for this word in Portuguese
            val response = client.get("/api/v1/word/1047860") {
                headers {
                    append(
                        name = "Accept-Language",
                        value = "pt-PT,pt;q=0.9,es;q=0.8,en;q=0.7"
                    )
                }
            }

            // Then: The information on the word "ケーキ" is returned
            // And: The meanings are returned in the global fallback language,
            // i.e. English
            assertEquals(HttpStatusCode.OK, response.status)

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
                    )
                ),
                commonWord = true
            )
            val actualWord = response.body<WordResponse>()
            assertEquals(expectedWord, actualWord)
        }
    // endregion

    // region Invalid requests
    @Test
    fun `looking up an invalid JMDICT sequence number`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for sequence number 11037
        val response = client.get("/api/v1/word/11037")

        // Then: The information that such a word does not exist is returned
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertFails { response.body<WordResponse>() }
    }
    // endregion
    // endregion

    // region Searching for words
    @Test
    fun `searching for a word with its kanji spelling returns valid results`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for the word "海の日"
        val response = client.get("/api/v1/word/search?query=海の日")

        // Then: The information on the word "海の日" is returned
        // And: Information on the kanji contained in the word is also returned
        // And: The original search term is returned, too
        assertEquals(HttpStatusCode.OK, response.status)

        val expectedSearchTerm = "海の日"
        val expectedWord = WordOverviewModel(
            jmdictSequenceNumber = 2260430,
            word = "海の日",
            readings = listOf("うみのひ"),
            meanings = listOf("Marine Day (national holiday; 3rd Monday of July)")
        )
        val expectedKanji = listOf("海", "日")

        val body = response.body<SearchResultsResponse>()
        val actualSearchTerm = body.searchTerm
        val actualWord = body.words.singleOrNull()

        // TODO assert more on the kanji?
        val actualKanji = body.kanjiContainedInSearch?.map { it.literal }

        assertEquals(expectedSearchTerm, actualSearchTerm)
        assertEquals(expectedWord, actualWord)
        assertEquals(expectedKanji, actualKanji)
    }

    @Test
    fun `searching for words without specifying a search term`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user calls the search endpoint but does not specify a
        // search term
        val response = client.get("/api/v1/word/search")

        // Then: Then the information that this request cannot be satisfied is
        // returned.
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertFails { response.body<SearchResultsResponse>() }
    }

    // region Other languages
    @Test
    fun `searching for a word with its kanji spelling with another preferred language`() =
        testApplication {
            // Given: The dictionary service is running with standard data
            val client = makeClient()
            application {
                module()
            }

            // When: The user searches for the word "海の日"
            // And: They prefer results in German
            // And: There are meanings for this word in German
            val response = client.get("/api/v1/word/search?query=海の日") {
                headers {
                    append(
                        name = "Accept-Language",
                        value = "de,en;q=0.9"
                    )
                }
            }

            // Then: The information on the word "海の日" is returned
            // And: The meanings of the word are in German
            // And: Information on the kanji contained in the word is also
            // returned
            // And: The meanings of the kanji are returned in German
            // And: The original search term is returned, too
            assertEquals(HttpStatusCode.OK, response.status)

            val expectedSearchTerm = "海の日"
            val expectedWord = WordOverviewModel(
                jmdictSequenceNumber = 2260430,
                word = "海の日",
                readings = listOf("うみのひ"),
                // TODO awkward whitespace handling
                meanings = listOf(
                    "Tag des Meeres (seit 1996 nationaler Feiertag; am dritten Montag\n" +
                            "                im Juli; ursprünglich am 20. Juli)"
                )
            )
            val expectedKanji = listOf("海", "日")

            val body = response.body<SearchResultsResponse>()
            val actualSearchTerm = body.searchTerm
            val actualWord = body.words.singleOrNull()

            // TODO assert more on the kanji -> language of meanings!
            val actualKanji = body.kanjiContainedInSearch?.map { it.literal }

            assertEquals(expectedSearchTerm, actualSearchTerm)
            assertEquals(expectedWord, actualWord)
            assertEquals(expectedKanji, actualKanji)
        }
    // endregion
    // endregion
}
