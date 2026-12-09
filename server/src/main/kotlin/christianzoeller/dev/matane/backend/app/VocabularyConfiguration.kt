package christianzoeller.dev.matane.backend.app

import christianzoeller.dev.matane.backend.datasource.KanjiDatasourceImpl
import christianzoeller.dev.matane.backend.datasource.VocabularyDatasource
import christianzoeller.dev.matane.backend.datasource.VocabularyDatasourceImpl
import christianzoeller.dev.matane.backend.feature.route.vocabularyRoutes
import christianzoeller.dev.matane.backend.feature.service.VocabularyService
import christianzoeller.dev.matane.backend.repository.KanjiRepositoryImpl
import christianzoeller.dev.matane.backend.repository.VocabularyRepository
import christianzoeller.dev.matane.backend.repository.VocabularyRepositoryImpl
import io.ktor.server.application.*
import io.ktor.server.routing.*

/**
 * Wires the vocabulary feature together and installs its routes.
 *
 * This is the composition root for the vocabulary feature: it is the only place
 * aware of the concrete implementations of each layer.
 */
fun Application.configureVocabulary() {
    val datasource: VocabularyDatasource = VocabularyDatasourceImpl()
    val repository: VocabularyRepository = VocabularyRepositoryImpl(datasource)
    val kanjiRepository = KanjiRepositoryImpl(KanjiDatasourceImpl())
    val service = VocabularyService(repository, kanjiRepository)

    routing {
        vocabularyRoutes(service)
    }
}
