package christianzoeller.dev.matane.backend.feature.route

import christianzoeller.dev.matane.backend.feature.service.GreetingService
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Registers the greeting endpoints, delegating to a [GreetingService].
 */
fun Route.greetingRoutes(greetingService: GreetingService) {
    get("/") {
        call.respondText(greetingService.greet("Ktor"))
    }
}
