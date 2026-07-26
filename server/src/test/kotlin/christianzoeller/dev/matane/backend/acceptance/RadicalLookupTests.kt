package christianzoeller.dev.matane.backend.acceptance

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
}
