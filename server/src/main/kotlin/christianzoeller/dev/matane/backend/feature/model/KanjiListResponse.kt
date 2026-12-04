package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class KanjiListResponse(
    val pagination: PaginationModel,
    val kanji: List<KanjiOverviewModel>
)
