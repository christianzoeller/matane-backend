package christianzoeller.dev.matane.backend.feature.model

import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
internal data class KanjiResponse(
    val literal: String,
    val taughtInGrade: Int?,
    val isJouyou: Boolean,
    val isJinmeiyou: Boolean,
    val isJouyouVariant: Boolean,
    val groups: List<@Contextual KanjiReadingMeaningGroup>,
    val nanori: List<String>
)