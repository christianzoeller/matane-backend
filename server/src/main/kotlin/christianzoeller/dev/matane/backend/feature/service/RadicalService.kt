package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.RadicalResponse
import christianzoeller.dev.matane.backend.model.domain.Radical
import christianzoeller.dev.matane.backend.repository.RadicalRepository

/**
 * Service exposing radicals to the presentation layer, sourcing them from a
 * [RadicalRepository] and mapping the domain [Radical] onto the API
 * [RadicalResponse].
 */
class RadicalService(
    private val repository: RadicalRepository
) {
    internal suspend fun getRadicalByLiteral(
        literal: String
    ): Result<RadicalResponse?> =
        repository.getRadicalByLiteral(literal)
            .map { it?.toResponse() }
}

private fun Radical.toResponse(): RadicalResponse = RadicalResponse(
    literal = literal,
    strokeCount = strokeCount,
    numberOfKanji = numberOfKanji,
    kanjiWithStrokeCounts = kanjiWithStrokeCounts
)
