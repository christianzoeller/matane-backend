package christianzoeller.dev.matane.backend.acceptance

import christianzoeller.dev.matane.backend.feature.model.KanjiListResponse
import christianzoeller.dev.matane.backend.feature.model.KanjiResponse
import christianzoeller.dev.matane.backend.feature.serializer.KanjiReadingMeaningGroupSerializer
import christianzoeller.dev.matane.backend.model.domain.KanjiMeaning
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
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

class KanjiLookupTests {
    private fun ApplicationTestBuilder.makeClient(): HttpClient {
        // TODO prevent deviation from production code
        val json = Json {
            serializersModule = SerializersModule {
                contextual(KanjiReadingMeaningGroupSerializer)
            }
        }

        return createClient {
            install(ContentNegotiation) {
                json(json)
            }
        }
    }

    // region Looking up individual kanji
    @Test
    fun `looking up a valid kanji by literal`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for "海"
        val response = client.get("/api/v1/kanji/海")

        // Then: The information on the kanji "海" is returned
        assertEquals(HttpStatusCode.OK, response.status)

        val expectedKanji = KanjiResponse(
            literal = "海",
            strokeCount = 9,
            taughtInGrade = 2,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "sea",
                            iso639LanguageCode = "en"
                        ),
                        KanjiMeaning(
                            meaning = "ocean",
                            iso639LanguageCode = "en"
                        )
                    ),
                    onyomi = listOf("カイ"),
                    kunyomi = listOf("うみ")
                )
            ),
            nanori = listOf(
                "あ", "あま", "うな", "うん", "え", "か", "た", "ひろ", "ひろし", "ぶ", "まち",
                "まま", "み", "め", "わたる"
            )
        )
        val actualKanji = response.body<KanjiResponse>()
        assertEquals(expectedKanji, actualKanji)
    }

    @Test
    fun `looking up a kanji in another language by literal`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for "海"
        // And: They prefer results in Portuguese
        // And: There are meanings for this kanji in Portuguese
        val response = client.get("/api/v1/kanji/海") {
            headers {
                append(
                    name = "Accept-Language",
                    value = "pt-PT,pt;q=0.9,es;q=0.8,en;q=0.7"
                )
            }
        }

        // Then: The information on the kanji "海" is returned
        // And: Only the Portuguese meanings are presented to the user
        assertEquals(HttpStatusCode.OK, response.status)

        val expectedKanji = KanjiResponse(
            literal = "海",
            strokeCount = 9,
            taughtInGrade = 2,
            groups = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf(
                        KanjiMeaning(
                            meaning = "oceano",
                            iso639LanguageCode = "pt"
                        ),
                        KanjiMeaning(
                            meaning = "mar",
                            iso639LanguageCode = "pt"
                        )
                    ),
                    onyomi = listOf("カイ"),
                    kunyomi = listOf("うみ")
                )
            ),
            nanori = listOf(
                "あ", "あま", "うな", "うん", "え", "か", "た", "ひろ", "ひろし", "ぶ", "まち",
                "まま", "み", "め", "わたる"
            )
        )
        val actualKanji = response.body<KanjiResponse>()
        assertEquals(expectedKanji, actualKanji)
    }

    @Test
    fun `looking up a kanji in another language without meanings in that language by literal`() =
        testApplication {
            // Given: The dictionary service is running with standard data
            val client = makeClient()
            application {
                module()
            }

            // When: The user searches for "美"
            // And: They prefer results in Dutch
            // And: There are no meanings for this word in Dutch
            val response = client.get("/api/v1/kanji/美") {
                headers {
                    append(
                        name = "Accept-Language",
                        value = "nl-NL,nl;q=0.9,de;q=0.8,en;q=0.7"
                    )
                }
            }

            // Then: The information on the kanji "美" is returned
            // And: The meanings are returned in the global fallback language,
            // i.e. English
            assertEquals(HttpStatusCode.OK, response.status)

            val expectedKanji = KanjiResponse(
                literal = "美",
                strokeCount = 9,
                taughtInGrade = 3,
                groups = listOf(
                    KanjiReadingMeaningGroup(
                        meanings = listOf(
                            KanjiMeaning(
                                meaning = "beauty",
                                iso639LanguageCode = "en"
                            ),
                            KanjiMeaning(
                                meaning = "beautiful",
                                iso639LanguageCode = "en"
                            )
                        ),
                        onyomi = listOf("ビ", "ミ"),
                        kunyomi = listOf("うつく.しい")
                    )
                ),
                nanori = listOf("はる", "よし", "よしみ", "り")
            )
            val actualKanji = response.body<KanjiResponse>()
            assertEquals(expectedKanji, actualKanji)
        }

    @Test
    fun `looking up an invalid kanji by literal`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for "umi"
        val response = client.get("/api/v1/kanji/umi")

        // Then: The information that such a kanji does not exist is returned
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertFails { response.body<KanjiResponse>() }
    }
    // endregion

    // region Kanji lists
    // region Most frequent
    @Test
    fun `looking up the first most frequently used kanji`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the first 5 most frequently used kanji
        val response = client.get("/api/v1/kanji/lists/most-frequent") {
            url {
                parameters.append("limit", "5")
            }
        }

        // Then: 5 kanji are returned
        // And: Those with a lower frequency ranking come first
        // And: The user gets information on follow-up data.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(18, totalRecords)
        }

        val expectedRankings = listOf("1", "31", "113", "200", "218")
        val expectedContexts = expectedRankings.map { "# $it" } // TODO
        val expectedLiterals = listOf("日", "五", "気", "海", "引")

        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up the last most frequently used kanji `() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the last 4 most frequently used kanji.
        val response = client.get("/api/v1/kanji/lists/most-frequent") {
            url {
                parameters.append("limit", "4")
                parameters.append("offset", "14")
            }
        }

        // Then: 4 kanji are returned
        // And: Those with a lower frequency ranking come first.
        // And: The user gets information that there are no further kanji.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(14, currentOffset)
            assertEquals(4, limit)
            assertEquals(18, nextOffset)
            assertEquals(18, totalRecords)
        }

        val expectedRankings = listOf("1881", "1920", "2020", "2347")
        val expectedContexts = expectedRankings.map { "# $it" } // TODO
        val expectedLiterals = listOf("伍", "郁", "汽", "饗")

        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up all most frequently used kanji`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up all most frequently used kanji in three
        // batches
        val firstResponse = client.get("/api/v1/kanji/lists/most-frequent") {
            url {
                parameters.append("limit", "7")
            }
        }
        val firstKanjiList = firstResponse.body<KanjiListResponse>()
        val firstPagination = firstKanjiList.pagination
        val secondResponse = client.get("/api/v1/kanji/lists/most-frequent") {
            url {
                parameters.append("limit", "7")
                parameters.append("offset", firstPagination.nextOffset.toString())
            }
        }
        val secondKanjiList = secondResponse.body<KanjiListResponse>()
        val secondPagination = secondKanjiList.pagination
        val thirdResponse = client.get("/api/v1/kanji/lists/most-frequent") {
            url {
                parameters.append("limit", "7")
                parameters.append("offset", secondPagination.nextOffset.toString())
            }
        }
        val thirdKanjiList = thirdResponse.body<KanjiListResponse>()
        val thirdPagination = thirdKanjiList.pagination

        // Then: 7 kanji are returned for the first and second batch
        // And: The last batch contains the remaining 4 kanji and a signal that
        // there are no more kanji.
        assertEquals(HttpStatusCode.OK, firstResponse.status)
        assertEquals(HttpStatusCode.OK, secondResponse.status)
        assertEquals(HttpStatusCode.OK, thirdResponse.status)

        with(firstPagination) {
            assertEquals(0, currentOffset)
            assertEquals(7, limit)
            assertEquals(7, nextOffset)
            assertEquals(18, totalRecords)
        }
        with(secondPagination) {
            assertEquals(7, currentOffset)
            assertEquals(7, limit)
            assertEquals(14, nextOffset)
            assertEquals(18, totalRecords)
        }
        with(thirdPagination) {
            assertEquals(14, currentOffset)
            assertEquals(7, limit)
            assertEquals(21, nextOffset)
            assertEquals(18, totalRecords)
        }

        val firstExpectedRankings = listOf("1", "31", "113", "200", "218", "301", "462")
        val firstExpectedContexts = firstExpectedRankings.map { "# $it" } // TODO
        val firstExpectedLiterals = listOf("日", "五", "気", "海", "引", "語", "美")
        val secondExpectedRankings = listOf("502", "631", "965", "1077", "1411", "1670", "1828")
        val secondExpectedContexts = secondExpectedRankings.map { "# $it" } // TODO
        val secondExpectedLiterals = listOf("響", "異", "郡", "郷", "悟", "郭", "吾")
        val thirdExpectedRankings = listOf("1881", "1920", "2020", "2347")
        val thirdExpectedContexts = thirdExpectedRankings.map { "# $it" } // TODO
        val thirdExpectedLiterals = listOf("伍", "郁", "汽", "饗")

        with(firstKanjiList) {
            assertEquals(
                expected = firstExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = firstExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
        with(secondKanjiList) {
            assertEquals(
                expected = secondExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = secondExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
        with(thirdKanjiList) {
            assertEquals(
                expected = thirdExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = thirdExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
    }

    @Test
    fun `looking up the most frequently used kanji without specifying an amount`() =
        testApplication {
            // Given: The dictionary service is running with standard data
            val client = makeClient()
            application {
                module()
            }

            // When: The user looks up the most frequent kanji.
            // And: They do not specify the amount of kanji they want to get
            val response = client.get("/api/v1/kanji/lists/most-frequent")

            // Then: Then the information that this request cannot be satisfied is
            // returned.
            assertEquals(HttpStatusCode.BadRequest, response.status)
            assertFails { response.body<KanjiListResponse>() }
        }
    // endregion

    // region Taught in school
    @Test
    fun `looking up the first kanji taught in school`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the first 6 kanji taught in Japanese schools
        val response = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "6")
            }
        }

        // Then: 6 kanji are returned
        // And: Those in lower grades come first
        // And: For kanji with the same grade, those with a lower stroke count
        // come first.
        // And: For kanji with the same grade and stroke count, the more
        // frequent kanji comes first.
        // And: The user gets information on follow-up data.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(0, currentOffset)
            assertEquals(6, limit)
            assertEquals(6, nextOffset)
            assertEquals(14, totalRecords)
        }

        val expectedGrades = listOf("1", "1", "1", "2", "2", "2")
        val expectedContexts = expectedGrades.map { "Grade $it" }
        val expectedLiterals = listOf("日", "五", "気", "引", "汽", "海")

        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up the last kanji taught in school`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the last 5 kanji taught in Japanese schools
        val response = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", "9")
            }
        }

        // Then: 5 kanji are returned
        // And: Those in lower grades come first
        // And: Jouyou kanji come after Kyouiku kanji.
        // And: For kanji with the same grade, those with a lower stroke count
        // come first.
        // And: For kanji with the same grade and stroke count, the more
        // frequent kanji comes first.
        // And: The user gets information that there are no further kanji.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(9, currentOffset)
            assertEquals(5, limit)
            assertEquals(14, nextOffset)
            assertEquals(14, totalRecords)
        }

        val expectedGrades = listOf("6", "6", "8", "8", "8")
        val expectedContexts = expectedGrades.map { grade ->
            when (grade) {
                "8" -> "Junior high school"
                else -> "Grade $grade"
            }
        }
        val expectedLiterals = listOf("異", "郷", "悟", "郭", "響")

        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up all kanji taught in school`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up all kanji taught in Japanese schools in
        // three batches
        val firstResponse = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "5")
            }
        }
        val firstKanjiList = firstResponse.body<KanjiListResponse>()
        val firstPagination = firstKanjiList.pagination
        val secondResponse = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", firstPagination.nextOffset.toString())
            }
        }
        val secondKanjiList = secondResponse.body<KanjiListResponse>()
        val secondPagination = secondKanjiList.pagination
        val thirdResponse = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", secondPagination.nextOffset.toString())
            }
        }
        val thirdKanjiList = thirdResponse.body<KanjiListResponse>()
        val thirdPagination = thirdKanjiList.pagination

        // Then: 5 kanji are returned for the first and second batch
        // And: The last batch contains the remaining 4 kanji and a signal that
        // there are no more kanji.
        assertEquals(HttpStatusCode.OK, firstResponse.status)
        assertEquals(HttpStatusCode.OK, secondResponse.status)
        assertEquals(HttpStatusCode.OK, thirdResponse.status)

        with(firstPagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(14, totalRecords)
        }
        with(secondPagination) {
            assertEquals(5, currentOffset)
            assertEquals(5, limit)
            assertEquals(10, nextOffset)
            assertEquals(14, totalRecords)
        }
        with(thirdPagination) {
            assertEquals(10, currentOffset)
            assertEquals(5, limit)
            assertEquals(15, nextOffset)
            assertEquals(14, totalRecords)
        }

        val firstExpectedGrades = listOf("1", "1", "1", "2", "2")
        val firstExpectedContexts = firstExpectedGrades.map { "Grade $it" }
        val firstExpectedLiterals = listOf("日", "五", "気", "引", "汽")
        val secondExpectedGrades = listOf("2", "2", "3", "4", "6")
        val secondExpectedContexts = secondExpectedGrades.map { "Grade $it" }
        val secondExpectedLiterals = listOf("海", "語", "美", "郡", "異")
        val thirdExpectedContexts = listOf("Grade 6") + List(3) { "Junior high school" }
        val thirdExpectedLiterals = listOf("郷", "悟", "郭", "響")

        with(firstKanjiList) {
            assertEquals(
                expected = firstExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = firstExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
        with(secondKanjiList) {
            assertEquals(
                expected = secondExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = secondExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
        with(thirdKanjiList) {
            assertEquals(
                expected = thirdExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = thirdExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
    }

    @Test
    fun `looking up kanji taught in school without specifying an amount`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up kanji taught in Japanese schools
        // And: They do not specify the amount of kanji they want to get
        val response = client.get("/api/v1/kanji/lists/taught-in-school")

        // Then: Then the information that this request cannot be satisfied is
        // returned.
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertFails { response.body<KanjiListResponse>() }
    }
    // endregion

    // region Jinmeiyou kanji
    @Test
    fun `looking up the first Jinmeiyou kanji`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the first 5 Jinmeiyou kanji
        val response = client.get("/api/v1/kanji/lists/jinmeiyou") {
            url {
                parameters.append("limit", "5")
            }
        }

        // Then: 5 kanji are returned
        // And: Jinmeiyou kanji which are a variation of a Jouyou kanji come
        // before Jinmeiyou kanji that are not a variation of a Jouyou kanji.
        // And: For kanji with the same classification, those with a lower
        // stroke count come first.
        // And: For kanji with the same classification and stroke count, the
        // more frequent kanji comes first; kanji without a frequency come
        // last.
        // And: The kanji's context yields information about whether the kanji
        // is a variant of a Jouyou kanji.
        // And: The user gets information on follow-up data.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(8, totalRecords)
        }

        val expectedContexts = listOf("Variant of a Jouyou kanji") + List(4) { null }
        val expectedLiterals = listOf("氣", "伍", "吾", "伶", "祁")
        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up all Jinmeiyou kanji`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up all Jinmeiyou kanji in two batches
        val firstResponse = client.get("/api/v1/kanji/lists/jinmeiyou") {
            url {
                parameters.append("limit", "5")
            }
        }
        val firstKanjiList = firstResponse.body<KanjiListResponse>()
        val firstPagination = firstKanjiList.pagination
        val secondResponse = client.get("/api/v1/kanji/lists/jinmeiyou") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", firstPagination.nextOffset.toString())
            }
        }
        val secondKanjiList = secondResponse.body<KanjiListResponse>()
        val secondPagination = secondKanjiList.pagination

        // Then: The first batch returns 5 kanji and the second one 3 kanji.
        // And: The ordering is as described above.
        // And: The user is signaled that there is no follow-up data.
        assertEquals(HttpStatusCode.OK, firstResponse.status)
        assertEquals(HttpStatusCode.OK, secondResponse.status)

        with(firstPagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(8, totalRecords)
        }
        with(secondPagination) {
            assertEquals(5, currentOffset)
            assertEquals(5, limit)
            assertEquals(10, nextOffset)
            assertEquals(8, totalRecords)
        }

        val firstExpectedContexts = listOf("Variant of a Jouyou kanji") + List(4) { null }
        val firstExpectedLiterals = listOf("氣", "伍", "吾", "伶", "祁")
        val secondExpectedContexts = List<String?>(3) { null }
        val secondExpectedLiterals = listOf("郁", "梧", "饗")

        with(firstKanjiList) {
            assertEquals(
                expected = firstExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = firstExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
        with(secondKanjiList) {
            assertEquals(
                expected = secondExpectedContexts,
                actual = kanji.map { it.context }
            )
            assertEquals(
                expected = secondExpectedLiterals,
                actual = kanji.map { it.literal }
            )
        }
    }

    @Test
    fun `looking up Jinmeiyou kanji without specifying an amount`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up Jinmeiyou kanji
        // And: They do not specify the amount of kanji they want to get
        val response = client.get("/api/v1/kanji/lists/jinmeiyou")

        // Then: Then the information that this request cannot be satisfied is
        // returned.
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertFails { response.body<KanjiListResponse>() }
    }
    // endregion

    // region Localization
    @Test
    fun `looking up the first kanji taught in school in another language`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the first 6 kanji taught in Japanese schools
        // And: They prefer results in Dutch
        val response = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "6")
            }
            headers {
                append(
                    name = "Accept-Language",
                    value = "nl-NL,nl;q=0.9,de;q=0.8,en;q=0.7"
                )
            }
        }

        // Then: 6 kanji are returned
        // And: Those in lower grades come first
        // And: For kanji with the same grade, those with a lower stroke count
        // come first.
        // And: The information on the grade (the context) is in Dutch.
        // And: The user gets information on follow-up data.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(0, currentOffset)
            assertEquals(6, limit)
            assertEquals(6, nextOffset)
            assertEquals(14, totalRecords)
        }

        val expectedGrades = listOf("1", "1", "1", "2", "2", "2")
        val expectedContexts = expectedGrades.map { "Leerjaar $it" }
        val expectedLiterals = listOf("日", "五", "気", "引", "汽", "海")

        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up the last kanji taught in school in another language`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the last 5 kanji taught in Japanese schools
        // And: They prefer results in Portuguese
        val response = client.get("/api/v1/kanji/lists/taught-in-school") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", "9")
            }
            headers {
                append(
                    name = "Accept-Language",
                    value = "pt-PT,es;q=0.8,en;q=0.7"
                )
            }
        }

        // Then: 5 kanji are returned
        // And: Those in lower grades come first
        // And: Jouyou kanji come after Kyouiku kanji.
        // And: For kanji with the same grade, those with a lower stroke count
        // come first.
        // And: For kanji with the same grade and stroke count, the more
        // frequent kanji comes first.
        // And: The information on the grade (the context) is in Portuguese.
        // And: The user gets information that there are no further kanji.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(9, currentOffset)
            assertEquals(5, limit)
            assertEquals(14, nextOffset)
            assertEquals(14, totalRecords)
        }

        val expectedGrades = listOf("6", "6", "8", "8", "8")
        val expectedContexts = expectedGrades.map { grade ->
            when (grade) {
                "8" -> "Ensino secundário inferior"
                else -> "$grade.º ano"
            }
        }
        val expectedLiterals = listOf("異", "郷", "悟", "郭", "響")

        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }

    @Test
    fun `looking up the first Jinmeiyou kanji in another language`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the first 5 Jinmeiyou kanji
        // And: They prefer results in Dutch
        val response = client.get("/api/v1/kanji/lists/jinmeiyou") {
            url {
                parameters.append("limit", "5")
            }
            headers {
                append(
                    name = "Accept-Language",
                    value = "nl-NL,nl;q=0.9,de;q=0.8,en;q=0.7"
                )
            }
        }

        // Then: 5 kanji are returned
        // And: Jinmeiyou kanji which are a variation of a Jouyou kanji come
        // before Jinmeiyou kanji that are not a variation of a Jouyou kanji.
        // And: For kanji with the same classification, those with a lower
        // stroke count come first.
        // And: For kanji with the same classification and stroke count, the
        // more frequent kanji comes first; kanji without a frequency come
        // last.
        // And: The kanji's context yields information about whether the kanji
        // is a variant of a Jouyou kanji.
        // And: The kanji's context is in Dutch.
        // And: The user gets information on follow-up data.
        assertEquals(HttpStatusCode.OK, response.status)

        val kanjiListResponse = response.body<KanjiListResponse>()

        with(kanjiListResponse.pagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(8, totalRecords)
        }

        val expectedContexts = listOf("Variant van een Jouyou-kanji") + List(4) { null }
        val expectedLiterals = listOf("氣", "伍", "吾", "伶", "祁")
        val actualContexts = kanjiListResponse.kanji.map { it.context }
        val actualLiterals = kanjiListResponse.kanji.map { it.literal }

        assertEquals(expectedContexts, actualContexts)
        assertEquals(expectedLiterals, actualLiterals)
    }
    // endregion
    // endregion
}
