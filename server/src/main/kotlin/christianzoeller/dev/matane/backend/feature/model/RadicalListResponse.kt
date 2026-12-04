package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class RadicalListResponse(
    val pagination: PaginationModel,
    val radicals: List<RadicalOverviewModel>
)
