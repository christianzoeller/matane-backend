package christianzoeller.dev.matane.backend.app

import christianzoeller.dev.matane.backend.datasource.RadicalDatasource
import christianzoeller.dev.matane.backend.datasource.RadicalDatasourceImpl
import christianzoeller.dev.matane.backend.feature.route.radicalRoutes
import christianzoeller.dev.matane.backend.feature.service.RadicalService
import christianzoeller.dev.matane.backend.repository.RadicalRepository
import christianzoeller.dev.matane.backend.repository.RadicalRepositoryImpl
import io.ktor.server.application.*
import io.ktor.server.routing.*

/**
 * Wires the radical feature together and installs its routes.
 *
 * This is the composition root for the radical feature: it is the only place
 * aware of the concrete implementations of each layer.
 */
fun Application.configureRadical() {
    val datasource: RadicalDatasource = RadicalDatasourceImpl()
    val repository: RadicalRepository = RadicalRepositoryImpl(datasource)
    val service = RadicalService(repository)

    routing {
        radicalRoutes(service)
    }
}
