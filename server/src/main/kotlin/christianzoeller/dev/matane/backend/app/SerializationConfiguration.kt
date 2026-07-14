package christianzoeller.dev.matane.backend.app

import christianzoeller.dev.matane.backend.feature.serializer.KanjiReadingMeaningGroupSerializer
import christianzoeller.dev.matane.backend.feature.serializer.WordMeaningGroupSerializer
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
 * The [KanjiReadingMeaningGroupSerializer] and [WordMeaningGroupSerializer] are
 * registered contextually because their targets live in the model layer and
 * cannot carry serialization annotations of their own.
 */
fun Application.configureSerialization() {
    val json = Json {
        serializersModule = SerializersModule {
            contextual(KanjiReadingMeaningGroupSerializer)
            contextual(WordMeaningGroupSerializer)
        }
    }

    install(ContentNegotiation) {
        json(json)
    }
}
