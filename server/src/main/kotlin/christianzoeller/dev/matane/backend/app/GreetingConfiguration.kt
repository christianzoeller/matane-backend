package christianzoeller.dev.matane.backend.app

import christianzoeller.dev.matane.backend.datasource.GreetingDatasource
import christianzoeller.dev.matane.backend.datasource.GreetingDatasourceImpl
import christianzoeller.dev.matane.backend.feature.route.greetingRoutes
import christianzoeller.dev.matane.backend.feature.service.GreetingService
import christianzoeller.dev.matane.backend.feature.service.GreetingServiceImpl
import christianzoeller.dev.matane.backend.repository.GreetingRepository
import christianzoeller.dev.matane.backend.repository.GreetingRepositoryImpl
import io.ktor.server.application.*
import io.ktor.server.routing.*

/**
 * Wires the greeting feature together and installs its routes.
 *
 * This is the composition root for the greeting feature: it is the only place
 * aware of the concrete implementations of each layer.
 */
fun Application.configureGreeting() {
    val datasource: GreetingDatasource = GreetingDatasourceImpl()
    val repository: GreetingRepository = GreetingRepositoryImpl(datasource)
    val service: GreetingService = GreetingServiceImpl(repository)

    routing {
        greetingRoutes(service)
    }
}
