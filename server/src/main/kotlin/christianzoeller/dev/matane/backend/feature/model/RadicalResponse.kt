package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class RadicalResponse(
    val literal: String,
    val strokeCount: Int,
    val numberOfKanji: Int,
    val kanjiWithStrokeCounts: Map<String, Int>
)
