package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.KanjiContainingRadicalsResponse
import christianzoeller.dev.matane.backend.feature.model.PaginationModel
import christianzoeller.dev.matane.backend.feature.model.RadicalListResponse
import christianzoeller.dev.matane.backend.feature.model.RadicalOverviewModel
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
    internal suspend fun getRadicals(limit: Int, offset: Int): Result<RadicalListResponse> = runCatching {
        val radicals = repository.getRadicals(limit, offset).getOrThrow()
        val totalRecords = repository.getNumberOfRadicals().getOrThrow()
        RadicalListResponse(
            pagination = PaginationModel(
                currentOffset = offset,
                limit = limit,
                nextOffset = (offset.toLong() + limit).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                totalRecords = totalRecords
            ),
            radicals = radicals.map { RadicalOverviewModel(it.literal, it.strokeCount, it.numberOfKanji) }
        )
    }

    internal suspend fun getKanjiContainingRadicals(
        literals: List<String>
    ): Result<KanjiContainingRadicalsResponse> =
        repository.getKanjiContainingRadicals(literals)
            .map { KanjiContainingRadicalsResponse(radicals = literals, kanji = it) }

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
