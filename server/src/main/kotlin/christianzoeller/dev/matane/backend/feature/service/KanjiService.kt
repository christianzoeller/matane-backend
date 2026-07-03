package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.feature.model.KanjiResponse
import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.repository.KanjiRepository

/**
 * Service exposing kanji to the presentation layer, sourcing them from a
 * [KanjiRepository] and mapping the domain [Kanji] onto the API [KanjiResponse].
 */
class KanjiService(
    private val repository: KanjiRepository
) {
    internal suspend fun getKanjiByLiteral(literal: String): Result<KanjiResponse?> =
        repository.getKanjiByLiteral(literal)
            .map { it?.toResponse() }
}

private fun Kanji.toResponse(): KanjiResponse = KanjiResponse(
    literal = literal,
    taughtInGrade = (subset as? KanjiSubset.Kyouiku)?.taughtInGrade?.grade,
    isJouyou = subset is KanjiSubset.Jouyou,
    isJinmeiyou = subset is KanjiSubset.Jinmeiyou,
    isJouyouVariant = (subset as? KanjiSubset.Jinmeiyou)?.isJouyouKanjiVariant == true,
    groups = groups,
    nanori = nanori
)
