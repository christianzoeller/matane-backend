package christianzoeller.dev.matane.backend.acceptance

import christianzoeller.dev.matane.backend.feature.model.KanjiContainingRadicalsResponse
import christianzoeller.dev.matane.backend.feature.model.RadicalListResponse
import christianzoeller.dev.matane.backend.feature.model.RadicalOverviewModel
import christianzoeller.dev.matane.backend.feature.model.RadicalResponse
import christianzoeller.dev.matane.backend.module
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class RadicalLookupTests {
    private fun ApplicationTestBuilder.makeClient(): HttpClient {
        // TODO prevent deviation from production code
        return createClient {
            install(ContentNegotiation) {
                json()
            }
        }
    }

    // region Looking up individual radicals
    @Test
    fun `looking up a valid radical by literal`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for "五"
        val response = client.get("/api/v1/radical/五")

        // Then: The information on the radical "五" is returned
        assertEquals(HttpStatusCode.OK, response.status)

        val expectedRadical = RadicalResponse(
            literal = "五",
            strokeCount = 4,
            numberOfKanji = 14,
            kanjiWithStrokeCounts = mapOf(
                "五" to 4,
                "伍" to 6,
                "吾" to 7,
                "悟" to 10,
                "梧" to 11,
                "語" to 14,
                "唔" to 10,
                "圄" to 10,
                "寤" to 14,
                "晤" to 11,
                "牾" to 11,
                "珸" to 11,
                "衙" to 13,
                "齬" to 22
            )
        )
        val actualRadical = response.body<RadicalResponse>()
        assertEquals(expectedRadical, actualRadical)
    }

    @Test
    fun `looking up an invalid radical by literal`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for "悟"
        val response = client.get("/api/v1/radical/悟")

        // Then: The information that such a radical does not exist is returned
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertFails { response.body<RadicalResponse>() }
    }
    // endregion

    // region Radical lists
    @Test
    fun `looking up the first radicals`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the first 5 radicals
        val response = client.get("/api/v1/radical/list") {
            url {
                parameters.append("limit", "5")
            }
        }

        // Then: 5 radicals are returned
        // And: Those with a lower stroke count come first.
        // And: For radicals with the same stroke count, those with more
        // associated kanji come first.
        // And: The user gets information on follow-up data.
        assertEquals(HttpStatusCode.OK, response.status)

        val radicalListResponse = response.body<RadicalListResponse>()

        with(radicalListResponse.pagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(12, totalRecords)
        }

        val expectedRadicals = firstFiveRadicals
        val actualRadicals = radicalListResponse.radicals

        assertEquals(expectedRadicals, actualRadicals)
    }

    @Test
    fun `looking up the last radicals`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up the last 4 radicals
        val response = client.get("/api/v1/radical/list") {
            url {
                parameters.append("limit", "4")
                parameters.append("offset", "8")
            }
        }

        // Then: 4 radicals are returned
        // And: Those with a lower stroke count come first.
        // And: For radicals with the same stroke count, those with more
        // associated kanji come first.
        // And: The user gets information that there are no further radicals.
        assertEquals(HttpStatusCode.OK, response.status)

        val radicalListResponse = response.body<RadicalListResponse>()

        with(radicalListResponse.pagination) {
            assertEquals(8, currentOffset)
            assertEquals(4, limit)
            assertEquals(12, nextOffset)
            assertEquals(12, totalRecords)
        }

        val expectedRadicals = lastFourRadicals
        val actualRadicals = radicalListResponse.radicals

        assertEquals(expectedRadicals, actualRadicals)
    }

    @Test
    fun `looking up all radicals in batches`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up all radicals in three batches
        val firstResponse = client.get("/api/v1/radical/list") {
            url {
                parameters.append("limit", "5")
            }
        }
        val firstRadicalList = firstResponse.body<RadicalListResponse>()
        val firstPagination = firstRadicalList.pagination
        val secondResponse = client.get("/api/v1/radical/list") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", firstPagination.nextOffset.toString())
            }
        }
        val secondRadicalList = secondResponse.body<RadicalListResponse>()
        val secondPagination = secondRadicalList.pagination
        val thirdResponse = client.get("/api/v1/radical/list") {
            url {
                parameters.append("limit", "5")
                parameters.append("offset", secondPagination.nextOffset.toString())
            }
        }
        val thirdRadicalList = thirdResponse.body<RadicalListResponse>()
        val thirdPagination = thirdRadicalList.pagination

        // Then: 5 radicals are returned for the first and second batch
        // And: The last batch contains the remaining 2 radicals and a signal
        // that there are no more radicals.
        assertEquals(HttpStatusCode.OK, firstResponse.status)
        assertEquals(HttpStatusCode.OK, secondResponse.status)
        assertEquals(HttpStatusCode.OK, thirdResponse.status)

        with(firstPagination) {
            assertEquals(0, currentOffset)
            assertEquals(5, limit)
            assertEquals(5, nextOffset)
            assertEquals(12, totalRecords)
        }
        with(secondPagination) {
            assertEquals(5, currentOffset)
            assertEquals(5, limit)
            assertEquals(10, nextOffset)
            assertEquals(12, totalRecords)
        }
        with(thirdPagination) {
            assertEquals(10, currentOffset)
            assertEquals(5, limit)
            assertEquals(15, nextOffset)
            assertEquals(12, totalRecords)
        }

        val firstExpectedRadicals = firstFiveRadicals
        val secondExpectedRadicals = listOf(
            RadicalOverviewModel(
                literal = "谷",
                strokeCount = 7,
                numberOfKanji = 22
            ),
            RadicalOverviewModel(
                literal = "雨",
                strokeCount = 8,
                numberOfKanji = 65
            ),
            RadicalOverviewModel(
                literal = "食",
                strokeCount = 9,
                numberOfKanji = 47
            )
        ) + lastFourRadicals.take(2)
        val thirdExpectedRadicals = lastFourRadicals.takeLast(2)

        assertEquals(
            expected = firstExpectedRadicals,
            actual = firstRadicalList.radicals
        )
        assertEquals(
            expected = secondExpectedRadicals,
            actual = secondRadicalList.radicals
        )
        assertEquals(
            expected = thirdExpectedRadicals,
            actual = thirdRadicalList.radicals
        )
    }

    @Test
    fun `looking up radicals without specifying an amount`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user looks up radicals
        // And: They do not specify the amount of radicals they want to get
        val response = client.get("/api/v1/radical/list")

        // Then: Then the information that this request cannot be satisfied is
        // returned.
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertFails { response.body<RadicalListResponse>() }
    }
    // endregion

    // region Finding kanji by radicals
    @Test
    fun `looking up all kanji containing a radical`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for kanji containing the radical "五"
        val response = client.get("/api/v1/radical/kanji-containing-radicals") {
            url {
                parameters.append("literals", "五")
            }
        }

        // Then: The kanji containing the radical "五" are returned.
        // And: Kanji with a lower stroke count come first.
        // And: For kanji with the same stroke count, the more frequent kanji
        // comes first; kanji without a frequency come last.
        // And: The user gets information about which radical they were
        // searching for.
        assertEquals(HttpStatusCode.OK, response.status)

        val expectedRadicals = listOf("五")
        val expectedKanji = listOf(
            "五",
            "伍",
            "吾",
            "悟",
            "唔",
            "圄",
            "晤",
            "梧",
            "牾",
            "珸",
            "衙",
            "語",
            "寤",
            "齬"
        )

        val body = response.body<KanjiContainingRadicalsResponse>()
        val actualRadicals = body.radicals
        val actualKanji = body.kanji

        assertEquals(expectedRadicals, actualRadicals)
        assertEquals(expectedKanji, actualKanji)
    }

    @Test
    fun `looking up all kanji containing multiple radicals`() = testApplication {
        // Given: The dictionary service is running with standard data
        val client = makeClient()
        application {
            module()
        }

        // When: The user searches for kanji containing the radicals "歯" and
        // "五"
        val response = client.get("/api/v1/radical/kanji-containing-radicals") {
            url {
                parameters.appendAll("literals", listOf("歯", "五"))
            }
        }

        // Then: The kanji containing the radicals "歯" and "五" are returned
        // And: The user gets information about which radicals they were
        // searching for
        assertEquals(HttpStatusCode.OK, response.status)

        val expectedRadicals = listOf("歯", "五")
        val expectedKanji = listOf("齬")

        val body = response.body<KanjiContainingRadicalsResponse>()
        val actualRadicals = body.radicals
        val actualKanji = body.kanji

        assertEquals(expectedRadicals, actualRadicals)
        assertEquals(expectedKanji, actualKanji)
    }

    @Test
    fun `looking up all kanji containing radicals without specifying the radicals`() =
        testApplication {
            // Given: The dictionary service is running with standard data
            val client = makeClient()
            application {
                module()
            }

            // When: The user searches for kanji containing radicals
            // And: They do not specify the radicals
            val response = client.get("/api/v1/radical/kanji-containing-radicals")

            // Then: Then the information that this request cannot be satisfied is
            // returned.
            assertEquals(HttpStatusCode.BadRequest, response.status)
            assertFails { response.body<KanjiContainingRadicalsResponse>() }
        }
    // endregion

    // region Test data
    companion object {
        private val firstFiveRadicals = listOf(
            RadicalOverviewModel(
                literal = "五",
                strokeCount = 4,
                numberOfKanji = 14
            ),
            RadicalOverviewModel(
                literal = "屯",
                strokeCount = 4,
                numberOfKanji = 9
            ),
            RadicalOverviewModel(
                literal = "穴",
                strokeCount = 5,
                numberOfKanji = 49
            ),
            RadicalOverviewModel(
                literal = "車",
                strokeCount = 7,
                numberOfKanji = 88
            ),
            RadicalOverviewModel(
                literal = "臣",
                strokeCount = 7,
                numberOfKanji = 41
            )
        )

        private val lastFourRadicals = listOf(
            RadicalOverviewModel(
                literal = "鳥",
                strokeCount = 11,
                numberOfKanji = 89
            ),
            RadicalOverviewModel(
                literal = "魚",
                strokeCount = 11,
                numberOfKanji = 81
            ),
            RadicalOverviewModel(
                literal = "歯",
                strokeCount = 12,
                numberOfKanji = 17
            ),
            RadicalOverviewModel(
                literal = "鼻",
                strokeCount = 14,
                numberOfKanji = 4
            )
        )
    }
    // endregion
}
