package christianzoeller.dev.matane.backend.feature.route

import christianzoeller.dev.matane.backend.feature.service.RadicalService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Registers the radical endpoints, delegating to a [RadicalService].
 */
fun Route.radicalRoutes(radicalService: RadicalService) {
    get("/api/v1/radical/{literal}") {
        val literal = call.parameters["literal"]
        if (literal.isNullOrEmpty()) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        radicalService.getRadicalByLiteral(literal)
            .onSuccess { radical ->
                if (radical == null) {
                    call.respond(HttpStatusCode.NotFound)
                } else {
                    call.respond(radical)
                }
            }
            .onFailure { throwable ->
                call.application.environment.log.error("Failed to look up radical '$literal'", throwable)
                call.respond(HttpStatusCode.InternalServerError)
            }
    }
}
