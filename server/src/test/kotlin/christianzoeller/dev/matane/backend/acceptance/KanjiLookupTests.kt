package christianzoeller.dev.matane.backend.acceptance

import christianzoeller.dev.matane.backend.feature.model.KanjiResponse
import christianzoeller.dev.matane.backend.feature.serializer.KanjiReadingMeaningGroupSerializer
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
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

        val kanji = response.body<KanjiResponse>()
        assertEquals("海", kanji.literal)
        assertEquals(2, kanji.taughtInGrade)
        assertEquals(false, kanji.isJouyou)
        assertEquals(false, kanji.isJinmeiyou)
        assertEquals(false, kanji.isJouyouVariant)
        assertEquals(
            expected = listOf(
                KanjiReadingMeaningGroup(
                    meanings = listOf("sea", "ocean"),
                    onyomi = listOf("カイ"),
                    kunyomi = listOf("うみ")
                )
            ),
            actual = kanji.groups
        )
        assertEquals(
            expected = listOf(
                "あ", "あま", "うな", "うん", "え", "か", "た", "ひろ", "ひろし", "ぶ", "まち",
                "まま", "み", "め", "わたる"
            ),
            actual = kanji.nanori
        )
    }

    @Test
    fun `looking up an invalid kanji by literal`() = testApplication {
        // Given: The dictionary service is running with standard data
        application {
            module()
        }

        // When: The user searches for "umi"
        val response = client.get("/api/v1/kanji/umi")

        // Then: The information that such a does not exist is returned
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertFails { response.body<KanjiResponse>() }
    }
}