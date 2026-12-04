package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class RadicalOverviewModel(
    val literal: String,
    val strokeCount: Int,
    val numberOfKanji: Int
)
