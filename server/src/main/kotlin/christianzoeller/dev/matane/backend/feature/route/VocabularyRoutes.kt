package christianzoeller.dev.matane.backend.feature.route

import christianzoeller.dev.matane.backend.feature.service.VocabularyService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Registers the vocabulary endpoints, delegating to a [VocabularyService].
 */
fun Route.vocabularyRoutes(vocabularyService: VocabularyService) {
    get("/api/v1/word/{sequenceNumber}") {
        val sequenceNumber = call.parameters["sequenceNumber"]?.toLongOrNull()
        if (sequenceNumber == null) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        vocabularyService.getWordByJmdictSequenceNumber(sequenceNumber)
            .onSuccess { word ->
                if (word == null) {
                    call.respond(HttpStatusCode.NotFound)
                } else {
                    call.respond(word)
                }
            }
            .onFailure { throwable ->
                call.application.environment.log.error(
                    "Failed to look up word '$sequenceNumber'",
                    throwable
                )
                call.respond(HttpStatusCode.InternalServerError)
            }
    }
}
