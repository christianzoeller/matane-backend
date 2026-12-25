package christianzoeller.dev.matane.backend.feature.route

import christianzoeller.dev.matane.backend.feature.service.RadicalService
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

/**
 * Registers the radical endpoints, delegating to a [RadicalService].
 */
fun Route.radicalRoutes(radicalService: RadicalService) {
    get("/api/v1/radical/list") {
        val limit = call.request.queryParameters["limit"]?.toIntOrNull()
        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
        if (limit == null || limit <= 0 || offset < 0) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        radicalService.getRadicals(limit, offset)
            .onSuccess { call.respond(it) }
            .onFailure { throwable ->
                call.application.environment.log.error(
                    "Failed to look up the radical list",
                    throwable
                )
                call.respond(HttpStatusCode.InternalServerError)
            }
    }

    get("/api/v1/radical/kanji-containing-radicals") {
        val literals = call.request.queryParameters.getAll("literals")
        if (literals.isNullOrEmpty() || literals.any { it.isBlank() }) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        radicalService.getKanjiContainingRadicals(literals)
            .onSuccess { call.respond(it) }
            .onFailure { throwable ->
                call.application.environment.log.error("Failed to look up kanji by radicals", throwable)
                call.respond(HttpStatusCode.InternalServerError)
            }
    }

    get("/api/v1/radical/{literal}") {
        val literal = call.parameters["literal"]
        if (literal.isNullOrEmpty()) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        radicalService.getRadicalByLiteral(literal)
            .onSuccess { radical ->
                if (radical == null) {
                    call.respond(HttpStatusCode.BadRequest)
                } else {
                    call.respond(radical)
                }
            }
            .onFailure { throwable ->
                call.application.environment.log.error(
                    "Failed to look up radical '$literal'",
                    throwable
                )
                call.respond(HttpStatusCode.InternalServerError)
            }
    }
}
