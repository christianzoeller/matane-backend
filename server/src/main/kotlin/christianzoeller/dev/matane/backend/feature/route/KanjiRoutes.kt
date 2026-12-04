package christianzoeller.dev.matane.backend.feature.route

import christianzoeller.dev.matane.backend.feature.model.KanjiListResponse
import christianzoeller.dev.matane.backend.feature.service.KanjiService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.Locale

/**
 * Registers the kanji endpoints, delegating to a [KanjiService].
 */
fun Route.kanjiRoutes(kanjiService: KanjiService) {
    route("/api/v1/kanji") {
        kanjiListRoute("/lists/taught-in-school", kanjiService::getKanjiTaughtInSchool)
        kanjiListRoute("/lists/jinmeiyou", kanjiService::getJinmeiyouKanji)
        kanjiListRoute("/lists/most-frequent") { limit, offset, _ ->
            kanjiService.getMostFrequentKanji(limit, offset)
        }

        get("/{literal}") {
            val literal = call.parameters["literal"]
            if (literal.isNullOrEmpty()) {
                call.respond(HttpStatusCode.BadRequest)
                return@get
            }

            val preferredLanguage = call.request.acceptLanguageItems()
                .firstOrNull()
                ?.value
                ?.let(Locale::forLanguageTag)

            kanjiService.getKanjiByLiteral(literal, preferredLanguage)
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
}

private fun Route.kanjiListRoute(
    path: String,
    getKanji: suspend (limit: Int, offset: Int, preferredLanguages: List<Locale>) -> Result<KanjiListResponse>
) {
    get(path) {
        val limit = call.request.queryParameters["limit"]?.toIntOrNull()
        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
        if (limit == null || limit <= 0 || offset < 0) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        val preferredLanguages = call.request.acceptLanguageItems()
            .filter { it.quality > 0 }
            .map { Locale.forLanguageTag(it.value) }
        getKanji(limit, offset, preferredLanguages)
            .onSuccess { call.respond(it) }
            .onFailure { throwable ->
                call.application.environment.log.error("Failed to look up kanji at '$path'", throwable)
                call.respond(HttpStatusCode.InternalServerError)
            }
    }
}
