package christianzoeller.dev.matane.backend.app

import christianzoeller.dev.matane.backend.datasource.KanjiDatasource
import christianzoeller.dev.matane.backend.datasource.KanjiDatasourceImpl
import christianzoeller.dev.matane.backend.feature.route.kanjiRoutes
import christianzoeller.dev.matane.backend.feature.service.KanjiService
import christianzoeller.dev.matane.backend.repository.KanjiRepository
import christianzoeller.dev.matane.backend.repository.KanjiRepositoryImpl
import io.ktor.server.application.*
import io.ktor.server.routing.*

/**
 * Wires the kanji feature together and installs its routes.
 *
 * This is the composition root for the kanji feature: it is the only place
 * aware of the concrete implementations of each layer.
 */
fun Application.configureKanji() {
    val datasource: KanjiDatasource = KanjiDatasourceImpl()
    val repository: KanjiRepository = KanjiRepositoryImpl(datasource)
    val service = KanjiService(repository)

    routing {
        kanjiRoutes(service)
    }
}
