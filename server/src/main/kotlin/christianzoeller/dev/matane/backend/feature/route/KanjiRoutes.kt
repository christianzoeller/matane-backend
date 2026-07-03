package christianzoeller.dev.matane.backend.feature.route

import christianzoeller.dev.matane.backend.feature.service.KanjiService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Registers the kanji endpoints, delegating to a [KanjiService].
 */
fun Route.kanjiRoutes(kanjiService: KanjiService) {
    get("/api/v1/kanji/{literal}") {
        val literal = call.parameters["literal"]
        if (literal.isNullOrEmpty()) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        kanjiService.getKanjiByLiteral(literal)
            .onSuccess { kanji ->
                if (kanji == null) {
                    call.respond(HttpStatusCode.NotFound)
                } else {
                    call.respond(kanji)
                }
            }
            .onFailure { throwable ->
                call.application.environment.log.error("Failed to look up kanji '$literal'", throwable)
                call.respond(HttpStatusCode.InternalServerError)
            }
    }
}
