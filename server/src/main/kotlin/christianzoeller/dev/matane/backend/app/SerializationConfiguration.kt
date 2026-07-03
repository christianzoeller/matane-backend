package christianzoeller.dev.matane.backend.app

import christianzoeller.dev.matane.backend.feature.serializer.KanjiReadingMeaningGroupSerializer
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

/**
 * Installs content negotiation so requests and responses are (de)serialized as
 * JSON.
 *
 * The [KanjiReadingMeaningGroupSerializer] is registered contextually because
 * its target lives in the model layer and cannot carry serialization
 * annotations of its own.
 */
fun Application.configureSerialization() {
    val json = Json {
        serializersModule = SerializersModule {
            contextual(KanjiReadingMeaningGroupSerializer)
        }
    }

    install(ContentNegotiation) {
        json(json)
    }
}
